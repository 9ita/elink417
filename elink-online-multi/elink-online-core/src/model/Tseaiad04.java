package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaiad04 database table.
 * 
 */
@Entity
@Table(name="tseaiad04")
@NamedQuery(name="Tseaiad04.findAll", query="SELECT t FROM Tseaiad04 t")
public class Tseaiad04 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaiad04PK id;

	@Column(length=200)
	private String adptrprptydesc;

	@Column(length=20)
	private String dmnknd;

	public Tseaiad04() {
	}

	public Tseaiad04PK getId() {
		return this.id;
	}

	public void setId(Tseaiad04PK id) {
		this.id = id;
	}

	public String getAdptrprptydesc() {
		return this.adptrprptydesc;
	}

	public void setAdptrprptydesc(String adptrprptydesc) {
		this.adptrprptydesc = adptrprptydesc;
	}

	public String getDmnknd() {
		return this.dmnknd;
	}

	public void setDmnknd(String dmnknd) {
		this.dmnknd = dmnknd;
	}

}