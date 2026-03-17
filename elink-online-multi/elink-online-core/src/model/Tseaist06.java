package model;

import java.io.Serializable;
import jakarta.persistence.*;
import java.math.BigDecimal;


/**
 * The persistent class for the tseaist06 database table.
 * 
 */
@Entity
@Table(name="tseaist06")
@NamedQuery(name="Tseaist06.findAll", query="SELECT t FROM Tseaist06 t")
public class Tseaist06 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaist06PK id;

	private Long errorcnt;

	@Column(precision=10)
	private BigDecimal errorlen;

	private Long successcnt;

	@Column(precision=10)
	private BigDecimal successlen;

	private Long totalcnt;

	@Column(precision=10)
	private BigDecimal totallen;

	public Tseaist06() {
	}

	public Tseaist06PK getId() {
		return this.id;
	}

	public void setId(Tseaist06PK id) {
		this.id = id;
	}

	public Long getErrorcnt() {
		return this.errorcnt;
	}

	public void setErrorcnt(Long errorcnt) {
		this.errorcnt = errorcnt;
	}

	public BigDecimal getErrorlen() {
		return this.errorlen;
	}

	public void setErrorlen(BigDecimal errorlen) {
		this.errorlen = errorlen;
	}

	public Long getSuccesscnt() {
		return this.successcnt;
	}

	public void setSuccesscnt(Long successcnt) {
		this.successcnt = successcnt;
	}

	public BigDecimal getSuccesslen() {
		return this.successlen;
	}

	public void setSuccesslen(BigDecimal successlen) {
		this.successlen = successlen;
	}

	public Long getTotalcnt() {
		return this.totalcnt;
	}

	public void setTotalcnt(Long totalcnt) {
		this.totalcnt = totalcnt;
	}

	public BigDecimal getTotallen() {
		return this.totallen;
	}

	public void setTotallen(BigDecimal totallen) {
		this.totallen = totallen;
	}

}