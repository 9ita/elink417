package com.eactive.eai.adapter.socket2.protocol.inisafenatn.codec;

import com.eactive.eai.adapter.EAIException;
import com.eactive.eai.adapter.socket2.common.CommonLib;
import com.eactive.eai.adapter.socket2.common.SMSLogger;
import com.eactive.eai.adapter.socket2.config.SocketAdapterContext;
import com.eactive.eai.adapter.socket2.config.SocketLoggerManager;
import com.eactive.eai.adapter.socket2.protocol.ByteMessage;
import com.eactive.eai.adapter.socket2.protocol.ISocketAdapter;
import com.eactive.eai.adapter.socket2.protocol.ProtocolHandler;
import com.eactive.eai.adapter.socket2.protocol.inisafenatn.handshake.InisafeNatnPayloadFilter;
import com.eactive.eai.adapter.socket2.protocol.inisafenatn.handshake.InisafeNatnPayloadFilter.FilterState;
import com.eactive.eai.common.util.Logger;
import org.apache.mina.common.ByteBuffer;
import org.apache.mina.common.IdleStatus;
import org.apache.mina.common.IoSession;
import org.apache.mina.filter.codec.ProtocolDecoderAdapter;
import org.apache.mina.filter.codec.ProtocolDecoderOutput;

public class InisafeNatnPayloadDecoder extends ProtocolDecoderAdapter  {
	protected final Logger logger;
	protected final Logger errLogger;
	
	public static final int MAX_PAYLOAD_SIZE = 100 * 1024;   // 100KB

	private static final String DECODER_STATE_KEY = InisafeNatnPayloadDecoder.class.getName() + ".STATE";
	private static final String H_DECODER_STATE_KEY = "H" + InisafeNatnPayloadDecoder.class.getName() + ".STATE";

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

	public InisafeNatnPayloadDecoder(ISocketAdapter adapter) {
		this.adapter = adapter;
		this.context = adapter.getContext();

	    logger    = SocketLoggerManager.getInstance().getLogger(context.getAdapterGroupName());
	    errLogger = SocketLoggerManager.getInstance().getErrLogger();
	}

	public void decode(IoSession session, ByteBuffer in, ProtocolDecoderOutput out) throws Exception {
		boolean isHandshakeState = false;
		FilterState filterState = (FilterState) session.getAttribute(InisafeNatnPayloadFilter.FILTER_STATE_KEY);
		if (filterState != null && filterState.state != InisafeNatnPayloadFilter.State.STATE_MESSAGE) {
			isHandshakeState = true;
		}
		
		if (isHandshakeState) {
			decodeHandshake(session, in, out);
		} else {
			decodeMessage(session, in, out);
		}		
	}
	
