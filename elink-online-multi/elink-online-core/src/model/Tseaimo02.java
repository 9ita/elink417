package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaimo02 database table.
 * 
 */
@Entity
@Table(name="tseaimo02")
@NamedQuery(name="Tseaimo02.findAll", query="SELECT t FROM Tseaimo02 t")
public class Tseaimo02 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaimo02PK id;

	@Column(length=8)
	private String baseymd;

	public Tseaimo02() {
	}

	public Tseaimo02PK getId() {
		return this.id;
	}

	public void setId(Tseaimo02PK id) {
		this.id = id;
	}

	public String getBaseymd() {
		return this.baseymd;
	}

	public void setBaseymd(String baseymd) {
		this.baseymd = baseymd;
	}

}