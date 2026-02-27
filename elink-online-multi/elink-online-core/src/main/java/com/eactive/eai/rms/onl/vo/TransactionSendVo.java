package com.eactive.eai.rms.onl.vo;

import java.util.HashMap;

import com.eactive.eai.common.monitor.MonitorVO;

public class TransactionSendVo extends MonitorDataVo {

    private String cmd;

    private String key1;

    private String key2;

    private MonitorVO vo;
    
    /**
     * 서버로 부터 수신받은 MonitorVO 객체들은 저장해 두기 위한 임시 저장소
     * UDP 통신시 에는 NULL 상태 이다.
     */
    private HashMap<String, HashMap<String,MonitorVO>> mapRepo;

    /**
     * @return the cmd
     */
    public String getCmd() {
        return cmd;
    }

    /**
     * @param cmd the cmd to set
     */
    public void setCmd(String cmd) {
        this.cmd = cmd;
    }

    /**
     * @return the key1
     */
    public String getKey1() {
        return key1;
    }

    /**
     * @param key1 the key1 to set
     */
    public void setKey1(String key1) {
        this.key1 = key1;
    }

    /**
     * @return the key2
     */
    public String getKey2() {
        return key2;
    }

    /**
     * @param key2 the key2 to set
     */
    public void setKey2(String key2) {
        this.key2 = key2;
    }

    /**
     * @return the vo
     */
    public MonitorVO getVo() {
        return vo;
    }

    /**
     * @param vo the vo to set
     */
    public void setVo(MonitorVO vo) {
        this.vo = vo;
    }
    
    public HashMap<String, HashMap<String,MonitorVO>> getMapRepo() {
        if( mapRepo == null ) {
            //최초 요청시
            mapRepo = new HashMap<String, HashMap<String,MonitorVO>>();
        }
        return mapRepo;
    }
    
    public void setMapRepo( String key1, String key2, MonitorVO vo ) {        
        if( mapRepo == null ) {
            mapRepo = new HashMap<String, HashMap<String,MonitorVO>>();
        }
        
        HashMap<String,MonitorVO> map = mapRepo.get(key1);
        if( map == null ) {
            map = new HashMap<String,MonitorVO>();
            map.put(key2, vo);
            mapRepo.put(key1, map);
        } else {
            map.put(key2, vo);
        }
    }

	@Override
	public String toString() {
		return "TransactionSendVo [cmd=" + cmd + ", key1=" + key1 + ", key2=" + key2 + ", vo=" + vo + ", mapRepo="
				+ mapRepo + "]";
	}
    
}
