package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseaifr01 database table.
 * 
 */
@Embeddable
public class Tseaifr01PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=30)
	private String eaisvcname;

	@Column(unique=true, nullable=false)
	private Integer svcprcssno;

	@Column(unique=true, nullable=false)
	private Integer ruleserno;

	public Tseaifr01PK() {
	}
	public String getEaisvcname() {
		return this.eaisvcname;
	}
	public void setEaisvcname(String eaisvcname) {
		this.eaisvcname = eaisvcname;
	}
	public Integer getSvcprcssno() {
		return this.svcprcssno;
	}
	public void setSvcprcssno(Integer svcprcssno) {
		this.svcprcssno = svcprcssno;
	}
	public Integer getRuleserno() {
		return this.ruleserno;
	}
	public void setRuleserno(Integer ruleserno) {
		this.ruleserno = ruleserno;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseaifr01PK)) {
			return false;
		}
		Tseaifr01PK castOther = (Tseaifr01PK)other;
		return 
			this.eaisvcname.equals(castOther.eaisvcname)
			&& this.svcprcssno.equals(castOther.svcprcssno)
			&& this.ruleserno.equals(castOther.ruleserno);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.eaisvcname.hashCode();
		hash = hash * prime + this.svcprcssno.hashCode();
		hash = hash * prime + this.ruleserno.hashCode();
		
		return hash;
	}
}