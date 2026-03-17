package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseaifr07 database table.
 * 
 */
@Embeddable
public class Tseaifr07PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=20)
	private String eaisevrinstncname;

	@Column(unique=true, nullable=false, length=30)
	private String eaisvcname;

	@Column(unique=true, nullable=false, length=8)
	private String extnlinstiidnfiname;

	@Column(unique=true, nullable=false, length=30)
	private String dmnddtalsbzwkdsticname;

	public Tseaifr07PK() {
	}
	public String getEaisevrinstncname() {
		return this.eaisevrinstncname;
	}
	public void setEaisevrinstncname(String eaisevrinstncname) {
		this.eaisevrinstncname = eaisevrinstncname;
	}
	public String getEaisvcname() {
		return this.eaisvcname;
	}
	public void setEaisvcname(String eaisvcname) {
		this.eaisvcname = eaisvcname;
	}
	public String getExtnlinstiidnfiname() {
		return this.extnlinstiidnfiname;
	}
	public void setExtnlinstiidnfiname(String extnlinstiidnfiname) {
		this.extnlinstiidnfiname = extnlinstiidnfiname;
	}
	public String getDmnddtalsbzwkdsticname() {
		return this.dmnddtalsbzwkdsticname;
	}
	public void setDmnddtalsbzwkdsticname(String dmnddtalsbzwkdsticname) {
		this.dmnddtalsbzwkdsticname = dmnddtalsbzwkdsticname;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseaifr07PK)) {
			return false;
		}
		Tseaifr07PK castOther = (Tseaifr07PK)other;
		return 
			this.eaisevrinstncname.equals(castOther.eaisevrinstncname)
			&& this.eaisvcname.equals(castOther.eaisvcname)
			&& this.extnlinstiidnfiname.equals(castOther.extnlinstiidnfiname)
			&& this.dmnddtalsbzwkdsticname.equals(castOther.dmnddtalsbzwkdsticname);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.eaisevrinstncname.hashCode();
		hash = hash * prime + this.eaisvcname.hashCode();
		hash = hash * prime + this.extnlinstiidnfiname.hashCode();
		hash = hash * prime + this.dmnddtalsbzwkdsticname.hashCode();
		
		return hash;
	}
}