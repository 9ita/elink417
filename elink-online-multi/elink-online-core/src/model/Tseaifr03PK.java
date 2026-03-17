package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseaifr03 database table.
 * 
 */
@Embeddable
public class Tseaifr03PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=30)
	private String eaisvcname;

	@Column(unique=true, nullable=false, length=2)
	private String etractdstcd;

	@Column(unique=true, nullable=false)
	private Integer fldprcssno;

	public Tseaifr03PK() {
	}
	public String getEaisvcname() {
		return this.eaisvcname;
	}
	public void setEaisvcname(String eaisvcname) {
		this.eaisvcname = eaisvcname;
	}
	public String getEtractdstcd() {
		return this.etractdstcd;
	}
	public void setEtractdstcd(String etractdstcd) {
		this.etractdstcd = etractdstcd;
	}
	public Integer getFldprcssno() {
		return this.fldprcssno;
	}
	public void setFldprcssno(Integer fldprcssno) {
		this.fldprcssno = fldprcssno;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseaifr03PK)) {
			return false;
		}
		Tseaifr03PK castOther = (Tseaifr03PK)other;
		return 
			this.eaisvcname.equals(castOther.eaisvcname)
			&& this.etractdstcd.equals(castOther.etractdstcd)
			&& this.fldprcssno.equals(castOther.fldprcssno);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.eaisvcname.hashCode();
		hash = hash * prime + this.etractdstcd.hashCode();
		hash = hash * prime + this.fldprcssno.hashCode();
		
		return hash;
	}
}