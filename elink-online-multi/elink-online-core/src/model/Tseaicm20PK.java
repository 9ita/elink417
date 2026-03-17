package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseaicm20 database table.
 * 
 */
@Embeddable
public class Tseaicm20PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=50)
	private String codegroup;

	@Column(unique=true, nullable=false, length=100)
	private String code;

	public Tseaicm20PK() {
	}
	public String getCodegroup() {
		return this.codegroup;
	}
	public void setCodegroup(String codegroup) {
		this.codegroup = codegroup;
	}
	public String getCode() {
		return this.code;
	}
	public void setCode(String code) {
		this.code = code;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseaicm20PK)) {
			return false;
		}
		Tseaicm20PK castOther = (Tseaicm20PK)other;
		return 
			this.codegroup.equals(castOther.codegroup)
			&& this.code.equals(castOther.code);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.codegroup.hashCode();
		hash = hash * prime + this.code.hashCode();
		
		return hash;
	}
}