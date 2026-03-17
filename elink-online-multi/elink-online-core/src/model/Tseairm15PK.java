package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseairm15 database table.
 * 
 */
@Embeddable
public class Tseairm15PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=3)
	private String baseinfodstcd;

	@Column(unique=true, nullable=false, length=5)
	private String bzwkgroupname;

	@Column(unique=true, nullable=false, length=3)
	private String eaigroupcodstcd;

	@Column(unique=true, nullable=false, length=8)
	private String baseymd;

	public Tseairm15PK() {
	}
	public String getBaseinfodstcd() {
		return this.baseinfodstcd;
	}
	public void setBaseinfodstcd(String baseinfodstcd) {
		this.baseinfodstcd = baseinfodstcd;
	}
	public String getBzwkgroupname() {
		return this.bzwkgroupname;
	}
	public void setBzwkgroupname(String bzwkgroupname) {
		this.bzwkgroupname = bzwkgroupname;
	}
	public String getEaigroupcodstcd() {
		return this.eaigroupcodstcd;
	}
	public void setEaigroupcodstcd(String eaigroupcodstcd) {
		this.eaigroupcodstcd = eaigroupcodstcd;
	}
	public String getBaseymd() {
		return this.baseymd;
	}
	public void setBaseymd(String baseymd) {
		this.baseymd = baseymd;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseairm15PK)) {
			return false;
		}
		Tseairm15PK castOther = (Tseairm15PK)other;
		return 
			this.baseinfodstcd.equals(castOther.baseinfodstcd)
			&& this.bzwkgroupname.equals(castOther.bzwkgroupname)
			&& this.eaigroupcodstcd.equals(castOther.eaigroupcodstcd)
			&& this.baseymd.equals(castOther.baseymd);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.baseinfodstcd.hashCode();
		hash = hash * prime + this.bzwkgroupname.hashCode();
		hash = hash * prime + this.eaigroupcodstcd.hashCode();
		hash = hash * prime + this.baseymd.hashCode();
		
		return hash;
	}
}