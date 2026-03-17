package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseaist01 database table.
 * 
 */
@Embeddable
public class Tseaist01PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=8)
	private String statcjobymd;

	@Column(unique=true, nullable=false, length=1)
	private String statcjobcycldstcd;

	public Tseaist01PK() {
	}
	public String getStatcjobymd() {
		return this.statcjobymd;
	}
	public void setStatcjobymd(String statcjobymd) {
		this.statcjobymd = statcjobymd;
	}
	public String getStatcjobcycldstcd() {
		return this.statcjobcycldstcd;
	}
	public void setStatcjobcycldstcd(String statcjobcycldstcd) {
		this.statcjobcycldstcd = statcjobcycldstcd;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseaist01PK)) {
			return false;
		}
		Tseaist01PK castOther = (Tseaist01PK)other;
		return 
			this.statcjobymd.equals(castOther.statcjobymd)
			&& this.statcjobcycldstcd.equals(castOther.statcjobcycldstcd);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.statcjobymd.hashCode();
		hash = hash * prime + this.statcjobcycldstcd.hashCode();
		
		return hash;
	}
}