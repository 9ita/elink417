package com.eactive.eai.adapter.socket2.protocol.append.codec;

import org.apache.mina.common.ByteBuffer;
import org.apache.mina.common.IdleStatus;
import org.apache.mina.common.IoSession;
import org.apache.mina.filter.codec.ProtocolDecoderAdapter;
import org.apache.mina.filter.codec.ProtocolDecoderOutput;

import com.eactive.eai.adapter.EAIException;
import com.eactive.eai.adapter.socket2.common.CommonLib;
import com.eactive.eai.adapter.socket2.common.SMSLogger;
import com.eactive.eai.adapter.socket2.config.SocketAdapterContext;
import com.eactive.eai.adapter.socket2.config.SocketLoggerManager;
import com.eactive.eai.adapter.socket2.protocol.ByteMessage;
import com.eactive.eai.adapter.socket2.protocol.ISocketAdapter;
import com.eactive.eai.adapter.socket2.protocol.ProtocolHandler;
import com.eactive.eai.common.util.Logger;

public class AppendDecoder extends ProtocolDecoderAdapter  {
	protected final Logger logger;
	protected final Logger errLogger;
	
	private static final String errorCode = "RECEAINNA008";
	
	public static final int MAX_PAYLOAD_SIZE = 25 * 1024 * 1024;   // 25MB

	private static final String DECODER_STATE_KEY = AppendDecoder.class.getName() + ".STATE";

	private enum State {
		STATE_HEADER_READ, STATE_PAYLOAD_READ;
	}

	private static class CodecState {
		State       state = State.STATE_HEADER_READ; 
		ByteBuffer 	buffer = ByteBuffer.allocate(0).setAutoExpand(true);
		int      	payloadSize;
	}
	
	SocketAdapterContext context;
	ISocketAdapter adapter;

	public AppendDecoder(ISocketAdapter adapter) {
		this.adapter = adapter;
		this.context = adapter.getContext();

	    logger    = SocketLoggerManager.getInstance().getLogger(context.getAdapterGroupName());
	    errLogger = SocketLoggerManager.getInstance().getErrLogger();
	}

