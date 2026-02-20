package com.eactive.eai.rms.client;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.ObjectStreamClass;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.DatagramChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import com.eactive.eai.rms.client.util.KeyValueExtMap;
import com.eactive.eai.rms.onl.vo.UdpHealthcheckVO;
import org.springframework.beans.factory.InitializingBean;

import com.eactive.eai.rms.client.common.AbstractSocketClient;
import com.eactive.eai.rms.client.context.RmsProperties;
import com.eactive.eai.rms.onl.vo.MonitorDataVo;

/**
 * The Class SocketClientUdpImpl.
 * <ul>
 * <li>1. Function :</li>
 * <li>2. Summary :</li>
 * <li>3. Notification :</li>
 * </ul>
 * 
 * @author  : $Author: 윤창용 $
 * @version : $Revision: 1.12 $
 */
public class SocketClientUdpImpl extends AbstractSocketClient implements
        InitializingBean {

    /**
     * F/W logger.
     */
    private static com.eactive.eai.common.util.Logger logger = com.eactive.eai.common.util.Logger.getLogger(com.eactive.eai.common.util.Logger.LOGGER_CLIENT);

    private KeyValueExtMap<DatagramChannel, String, AtomicInteger> dChannels = new KeyValueExtMap<DatagramChannel, String, AtomicInteger>();
    private static final int SELECT_TIMEOUT = 2000; // 0.5s
    private static final int MAX_MISSED = 4;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private Future<?> retryTask;
    private static Set<String> validIps = ConcurrentHashMap.newKeySet();

    public synchronized void afterPropertiesSet() throws Exception {
        if (logger.isDebugEnabled()) {
            logger.debug("RMS_DEBUG:start afterPropertiesSet()");
        }
        connect();

        if (logger.isDebugEnabled()) {
            logger.debug("RMS_DEBUG:end   afterPropertiesSet()");
        }
    }

    public boolean reload() {
        try {
            return connect();
        } catch (Exception e) {
            logger.error("Reload Error.", e);
        }
        return false;
    }

    public boolean reconnect(String ip) throws IOException {
        logger.info("SocketClientUdpImpl] reconnection start " + ip);
        //destory
        DatagramChannel ch = dChannels.getByValue(ip);
        if (ch != null) {
            try {
                ch.disconnect();
            } catch (Exception e) {

            }
            dChannels.removeByKey(ch);
        }
        int port = rmsProperties.getIntProperty(RmsProperties.RMS_SERVER_PORT_KEY);
        DatagramChannel newCh = null;
        try {
            newCh = getChannel(ip,port);
        } catch (Exception e) {
            return false;
        }
        this.dChannels.put(newCh, ip, new AtomicInteger(0));
        logger.info("SocketClientUdpImpl] reconnection end " + ip);
        return true;

    }

    private boolean connect() throws Exception {
        logger.info("SocketClientUdpImpl] connection start");
        destroy();

        String ipString = rmsProperties.getStringProperty(RmsProperties.RMS_SERVER_IP_KEY);
        int port = rmsProperties.getIntProperty(RmsProperties.RMS_SERVER_PORT_KEY);
        boolean isAdd = false;
        if (ipString != null) {
            String[] ips = ipString.split(",");

            if (ips != null && ips.length > 0) {
                for (int i = 0; i < ips.length; i++) {
                    String ip = ips[i];
                    DatagramChannel ch = null;
                    try {
                        ch = getChannel(ip, port);
                    }catch(Exception e){
                        validIps.add(ip);
                        isAdd= true;
                        continue;
                    }
                    this.dChannels.put(ch, ip, new AtomicInteger(0));
                }
            }
        }
        logger.info("SocketClientUdpImpl] connection end");
        if (isAdd) {
            retryThread();
            return false;
        }
        return true;
    }
    private DatagramChannel getChannel(String ip, int port) throws Exception{
        DatagramChannel ch = null;
        try {
            ch = DatagramChannel.open();
            InetSocketAddress ad = new InetSocketAddress(ip, port);
            ch.connect(ad);
            ch.configureBlocking(false);
            logger.info("SocketClientUdpImpl] udp address hostname=" + ad.getHostName() + ", port=" + ad.getPort());
        } catch (Exception e) {
            if (ch != null) try {ch.disconnect();} catch (Exception e1) {}
            logger.error("SocketClientUdpImpl] udp address hostname=" + ip + ", port=" + port + " connection error " + e.getMessage(), e);
            throw e;
        }
        return ch;
    }

    public void send(final MonitorDataVo vo) {
        boolean isHealthCheck = (vo instanceof UdpHealthcheckVO );

        // 현재 900k 이지만 테스트 수행수 적정 사이즈로 조정한다.
        ByteBuffer buffer = ByteBuffer.allocate(1024 * 10);
        buffer.position(4);
        try {
            try {
                ObjectOutputStream out = new ObjectOutputStream(asOutputStream(buffer)) {
                    protected void writeClassDescriptor(ObjectStreamClass desc)
                            throws IOException {
                        String className = desc.getName();
                        if (primitiveTypeNames.contains(className)) {
                            write(0);
                            super.writeClassDescriptor(desc);
                        } else {
                            write(1);
                            writeUTF(desc.getName());
                        }
                    }
                };
                out.writeObject(vo);
                out.flush();
            } catch (IOException e) {
                throw e;
            }

            int size = buffer.position() - 4;
            buffer.position(0);
            buffer.putInt(size);
            buffer.position(4 + size);

            buffer.flip();
            for (DatagramChannel ch : dChannels.keySet()) {
                String remoteAddress = "";
                try{
                    remoteAddress = ch.getRemoteAddress().toString();
                }catch (Exception e){
                    remoteAddress = null;
                }

                try {
                    if (!ch.isConnected()) {
                        logger.warn("DatagramChannel Not Connected. remote address :" + remoteAddress);
                        continue;
                    }
                    if (isHealthCheck) {
                        if (!waitForResponse(ch, buffer)) {
                            logger.error("Not response OK. remote address: " + remoteAddress);
                            dChannels.getExt(ch).incrementAndGet();
                        }
                    } else {
                        //buffer.position(0);
                        buffer.rewind(); // position(0) 대신 rewind() 사용하여 성능 최적화
                        int written = ch.write(buffer);
                        logger.debug("DatagramChannel send data : " + written + " remote address :" + remoteAddress);
                    }
                } catch (Exception e) {
                    if (isHealthCheck) {
                        dChannels.getExt(ch).incrementAndGet();
                    }
                    logger.error("RMS_ERROR : channel write error remote address[" + remoteAddress + "]", e);
                } catch (Throwable t) {
                    if (isHealthCheck) {
                        dChannels.getExt(ch).incrementAndGet();
                    }
                    logger.error("RMS_ERROR : channel write error remote address[" + remoteAddress + "]", t);
                }
            }
        } catch (Exception e) {
            // 현재 AIX 의 udp_send buffer size 가 1M 로 설정되어 있음. ( 2009.02.23 )
            logger.error("RMS_ERROR : UDP buffer size error buffer.limit()=" + buffer.limit(), e);
        }
        if (isHealthCheck) {
            List<String> noResponseList = new CopyOnWriteArrayList<String>();
            for (DatagramChannel ch : dChannels.keySet()) {
                // 일정 횟수 이상 "OK" 못 받으면 재연결
                if (dChannels.getExt(ch).get() >= MAX_MISSED) {
                    logger.error("No OK for " + dChannels.getExt(ch).get() + " times. Reconnecting..." + dChannels.getByKey(ch));
                    noResponseList.add(dChannels.getByKey(ch));
                }
            }
            if (!noResponseList.isEmpty()) {
                for (String ip : noResponseList) {
                    DatagramChannel ch = dChannels.getByValue(ip);
                    try {
                        ch.disconnect();
                    } catch (Exception e) {
                    }
                    dChannels.removeByValue(ip);
                }
                for (String ip : noResponseList) {
                    validIps.add(ip);
                }
                retryThread();
            }
        }
    }

    public OutputStream asOutputStream(final ByteBuffer buffer) {
        return new OutputStream() {
            public void write(byte[] b, int off, int len) {
                buffer.put(b, off, len);
            }

            public void write(int b) {
                buffer.put((byte) b);
            }
        };
    }

    public void destroy() {
        for (DatagramChannel ch : dChannels.keySet()) {
            if (ch != null) {
                try {
                    ch.disconnect();
                } catch (Exception ex) {
                    logger.error("udp destory error=" + ex.getMessage(), ex);
                }
            }
        }
        dChannels.clear();
        validIps.clear();
    }
    public String channelLog()  {
        StringBuffer sb = new StringBuffer();
        for (DatagramChannel ch : dChannels.keySet()) {
            try {
                if (sb.length() > 0){
                    sb.append("\n");
                }
                sb.append(dChannels.getByKey(ch)+"[local address : " + ch.getLocalAddress() + ",");
                sb.append("remote address : " + ch.getRemoteAddress()+"]");
            }catch (Exception e){
                sb.append("["+e.getMessage()+"]");
            }
        }
        return sb.toString();
    }
    public String threadLog(){
        StringBuffer sb = new StringBuffer();
        sb.append(retryTask);
        sb.append("\n");
        sb.append("not valid ip").append("\n");
        sb.append("[");
        for(String ip : validIps){
            sb.append(ip).append(",");
        }
        sb.append("]");
        return sb.toString();
    }

    private static final Set primitiveTypeNames = new HashSet();

    static {
        primitiveTypeNames.add("void");
        primitiveTypeNames.add("boolean");
        primitiveTypeNames.add("byte");
        primitiveTypeNames.add("char");
        primitiveTypeNames.add("short");
        primitiveTypeNames.add("int");
        primitiveTypeNames.add("long");
        primitiveTypeNames.add("float");
        primitiveTypeNames.add("double");
    }

    private boolean waitForResponse(DatagramChannel channel, ByteBuffer writeBuffer) throws IOException {

        try(Selector selector = Selector.open();){
	        channel.register(selector, SelectionKey.OP_READ);
	        writeBuffer.position(0);
	        int written = channel.write(writeBuffer);
	        logger.debug("written=" + written);
	
	        int readyChannels = selector.select(SELECT_TIMEOUT);
	        if (readyChannels == 0) {
	            // 타임아웃 내에 아무 이벤트가 없음 -> 응답 미수신
	            return false;
	        }
	
	        Iterator<SelectionKey> it = selector.selectedKeys().iterator();
	        while (it.hasNext()) {
	            SelectionKey key = it.next();
	            it.remove();
	
	            if (key.isReadable()) {
	                DatagramChannel ch = (DatagramChannel) key.channel();
	                ByteBuffer buffer = ByteBuffer.allocate(1024);
	                buffer.clear();
	
	                InetSocketAddress from = (InetSocketAddress) ch.receive(buffer);
	                if (from != null) {
	                    buffer.flip();
	                    String response = new String(buffer.array(), 0, buffer.limit());
	                    logger.debug("UDP received:" + response);
	                    if ("OK".equals(response)) {
	                        return true;
	                    } else {
	                        return false;
	                    }
	                }
	            }
	        }
	        return false;
        }
    }
    private void retryThread() {
        if (retryTask != null && !retryTask.isDone()) {
            retryTask.cancel(true);  // 이전 스레드 중지 요청
        }

        Future<?> newTask = executor.submit(() -> {
            Thread.currentThread().setName("UDP-ConnectionRetry");
            while (!Thread.currentThread().isInterrupted() && !validIps.isEmpty()) {
                try {
                    Iterator<String> iterator = validIps.iterator();
                    while (iterator.hasNext()) {
                        String ip = iterator.next();
                        if (reconnect(ip)) {
                            iterator.remove();
                        }
                    }
                } catch (Throwable t) {
                    logger.error(" - Reconnection error: " + t.getMessage(),t);
                }

                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    logger.error(" - Interrupted. Stopping retry task.");
                    Thread.currentThread().interrupt(); // 인터럽트 플래그 복구 후 종료
                    break;
                }
            }
        });
        retryTask = newTask;
    }
}