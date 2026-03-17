package model;

import java.io.Serializable;
import jakarta.persistence.*;
import java.sql.Timestamp;


/**
 * The persistent class for the tseaicm01 database table.
 * 
 */
@Entity
@Table(name="tseaicm01")
@NamedQuery(name="Tseaicm01.findAll", query="SELECT t FROM Tseaicm01 t")
public class Tseaicm01 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=4)
	private String eaibzwkdstcd;

	@Column(length=4)
	private String applcd;

	@Column(length=300)
	private String bzwkdsticdesc;

	@Column(length=100)
	private String bzwkdsticname;

	@Column(length=8)
	private String discarddate;

	@Column(length=3)
	private String groupcocd;

	@Column(length=5)
	private String inputdstcd;

	@Column(name="last_mod_dtm")
	private Timestamp lastModDtm;

	@Column(length=80)
	private String rsempname;

	@Column(length=50)
	private String rspblpsncntpctnt;

	@Column(length=100)
	private String trackasiskey1name;

	@Column(length=100)
	private String trackasiskey2name;

	public Tseaicm01() {
	}

	public String getEaibzwkdstcd() {
		return this.eaibzwkdstcd;
	}

	public void setEaibzwkdstcd(String eaibzwkdstcd) {
		this.eaibzwkdstcd = eaibzwkdstcd;
	}

	public String getApplcd() {
		return this.applcd;
	}

	public void setApplcd(String applcd) {
		this.applcd = applcd;
	}

	public String getBzwkdsticdesc() {
		return this.bzwkdsticdesc;
	}

	public void setBzwkdsticdesc(String bzwkdsticdesc) {
		this.bzwkdsticdesc = bzwkdsticdesc;
	}

	public String getBzwkdsticname() {
		return this.bzwkdsticname;
	}

	public void setBzwkdsticname(String bzwkdsticname) {
		this.bzwkdsticname = bzwkdsticname;
	}

	public String getDiscarddate() {
		return this.discarddate;
	}

	public void setDiscarddate(String discarddate) {
		this.discarddate = discarddate;
	}

	public String getGroupcocd() {
		return this.groupcocd;
	}

	public void setGroupcocd(String groupcocd) {
		this.groupcocd = groupcocd;
	}

	public String getInputdstcd() {
		return this.inputdstcd;
	}

	public void setInputdstcd(String inputdstcd) {
		this.inputdstcd = inputdstcd;
	}

	public Timestamp getLastModDtm() {
		return this.lastModDtm;
	}

	public void setLastModDtm(Timestamp lastModDtm) {
		this.lastModDtm = lastModDtm;
	}

	public String getRsempname() {
		return this.rsempname;
	}

	public void setRsempname(String rsempname) {
		this.rsempname = rsempname;
	}

	public String getRspblpsncntpctnt() {
		return this.rspblpsncntpctnt;
	}

	public void setRspblpsncntpctnt(String rspblpsncntpctnt) {
		this.rspblpsncntpctnt = rspblpsncntpctnt;
	}

	public String getTrackasiskey1name() {
		return this.trackasiskey1name;
	}

	public void setTrackasiskey1name(String trackasiskey1name) {
		this.trackasiskey1name = trackasiskey1name;
	}

	public String getTrackasiskey2name() {
		return this.trackasiskey2name;
	}

	public void setTrackasiskey2name(String trackasiskey2name) {
		this.trackasiskey2name = trackasiskey2name;
	}

}