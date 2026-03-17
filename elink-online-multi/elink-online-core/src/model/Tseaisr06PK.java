package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseaisr06 database table.
 * 
 */
@Embeddable
public class Tseaisr06PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=8)
	private String baseymd;

	@Column(unique=true, nullable=false, length=3)
	private String sevrdstcd;

	@Column(unique=true, nullable=false, length=3)
	private String groupcocd;

	@Column(unique=true, nullable=false, length=6)
	private String tranfmatdstcd;

	public Tseaisr06PK() {
	}
	public String getBaseymd() {
		return this.baseymd;
	}
	public void setBaseymd(String baseymd) {
		this.baseymd = baseymd;
	}
	public String getSevrdstcd() {
		return this.sevrdstcd;
	}
	public void setSevrdstcd(String sevrdstcd) {
		this.sevrdstcd = sevrdstcd;
	}
	public String getGroupcocd() {
		return this.groupcocd;
	}
	public void setGroupcocd(String groupcocd) {
		this.groupcocd = groupcocd;
	}
	public String getTranfmatdstcd() {
		return this.tranfmatdstcd;
	}
	public void setTranfmatdstcd(String tranfmatdstcd) {
		this.tranfmatdstcd = tranfmatdstcd;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseaisr06PK)) {
			return false;
		}
		Tseaisr06PK castOther = (Tseaisr06PK)other;
		return 
			this.baseymd.equals(castOther.baseymd)
			&& this.sevrdstcd.equals(castOther.sevrdstcd)
			&& this.groupcocd.equals(castOther.groupcocd)
			&& this.tranfmatdstcd.equals(castOther.tranfmatdstcd);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.baseymd.hashCode();
		hash = hash * prime + this.sevrdstcd.hashCode();
		hash = hash * prime + this.groupcocd.hashCode();
		hash = hash * prime + this.tranfmatdstcd.hashCode();
		
		return hash;
	}
}