package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseairm14 database table.
 * 
 */
@Embeddable
public class Tseairm14PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=30)
	private String eaisvcname;

	@Column(unique=true, nullable=false, length=50)
	private String adptrbzwkgroupname;

	public Tseairm14PK() {
	}
	public String getEaisvcname() {
		return this.eaisvcname;
	}
	public void setEaisvcname(String eaisvcname) {
		this.eaisvcname = eaisvcname;
	}
	public String getAdptrbzwkgroupname() {
		return this.adptrbzwkgroupname;
	}
	public void setAdptrbzwkgroupname(String adptrbzwkgroupname) {
		this.adptrbzwkgroupname = adptrbzwkgroupname;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseairm14PK)) {
			return false;
		}
		Tseairm14PK castOther = (Tseairm14PK)other;
		return 
			this.eaisvcname.equals(castOther.eaisvcname)
			&& this.adptrbzwkgroupname.equals(castOther.adptrbzwkgroupname);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.eaisvcname.hashCode();
		hash = hash * prime + this.adptrbzwkgroupname.hashCode();
		
		return hash;
	}
}