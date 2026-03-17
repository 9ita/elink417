package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseaidr01 database table.
 * 
 */
@Embeddable
public class Tseaidr01PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=8)
	private String baseymd;

	@Column(unique=true, nullable=false, length=1)
	private String occursysdstcd;

	@Column(unique=true, nullable=false, length=1)
	private String eaisysdstcd;

	@Column(unique=true, nullable=false, length=1)
	private String sysobstclptrndstcd;

	@Column(unique=true, nullable=false, length=36)
	private String guid;

	@Column(unique=true, nullable=false, length=50)
	private String adptrbzwkgroupname;

	@Column(unique=true, nullable=false, length=12)
	private String osidinstino;

	@Column(unique=true, nullable=false, length=30)
	private String eaisvcname;

	public Tseaidr01PK() {
	}
	public String getBaseymd() {
		return this.baseymd;
	}
	public void setBaseymd(String baseymd) {
		this.baseymd = baseymd;
	}
	public String getOccursysdstcd() {
		return this.occursysdstcd;
	}
	public void setOccursysdstcd(String occursysdstcd) {
		this.occursysdstcd = occursysdstcd;
	}
	public String getEaisysdstcd() {
		return this.eaisysdstcd;
	}
	public void setEaisysdstcd(String eaisysdstcd) {
		this.eaisysdstcd = eaisysdstcd;
	}
	public String getSysobstclptrndstcd() {
		return this.sysobstclptrndstcd;
	}
	public void setSysobstclptrndstcd(String sysobstclptrndstcd) {
		this.sysobstclptrndstcd = sysobstclptrndstcd;
	}
	public String getGuid() {
		return this.guid;
	}
	public void setGuid(String guid) {
		this.guid = guid;
	}
	public String getAdptrbzwkgroupname() {
		return this.adptrbzwkgroupname;
	}
	public void setAdptrbzwkgroupname(String adptrbzwkgroupname) {
		this.adptrbzwkgroupname = adptrbzwkgroupname;
	}
	public String getOsidinstino() {
		return this.osidinstino;
	}
	public void setOsidinstino(String osidinstino) {
		this.osidinstino = osidinstino;
	}
	public String getEaisvcname() {
		return this.eaisvcname;
	}
	public void setEaisvcname(String eaisvcname) {
		this.eaisvcname = eaisvcname;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseaidr01PK)) {
			return false;
		}
		Tseaidr01PK castOther = (Tseaidr01PK)other;
		return 
			this.baseymd.equals(castOther.baseymd)
			&& this.occursysdstcd.equals(castOther.occursysdstcd)
			&& this.eaisysdstcd.equals(castOther.eaisysdstcd)
			&& this.sysobstclptrndstcd.equals(castOther.sysobstclptrndstcd)
			&& this.guid.equals(castOther.guid)
			&& this.adptrbzwkgroupname.equals(castOther.adptrbzwkgroupname)
			&& this.osidinstino.equals(castOther.osidinstino)
			&& this.eaisvcname.equals(castOther.eaisvcname);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.baseymd.hashCode();
		hash = hash * prime + this.occursysdstcd.hashCode();
		hash = hash * prime + this.eaisysdstcd.hashCode();
		hash = hash * prime + this.sysobstclptrndstcd.hashCode();
		hash = hash * prime + this.guid.hashCode();
		hash = hash * prime + this.adptrbzwkgroupname.hashCode();
		hash = hash * prime + this.osidinstino.hashCode();
		hash = hash * prime + this.eaisvcname.hashCode();
		
		return hash;
	}
}