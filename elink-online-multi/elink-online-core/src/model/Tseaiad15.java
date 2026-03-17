package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaiad15 database table.
 * 
 */
@Entity
@Table(name="tseaiad15")
@NamedQuery(name="Tseaiad15.findAll", query="SELECT t FROM Tseaiad15 t")
public class Tseaiad15 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaiad15PK id;

	@Column(length=2000)
	private String prpty2val;

	public Tseaiad15() {
	}

	public Tseaiad15PK getId() {
		return this.id;
	}

	public void setId(Tseaiad15PK id) {
		this.id = id;
	}

	public String getPrpty2val() {
		return this.prpty2val;
	}

	public void setPrpty2val(String prpty2val) {
		this.prpty2val = prpty2val;
	}

}