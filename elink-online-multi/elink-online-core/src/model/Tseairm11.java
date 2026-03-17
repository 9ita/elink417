package model;

import java.io.Serializable;
import jakarta.persistence.*;
import java.math.BigDecimal;


/**
 * The persistent class for the tseairm11 database table.
 * 
 */
@Entity
@Table(name="tseairm11")
@NamedQuery(name="Tseairm11.findAll", query="SELECT t FROM Tseairm11 t")
public class Tseairm11 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseairm11PK id;

	@Column(precision=10)
	private BigDecimal eaimonierrnoitm;

	@Column(precision=10)
	private BigDecimal eaimoniprcssnoitm;

	@Column(precision=10)
	private BigDecimal eaimonitoutnoitm;

	@Column(precision=10, scale=2)
	private BigDecimal maxssperprcssqanty;

	public Tseairm11() {
	}

	public Tseairm11PK getId() {
		return this.id;
	}

	public void setId(Tseairm11PK id) {
		this.id = id;
	}

	public BigDecimal getEaimonierrnoitm() {
		return this.eaimonierrnoitm;
	}

	public void setEaimonierrnoitm(BigDecimal eaimonierrnoitm) {
		this.eaimonierrnoitm = eaimonierrnoitm;
	}

	public BigDecimal getEaimoniprcssnoitm() {
		return this.eaimoniprcssnoitm;
	}

	public void setEaimoniprcssnoitm(BigDecimal eaimoniprcssnoitm) {
		this.eaimoniprcssnoitm = eaimoniprcssnoitm;
	}

	public BigDecimal getEaimonitoutnoitm() {
		return this.eaimonitoutnoitm;
	}

	public void setEaimonitoutnoitm(BigDecimal eaimonitoutnoitm) {
		this.eaimonitoutnoitm = eaimonitoutnoitm;
	}

	public BigDecimal getMaxssperprcssqanty() {
		return this.maxssperprcssqanty;
	}

	public void setMaxssperprcssqanty(BigDecimal maxssperprcssqanty) {
		this.maxssperprcssqanty = maxssperprcssqanty;
	}

}