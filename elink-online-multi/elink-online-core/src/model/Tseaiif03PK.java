package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseaiif03 database table.
 * 
 */
@Embeddable
public class Tseaiif03PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=3)
	private String groupcocd;

	@Column(unique=true, nullable=false, length=20)
	private String companycode;

	@Column(unique=true, nullable=false, length=3)
	private String appcode;

	@Column(unique=true, nullable=false, length=3)
	private String bzwkdstcode;

	public Tseaiif03PK() {
	}
	public String getGroupcocd() {
		return this.groupcocd;
	}
	public void setGroupcocd(String groupcocd) {
		this.groupcocd = groupcocd;
	}
	public String getCompanycode() {
		return this.companycode;
	}
	public void setCompanycode(String companycode) {
		this.companycode = companycode;
	}
	public String getAppcode() {
		return this.appcode;
	}
	public void setAppcode(String appcode) {
		this.appcode = appcode;
	}
	public String getBzwkdstcode() {
		return this.bzwkdstcode;
	}
	public void setBzwkdstcode(String bzwkdstcode) {
		this.bzwkdstcode = bzwkdstcode;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseaiif03PK)) {
			return false;
		}
		Tseaiif03PK castOther = (Tseaiif03PK)other;
		return 
			this.groupcocd.equals(castOther.groupcocd)
			&& this.companycode.equals(castOther.companycode)
			&& this.appcode.equals(castOther.appcode)
			&& this.bzwkdstcode.equals(castOther.bzwkdstcode);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.groupcocd.hashCode();
		hash = hash * prime + this.companycode.hashCode();
		hash = hash * prime + this.appcode.hashCode();
		hash = hash * prime + this.bzwkdstcode.hashCode();
		
		return hash;
	}
}