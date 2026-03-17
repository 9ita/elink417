package model;

import java.io.Serializable;
import jakarta.persistence.*;
import java.math.BigDecimal;


/**
 * The persistent class for the tseaisr05 database table.
 * 
 */
@Entity
@Table(name="tseaisr05")
@NamedQuery(name="Tseaisr05.findAll", query="SELECT t FROM Tseaisr05 t")
public class Tseaisr05 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaisr05PK id;

	@Column(precision=10, scale=6)
	private BigDecimal eaiprcssttmval;

	@Column(precision=10, scale=6)
	private BigDecimal eaipsvprcssttmval;

	@Column(precision=10, scale=6)
	private BigDecimal eaitotalprcssttmval;

	@Column(precision=10)
	private BigDecimal errznoitm;

	@Column(precision=10)
	private BigDecimal nomalnoitm;

	@Column(precision=10)
	private BigDecimal toutnoitm;

	@Column(precision=10)
	private BigDecimal wholprcssnoitm;

	public Tseaisr05() {
	}

	public Tseaisr05PK getId() {
		return this.id;
	}

	public void setId(Tseaisr05PK id) {
		this.id = id;
	}

	public BigDecimal getEaiprcssttmval() {
		return this.eaiprcssttmval;
	}

	public void setEaiprcssttmval(BigDecimal eaiprcssttmval) {
		this.eaiprcssttmval = eaiprcssttmval;
	}

	public BigDecimal getEaipsvprcssttmval() {
		return this.eaipsvprcssttmval;
	}

	public void setEaipsvprcssttmval(BigDecimal eaipsvprcssttmval) {
		this.eaipsvprcssttmval = eaipsvprcssttmval;
	}

	public BigDecimal getEaitotalprcssttmval() {
		return this.eaitotalprcssttmval;
	}

	public void setEaitotalprcssttmval(BigDecimal eaitotalprcssttmval) {
		this.eaitotalprcssttmval = eaitotalprcssttmval;
	}

	public BigDecimal getErrznoitm() {
		return this.errznoitm;
	}

	public void setErrznoitm(BigDecimal errznoitm) {
		this.errznoitm = errznoitm;
	}

	public BigDecimal getNomalnoitm() {
		return this.nomalnoitm;
	}

	public void setNomalnoitm(BigDecimal nomalnoitm) {
		this.nomalnoitm = nomalnoitm;
	}

	public BigDecimal getToutnoitm() {
		return this.toutnoitm;
	}

	public void setToutnoitm(BigDecimal toutnoitm) {
		this.toutnoitm = toutnoitm;
	}

	public BigDecimal getWholprcssnoitm() {
		return this.wholprcssnoitm;
	}

	public void setWholprcssnoitm(BigDecimal wholprcssnoitm) {
		this.wholprcssnoitm = wholprcssnoitm;
	}

}