	@SuppressWarnings("static-access")
	public void decode(IoSession session, ByteBuffer in, ProtocolDecoderOutput out) throws Exception {
		CodecState codecState = (CodecState) session.getAttribute(DECODER_STATE_KEY);
		
		
		if (codecState == null) {
			String line = context.getAppendHead();
			ByteMessage head = new ByteMessage();
			while(line.indexOf("0x") != -1) {
					head.append(line.substring(0, line.indexOf("0x")));
					String hex = line.substring(line.indexOf("0x"), line.indexOf("0x")+4);	
					head.append((byte) Integer.parseInt(hex.substring(2), 16));
					line = line.substring(line.indexOf("0x")+4);				
			}
			head.append(line);

			line = context.getAppendTail();
			
			ByteMessage tail = new ByteMessage();
			while(line.indexOf("0x") != -1) {
					tail.append(line.substring(0, line.indexOf("0x")));
					String hex = line.substring(line.indexOf("0x"), line.indexOf("0x")+4);	
					tail.append((byte) Integer.parseInt(hex.substring(2), 16));
					line = line.substring(line.indexOf("0x")+4);				
			}
			tail.append(line);
			session.setAttribute("head",head);
			session.setAttribute("tail",tail);
			
			codecState = new CodecState();
			codecState.buffer.limit(context.getLlFieldOffset() + context.getLlFieldLength() + head.size() );
			session.setAttribute(DECODER_STATE_KEY, codecState);
		}
		ByteMessage head = (ByteMessage)session.getAttribute("head");
		ByteMessage tail = (ByteMessage)session.getAttribute("tail");
		if (head == null) head = new ByteMessage();
		if (tail == null) tail = new ByteMessage();
		

		if ( context.getTraceLevel() >= context.TRACE_LEVEL_TRACE ) {
			StringBuilder sb = new StringBuilder();
			sb.append("FixedHeaderDecoder");
			if (codecState.state == State.STATE_PAYLOAD_READ) {
				sb.append("(" + codecState.payloadSize + ")");
			}
			sb.append(" | decode : " + CommonLib.hexDump(in, context));
			logger.debug(sb.toString());
			adapter.addRecentRecvTrace(session, sb.toString());
		}

		while(in.hasRemaining()) {
			session.setIdleTime(IdleStatus.BOTH_IDLE, context.getTimeout());

			switch (codecState.state) {
			case STATE_HEADER_READ:		
				if (readHeader(session, codecState, in)) {
					/**
					 * payload size < 0 인 경우
					 */
					if (codecState.payloadSize < 0) {
						throw new EAIException(errorCode, context.getAdapterName() +
								" (" + context.getLlFieldType() + "," + context.getLlFieldOffset() + "," + context.getLlFieldLength() +
								") | when read header, ll length field is invalid | " + CommonLib.hexDump(codecState.buffer, context));						
					/**
					 * payload size == 0 인 경우
					 */
					} else if (codecState.payloadSize == 0) {
						if (context.isSync()) {
							throw new Exception("<RECV> payload size 0 (ping). 'SYNC' response type socket does not support ping(size 0) message.");
						}

			 			//codecState.state = State.STATE_HEADER_READ;
						session.setAttribute(ProtocolHandler.CODEC_STATE, codecState.state.toString());

			 			if ( context.getTraceLevel() >= context.TRACE_LEVEL_INFO ) {
							logger.info(context.getAdapterName() + " | <RECV> payload size 0 (ping) -> ignore. - " + CommonLib.hexDump(in, context));
							adapter.addRecentRecvTrace(session, "payload size 0 (ping) -> ignore. - " + CommonLib.hexDump(in, context));
						}

			 			/**
						 * header 값을 읽은 후 buffer의 position을 이동해 준다.
						 * 이 작업을 안해주면 무한루프에 빠질 수 있다.
						 * 예) 법원 공탁금 (_LAW_IN_SOC_AsS{...})
						 */
						codecState.buffer.position(0).limit(context.getLlFieldOffset() + context.getLlFieldLength());
						
						if (context.isPollingUse() && context.isPollingSender() && context.isPermanent()) {
							session.setIdleTime(IdleStatus.BOTH_IDLE, context.getPollingTimeout());
						}else{
							session.setIdleTime(IdleStatus.BOTH_IDLE, context.getIdleTimeout());
						}

						break;
					}
					/**
					 * ll.include = 'Y' - LL을 포함해서 넘긴다.
					 */
					if ("Y".equals(context.getLlInclude())) {
						try {
							codecState.buffer.position(context.getLlFieldOffset() + context.getLlFieldLength()+ head.size())
							                   .limit(codecState.payloadSize + context.getLlFieldLength()+ head.size() +tail.size());
						} catch(IllegalArgumentException e) {
							StringBuilder sb = new StringBuilder();
							sb.append(context.getAdapterName() + " | error when handling buffer | ");							
							sb.append("offset=" + context.getLlFieldOffset() + context.getLlFieldLength());
							sb.append(", limit=" + codecState.payloadSize + context.getLlFieldLength());
							logger.error(sb.toString());
			    			errLogger.error(sb.toString());
			    			adapter.addRecentError(sb.toString());
			    			SMSLogger.loggingSMS4Soc(context.getAdapterName(), context.getDescription(), "RECEAINNA007");
							throw e;
						}
					/**
					 * ll.include = 'N' - LL을 제외하고 넘긴다.
					 */
					} else {
						try {
							codecState.buffer.position(context.getLlFieldOffset()).limit(codecState.payloadSize);
						} catch(IllegalArgumentException e) {
							StringBuilder sb = new StringBuilder();
							sb.append(context.getAdapterName() + " | error when handling buffer | ");
							sb.append("offset=" + context.getLlFieldOffset());
							sb.append(", limit=" + codecState.payloadSize);
							logger.error(sb.toString());
			    			errLogger.error(sb.toString());
			    			adapter.addRecentError(sb.toString());
			    			SMSLogger.loggingSMS4Soc(context.getAdapterName(), context.getDescription(), "RECEAINNA007");
							throw e;
						}
					}
					
					/**
					 * offset + ll 을 읽었고, 더 이상 읽을 것(payload)이 없는 경우
					 * - ll.length value = ll.offset + ll.field.length
					 */
					if (codecState.buffer.position() == codecState.buffer.limit()) {
						byte[] bytes = new byte[codecState.buffer.limit()-head.size()-tail.size()];
						byte[] tails = new byte[tail.size()];
						codecState.buffer.position(head.size());
						codecState.buffer.get(bytes);
						codecState.buffer.get(tails);
						ByteMessage message = new ByteMessage(bytes);		
						out.write(message);
						codecState.buffer.position(0).limit(context.getLlFieldOffset() + context.getLlFieldLength() + head.size());
						
						if (context.isPollingUse() && context.isPollingSender() && context.isPermanent()) {
							session.setIdleTime(IdleStatus.BOTH_IDLE, context.getPollingTimeout());
						}else{
							session.setIdleTime(IdleStatus.BOTH_IDLE, context.getIdleTimeout());
						}
						
						
						break;
					}
						
					codecState.state = State.STATE_PAYLOAD_READ;
					session.setAttribute(ProtocolHandler.CODEC_STATE, codecState.state.toString());
				}
				break;
			case STATE_PAYLOAD_READ:
				if (readPayload(session, codecState, in)) {
					byte[] bytes = new byte[codecState.buffer.limit()-head.size()-tail.size()];
					byte[] tails = new byte[tail.size()];
					codecState.buffer.position(head.size());
					codecState.buffer.get(bytes);
					codecState.buffer.get(tails);
					ByteMessage message = new ByteMessage(bytes);
					out.write(message);
					codecState.buffer.position(0).limit(context.getLlFieldOffset() + context.getLlFieldLength() + head.size());
					
					//by short11
					//polling.role 이 Server 가 sender일 경우 오류가 있었음
					if (context.isPollingUse() && context.isPollingSender() && context.isPermanent()) {
						session.setIdleTime(IdleStatus.BOTH_IDLE, context.getPollingTimeout());
					}else{
						session.setIdleTime(IdleStatus.BOTH_IDLE, context.getIdleTimeout());
					}
					
		 			codecState.state = State.STATE_HEADER_READ;
					session.setAttribute(ProtocolHandler.CODEC_STATE, codecState.state.toString());
				}
				
				break;
			default :
			}
			
			session.setAttribute(ProtocolHandler.CODEC_STATE_BUFFER, CommonLib.hexDumpRead(codecState.buffer, context));
		}
	}

