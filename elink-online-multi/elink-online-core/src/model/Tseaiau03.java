package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaiau03 database table.
 * 
 */
@Entity
@Table(name="tseaiau03")
@NamedQuery(name="Tseaiau03.findAll", query="SELECT t FROM Tseaiau03 t")
public class Tseaiau03 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=128)
	private String scopeid;

	@Column(length=50)
	private String classification;

	@Column(length=512)
	private String description;

	@Column(length=128)
	private String scopename;

	public Tseaiau03() {
	}

	public String getScopeid() {
		return this.scopeid;
	}

	public void setScopeid(String scopeid) {
		this.scopeid = scopeid;
	}

	public String getClassification() {
		return this.classification;
	}

	public void setClassification(String classification) {
		this.classification = classification;
	}

	public String getDescription() {
		return this.description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getScopename() {
		return this.scopename;
	}

	public void setScopename(String scopename) {
		this.scopename = scopename;
	}

}