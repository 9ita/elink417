package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaifr10 database table.
 * 
 */
@Entity
@Table(name="tseaifr10")
@NamedQuery(name="Tseaifr10.findAll", query="SELECT t FROM Tseaifr10 t")
public class Tseaifr10 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaifr10PK id;

	@Column(length=8)
	private String enddate;

	@Column(length=8)
	private String startdate;

	@Column(length=1)
	private String useyn;

	public Tseaifr10() {
	}

	public Tseaifr10PK getId() {
		return this.id;
	}

	public void setId(Tseaifr10PK id) {
		this.id = id;
	}

	public String getEnddate() {
		return this.enddate;
	}

	public void setEnddate(String enddate) {
		this.enddate = enddate;
	}

	public String getStartdate() {
		return this.startdate;
	}

	public void setStartdate(String startdate) {
		this.startdate = startdate;
	}

	public String getUseyn() {
		return this.useyn;
	}

	public void setUseyn(String useyn) {
		this.useyn = useyn;
	}

}