	private boolean readHeader(IoSession session, CodecState codecState, ByteBuffer in) throws Exception {
		ByteMessage head = (ByteMessage)session.getAttribute("head");
//		ByteMessage tail = (ByteMessage)session.getAttribute("tail");
		
        if (codecState.buffer.remaining() > in.remaining()) {
        	codecState.buffer.put(in);
            return false;
        }

    	while(codecState.buffer.hasRemaining()) {
    		codecState.buffer.put(in.get());
    	}
    	
		if ("BIN".equals(context.getLlFieldType())) {
			codecState.payloadSize = 0;
			for (int i=0; i<context.getLlFieldLength(); i++) {
				codecState.payloadSize += ((int) codecState.buffer.get(context.getLlFieldOffset() + i + head.size()) & 0xFF) * Math.pow(256, (context.getLlFieldLength()-i-1));
			}
		} else { // "CHAR"
			codecState.buffer.flip();
			try {
				byte[] header = new byte[context.getLlFieldLength()];				
				for (int i=0; i<context.getLlFieldLength(); i++) {
					header[i] = codecState.buffer.get(context.getLlFieldOffset() + i + head.size());
				}
				codecState.payloadSize = Integer.parseInt(new String(header));
			} catch (NumberFormatException e) {
				SMSLogger.loggingSMS4Soc(context.getAdapterName(), context.getDescription(), errorCode);
				throw new EAIException(errorCode, context.getAdapterName() +
						" (" + context.getLlFieldType() + "," + context.getLlFieldOffset() + "," + context.getLlFieldLength() 
						+ ") | when read header, number format is invalid - " 
						+ e.getMessage() + " | " + CommonLib.hexDump(codecState.buffer, context));
			}
		}
		if (codecState.payloadSize > MAX_PAYLOAD_SIZE) {
			throw new Exception("max payload size(" + MAX_PAYLOAD_SIZE + ") exceeded : " + 
					            codecState.payloadSize + " | " + 
					            CommonLib.hexDump(codecState.buffer, context));
		}
		
		/**
		 * ll.field.include = 'Y' - 헤더 길이를 빼 준다.
		 */
		if ("Y".equals(context.getLlFieldInclude())) {
			codecState.payloadSize = codecState.payloadSize - context.getLlFieldLength();
		}
		
		/**
		 * ll.offset.exclude = 'Y' - offset 만큼의 크기를 더해서 length를 계산한다.
		 */
		if ("Y".equals(context.getLlOffsetExclude())) {
			codecState.payloadSize = codecState.payloadSize + context.getLlFieldOffset();
		}
		
		return true;
	}

	private boolean readPayload(IoSession session, CodecState codecState, ByteBuffer in) throws Exception {

        if (codecState.buffer.remaining() > in.remaining()) {
        	codecState.buffer.put(in);
            return false;
        }
        
    	while(codecState.buffer.hasRemaining()) {
    		codecState.buffer.put(in.get());
    	}
		
		return true;
	}
}
