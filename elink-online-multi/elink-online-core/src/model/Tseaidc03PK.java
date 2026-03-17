package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseaidc03 database table.
 * 
 */
@Embeddable
public class Tseaidc03PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=40)
	private String evntrecvsysname;

	@Column(unique=true, nullable=false, length=1)
	private String eaievntdstcd;

	@Column(unique=true, nullable=false, length=14)
	private String evntsendyms;

	public Tseaidc03PK() {
	}
	public String getEvntrecvsysname() {
		return this.evntrecvsysname;
	}
	public void setEvntrecvsysname(String evntrecvsysname) {
		this.evntrecvsysname = evntrecvsysname;
	}
	public String getEaievntdstcd() {
		return this.eaievntdstcd;
	}
	public void setEaievntdstcd(String eaievntdstcd) {
		this.eaievntdstcd = eaievntdstcd;
	}
	public String getEvntsendyms() {
		return this.evntsendyms;
	}
	public void setEvntsendyms(String evntsendyms) {
		this.evntsendyms = evntsendyms;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseaidc03PK)) {
			return false;
		}
		Tseaidc03PK castOther = (Tseaidc03PK)other;
		return 
			this.evntrecvsysname.equals(castOther.evntrecvsysname)
			&& this.eaievntdstcd.equals(castOther.eaievntdstcd)
			&& this.evntsendyms.equals(castOther.evntsendyms);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.evntrecvsysname.hashCode();
		hash = hash * prime + this.eaievntdstcd.hashCode();
		hash = hash * prime + this.evntsendyms.hashCode();
		
		return hash;
	}
}