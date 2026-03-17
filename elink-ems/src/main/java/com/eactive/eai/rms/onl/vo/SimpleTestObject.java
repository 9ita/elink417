package com.eactive.eai.rms.onl.vo;


/**
 * The Class SimpleTestObject.
 * 이 클래스는 샘플입니다. UDP/IP로 이 객체를 전송 합니다. 
 * <ul>
 * <li>1. Function :</li>
 * <li>2. Summary :</li>
 * <li>3. Notification :</li>
 * </ul>
 * 
 * @see {@link MonitorDataVo}
 * 
 * @author  : $Author: 윤창용 $
 * @version : $Revision: 1.1 $
 * 
 */
public class SimpleTestObject extends MonitorDataVo {

	/** The Constant serialVersionUID. */
	private static final long serialVersionUID = -4244723062618730806L;

	/** The seq. */
	private int seq;

	/**
	 * Gets the seq.
	 * 
	 * @return the seq
	 */
	public int getSeq() {
		return seq;
	}

	/**
	 * Sets the seq.
	 * 
	 * @param seq the new seq
	 */
	public void setSeq(int seq) {
		this.seq = seq;
	}

}