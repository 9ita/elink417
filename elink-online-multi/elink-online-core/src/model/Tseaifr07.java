package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaifr07 database table.
 * 
 */
@Entity
@Table(name="tseaifr07")
@NamedQuery(name="Tseaifr07.findAll", query="SELECT t FROM Tseaifr07 t")
public class Tseaifr07 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaifr07PK id;

	@Column(length=50)
	private String adptrbzwkname;

	@Column(length=50)
	private String psvsysadptrbzwkgroupname;

	public Tseaifr07() {
	}

	public Tseaifr07PK getId() {
		return this.id;
	}

	public void setId(Tseaifr07PK id) {
		this.id = id;
	}

	public String getAdptrbzwkname() {
		return this.adptrbzwkname;
	}

	public void setAdptrbzwkname(String adptrbzwkname) {
		this.adptrbzwkname = adptrbzwkname;
	}

	public String getPsvsysadptrbzwkgroupname() {
		return this.psvsysadptrbzwkgroupname;
	}

	public void setPsvsysadptrbzwkgroupname(String psvsysadptrbzwkgroupname) {
		this.psvsysadptrbzwkgroupname = psvsysadptrbzwkgroupname;
	}

}