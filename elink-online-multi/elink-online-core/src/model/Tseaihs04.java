package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaihs04 database table.
 * 
 */
@Entity
@Table(name="tseaihs04")
@NamedQuery(name="Tseaihs04.findAll", query="SELECT t FROM Tseaihs04 t")
public class Tseaihs04 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable=false, length=200)
	private String bzwksvckeyname;

	@Column(length=1)
	private String eaidirection;

	@Column(length=17)
	private String eailastamndyms;

	@Column(length=1)
	private String eaisendrecv;

	@Column(length=1)
	private String eaisevrdstcd;

	@Column(length=40)
	private String eaisvcname;

	@Column(length=24)
	private String eaitranname;

	@Column(length=1)
	private String modfimgtstusdstcd;

	public Tseaihs04() {
	}

	public String getBzwksvckeyname() {
		return this.bzwksvckeyname;
	}

	public void setBzwksvckeyname(String bzwksvckeyname) {
		this.bzwksvckeyname = bzwksvckeyname;
	}

	public String getEaidirection() {
		return this.eaidirection;
	}

	public void setEaidirection(String eaidirection) {
		this.eaidirection = eaidirection;
	}

	public String getEailastamndyms() {
		return this.eailastamndyms;
	}

	public void setEailastamndyms(String eailastamndyms) {
		this.eailastamndyms = eailastamndyms;
	}

	public String getEaisendrecv() {
		return this.eaisendrecv;
	}

	public void setEaisendrecv(String eaisendrecv) {
		this.eaisendrecv = eaisendrecv;
	}

	public String getEaisevrdstcd() {
		return this.eaisevrdstcd;
	}

	public void setEaisevrdstcd(String eaisevrdstcd) {
		this.eaisevrdstcd = eaisevrdstcd;
	}

	public String getEaisvcname() {
		return this.eaisvcname;
	}

	public void setEaisvcname(String eaisvcname) {
		this.eaisvcname = eaisvcname;
	}

	public String getEaitranname() {
		return this.eaitranname;
	}

	public void setEaitranname(String eaitranname) {
		this.eaitranname = eaitranname;
	}

	public String getModfimgtstusdstcd() {
		return this.modfimgtstusdstcd;
	}

	public void setModfimgtstusdstcd(String modfimgtstusdstcd) {
		this.modfimgtstusdstcd = modfimgtstusdstcd;
	}

}