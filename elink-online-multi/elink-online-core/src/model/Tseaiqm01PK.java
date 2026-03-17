package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseaiqm01 database table.
 * 
 */
@Embeddable
public class Tseaiqm01PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=100)
	private String nonsyncztranquename;

	@Column(unique=true, nullable=false, length=20)
	private String eaisevrinstncname;

	public Tseaiqm01PK() {
	}
	public String getNonsyncztranquename() {
		return this.nonsyncztranquename;
	}
	public void setNonsyncztranquename(String nonsyncztranquename) {
		this.nonsyncztranquename = nonsyncztranquename;
	}
	public String getEaisevrinstncname() {
		return this.eaisevrinstncname;
	}
	public void setEaisevrinstncname(String eaisevrinstncname) {
		this.eaisevrinstncname = eaisevrinstncname;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseaiqm01PK)) {
			return false;
		}
		Tseaiqm01PK castOther = (Tseaiqm01PK)other;
		return 
			this.nonsyncztranquename.equals(castOther.nonsyncztranquename)
			&& this.eaisevrinstncname.equals(castOther.eaisevrinstncname);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.nonsyncztranquename.hashCode();
		hash = hash * prime + this.eaisevrinstncname.hashCode();
		
		return hash;
	}
}