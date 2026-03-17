package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaicm03 database table.
 * 
 */
@Entity
@Table(name="tseaicm03")
@NamedQuery(name="Tseaicm03.findAll", query="SELECT t FROM Tseaicm03 t")
public class Tseaicm03 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaicm03PK id;

	@Column(length=1000)
	private String prpty2val;

	public Tseaicm03() {
	}

	public Tseaicm03PK getId() {
		return this.id;
	}

	public void setId(Tseaicm03PK id) {
		this.id = id;
	}

	public String getPrpty2val() {
		return this.prpty2val;
	}

	public void setPrpty2val(String prpty2val) {
		this.prpty2val = prpty2val;
	}

}