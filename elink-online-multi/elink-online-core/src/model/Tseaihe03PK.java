package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseaihe03 database table.
 * 
 */
@Embeddable
public class Tseaihe03PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=8)
	private String extnlinstiidnfiname;

	@Column(unique=true, nullable=false)
	private Integer svcprcssno;

	public Tseaihe03PK() {
	}
	public String getExtnlinstiidnfiname() {
		return this.extnlinstiidnfiname;
	}
	public void setExtnlinstiidnfiname(String extnlinstiidnfiname) {
		this.extnlinstiidnfiname = extnlinstiidnfiname;
	}
	public Integer getSvcprcssno() {
		return this.svcprcssno;
	}
	public void setSvcprcssno(Integer svcprcssno) {
		this.svcprcssno = svcprcssno;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseaihe03PK)) {
			return false;
		}
		Tseaihe03PK castOther = (Tseaihe03PK)other;
		return 
			this.extnlinstiidnfiname.equals(castOther.extnlinstiidnfiname)
			&& this.svcprcssno.equals(castOther.svcprcssno);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.extnlinstiidnfiname.hashCode();
		hash = hash * prime + this.svcprcssno.hashCode();
		
		return hash;
	}
}