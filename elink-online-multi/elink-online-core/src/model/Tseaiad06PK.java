package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseaiad06 database table.
 * 
 */
@Embeddable
public class Tseaiad06PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=20)
	private String adptrgstatsevrname;

	@Column(unique=true, nullable=false, length=50)
	private String adptrgroupname;

	@Column(unique=true, nullable=false, length=55)
	private String lugroupname;

	@Column(unique=true, nullable=false, length=8)
	private String puname;

	@Column(unique=true, nullable=false, length=8)
	private String luname;

	public Tseaiad06PK() {
	}
	public String getAdptrgstatsevrname() {
		return this.adptrgstatsevrname;
	}
	public void setAdptrgstatsevrname(String adptrgstatsevrname) {
		this.adptrgstatsevrname = adptrgstatsevrname;
	}
	public String getAdptrgroupname() {
		return this.adptrgroupname;
	}
	public void setAdptrgroupname(String adptrgroupname) {
		this.adptrgroupname = adptrgroupname;
	}
	public String getLugroupname() {
		return this.lugroupname;
	}
	public void setLugroupname(String lugroupname) {
		this.lugroupname = lugroupname;
	}
	public String getPuname() {
		return this.puname;
	}
	public void setPuname(String puname) {
		this.puname = puname;
	}
	public String getLuname() {
		return this.luname;
	}
	public void setLuname(String luname) {
		this.luname = luname;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseaiad06PK)) {
			return false;
		}
		Tseaiad06PK castOther = (Tseaiad06PK)other;
		return 
			this.adptrgstatsevrname.equals(castOther.adptrgstatsevrname)
			&& this.adptrgroupname.equals(castOther.adptrgroupname)
			&& this.lugroupname.equals(castOther.lugroupname)
			&& this.puname.equals(castOther.puname)
			&& this.luname.equals(castOther.luname);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.adptrgstatsevrname.hashCode();
		hash = hash * prime + this.adptrgroupname.hashCode();
		hash = hash * prime + this.lugroupname.hashCode();
		hash = hash * prime + this.puname.hashCode();
		hash = hash * prime + this.luname.hashCode();
		
		return hash;
	}
}