package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaidc02 database table.
 * 
 */
@Entity
@Table(name="tseaidc02")
@NamedQuery(name="Tseaidc02.findAll", query="SELECT t FROM Tseaidc02 t")
public class Tseaidc02 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=40)
	private String evntrecvsysname;

	@Column(length=50)
	private String adptrbzwkgroupname;

	@Column(length=1)
	private String eaievntprcssdstcd;

	@Column(length=200)
	private String evntrecvsysctnt;

	public Tseaidc02() {
	}

	public String getEvntrecvsysname() {
		return this.evntrecvsysname;
	}

	public void setEvntrecvsysname(String evntrecvsysname) {
		this.evntrecvsysname = evntrecvsysname;
	}

	public String getAdptrbzwkgroupname() {
		return this.adptrbzwkgroupname;
	}

	public void setAdptrbzwkgroupname(String adptrbzwkgroupname) {
		this.adptrbzwkgroupname = adptrbzwkgroupname;
	}

	public String getEaievntprcssdstcd() {
		return this.eaievntprcssdstcd;
	}

	public void setEaievntprcssdstcd(String eaievntprcssdstcd) {
		this.eaievntprcssdstcd = eaievntprcssdstcd;
	}

	public String getEvntrecvsysctnt() {
		return this.evntrecvsysctnt;
	}

	public void setEvntrecvsysctnt(String evntrecvsysctnt) {
		this.evntrecvsysctnt = evntrecvsysctnt;
	}

}