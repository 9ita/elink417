package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseaihs05 database table.
 * 
 */
@Embeddable
public class Tseaihs05PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=200)
	private String bzwksvckeyname;

	@Column(unique=true, nullable=false, length=50)
	private String columnname;

	public Tseaihs05PK() {
	}
	public String getBzwksvckeyname() {
		return this.bzwksvckeyname;
	}
	public void setBzwksvckeyname(String bzwksvckeyname) {
		this.bzwksvckeyname = bzwksvckeyname;
	}
	public String getColumnname() {
		return this.columnname;
	}
	public void setColumnname(String columnname) {
		this.columnname = columnname;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseaihs05PK)) {
			return false;
		}
		Tseaihs05PK castOther = (Tseaihs05PK)other;
		return 
			this.bzwksvckeyname.equals(castOther.bzwksvckeyname)
			&& this.columnname.equals(castOther.columnname);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.bzwksvckeyname.hashCode();
		hash = hash * prime + this.columnname.hashCode();
		
		return hash;
	}
}