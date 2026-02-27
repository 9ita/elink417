package com.eactive.eai.adapter.socket2.protocol.append.codec;

import com.eactive.eai.adapter.socket2.common.CommonLib;
import com.eactive.eai.adapter.socket2.config.SocketAdapterContext;
import com.eactive.eai.adapter.socket2.config.SocketLoggerManager;
import com.eactive.eai.adapter.socket2.protocol.ByteMessage;
import com.eactive.eai.adapter.socket2.protocol.ISocketAdapter;
import com.eactive.eai.common.util.Logger;
import org.apache.mina.common.ByteBuffer;
import org.apache.mina.common.IoSession;
import org.apache.mina.filter.codec.ProtocolEncoder;
import org.apache.mina.filter.codec.ProtocolEncoderOutput;

public class AppendEncoder implements ProtocolEncoder {	
	protected final Logger logger;
	protected final Logger errLogger;

	SocketAdapterContext context;
	ISocketAdapter adapter;
	
	public AppendEncoder(ISocketAdapter adapter) {
		this.adapter = adapter;
		this.context = adapter.getContext();

	    logger    = SocketLoggerManager.getInstance().getLogger(context.getAdapterGroupName());
	    errLogger = SocketLoggerManager.getInstance().getErrLogger();
	}

	public void encode(IoSession session, Object message, ProtocolEncoderOutput out) throws Exception {
		ByteMessage m = null;
		if (message == null) {
			throw new Exception("cannot write null message.");
		} else if (message instanceof ByteMessage) {
			m = (ByteMessage) message;
		} else if (message instanceof String) {
			m = new ByteMessage((String) message);
		} else if (message instanceof byte[]) {
			m = new ByteMessage((byte[]) message);
		} else {
			throw new Exception("cannot write unknow format message.");
		}				
		/**
		 * head size 및 value
		 */
		
		String line = context.getAppendHead();
		ByteMessage head = new ByteMessage();
		while(line.indexOf("0x") != -1) {
				head.append(line.substring(0, line.indexOf("0x")));
				String hex = line.substring(line.indexOf("0x"), line.indexOf("0x")+4);	
				head.append((byte) Integer.parseInt(hex.substring(2), 16));
				line = line.substring(line.indexOf("0x")+4);				
		}
		head.append(line);
		
		/**
		 * tail size 및 value
		 */
		line = context.getAppendTail();
		
		ByteMessage tail = new ByteMessage();
		while(line.indexOf("0x") != -1) {
				tail.append(line.substring(0, line.indexOf("0x")));
				String hex = line.substring(line.indexOf("0x"), line.indexOf("0x")+4);	
				tail.append((byte) Integer.parseInt(hex.substring(2), 16));
				line = line.substring(line.indexOf("0x")+4);				
		}
		tail.append(line);
		
		
		
		/**
		 * ll.include = 'Y'  -  통째로 보낸다.
		 */
		if ("Y".equals(context.getLlInclude())) {
			ByteBuffer buffer = ByteBuffer.allocate(m.size() - context.getLlFieldLength());
			buffer.put(m.getBytes(0, context.getLlFieldOffset()));
			buffer.put(m.getBytes(context.getLlFieldOffset() + context.getLlFieldLength()));
			buffer.flip();
			m.setByteBuffer(buffer);
		}

		int length = m.size();
		ByteBuffer buffer = ByteBuffer.allocate(context.getLlFieldLength() + length + head.size()+ tail.size()).limit(context.getLlFieldLength() + length+ head.size()+ tail.size());

		/**
		 * ll.field.include = 'Y'  -  header 길이 포함하여 ll 을 계산한다.
		 */
		if ("Y".equals(context.getLlFieldInclude())) {
			length = length + context.getLlFieldLength();
		}

		/**
		 * ll.offset.exclude = 'Y'  -  offset 만큼의 크기를 빼서 length를 계산한다.
		 */
		if ("Y".equals(context.getLlOffsetExclude())) {
			length = length - context.getLlFieldOffset();
		}

		/**
		 * [1] head 추가
		 */
		
		buffer.put(head.getBytes());
        /**
         * [2] before-payload
         */
        buffer.put(m.getBytes(0, context.getLlFieldOffset()));
		
		/**
		 * [3] write header
		 */
    	if ("BIN".equals(context.getLlFieldType())) {
    		int tmpLength = length;
			byte[] header = new byte[context.getLlFieldLength()];
			for (int i = context.getLlFieldLength()-1; i>=0; i--) {
				header[i] = (byte) (tmpLength % 256);
				tmpLength = tmpLength / 256;
			}
    		buffer.put(header);
    	} else { // "CHAR"
    		String lenStr = CommonLib.getFormatString(length, context.getLlFieldLength());
    		buffer.put(lenStr.getBytes());
    	}
        /**
         * [4] after-payload
         */
        buffer.put(m.getBytes(context.getLlFieldOffset(), m.getBytes().length - context.getLlFieldOffset()));
        
        
		/**
		 * [5]tail 추가
		 */
		buffer.put(tail.getBytes());        
        
        
        /**
         * write
         */
        int mark = buffer.position();
        buffer.position(0);
		if ( context.getTraceLevel() >= SocketAdapterContext.TRACE_LEVEL_TRACE ) {
			logger.debug(context.getAdapterName() + " | FixedHeaderEncoder | encode : " + CommonLib.hexDump(buffer, context));
			adapter.addRecentSendTrace(session, "FixedHeaderEncoder | encode : " + CommonLib.hexDump(buffer, context));
		}
        buffer.position(mark);
        buffer.flip();
		out.write(buffer);
		out.flush();
	}

	public void dispose(IoSession session) throws Exception {
   // empty
 }
}
