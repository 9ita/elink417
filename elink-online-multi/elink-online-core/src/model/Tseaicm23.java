package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaicm23 database table.
 * 
 */
@Entity
@Table(name="tseaicm23")
@NamedQuery(name="Tseaicm23.findAll", query="SELECT t FROM Tseaicm23 t")
public class Tseaicm23 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=20)
	private String domainnm;

	@Column(length=10)
	private String domainoption;

	@Column(length=10)
	private String domaintype;

	@Column(length=1000)
	private String domainval;

	public Tseaicm23() {
	}

	public String getDomainnm() {
		return this.domainnm;
	}

	public void setDomainnm(String domainnm) {
		this.domainnm = domainnm;
	}

	public String getDomainoption() {
		return this.domainoption;
	}

	public void setDomainoption(String domainoption) {
		this.domainoption = domainoption;
	}

	public String getDomaintype() {
		return this.domaintype;
	}

	public void setDomaintype(String domaintype) {
		this.domaintype = domaintype;
	}

	public String getDomainval() {
		return this.domainval;
	}

	public void setDomainval(String domainval) {
		this.domainval = domainval;
	}

}