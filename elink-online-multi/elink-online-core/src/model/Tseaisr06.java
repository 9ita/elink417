package model;

import java.io.Serializable;
import jakarta.persistence.*;
import java.math.BigDecimal;


/**
 * The persistent class for the tseaisr06 database table.
 * 
 */
@Entity
@Table(name="tseaisr06")
@NamedQuery(name="Tseaisr06.findAll", query="SELECT t FROM Tseaisr06 t")
public class Tseaisr06 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaisr06PK id;

	@Column(precision=10)
	private BigDecimal tpsnoitm;

	@Column(length=6)
	private String tpsoccurhms;

	@Column(precision=10)
	private BigDecimal wholprcssnoitm;

	public Tseaisr06() {
	}

	public Tseaisr06PK getId() {
		return this.id;
	}

	public void setId(Tseaisr06PK id) {
		this.id = id;
	}

	public BigDecimal getTpsnoitm() {
		return this.tpsnoitm;
	}

	public void setTpsnoitm(BigDecimal tpsnoitm) {
		this.tpsnoitm = tpsnoitm;
	}

	public String getTpsoccurhms() {
		return this.tpsoccurhms;
	}

	public void setTpsoccurhms(String tpsoccurhms) {
		this.tpsoccurhms = tpsoccurhms;
	}

	public BigDecimal getWholprcssnoitm() {
		return this.wholprcssnoitm;
	}

	public void setWholprcssnoitm(BigDecimal wholprcssnoitm) {
		this.wholprcssnoitm = wholprcssnoitm;
	}

}