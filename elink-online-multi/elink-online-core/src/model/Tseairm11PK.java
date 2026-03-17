package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseairm11 database table.
 * 
 */
@Embeddable
public class Tseairm11PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=1)
	private String eaimonijobdstcd;

	@Column(unique=true, nullable=false, length=1)
	private String eaimonisvcdstcd;

	@Column(unique=true, nullable=false, length=8)
	private String statcymd;

	@Column(unique=true, nullable=false, length=6)
	private String statchms;

	@Column(unique=true, nullable=false, length=20)
	private String eaimonisyshostname;

	public Tseairm11PK() {
	}
	public String getEaimonijobdstcd() {
		return this.eaimonijobdstcd;
	}
	public void setEaimonijobdstcd(String eaimonijobdstcd) {
		this.eaimonijobdstcd = eaimonijobdstcd;
	}
	public String getEaimonisvcdstcd() {
		return this.eaimonisvcdstcd;
	}
	public void setEaimonisvcdstcd(String eaimonisvcdstcd) {
		this.eaimonisvcdstcd = eaimonisvcdstcd;
	}
	public String getStatcymd() {
		return this.statcymd;
	}
	public void setStatcymd(String statcymd) {
		this.statcymd = statcymd;
	}
	public String getStatchms() {
		return this.statchms;
	}
	public void setStatchms(String statchms) {
		this.statchms = statchms;
	}
	public String getEaimonisyshostname() {
		return this.eaimonisyshostname;
	}
	public void setEaimonisyshostname(String eaimonisyshostname) {
		this.eaimonisyshostname = eaimonisyshostname;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseairm11PK)) {
			return false;
		}
		Tseairm11PK castOther = (Tseairm11PK)other;
		return 
			this.eaimonijobdstcd.equals(castOther.eaimonijobdstcd)
			&& this.eaimonisvcdstcd.equals(castOther.eaimonisvcdstcd)
			&& this.statcymd.equals(castOther.statcymd)
			&& this.statchms.equals(castOther.statchms)
			&& this.eaimonisyshostname.equals(castOther.eaimonisyshostname);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.eaimonijobdstcd.hashCode();
		hash = hash * prime + this.eaimonisvcdstcd.hashCode();
		hash = hash * prime + this.statcymd.hashCode();
		hash = hash * prime + this.statchms.hashCode();
		hash = hash * prime + this.eaimonisyshostname.hashCode();
		
		return hash;
	}
}