	private void decodeHandshake(IoSession session, ByteBuffer in, ProtocolDecoderOutput out) throws Exception {
		if ( context.getTraceLevel() >= SocketAdapterContext.TRACE_LEVEL_TRACE ) {
			logger.debug(context.getAdapterName() + " | InisafeNatnPayloadDecoder | handshake : " + CommonLib.hexDump(in, context));
			adapter.addRecentRecvTrace(session, "InisafeNatnPayloadDecoder | handshake : " + CommonLib.hexDump(in, context));
		}		
		
		CodecState codecState = (CodecState) session.getAttribute(H_DECODER_STATE_KEY);
		if (codecState == null) {
			codecState = new CodecState();
			codecState.buffer.limit(InisafeNatnPayloadConstants.COMMON_LENGTH); // LL Field 길이값(4): 전체전문 - LL필드길이
			session.setAttribute(H_DECODER_STATE_KEY, codecState);
		}

		while(in.hasRemaining()) {
			session.setIdleTime(IdleStatus.BOTH_IDLE, context.getTimeout());

			switch (codecState.state) {
			case STATE_HEADER_READ:		
				if (readHeader(session, codecState, in)) {	//length 읽은 이후?
					//데이터 읽기
					codecState.buffer.position(InisafeNatnPayloadConstants.COMMON_LENGTH).limit(4+codecState.payloadSize);					
					codecState.state = State.STATE_PAYLOAD_READ;
					session.setAttribute(ProtocolHandler.CODEC_STATE, codecState.state.toString());
				}
				break;
			case STATE_PAYLOAD_READ:
				if (readPayload(session, codecState, in)) {
					//암호화 부분 : (length) + 암호회
					byte[] individualLL = new byte[4];
					codecState.buffer.position(InisafeNatnPayloadConstants.COMMON_LENGTH).get(individualLL);
					int individualLength = Integer.parseInt(new String(individualLL));
					byte[] bytes = new byte[individualLength-4];
					codecState.buffer.position(InisafeNatnPayloadConstants.COMMON_LENGTH+4).get(bytes);
					ByteMessage message = new ByteMessage(bytes);
					out.write(message);
					
					codecState.buffer.position(0).limit(InisafeNatnPayloadConstants.COMMON_LENGTH);
					if (context.isClient() && context.isPermanent() && context.isPollingUse()) {
						session.setIdleTime(IdleStatus.BOTH_IDLE, context.getPollingTimeout());
					} else {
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

	private void decodeMessage(IoSession session, ByteBuffer in, ProtocolDecoderOutput out) throws Exception {
		
		if ( context.getTraceLevel() >= SocketAdapterContext.TRACE_LEVEL_TRACE ) {
			logger.debug(context.getAdapterName() + " | InisafeNatnPayloadDecoder | decode : " + CommonLib.hexDump(in, context));
			adapter.addRecentRecvTrace(session, "InisafeNatnPayloadDecoder | decode : " + CommonLib.hexDump(in, context));
		}		

		CodecState codecState = (CodecState) session.getAttribute(DECODER_STATE_KEY);
		
		int ll = context.getLlFieldLength();
		if (codecState == null) {
			codecState = new CodecState();
			codecState.buffer.limit(ll + context.getRecvPayloadLength());			
			session.setAttribute(DECODER_STATE_KEY, codecState);
		}

		while(in.hasRemaining()) {
			session.setIdleTime(IdleStatus.BOTH_IDLE, context.getTimeout());
			if (readPayload(session, codecState, in)) {
				byte[] bytes = new byte[codecState.buffer.limit() - ll];
				codecState.buffer.position(ll);
				codecState.buffer.get(bytes);
				ByteMessage message = new ByteMessage(bytes);
				out.write(message);

    			codecState.buffer.position(0).limit(ll + context.getRecvPayloadLength());

				if (context.isClient() && context.isPermanent() && context.isPollingUse()) {
					session.setIdleTime(IdleStatus.BOTH_IDLE, context.getPollingTimeout());
				} else {
					session.setIdleTime(IdleStatus.BOTH_IDLE, context.getIdleTimeout());
				}
			}
			session.setAttribute(ProtocolHandler.CODEC_STATE_BUFFER, CommonLib.hexDumpRead(codecState.buffer, context));
		}
	}
	
	private boolean readHeader(IoSession session, CodecState codecState, ByteBuffer in) throws Exception {
        if (codecState.buffer.remaining() > in.remaining()) {
        	codecState.buffer.put(in);
            return false;
        }

    	while(codecState.buffer.hasRemaining()) {
    		codecState.buffer.put(in.get());
    	}    	
		
		codecState.buffer.flip();
		try {
			byte[] commonLL = new byte[4];			
			codecState.buffer.position(0).get(commonLL);
			codecState.payloadSize = Integer.parseInt(new String(commonLL));	//전문 전체 크기
			codecState.buffer.position(0);
		} catch (NumberFormatException e) {
//			SMSLogger.loggingSMSWithCode(context.getAdapterName(), "RECEAINNA008");
			SMSLogger.loggingSMS4Soc(context.getAdapterName(), context.getDescription(), "RECEAINNA008");
			throw new EAIException("RECEAINNA008", context.getAdapterName() +
					"when read header, number format is invalid - " 
					+ e.getMessage() + " | " + CommonLib.hexDump(codecState.buffer, context));
		}
		
		if (codecState.payloadSize > MAX_PAYLOAD_SIZE) {
			throw new Exception("max payload size(" + MAX_PAYLOAD_SIZE + ") exceeded : " + codecState.payloadSize);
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
