package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseaisr04 database table.
 * 
 */
@Embeddable
public class Tseaisr04PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=8)
	private String baseymd;

	@Column(unique=true, nullable=false, length=2)
	private String basehh;

	@Column(unique=true, nullable=false, length=4)
	private String basehhmm;

	@Column(unique=true, nullable=false, length=4)
	private String eaibzwkdstcd;

	@Column(unique=true, nullable=false, length=30)
	private String eaisvcname;

	@Column(unique=true, nullable=false, length=50)
	private String adptrbzwkgroupname;

	@Column(unique=true, nullable=false, length=20)
	private String eaisevrinstncname;

	public Tseaisr04PK() {
	}
	public String getBaseymd() {
		return this.baseymd;
	}
	public void setBaseymd(String baseymd) {
		this.baseymd = baseymd;
	}
	public String getBasehh() {
		return this.basehh;
	}
	public void setBasehh(String basehh) {
		this.basehh = basehh;
	}
	public String getBasehhmm() {
		return this.basehhmm;
	}
	public void setBasehhmm(String basehhmm) {
		this.basehhmm = basehhmm;
	}
	public String getEaibzwkdstcd() {
		return this.eaibzwkdstcd;
	}
	public void setEaibzwkdstcd(String eaibzwkdstcd) {
		this.eaibzwkdstcd = eaibzwkdstcd;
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
		if (!(other instanceof Tseaisr04PK)) {
			return false;
		}
		Tseaisr04PK castOther = (Tseaisr04PK)other;
		return 
			this.baseymd.equals(castOther.baseymd)
			&& this.basehh.equals(castOther.basehh)
			&& this.basehhmm.equals(castOther.basehhmm)
			&& this.eaibzwkdstcd.equals(castOther.eaibzwkdstcd)
			&& this.eaisvcname.equals(castOther.eaisvcname)
			&& this.adptrbzwkgroupname.equals(castOther.adptrbzwkgroupname)
			&& this.eaisevrinstncname.equals(castOther.eaisevrinstncname);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.baseymd.hashCode();
		hash = hash * prime + this.basehh.hashCode();
		hash = hash * prime + this.basehhmm.hashCode();
		hash = hash * prime + this.eaibzwkdstcd.hashCode();
		hash = hash * prime + this.eaisvcname.hashCode();
		hash = hash * prime + this.adptrbzwkgroupname.hashCode();
		hash = hash * prime + this.eaisevrinstncname.hashCode();
		
		return hash;
	}
}