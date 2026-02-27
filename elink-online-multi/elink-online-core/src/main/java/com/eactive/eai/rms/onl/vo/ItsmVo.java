package com.eactive.eai.rms.onl.vo;

import java.util.Calendar;

public class ItsmVo extends MonitorDataVo {
	
	// Monitoring time : YYYYmmddhhmmss 
	private String time ;
	
	// hostName <- use base class
	
	// cpu use
	private String cpu ;
	
	// memory usage
	private String memory ;
	
	// network in bps
	private String in ;
	
	// network out bps
	private String out ;
	
	// disk swap usage
	private String swap ;
	
	// disk useage
	private String disk ;
	
	
	// ITSM 서비스별 거래건수 관련 코드 ( 내부:07, 일괄:08, 대외:09, 공동:10 )
	private String code ;
	
	// 서비스별 거래건수 
	private int tranCount ;
	
	// 그룹사코드
	private String groupCoCd;


	public String getGroupCoCd() {
		return groupCoCd;
	}

	public void setGroupCoCd(String groupCoCd) {
		this.groupCoCd = groupCoCd;
	}

	/**
     * @return the code
     */
    public String getCode() {
        return code;
    }

    /**
     * @param code the code to set
     */
    public void setCode(String code) {
        this.code = code;
    }

    /**
     * @return the tranCount
     */
    public int getTranCount() {
        return tranCount;
    }

    /**
     * @param tranCount the tranCount to set
     */
    public void setTranCount(int tranCount) {
        this.tranCount = tranCount;
    }

    /**
	 * @return the time
	 */
	public String getTime() {
		return time;
	}

	/**
	 * @param time the time to set
	 */
	public void setTime(String time) {
		if( time != null ) {
			this.time = time ;
			return ;
		}
		
	    Calendar cal = Calendar.getInstance( );


	    // 14자리 포맷
	    this.time = String.format("%04d%02d%02d%02d%02d%02d",
	                                 cal.get(Calendar.YEAR),
	                                 (cal.get(Calendar.MONTH) + 1),
	                                 cal.get(Calendar.DAY_OF_MONTH),

	                                 cal.get(Calendar.HOUR_OF_DAY),
	                                 cal.get(Calendar.MINUTE),
	                                 cal.get(Calendar.SECOND)
	                             );
	}

	/**
	 * @return the cpu
	 */
	public String getCpu() {
		return cpu;
	}

	/**
	 * @param cpu the cpu to set
	 */
	public void setCpu(String cpu) {
		this.cpu = cpu;
	}

	/**
	 * @return the memory
	 */
	public String getMemory() {
		return memory;
	}

	/**
	 * @param memory the memory to set
	 */
	public void setMemory(String memory) {
		this.memory = memory;
	}

	/**
	 * @return the in
	 */
	public String getIn() {
		return in;
	}

	/**
	 * @param in the in to set
	 */
	public void setIn(String in) {
		this.in = in;
	}

	/**
	 * @return the out
	 */
	public String getOut() {
		return out;
	}

	/**
	 * @param out the out to set
	 */
	public void setOut(String out) {
		this.out = out;
	}

	/**
	 * @return the swap
	 */
	public String getSwap() {
		return swap;
	}

	/**
	 * @param swap the swap to set
	 */
	public void setSwap(String swap) {
		this.swap = swap;
	}

	/**
	 * @return the disk
	 */
	public String getDisk() {
		return disk;
	}

	/**
	 * @param disk the disk to set
	 */
	public void setDisk(String disk) {
		this.disk = disk;
	}

	public String toString() {
		StringBuffer sb = new StringBuffer();
		
		sb.append( "time=" + getTime() );
		sb.append( ", cpu=" + getCpu() );
		sb.append( ", memory=" + getMemory() );
		sb.append( ", in=" + getIn() );
		sb.append( ", out=" + getOut() );
		sb.append( ", swap=" + getSwap() );
		sb.append( ", disk=" + getDisk() );
		
		return sb.toString();
	}
}
