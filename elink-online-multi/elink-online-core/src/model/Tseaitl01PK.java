package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseaitl01 database table.
 * 
 */
@Embeddable
public class Tseaitl01PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=30)
	private String eaictrlname;

	@Column(unique=true, nullable=false, length=17)
	private String ctrlprcssyms;

	public Tseaitl01PK() {
	}
	public String getEaictrlname() {
		return this.eaictrlname;
	}
	public void setEaictrlname(String eaictrlname) {
		this.eaictrlname = eaictrlname;
	}
	public String getCtrlprcssyms() {
		return this.ctrlprcssyms;
	}
	public void setCtrlprcssyms(String ctrlprcssyms) {
		this.ctrlprcssyms = ctrlprcssyms;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseaitl01PK)) {
			return false;
		}
		Tseaitl01PK castOther = (Tseaitl01PK)other;
		return 
			this.eaictrlname.equals(castOther.eaictrlname)
			&& this.ctrlprcssyms.equals(castOther.ctrlprcssyms);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.eaictrlname.hashCode();
		hash = hash * prime + this.ctrlprcssyms.hashCode();
		
		return hash;
	}
}