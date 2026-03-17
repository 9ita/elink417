package model;

import java.io.Serializable;
import jakarta.persistence.*;
import java.math.BigDecimal;


/**
 * The persistent class for the tseairm15 database table.
 * 
 */
@Entity
@Table(name="tseairm15")
@NamedQuery(name="Tseairm15.findAll", query="SELECT t FROM Tseairm15 t")
public class Tseairm15 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseairm15PK id;

	@Column(precision=10)
	private BigDecimal prcssnoitm;

	@Column(precision=10)
	private BigDecimal tpsnoitm;

	public Tseairm15() {
	}

	public Tseairm15PK getId() {
		return this.id;
	}

	public void setId(Tseairm15PK id) {
		this.id = id;
	}

	public BigDecimal getPrcssnoitm() {
		return this.prcssnoitm;
	}

	public void setPrcssnoitm(BigDecimal prcssnoitm) {
		this.prcssnoitm = prcssnoitm;
	}

	public BigDecimal getTpsnoitm() {
		return this.tpsnoitm;
	}

	public void setTpsnoitm(BigDecimal tpsnoitm) {
		this.tpsnoitm = tpsnoitm;
	}

}