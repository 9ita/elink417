package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaiil01 database table.
 * 
 */
@Entity
@Table(name="tseaiil01")
@NamedQuery(name="Tseaiil01.findAll", query="SELECT t FROM Tseaiil01 t")
public class Tseaiil01 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable=false, length=3)
	private String chmnerrcd;

	@Column(nullable=false, length=1)
	private String chmnknddstcd;

	@Column(nullable=false, length=1)
	private String dtecnvsnyn;

	@Column(nullable=false, length=1)
	private String eaiaplyyn;

	@Column(nullable=false, length=4)
	private String eaibzwkdstcd;

	@Column(nullable=false, length=50)
	private String hostname;

	@Column(nullable=false, length=14)
	private String modfimgtmodfiyms;

	@Column(nullable=false, length=20)
	private String modfimgtpckagno;

	public Tseaiil01() {
	}

	public String getChmnerrcd() {
		return this.chmnerrcd;
	}

	public void setChmnerrcd(String chmnerrcd) {
		this.chmnerrcd = chmnerrcd;
	}

	public String getChmnknddstcd() {
		return this.chmnknddstcd;
	}

	public void setChmnknddstcd(String chmnknddstcd) {
		this.chmnknddstcd = chmnknddstcd;
	}

	public String getDtecnvsnyn() {
		return this.dtecnvsnyn;
	}

	public void setDtecnvsnyn(String dtecnvsnyn) {
		this.dtecnvsnyn = dtecnvsnyn;
	}

	public String getEaiaplyyn() {
		return this.eaiaplyyn;
	}

	public void setEaiaplyyn(String eaiaplyyn) {
		this.eaiaplyyn = eaiaplyyn;
	}

	public String getEaibzwkdstcd() {
		return this.eaibzwkdstcd;
	}

	public void setEaibzwkdstcd(String eaibzwkdstcd) {
		this.eaibzwkdstcd = eaibzwkdstcd;
	}

	public String getHostname() {
		return this.hostname;
	}

	public void setHostname(String hostname) {
		this.hostname = hostname;
	}

	public String getModfimgtmodfiyms() {
		return this.modfimgtmodfiyms;
	}

	public void setModfimgtmodfiyms(String modfimgtmodfiyms) {
		this.modfimgtmodfiyms = modfimgtmodfiyms;
	}

	public String getModfimgtpckagno() {
		return this.modfimgtpckagno;
	}

	public void setModfimgtpckagno(String modfimgtpckagno) {
		this.modfimgtpckagno = modfimgtpckagno;
	}

}