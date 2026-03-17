package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseaicl01 database table.
 * 
 */
@Embeddable
public class Tseaicl01PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=50)
	private String adptrbzwkgroupname;

	@Column(unique=true, nullable=false, length=8)
	private String pafiarinfoempid;

	@Column(unique=true, nullable=false, length=14)
	private String lastamndyms;

	public Tseaicl01PK() {
	}
	public String getAdptrbzwkgroupname() {
		return this.adptrbzwkgroupname;
	}
	public void setAdptrbzwkgroupname(String adptrbzwkgroupname) {
		this.adptrbzwkgroupname = adptrbzwkgroupname;
	}
	public String getPafiarinfoempid() {
		return this.pafiarinfoempid;
	}
	public void setPafiarinfoempid(String pafiarinfoempid) {
		this.pafiarinfoempid = pafiarinfoempid;
	}
	public String getLastamndyms() {
		return this.lastamndyms;
	}
	public void setLastamndyms(String lastamndyms) {
		this.lastamndyms = lastamndyms;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseaicl01PK)) {
			return false;
		}
		Tseaicl01PK castOther = (Tseaicl01PK)other;
		return 
			this.adptrbzwkgroupname.equals(castOther.adptrbzwkgroupname)
			&& this.pafiarinfoempid.equals(castOther.pafiarinfoempid)
			&& this.lastamndyms.equals(castOther.lastamndyms);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.adptrbzwkgroupname.hashCode();
		hash = hash * prime + this.pafiarinfoempid.hashCode();
		hash = hash * prime + this.lastamndyms.hashCode();
		
		return hash;
	}
}