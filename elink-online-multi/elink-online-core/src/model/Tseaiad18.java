package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaiad18 database table.
 * 
 */
@Entity
@Table(name="tseaiad18")
@NamedQuery(name="Tseaiad18.findAll", query="SELECT t FROM Tseaiad18 t")
public class Tseaiad18 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaiad18PK id;

	@Column(length=500)
	private String adptrevterrctnt;

	@Column(length=20)
	private String adptrevtstatus;

	@Column(length=1)
	private String adptrmngdstcd;

	@Column(length=50)
	private String adptrstarthms;

	@Column(length=10)
	private String adptrstartstop;

	@Column(length=50)
	private String adptrstophms;

	@Column(length=8)
	private String lastamnuserid;

	public Tseaiad18() {
	}

	public Tseaiad18PK getId() {
		return this.id;
	}

	public void setId(Tseaiad18PK id) {
		this.id = id;
	}

	public String getAdptrevterrctnt() {
		return this.adptrevterrctnt;
	}

	public void setAdptrevterrctnt(String adptrevterrctnt) {
		this.adptrevterrctnt = adptrevterrctnt;
	}

	public String getAdptrevtstatus() {
		return this.adptrevtstatus;
	}

	public void setAdptrevtstatus(String adptrevtstatus) {
		this.adptrevtstatus = adptrevtstatus;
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

	public String getAdptrstartstop() {
		return this.adptrstartstop;
	}

	public void setAdptrstartstop(String adptrstartstop) {
		this.adptrstartstop = adptrstartstop;
	}

	public String getAdptrstophms() {
		return this.adptrstophms;
	}

	public void setAdptrstophms(String adptrstophms) {
		this.adptrstophms = adptrstophms;
	}

	public String getLastamnuserid() {
		return this.lastamnuserid;
	}

	public void setLastamnuserid(String lastamnuserid) {
		this.lastamnuserid = lastamnuserid;
	}

}