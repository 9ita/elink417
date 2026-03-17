package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaicm05 database table.
 * 
 */
@Entity
@Table(name="tseaicm05")
@NamedQuery(name="Tseaicm05.findAll", query="SELECT t FROM Tseaicm05 t")
public class Tseaicm05 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(length=8)
	private String createby;

	@Column(length=4)
	private String eaibzwkdstcd;

	@Column(length=100)
	private String httpcontenttype;

	@Column(length=500)
	private String httpheaders;

	@Column(length=10)
	private String httpmethod;

	@Column(length=10)
	private String httpsleepseconds;

	@Column(length=10)
	private String httpstatuscode;

	@Column(length=18)
	private String lastamndhms;

	@Column(length=20)
	private String loutptrnname;

	@Column(nullable=false, length=3)
	private String menudstcd;

	@Column(nullable=false, length=1)
	private String msgiodstcd;

	@Column(nullable=false, length=10)
	private String psvintfacdsticname;

	@Column(length=4000)
	private String smltormsgctnt;

	@Column(nullable=false, length=30)
	private String smltormsgname;

	private double smltormsgserno;

	@Column(length=50)
	private String smltormsgtelgmctnt;

	@Column(nullable=false, length=400)
	private String smltortranctnt;

	@Column(nullable=false, length=1)
	private String stndmsguseyn;

	@Column(length=8)
	private String updateby;

	public Tseaicm05() {
	}

	public String getCreateby() {
		return this.createby;
	}

	public void setCreateby(String createby) {
		this.createby = createby;
	}

	public String getEaibzwkdstcd() {
		return this.eaibzwkdstcd;
	}

	public void setEaibzwkdstcd(String eaibzwkdstcd) {
		this.eaibzwkdstcd = eaibzwkdstcd;
	}

	public String getHttpcontenttype() {
		return this.httpcontenttype;
	}

	public void setHttpcontenttype(String httpcontenttype) {
		this.httpcontenttype = httpcontenttype;
	}

	public String getHttpheaders() {
		return this.httpheaders;
	}

	public void setHttpheaders(String httpheaders) {
		this.httpheaders = httpheaders;
	}

	public String getHttpmethod() {
		return this.httpmethod;
	}

	public void setHttpmethod(String httpmethod) {
		this.httpmethod = httpmethod;
	}

	public String getHttpsleepseconds() {
		return this.httpsleepseconds;
	}

	public void setHttpsleepseconds(String httpsleepseconds) {
		this.httpsleepseconds = httpsleepseconds;
	}

	public String getHttpstatuscode() {
		return this.httpstatuscode;
	}

	public void setHttpstatuscode(String httpstatuscode) {
		this.httpstatuscode = httpstatuscode;
	}

	public String getLastamndhms() {
		return this.lastamndhms;
	}

	public void setLastamndhms(String lastamndhms) {
		this.lastamndhms = lastamndhms;
	}

	public String getLoutptrnname() {
		return this.loutptrnname;
	}

	public void setLoutptrnname(String loutptrnname) {
		this.loutptrnname = loutptrnname;
	}

	public String getMenudstcd() {
		return this.menudstcd;
	}

	public void setMenudstcd(String menudstcd) {
		this.menudstcd = menudstcd;
	}

	public String getMsgiodstcd() {
		return this.msgiodstcd;
	}

	public void setMsgiodstcd(String msgiodstcd) {
		this.msgiodstcd = msgiodstcd;
	}

	public String getPsvintfacdsticname() {
		return this.psvintfacdsticname;
	}

	public void setPsvintfacdsticname(String psvintfacdsticname) {
		this.psvintfacdsticname = psvintfacdsticname;
	}

	public String getSmltormsgctnt() {
		return this.smltormsgctnt;
	}

	public void setSmltormsgctnt(String smltormsgctnt) {
		this.smltormsgctnt = smltormsgctnt;
	}

	public String getSmltormsgname() {
		return this.smltormsgname;
	}

	public void setSmltormsgname(String smltormsgname) {
		this.smltormsgname = smltormsgname;
	}

	public double getSmltormsgserno() {
		return this.smltormsgserno;
	}

	public void setSmltormsgserno(double smltormsgserno) {
		this.smltormsgserno = smltormsgserno;
	}

	public String getSmltormsgtelgmctnt() {
		return this.smltormsgtelgmctnt;
	}

	public void setSmltormsgtelgmctnt(String smltormsgtelgmctnt) {
		this.smltormsgtelgmctnt = smltormsgtelgmctnt;
	}

	public String getSmltortranctnt() {
		return this.smltortranctnt;
	}

	public void setSmltortranctnt(String smltortranctnt) {
		this.smltortranctnt = smltortranctnt;
	}

	public String getStndmsguseyn() {
		return this.stndmsguseyn;
	}

	public void setStndmsguseyn(String stndmsguseyn) {
		this.stndmsguseyn = stndmsguseyn;
	}

	public String getUpdateby() {
		return this.updateby;
	}

	public void setUpdateby(String updateby) {
		this.updateby = updateby;
	}

}