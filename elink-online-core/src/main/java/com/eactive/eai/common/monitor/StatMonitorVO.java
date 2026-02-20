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
public class StatMonitorVO implements Serializable {
	// 정상처리
	private long cnt100;
	private long cnt200;
	private long cnt300;
	private long cnt400;
	
	// 에러 
	private long err100;
	private long err200;
	private long err300;
	private long err400;
	private long err900;
	
	// 타임아웃
	private long timeout300;
	private long timeout400;
	private long timeout900;
	
	// 시스템에러 (에러에 간수 포함됨, 중복 count)
	private long system100;
	private long system200;
	private long system300;
	private long system400;
	private long system900;
	
	private double  sumOfprocessTime; // 전체처리시간
	private double  psvSumOfPssTime;  // 수동처리시간
	
	public long getCnt100() {
		return cnt100;
	}
	public void setCnt100(long cnt100) {
		this.cnt100 = cnt100;
	}
	public long getCnt200() {
		return cnt200;
	}
	public void setCnt200(long cnt200) {
		this.cnt200 = cnt200;
	}
	public long getCnt300() {
		return cnt300;
	}
	public void setCnt300(long cnt300) {
		this.cnt300 = cnt300;
	}
	public long getCnt400() {
		return cnt400;
	}
	public void setCnt400(long cnt400) {
		this.cnt400 = cnt400;
	}
	public long getErr100() {
		return err100;
	}
	public void setErr100(long err100) {
		this.err100 = err100;
	}
	public long getErr200() {
		return err200;
	}
	public void setErr200(long err200) {
		this.err200 = err200;
	}
	public long getErr300() {
		return err300;
	}
	public void setErr300(long err300) {
		this.err300 = err300;
	}
	public long getErr400() {
		return err400;
	}
	public void setErr400(long err400) {
		this.err400 = err400;
	}
	public long getErr900() {
		return err900;
	}
	public void setErr900(long err900) {
		this.err900 = err900;
	}
	public long getSystem100() {
		return system100;
	}
	public void setSystem100(long system100) {
		this.system100 = system100;
	}
	public long getSystem200() {
		return system200;
	}
	public void setSystem200(long system200) {
		this.system200 = system200;
	}
	public long getSystem300() {
		return system300;
	}
	public void setSystem300(long system300) {
		this.system300 = system300;
	}
	public long getSystem400() {
		return system400;
	}
	public void setSystem400(long system400) {
		this.system400 = system400;
	}
	public long getSystem900() {
		return system900;
	}
	public void setSystem900(long system900) {
		this.system900 = system900;
	}
	public long getTimeout300() {
		return timeout300;
	}
	public void setTimeout300(long timeout300) {
		this.timeout300 = timeout300;
	}
	public long getTimeout400() {
		return timeout400;
	}
	public void setTimeout400(long timeout400) {
		this.timeout400 = timeout400;
	}
	public long getTimeout900() {
		return timeout900;
	}
	public void setTimeout900(long timeout900) {
		this.timeout900 = timeout900;
	}
	public double getPsvSumOfPssTime() {
		return psvSumOfPssTime;
	}
	public void setPsvSumOfPssTime(double psvSumOfPssTime) {
		this.psvSumOfPssTime = psvSumOfPssTime;
	}
	public double getSumOfprocessTime() {
		return sumOfprocessTime;
	}
	public void setSumOfprocessTime(double sumOfprocessTime) {
		this.sumOfprocessTime = sumOfprocessTime;
	}
	
	public void addCount100() {
		this.cnt100++;
	}
	public void addCount200() {
		this.cnt200++;
	}
	public void addCount300() {
		this.cnt300++;
	}
	public void addCount400() {
		this.cnt400++;
	}
	
	public void addErr100() {
		this.err100++;
	}
	public void addErr200() {
		this.err200++;
	}
	public void addErr300() {
		this.err300++;
	}
	public void addErr400() {
		this.err400++;
	}
	public void addErr900() {
		this.err900++;
	}
	
	public void addTimeout300() {
		this.timeout300++;
	}
	public void addTimeout400() {
		this.timeout400++;
	}
	public void addTimeout900() {
		this.timeout900++;
	}
	
	public void addSystem100() {
		this.system100++;
	}
	public void addSystem200() {
		this.system200++;
	}
	public void addSystem300() {
		this.system300++;
	}
	public void addSystem400() {
		this.system400++;
	}
	public void addSystem900() {
		this.system900++;
	}
	
	public void addSumOfprocessTime(double sumOfprocessTime) {
		this.sumOfprocessTime += sumOfprocessTime;
	}
	
	public void addPsvSumOfPssTime(double psvSumOfPssTime) {
		this.psvSumOfPssTime += psvSumOfPssTime;
	}
	
	public String toString() {
		StringBuffer sb = new StringBuffer();
		sb.append("100=" + cnt100);
		sb.append(",200=" + cnt200);
		sb.append(",300=" + cnt300);
		sb.append(",400=" + cnt400);
		sb.append(",E100=" + err100);
		sb.append(",E200=" + err200);
		sb.append(",E300=" + err300);
		sb.append(",E400=" + err400);
		sb.append(",E900=" + err900);
		sb.append(",T300=" + timeout300);
		sb.append(",T400=" + timeout400);
		sb.append(",T900=" + timeout900);
		sb.append(",S100=" + system100);
		sb.append(",S200=" + system200);
		sb.append(",S300=" + system300);
		sb.append(",S400=" + system400);
		sb.append(",S900=" + system900);
		sb.append(",sumOfprocessTime=" + sumOfprocessTime);
		sb.append(",psvSumOfPssTime=" + psvSumOfPssTime);
		return sb.toString();
	}

}
