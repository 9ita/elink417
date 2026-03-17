package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaicm07 database table.
 * 
 */
@Entity
@Table(name="tseaicm07")
@NamedQuery(name="Tseaicm07.findAll", query="SELECT t FROM Tseaicm07 t")
public class Tseaicm07 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable=false, length=4000)
	private String bzwkdatactnt;

	@Column(nullable=false, length=1)
	private String msgiodstcd;

	@Column(nullable=false, length=40)
	private String smltorserno;

	@Column(nullable=false, length=1)
	private String sndrcvdstcd;

	@Column(nullable=false, length=1)
	private String supplbzwkdatayn;

	@Column(length=15)
	private String termlip;

	@Column(nullable=false, length=17)
	private String termltranyms;

	public Tseaicm07() {
	}

	public String getBzwkdatactnt() {
		return this.bzwkdatactnt;
	}

	public void setBzwkdatactnt(String bzwkdatactnt) {
		this.bzwkdatactnt = bzwkdatactnt;
	}

	public String getMsgiodstcd() {
		return this.msgiodstcd;
	}

	public void setMsgiodstcd(String msgiodstcd) {
		this.msgiodstcd = msgiodstcd;
	}

	public String getSmltorserno() {
		return this.smltorserno;
	}

	public void setSmltorserno(String smltorserno) {
		this.smltorserno = smltorserno;
	}

	public String getSndrcvdstcd() {
		return this.sndrcvdstcd;
	}

	public void setSndrcvdstcd(String sndrcvdstcd) {
		this.sndrcvdstcd = sndrcvdstcd;
	}

	public String getSupplbzwkdatayn() {
		return this.supplbzwkdatayn;
	}

	public void setSupplbzwkdatayn(String supplbzwkdatayn) {
		this.supplbzwkdatayn = supplbzwkdatayn;
	}

	public String getTermlip() {
		return this.termlip;
	}

	public void setTermlip(String termlip) {
		this.termlip = termlip;
	}

	public String getTermltranyms() {
		return this.termltranyms;
	}

	public void setTermltranyms(String termltranyms) {
		this.termltranyms = termltranyms;
	}

}