package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaimo01 database table.
 * 
 */
@Entity
@Table(name="tseaimo01")
@NamedQuery(name="Tseaimo01.findAll", query="SELECT t FROM Tseaimo01 t")
public class Tseaimo01 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable=false, length=8)
	private String baseymd;

	@Column(nullable=false, length=200)
	private String eaiosidinstiname;

	@Column(nullable=false, length=1)
	private String eaisevrdstcd;

	public Tseaimo01() {
	}

	public String getBaseymd() {
		return this.baseymd;
	}

	public void setBaseymd(String baseymd) {
		this.baseymd = baseymd;
	}

	public String getEaiosidinstiname() {
		return this.eaiosidinstiname;
	}

	public void setEaiosidinstiname(String eaiosidinstiname) {
		this.eaiosidinstiname = eaiosidinstiname;
	}

	public String getEaisevrdstcd() {
		return this.eaisevrdstcd;
	}

	public void setEaisevrdstcd(String eaisevrdstcd) {
		this.eaisevrdstcd = eaisevrdstcd;
	}

}