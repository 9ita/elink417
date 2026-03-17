package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseaiad04 database table.
 * 
 */
@Embeddable
public class Tseaiad04PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=3)
	private String adptrcd;

	@Column(unique=true, nullable=false, length=1)
	private String adptriodstcd;

	@Column(unique=true, nullable=false, length=100)
	private String adptrprptyname;

	public Tseaiad04PK() {
	}
	public String getAdptrcd() {
		return this.adptrcd;
	}
	public void setAdptrcd(String adptrcd) {
		this.adptrcd = adptrcd;
	}
	public String getAdptriodstcd() {
		return this.adptriodstcd;
	}
	public void setAdptriodstcd(String adptriodstcd) {
		this.adptriodstcd = adptriodstcd;
	}
	public String getAdptrprptyname() {
		return this.adptrprptyname;
	}
	public void setAdptrprptyname(String adptrprptyname) {
		this.adptrprptyname = adptrprptyname;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseaiad04PK)) {
			return false;
		}
		Tseaiad04PK castOther = (Tseaiad04PK)other;
		return 
			this.adptrcd.equals(castOther.adptrcd)
			&& this.adptriodstcd.equals(castOther.adptriodstcd)
			&& this.adptrprptyname.equals(castOther.adptrprptyname);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.adptrcd.hashCode();
		hash = hash * prime + this.adptriodstcd.hashCode();
		hash = hash * prime + this.adptrprptyname.hashCode();
		
		return hash;
	}
}