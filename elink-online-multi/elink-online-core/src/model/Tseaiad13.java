package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaiad13 database table.
 * 
 */
@Entity
@Table(name="tseaiad13")
@NamedQuery(name="Tseaiad13.findAll", query="SELECT t FROM Tseaiad13 t")
public class Tseaiad13 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=20)
	private String snaadptrsevrname;

	@Column(length=100)
	private String snaadptrsevrctnt;

	@Column(length=20)
	private String snaadptrsevripname;

	public Tseaiad13() {
	}

	public String getSnaadptrsevrname() {
		return this.snaadptrsevrname;
	}

	public void setSnaadptrsevrname(String snaadptrsevrname) {
		this.snaadptrsevrname = snaadptrsevrname;
	}

	public String getSnaadptrsevrctnt() {
		return this.snaadptrsevrctnt;
	}

	public void setSnaadptrsevrctnt(String snaadptrsevrctnt) {
		this.snaadptrsevrctnt = snaadptrsevrctnt;
	}

	public String getSnaadptrsevripname() {
		return this.snaadptrsevripname;
	}

	public void setSnaadptrsevripname(String snaadptrsevripname) {
		this.snaadptrsevripname = snaadptrsevripname;
	}

}