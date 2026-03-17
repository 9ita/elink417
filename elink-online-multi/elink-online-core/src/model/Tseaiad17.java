package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaiad17 database table.
 * 
 */
@Entity
@Table(name="tseaiad17")
@NamedQuery(name="Tseaiad17.findAll", query="SELECT t FROM Tseaiad17 t")
public class Tseaiad17 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=50)
	private String adptrbzwkgroupname;

	@Column(length=1)
	private String adptrmngdstcd;

	@Column(length=50)
	private String adptrstarthms;

	@Column(length=50)
	private String adptrstophms;

	@Column(length=17)
	private String lastamndyms;

	@Column(length=8)
	private String lastamnuserid;

	public Tseaiad17() {
	}

	public String getAdptrbzwkgroupname() {
		return this.adptrbzwkgroupname;
	}

	public void setAdptrbzwkgroupname(String adptrbzwkgroupname) {
		this.adptrbzwkgroupname = adptrbzwkgroupname;
	}

	public String getAdptrmngdstcd() {
		return this.adptrmngdstcd;
	}

	public void setAdptrmngdstcd(String adptrmngdstcd) {
		this.adptrmngdstcd = adptrmngdstcd;
	}

	public String getAdptrstarthms() {
		return this.adptrstarthms;
	}

	public void setAdptrstarthms(String adptrstarthms) {
		this.adptrstarthms = adptrstarthms;
	}

	public String getAdptrstophms() {
		return this.adptrstophms;
	}

	public void setAdptrstophms(String adptrstophms) {
		this.adptrstophms = adptrstophms;
	}

	public String getLastamndyms() {
		return this.lastamndyms;
	}

	public void setLastamndyms(String lastamndyms) {
		this.lastamndyms = lastamndyms;
	}

	public String getLastamnuserid() {
		return this.lastamnuserid;
	}

	public void setLastamnuserid(String lastamnuserid) {
		this.lastamnuserid = lastamnuserid;
	}

}