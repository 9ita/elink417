package model;

import java.io.Serializable;
import jakarta.persistence.*;
import java.math.BigDecimal;


/**
 * The persistent class for the tseaiad05 database table.
 * 
 */
@Entity
@Table(name="tseaiad05")
@NamedQuery(name="Tseaiad05.findAll", query="SELECT t FROM Tseaiad05 t")
public class Tseaiad05 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaiad05PK id;

	@Column(length=20)
	private String bkupadptrgstatsevrname;

	@Column(length=1)
	private String bkupautocnvsnyn;

	private Integer bkupcnvsnbaseobstclrt;

	@Column(precision=10)
	private BigDecimal bkupsoftlinkportno;

	private Integer dmymsgsituval;

	private Integer hostdpstruval;

	private Integer hostsndmsgruval;

	@Column(length=10)
	private String loglvelname;

	@Column(length=1)
	private String loguseyn;

	@Column(length=16)
	private String lugroupamndhms;

	@Column(length=16)
	private String lugroupregihms;

	private Integer maxlogfileval;

	@Column(precision=10)
	private BigDecimal softlinkportno;

	@Column(length=20)
	private String softlinksevrname;

	private Integer svctoutval;

	@Column(length=10)
	private String uapplidname;

	private Integer wcasesscnt;

	public Tseaiad05() {
	}

	public Tseaiad05PK getId() {
		return this.id;
	}

	public void setId(Tseaiad05PK id) {
		this.id = id;
	}

	public String getBkupadptrgstatsevrname() {
		return this.bkupadptrgstatsevrname;
	}

	public void setBkupadptrgstatsevrname(String bkupadptrgstatsevrname) {
		this.bkupadptrgstatsevrname = bkupadptrgstatsevrname;
	}

	public String getBkupautocnvsnyn() {
		return this.bkupautocnvsnyn;
	}

	public void setBkupautocnvsnyn(String bkupautocnvsnyn) {
		this.bkupautocnvsnyn = bkupautocnvsnyn;
	}

	public Integer getBkupcnvsnbaseobstclrt() {
		return this.bkupcnvsnbaseobstclrt;
	}

	public void setBkupcnvsnbaseobstclrt(Integer bkupcnvsnbaseobstclrt) {
		this.bkupcnvsnbaseobstclrt = bkupcnvsnbaseobstclrt;
	}

	public BigDecimal getBkupsoftlinkportno() {
		return this.bkupsoftlinkportno;
	}

	public void setBkupsoftlinkportno(BigDecimal bkupsoftlinkportno) {
		this.bkupsoftlinkportno = bkupsoftlinkportno;
	}

	public Integer getDmymsgsituval() {
		return this.dmymsgsituval;
	}

	public void setDmymsgsituval(Integer dmymsgsituval) {
		this.dmymsgsituval = dmymsgsituval;
	}

	public Integer getHostdpstruval() {
		return this.hostdpstruval;
	}

	public void setHostdpstruval(Integer hostdpstruval) {
		this.hostdpstruval = hostdpstruval;
	}

	public Integer getHostsndmsgruval() {
		return this.hostsndmsgruval;
	}

	public void setHostsndmsgruval(Integer hostsndmsgruval) {
		this.hostsndmsgruval = hostsndmsgruval;
	}

	public String getLoglvelname() {
		return this.loglvelname;
	}

	public void setLoglvelname(String loglvelname) {
		this.loglvelname = loglvelname;
	}

	public String getLoguseyn() {
		return this.loguseyn;
	}

	public void setLoguseyn(String loguseyn) {
		this.loguseyn = loguseyn;
	}

	public String getLugroupamndhms() {
		return this.lugroupamndhms;
	}

	public void setLugroupamndhms(String lugroupamndhms) {
		this.lugroupamndhms = lugroupamndhms;
	}

	public String getLugroupregihms() {
		return this.lugroupregihms;
	}

	public void setLugroupregihms(String lugroupregihms) {
		this.lugroupregihms = lugroupregihms;
	}

	public Integer getMaxlogfileval() {
		return this.maxlogfileval;
	}

	public void setMaxlogfileval(Integer maxlogfileval) {
		this.maxlogfileval = maxlogfileval;
	}

	public BigDecimal getSoftlinkportno() {
		return this.softlinkportno;
	}

	public void setSoftlinkportno(BigDecimal softlinkportno) {
		this.softlinkportno = softlinkportno;
	}

	public String getSoftlinksevrname() {
		return this.softlinksevrname;
	}

	public void setSoftlinksevrname(String softlinksevrname) {
		this.softlinksevrname = softlinksevrname;
	}

	public Integer getSvctoutval() {
		return this.svctoutval;
	}

	public void setSvctoutval(Integer svctoutval) {
		this.svctoutval = svctoutval;
	}

	public String getUapplidname() {
		return this.uapplidname;
	}

	public void setUapplidname(String uapplidname) {
		this.uapplidname = uapplidname;
	}

	public Integer getWcasesscnt() {
		return this.wcasesscnt;
	}

	public void setWcasesscnt(Integer wcasesscnt) {
		this.wcasesscnt = wcasesscnt;
	}

}