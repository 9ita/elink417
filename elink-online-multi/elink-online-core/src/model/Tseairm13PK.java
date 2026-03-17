package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseairm13 database table.
 * 
 */
@Embeddable
public class Tseairm13PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=8)
	private String statcymd;

	@Column(unique=true, nullable=false, length=1)
	private String eaimonisvcdstcd;

	@Column(unique=true, nullable=false, length=4)
	private String eaibzwkdstcd;

	@Column(unique=true, nullable=false, length=30)
	private String eaisvcname;

	@Column(unique=true, nullable=false, length=15)
	private String intfacsendtrancd;

	@Column(unique=true, nullable=false, length=1)
	private String testautonyn;

	@Column(unique=true, nullable=false, length=50)
	private String gstatsysadptrbzwkgroupname;

	@Column(unique=true, nullable=false, length=50)
	private String psvsysadptrbzwkgroupname;

	@Column(unique=true, nullable=false, length=11)
	private String screnno;

	public Tseairm13PK() {
	}
	public String getStatcymd() {
		return this.statcymd;
	}
	public void setStatcymd(String statcymd) {
		this.statcymd = statcymd;
	}
	public String getEaimonisvcdstcd() {
		return this.eaimonisvcdstcd;
	}
	public void setEaimonisvcdstcd(String eaimonisvcdstcd) {
		this.eaimonisvcdstcd = eaimonisvcdstcd;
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
	public String getIntfacsendtrancd() {
		return this.intfacsendtrancd;
	}
	public void setIntfacsendtrancd(String intfacsendtrancd) {
		this.intfacsendtrancd = intfacsendtrancd;
	}
	public String getTestautonyn() {
		return this.testautonyn;
	}
	public void setTestautonyn(String testautonyn) {
		this.testautonyn = testautonyn;
	}
	public String getGstatsysadptrbzwkgroupname() {
		return this.gstatsysadptrbzwkgroupname;
	}
	public void setGstatsysadptrbzwkgroupname(String gstatsysadptrbzwkgroupname) {
		this.gstatsysadptrbzwkgroupname = gstatsysadptrbzwkgroupname;
	}
	public String getPsvsysadptrbzwkgroupname() {
		return this.psvsysadptrbzwkgroupname;
	}
	public void setPsvsysadptrbzwkgroupname(String psvsysadptrbzwkgroupname) {
		this.psvsysadptrbzwkgroupname = psvsysadptrbzwkgroupname;
	}
	public String getScrenno() {
		return this.screnno;
	}
	public void setScrenno(String screnno) {
		this.screnno = screnno;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseairm13PK)) {
			return false;
		}
		Tseairm13PK castOther = (Tseairm13PK)other;
		return 
			this.statcymd.equals(castOther.statcymd)
			&& this.eaimonisvcdstcd.equals(castOther.eaimonisvcdstcd)
			&& this.eaibzwkdstcd.equals(castOther.eaibzwkdstcd)
			&& this.eaisvcname.equals(castOther.eaisvcname)
			&& this.intfacsendtrancd.equals(castOther.intfacsendtrancd)
			&& this.testautonyn.equals(castOther.testautonyn)
			&& this.gstatsysadptrbzwkgroupname.equals(castOther.gstatsysadptrbzwkgroupname)
			&& this.psvsysadptrbzwkgroupname.equals(castOther.psvsysadptrbzwkgroupname)
			&& this.screnno.equals(castOther.screnno);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.statcymd.hashCode();
		hash = hash * prime + this.eaimonisvcdstcd.hashCode();
		hash = hash * prime + this.eaibzwkdstcd.hashCode();
		hash = hash * prime + this.eaisvcname.hashCode();
		hash = hash * prime + this.intfacsendtrancd.hashCode();
		hash = hash * prime + this.testautonyn.hashCode();
		hash = hash * prime + this.gstatsysadptrbzwkgroupname.hashCode();
		hash = hash * prime + this.psvsysadptrbzwkgroupname.hashCode();
		hash = hash * prime + this.screnno.hashCode();
		
		return hash;
	}
}