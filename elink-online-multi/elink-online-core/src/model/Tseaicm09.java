package model;

import java.io.Serializable;
import jakarta.persistence.*;
import java.math.BigDecimal;


/**
 * The persistent class for the tseaicm09 database table.
 * 
 */
@Entity
@Table(name="tseaicm09")
@NamedQuery(name="Tseaicm09.findAll", query="SELECT t FROM Tseaicm09 t")
public class Tseaicm09 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(length=30)
	private String errsmltormsgname;

	private double errsmltormsgserno;

	@Column(precision=10)
	private BigDecimal msgfldlen1;

	@Column(precision=10)
	private BigDecimal msgfldlen2;

	@Column(precision=10)
	private BigDecimal msgfldstartsituval1;

	@Column(precision=10)
	private BigDecimal msgfldstartsituval2;

	@Column(nullable=false, length=1)
	private String responsetype;

	@Column(precision=10)
	private BigDecimal sleeptime;

	@Column(nullable=false, length=30)
	private String srcsmltormsgname;

	@Column(nullable=false, length=30)
	private String trgsmltormsgname;

	private double trgsmltormsgserno;

	public Tseaicm09() {
	}

	public String getErrsmltormsgname() {
		return this.errsmltormsgname;
	}

	public void setErrsmltormsgname(String errsmltormsgname) {
		this.errsmltormsgname = errsmltormsgname;
	}

	public double getErrsmltormsgserno() {
		return this.errsmltormsgserno;
	}

	public void setErrsmltormsgserno(double errsmltormsgserno) {
		this.errsmltormsgserno = errsmltormsgserno;
	}

	public BigDecimal getMsgfldlen1() {
		return this.msgfldlen1;
	}

	public void setMsgfldlen1(BigDecimal msgfldlen1) {
		this.msgfldlen1 = msgfldlen1;
	}

	public BigDecimal getMsgfldlen2() {
		return this.msgfldlen2;
	}

	public void setMsgfldlen2(BigDecimal msgfldlen2) {
		this.msgfldlen2 = msgfldlen2;
	}

	public BigDecimal getMsgfldstartsituval1() {
		return this.msgfldstartsituval1;
	}

	public void setMsgfldstartsituval1(BigDecimal msgfldstartsituval1) {
		this.msgfldstartsituval1 = msgfldstartsituval1;
	}

	public BigDecimal getMsgfldstartsituval2() {
		return this.msgfldstartsituval2;
	}

	public void setMsgfldstartsituval2(BigDecimal msgfldstartsituval2) {
		this.msgfldstartsituval2 = msgfldstartsituval2;
	}

	public String getResponsetype() {
		return this.responsetype;
	}

	public void setResponsetype(String responsetype) {
		this.responsetype = responsetype;
	}

	public BigDecimal getSleeptime() {
		return this.sleeptime;
	}

	public void setSleeptime(BigDecimal sleeptime) {
		this.sleeptime = sleeptime;
	}

	public String getSrcsmltormsgname() {
		return this.srcsmltormsgname;
	}

	public void setSrcsmltormsgname(String srcsmltormsgname) {
		this.srcsmltormsgname = srcsmltormsgname;
	}

	public String getTrgsmltormsgname() {
		return this.trgsmltormsgname;
	}

	public void setTrgsmltormsgname(String trgsmltormsgname) {
		this.trgsmltormsgname = trgsmltormsgname;
	}

	public double getTrgsmltormsgserno() {
		return this.trgsmltormsgserno;
	}

	public void setTrgsmltormsgserno(double trgsmltormsgserno) {
		this.trgsmltormsgserno = trgsmltormsgserno;
	}

}