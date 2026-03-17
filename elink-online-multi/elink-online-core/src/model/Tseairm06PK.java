package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseairm06 database table.
 * 
 */
@Embeddable
public class Tseairm06PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=20)
	private String userid;

	@Column(unique=true, nullable=false, length=4)
	private String eaibzwkdstcd;

	public Tseairm06PK() {
	}
	public String getUserid() {
		return this.userid;
	}
	public void setUserid(String userid) {
		this.userid = userid;
	}
	public String getEaibzwkdstcd() {
		return this.eaibzwkdstcd;
	}
	public void setEaibzwkdstcd(String eaibzwkdstcd) {
		this.eaibzwkdstcd = eaibzwkdstcd;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseairm06PK)) {
			return false;
		}
		Tseairm06PK castOther = (Tseairm06PK)other;
		return 
			this.userid.equals(castOther.userid)
			&& this.eaibzwkdstcd.equals(castOther.eaibzwkdstcd);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.userid.hashCode();
		hash = hash * prime + this.eaibzwkdstcd.hashCode();
		
		return hash;
	}
}