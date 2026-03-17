package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaiau04 database table.
 * 
 */
@Entity
@Table(name="tseaiau04")
@NamedQuery(name="Tseaiau04.findAll", query="SELECT t FROM Tseaiau04 t")
public class Tseaiau04 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaiau04PK id;

	public Tseaiau04() {
	}

	public Tseaiau04PK getId() {
		return this.id;
	}

	public void setId(Tseaiau04PK id) {
		this.id = id;
	}

}