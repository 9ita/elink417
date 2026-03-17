package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaicm04 database table.
 * 
 */
@Entity
@Table(name="tseaicm04")
@NamedQuery(name="Tseaicm04.findAll", query="SELECT t FROM Tseaicm04 t")
public class Tseaicm04 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=300)
	private String eaisvcserno;

	@Column(length=50)
	private String adptrbzwkgroupname;

	@Column(length=2147483647)
	private String bzwkdatactnt;

	@Column(length=200)
	private String bzwksvckeyname;

	@Column(length=12)
	private String eaierrcd;

	@Column(length=4000)
	private String eaierrctnt;

	@Column(length=2)
	private String eaierrdstcd;

	@Column(nullable=false, length=300)
	private String eaisevrinstncname;

	@Column(length=30)
	private String eaisvcname;

	@Column(length=16)
	private String erroccurhms;

	public Tseaicm04() {
	}

	public String getEaisvcserno() {
		return this.eaisvcserno;
	}

	public void setEaisvcserno(String eaisvcserno) {
		this.eaisvcserno = eaisvcserno;
	}

	public String getAdptrbzwkgroupname() {
		return this.adptrbzwkgroupname;
	}

	public void setAdptrbzwkgroupname(String adptrbzwkgroupname) {
		this.adptrbzwkgroupname = adptrbzwkgroupname;
	}

	public String getBzwkdatactnt() {
		return this.bzwkdatactnt;
	}

	public void setBzwkdatactnt(String bzwkdatactnt) {
		this.bzwkdatactnt = bzwkdatactnt;
	}

	public String getBzwksvckeyname() {
		return this.bzwksvckeyname;
	}

	public void setBzwksvckeyname(String bzwksvckeyname) {
		this.bzwksvckeyname = bzwksvckeyname;
	}

	public String getEaierrcd() {
		return this.eaierrcd;
	}

	public void setEaierrcd(String eaierrcd) {
		this.eaierrcd = eaierrcd;
	}

	public String getEaierrctnt() {
		return this.eaierrctnt;
	}

	public void setEaierrctnt(String eaierrctnt) {
		this.eaierrctnt = eaierrctnt;
	}

	public String getEaierrdstcd() {
		return this.eaierrdstcd;
	}

	public void setEaierrdstcd(String eaierrdstcd) {
		this.eaierrdstcd = eaierrdstcd;
	}

	public String getEaisevrinstncname() {
		return this.eaisevrinstncname;
	}

	public void setEaisevrinstncname(String eaisevrinstncname) {
		this.eaisevrinstncname = eaisevrinstncname;
	}

	public String getEaisvcname() {
		return this.eaisvcname;
	}

	public void setEaisvcname(String eaisvcname) {
		this.eaisvcname = eaisvcname;
	}

	public String getErroccurhms() {
		return this.erroccurhms;
	}

	public void setErroccurhms(String erroccurhms) {
		this.erroccurhms = erroccurhms;
	}

}