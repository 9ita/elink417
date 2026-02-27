package com.eactive.eai.common.monitor;

import java.io.Serializable;

/** 
* 1. 기능 : 처리내역 통계를 저장
* 2. 처리 개요 : 
* *     - MonitorVO에서 해당 키별로 HashMap에 보관
*       - 스커줄러에 의해 reset되고 reset 전에 DB에 저장함
*  
* 3. 주의사항 
*
* @author  : 
* @version : v 1.0.0
* @see : 관련 기능을 참조
* @since   : 
*/
public class StatMonitorLogVO implements Serializable {
	
	private String ymd;
	private String hour;
	private String min;
	
	private String bzwkDstcd;
	private String svcName;
	private String key; // optional
	private String sevrInstncName;
	private double prcssTtmVal;
	private double psvPrcssTtmVal;
	private double totalPrcssTtmVal;
	private long wholPrcssNoitm;
	private long errzNoitm;
	private long toutNoitm;
	private long nomalNoitm;
	
	public String toString() {
		StringBuffer sb = new StringBuffer();
		sb.append(  "ymd             =" + ymd);
		sb.append("\nhour            =" + hour);
		sb.append("\nmin             =" + min);
		sb.append("\nbzwkDstcd       =" + bzwkDstcd);
		sb.append("\nsvcName         =" + svcName);
		sb.append("\nkey             =" + key);
		sb.append("\nsevrInstncName  =" + sevrInstncName);
		sb.append("\nprcssTtmVal     =" + prcssTtmVal);
		sb.append("\npsvPrcssTtmVal  =" + psvPrcssTtmVal);
		sb.append("\ntotalPrcssTtmVal=" + totalPrcssTtmVal);
		sb.append("\nwholPrcssNoitm  =" + wholPrcssNoitm);
		sb.append("\nerrzNoitm       =" + errzNoitm);
		sb.append("\ntoutNoitm       =" + toutNoitm);
		sb.append("\nnomalNoitm      =" + nomalNoitm);

		return sb.toString();
	}

	public String getBzwkDstcd() {
		return bzwkDstcd;
	}

	public void setBzwkDstcd(String bzwkDstcd) {
		this.bzwkDstcd = bzwkDstcd;
	}

	public long getErrzNoitm() {
		return errzNoitm;
	}

	public void setErrzNoitm(long errzNoitm) {
		this.errzNoitm = errzNoitm;
	}

	public String getHour() {
		return hour;
	}

	public void setHour(String hour) {
		this.hour = hour;
	}

	public String getKey() {
		return key;
	}

	public void setKey(String key) {
		this.key = key;
	}

	public String getMin() {
		return min;
	}

	public void setMin(String min) {
		this.min = min;
	}

	public long getNomalNoitm() {
		return nomalNoitm;
	}

	public void setNomalNoitm(long nomalNoitm) {
		this.nomalNoitm = nomalNoitm;
	}

	public double getPrcssTtmVal() {
		return prcssTtmVal;
	}

	public void setPrcssTtmVal(double prcssTtmVal) {
		this.prcssTtmVal = prcssTtmVal;
	}

	public double getPsvPrcssTtmVal() {
		return psvPrcssTtmVal;
	}

	public void setPsvPrcssTtmVal(double psvPrcssTtmVal) {
		this.psvPrcssTtmVal = psvPrcssTtmVal;
	}

	public String getSevrInstncName() {
		return sevrInstncName;
	}

	public void setSevrInstncName(String sevrInstncName) {
		this.sevrInstncName = sevrInstncName;
	}

	public String getSvcName() {
		return svcName;
	}

	public void setSvcName(String svcName) {
		this.svcName = svcName;
	}

	public double getTotalPrcssTtmVal() {
		return totalPrcssTtmVal;
	}

	public void setTotalPrcssTtmVal(double totalPrcssTtmVal) {
		this.totalPrcssTtmVal = totalPrcssTtmVal;
	}

	public long getToutNoitm() {
		return toutNoitm;
	}

	public void setToutNoitm(long toutNoitm) {
		this.toutNoitm = toutNoitm;
	}

	public long getWholPrcssNoitm() {
		return wholPrcssNoitm;
	}

	public void setWholPrcssNoitm(long wholPrcssNoitm) {
		this.wholPrcssNoitm = wholPrcssNoitm;
	}

	public String getYmd() {
		return ymd;
	}

	public void setYmd(String ymd) {
		this.ymd = ymd;
	}

}
