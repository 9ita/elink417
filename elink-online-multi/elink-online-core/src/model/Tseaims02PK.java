package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseaims02 database table.
 * 
 */
@Embeddable
public class Tseaims02PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=30)
	private String eaisvcname;

	@Column(unique=true, nullable=false)
	private Integer svcprcssno;

	@Column(unique=true, nullable=false)
	private Integer refmsgidno;

	public Tseaims02PK() {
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
	public Integer getRefmsgidno() {
		return this.refmsgidno;
	}
	public void setRefmsgidno(Integer refmsgidno) {
		this.refmsgidno = refmsgidno;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseaims02PK)) {
			return false;
		}
		Tseaims02PK castOther = (Tseaims02PK)other;
		return 
			this.eaisvcname.equals(castOther.eaisvcname)
			&& this.svcprcssno.equals(castOther.svcprcssno)
			&& this.refmsgidno.equals(castOther.refmsgidno);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.eaisvcname.hashCode();
		hash = hash * prime + this.svcprcssno.hashCode();
		hash = hash * prime + this.refmsgidno.hashCode();
		
		return hash;
	}
}