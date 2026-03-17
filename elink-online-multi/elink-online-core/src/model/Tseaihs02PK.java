package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseaihs02 database table.
 * 
 */
@Embeddable
public class Tseaihs02PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=3)
	private String nwuapplcd;

	@Column(unique=true, nullable=false, length=50)
	private String keymgtmsgctnt;

	public Tseaihs02PK() {
	}
	public String getNwuapplcd() {
		return this.nwuapplcd;
	}
	public void setNwuapplcd(String nwuapplcd) {
		this.nwuapplcd = nwuapplcd;
	}
	public String getKeymgtmsgctnt() {
		return this.keymgtmsgctnt;
	}
	public void setKeymgtmsgctnt(String keymgtmsgctnt) {
		this.keymgtmsgctnt = keymgtmsgctnt;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseaihs02PK)) {
			return false;
		}
		Tseaihs02PK castOther = (Tseaihs02PK)other;
		return 
			this.nwuapplcd.equals(castOther.nwuapplcd)
			&& this.keymgtmsgctnt.equals(castOther.keymgtmsgctnt);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.nwuapplcd.hashCode();
		hash = hash * prime + this.keymgtmsgctnt.hashCode();
		
		return hash;
	}
}