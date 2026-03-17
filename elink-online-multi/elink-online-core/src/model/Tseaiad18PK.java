package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseaiad18 database table.
 * 
 */
@Embeddable
public class Tseaiad18PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=50)
	private String adptrbzwkgroupname;

	@Column(unique=true, nullable=false, length=17)
	private String adptreventhms;

	public Tseaiad18PK() {
	}
	public String getAdptrbzwkgroupname() {
		return this.adptrbzwkgroupname;
	}
	public void setAdptrbzwkgroupname(String adptrbzwkgroupname) {
		this.adptrbzwkgroupname = adptrbzwkgroupname;
	}
	public String getAdptreventhms() {
		return this.adptreventhms;
	}
	public void setAdptreventhms(String adptreventhms) {
		this.adptreventhms = adptreventhms;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseaiad18PK)) {
			return false;
		}
		Tseaiad18PK castOther = (Tseaiad18PK)other;
		return 
			this.adptrbzwkgroupname.equals(castOther.adptrbzwkgroupname)
			&& this.adptreventhms.equals(castOther.adptreventhms);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.adptrbzwkgroupname.hashCode();
		hash = hash * prime + this.adptreventhms.hashCode();
		
		return hash;
	}
}