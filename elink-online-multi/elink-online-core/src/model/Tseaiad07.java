package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaiad07 database table.
 * 
 */
@Entity
@Table(name="tseaiad07")
@NamedQuery(name="Tseaiad07.findAll", query="SELECT t FROM Tseaiad07 t")
public class Tseaiad07 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaiad07PK id;

	@Column(length=1)
	private String datadstcd;

	@Column(length=12)
	private String eaierrctnt;

	@Column(length=16)
	private String frtimmsgdpsthms;

	public Tseaiad07() {
	}

	public Tseaiad07PK getId() {
		return this.id;
	}

	public void setId(Tseaiad07PK id) {
		this.id = id;
	}

	public String getDatadstcd() {
		return this.datadstcd;
	}

	public void setDatadstcd(String datadstcd) {
		this.datadstcd = datadstcd;
	}

	public String getEaierrctnt() {
		return this.eaierrctnt;
	}

	public void setEaierrctnt(String eaierrctnt) {
		this.eaierrctnt = eaierrctnt;
	}

	public String getFrtimmsgdpsthms() {
		return this.frtimmsgdpsthms;
	}

	public void setFrtimmsgdpsthms(String frtimmsgdpsthms) {
		this.frtimmsgdpsthms = frtimmsgdpsthms;
	}

}