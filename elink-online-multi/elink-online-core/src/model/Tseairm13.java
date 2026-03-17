package model;

import java.io.Serializable;
import jakarta.persistence.*;
import java.math.BigDecimal;


/**
 * The persistent class for the tseairm13 database table.
 * 
 */
@Entity
@Table(name="tseairm13")
@NamedQuery(name="Tseairm13.findAll", query="SELECT t FROM Tseairm13 t")
public class Tseairm13 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseairm13PK id;

	@Column(precision=10)
	private BigDecimal eaitranfailnoitm;

	@Column(precision=10)
	private BigDecimal eaitransucssnoitm;

	@Column(precision=10)
	private BigDecimal eaitranwholnoitm;

	@Column(length=12)
	private String osidinstino;

	public Tseairm13() {
	}

	public Tseairm13PK getId() {
		return this.id;
	}

	public void setId(Tseairm13PK id) {
		this.id = id;
	}

	public BigDecimal getEaitranfailnoitm() {
		return this.eaitranfailnoitm;
	}

	public void setEaitranfailnoitm(BigDecimal eaitranfailnoitm) {
		this.eaitranfailnoitm = eaitranfailnoitm;
	}

	public BigDecimal getEaitransucssnoitm() {
		return this.eaitransucssnoitm;
	}

	public void setEaitransucssnoitm(BigDecimal eaitransucssnoitm) {
		this.eaitransucssnoitm = eaitransucssnoitm;
	}

	public BigDecimal getEaitranwholnoitm() {
		return this.eaitranwholnoitm;
	}

	public void setEaitranwholnoitm(BigDecimal eaitranwholnoitm) {
		this.eaitranwholnoitm = eaitranwholnoitm;
	}

	public String getOsidinstino() {
		return this.osidinstino;
	}

	public void setOsidinstino(String osidinstino) {
		this.osidinstino = osidinstino;
	}

}