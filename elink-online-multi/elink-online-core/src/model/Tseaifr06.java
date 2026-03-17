package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaifr06 database table.
 * 
 */
@Entity
@Table(name="tseaifr06")
@NamedQuery(name="Tseaifr06.findAll", query="SELECT t FROM Tseaifr06 t")
public class Tseaifr06 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaifr06PK id;

	@Column(length=100)
	private String adptrroutclsname;

	@Column(length=17)
	private String eailastamndyms;

	@Column(length=1)
	private String eaisevrdstcd;

	@Column(length=1)
	private String modfimgtstusdstcd;

	@Column(length=100)
	private String svcroutclsname;

	public Tseaifr06() {
	}

	public Tseaifr06PK getId() {
		return this.id;
	}

	public void setId(Tseaifr06PK id) {
		this.id = id;
	}

	public String getAdptrroutclsname() {
		return this.adptrroutclsname;
	}

	public void setAdptrroutclsname(String adptrroutclsname) {
		this.adptrroutclsname = adptrroutclsname;
	}

	public String getEailastamndyms() {
		return this.eailastamndyms;
	}

	public void setEailastamndyms(String eailastamndyms) {
		this.eailastamndyms = eailastamndyms;
	}

	public String getEaisevrdstcd() {
		return this.eaisevrdstcd;
	}

	public void setEaisevrdstcd(String eaisevrdstcd) {
		this.eaisevrdstcd = eaisevrdstcd;
	}

	public String getModfimgtstusdstcd() {
		return this.modfimgtstusdstcd;
	}

	public void setModfimgtstusdstcd(String modfimgtstusdstcd) {
		this.modfimgtstusdstcd = modfimgtstusdstcd;
	}

	public String getSvcroutclsname() {
		return this.svcroutclsname;
	}

	public void setSvcroutclsname(String svcroutclsname) {
		this.svcroutclsname = svcroutclsname;
	}

}