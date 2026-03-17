package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaicm13 database table.
 * 
 */
@Entity
@Table(name="tseaicm13")
@NamedQuery(name="Tseaicm13.findAll", query="SELECT t FROM Tseaicm13 t")
public class Tseaicm13 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(length=200)
	private String adptrbzwkgroupname;

	private double msgfldlen;

	private double msgfldoffset;

	private double msgfldrnk;

	private double msgfldserno;

	@Column(length=3)
	private String msgfldtype;

	@Column(length=200)
	private String msgfldvalue;

	@Column(length=3)
	private String otsdchnlinstcd;

	public Tseaicm13() {
	}

	public String getAdptrbzwkgroupname() {
		return this.adptrbzwkgroupname;
	}

	public void setAdptrbzwkgroupname(String adptrbzwkgroupname) {
		this.adptrbzwkgroupname = adptrbzwkgroupname;
	}

	public double getMsgfldlen() {
		return this.msgfldlen;
	}

	public void setMsgfldlen(double msgfldlen) {
		this.msgfldlen = msgfldlen;
	}

	public double getMsgfldoffset() {
		return this.msgfldoffset;
	}

	public void setMsgfldoffset(double msgfldoffset) {
		this.msgfldoffset = msgfldoffset;
	}

	public double getMsgfldrnk() {
		return this.msgfldrnk;
	}

	public void setMsgfldrnk(double msgfldrnk) {
		this.msgfldrnk = msgfldrnk;
	}

	public double getMsgfldserno() {
		return this.msgfldserno;
	}

	public void setMsgfldserno(double msgfldserno) {
		this.msgfldserno = msgfldserno;
	}

	public String getMsgfldtype() {
		return this.msgfldtype;
	}

	public void setMsgfldtype(String msgfldtype) {
		this.msgfldtype = msgfldtype;
	}

	public String getMsgfldvalue() {
		return this.msgfldvalue;
	}

	public void setMsgfldvalue(String msgfldvalue) {
		this.msgfldvalue = msgfldvalue;
	}

	public String getOtsdchnlinstcd() {
		return this.otsdchnlinstcd;
	}

	public void setOtsdchnlinstcd(String otsdchnlinstcd) {
		this.otsdchnlinstcd = otsdchnlinstcd;
	}

}