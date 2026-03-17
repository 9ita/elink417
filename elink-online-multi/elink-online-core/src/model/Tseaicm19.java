package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaicm19 database table.
 * 
 */
@Entity
@Table(name="tseaicm19")
@NamedQuery(name="Tseaicm19.findAll", query="SELECT t FROM Tseaicm19 t")
public class Tseaicm19 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable=false, length=50)
	private String codegroup;

	@Column(length=1000)
	private String description;

	public Tseaicm19() {
	}

	public String getCodegroup() {
		return this.codegroup;
	}

	public void setCodegroup(String codegroup) {
		this.codegroup = codegroup;
	}

	public String getDescription() {
		return this.description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

}