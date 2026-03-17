package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseaiad02 database table.
 * 
 */
@Embeddable
public class Tseaiad02PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=50)
	private String adptrbzwkgroupname;

	@Column(unique=true, nullable=false, length=50)
	private String adptrbzwkname;

	public Tseaiad02PK() {
	}
	public String getAdptrbzwkgroupname() {
		return this.adptrbzwkgroupname;
	}
	public void setAdptrbzwkgroupname(String adptrbzwkgroupname) {
		this.adptrbzwkgroupname = adptrbzwkgroupname;
	}
	public String getAdptrbzwkname() {
		return this.adptrbzwkname;
	}
	public void setAdptrbzwkname(String adptrbzwkname) {
		this.adptrbzwkname = adptrbzwkname;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseaiad02PK)) {
			return false;
		}
		Tseaiad02PK castOther = (Tseaiad02PK)other;
		return 
			this.adptrbzwkgroupname.equals(castOther.adptrbzwkgroupname)
			&& this.adptrbzwkname.equals(castOther.adptrbzwkname);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.adptrbzwkgroupname.hashCode();
		hash = hash * prime + this.adptrbzwkname.hashCode();
		
		return hash;
	}
}