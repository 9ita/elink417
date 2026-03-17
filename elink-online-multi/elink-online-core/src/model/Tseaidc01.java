package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaidc01 database table.
 * 
 */
@Entity
@Table(name="tseaidc01")
@NamedQuery(name="Tseaidc01.findAll", query="SELECT t FROM Tseaidc01 t")
public class Tseaidc01 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=30)
	private String eaisvcname;

	@Column(length=8)
	private String splizvaldymd;

	public Tseaidc01() {
	}

	public String getEaisvcname() {
		return this.eaisvcname;
	}

	public void setEaisvcname(String eaisvcname) {
		this.eaisvcname = eaisvcname;
	}

	public String getSplizvaldymd() {
		return this.splizvaldymd;
	}

	public void setSplizvaldymd(String splizvaldymd) {
		this.splizvaldymd = splizvaldymd;
	}

}