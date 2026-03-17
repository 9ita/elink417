package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseaimo02 database table.
 * 
 */
@Embeddable
public class Tseaimo02PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=1)
	private String eaisevrdstcd;

	@Column(unique=true, nullable=false, length=4)
	private String eaibzwkdstcd;

	@Column(unique=true, nullable=false, length=100)
	private String bzwkdsticname;

	public Tseaimo02PK() {
	}
	public String getEaisevrdstcd() {
		return this.eaisevrdstcd;
	}
	public void setEaisevrdstcd(String eaisevrdstcd) {
		this.eaisevrdstcd = eaisevrdstcd;
	}
	public String getEaibzwkdstcd() {
		return this.eaibzwkdstcd;
	}
	public void setEaibzwkdstcd(String eaibzwkdstcd) {
		this.eaibzwkdstcd = eaibzwkdstcd;
	}
	public String getBzwkdsticname() {
		return this.bzwkdsticname;
	}
	public void setBzwkdsticname(String bzwkdsticname) {
		this.bzwkdsticname = bzwkdsticname;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseaimo02PK)) {
			return false;
		}
		Tseaimo02PK castOther = (Tseaimo02PK)other;
		return 
			this.eaisevrdstcd.equals(castOther.eaisevrdstcd)
			&& this.eaibzwkdstcd.equals(castOther.eaibzwkdstcd)
			&& this.bzwkdsticname.equals(castOther.bzwkdsticname);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.eaisevrdstcd.hashCode();
		hash = hash * prime + this.eaibzwkdstcd.hashCode();
		hash = hash * prime + this.bzwkdsticname.hashCode();
		
		return hash;
	}
}