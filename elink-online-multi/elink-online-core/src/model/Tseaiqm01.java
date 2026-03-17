package model;

import java.io.Serializable;
import jakarta.persistence.*;
import java.math.BigDecimal;


/**
 * The persistent class for the tseaiqm01 database table.
 * 
 */
@Entity
@Table(name="tseaiqm01")
@NamedQuery(name="Tseaiqm01.findAll", query="SELECT t FROM Tseaiqm01 t")
public class Tseaiqm01 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaiqm01PK id;

	@Column(length=4)
	private String eaibzwkdstcd;

	@Column(length=200)
	private String eaiquebzwkctnt;

	@Column(length=400)
	private String eaiquebzwkdtalsctnt;

	@Column(precision=10)
	private BigDecimal eaiquecrtcnmvlval;

	@Column(length=1)
	private String queusagdstcd;

	@Column(length=1)
	private String queuseyn;

	public Tseaiqm01() {
	}

	public Tseaiqm01PK getId() {
		return this.id;
	}

	public void setId(Tseaiqm01PK id) {
		this.id = id;
	}

	public String getEaibzwkdstcd() {
		return this.eaibzwkdstcd;
	}

	public void setEaibzwkdstcd(String eaibzwkdstcd) {
		this.eaibzwkdstcd = eaibzwkdstcd;
	}

	public String getEaiquebzwkctnt() {
		return this.eaiquebzwkctnt;
	}

	public void setEaiquebzwkctnt(String eaiquebzwkctnt) {
		this.eaiquebzwkctnt = eaiquebzwkctnt;
	}

	public String getEaiquebzwkdtalsctnt() {
		return this.eaiquebzwkdtalsctnt;
	}

	public void setEaiquebzwkdtalsctnt(String eaiquebzwkdtalsctnt) {
		this.eaiquebzwkdtalsctnt = eaiquebzwkdtalsctnt;
	}

	public BigDecimal getEaiquecrtcnmvlval() {
		return this.eaiquecrtcnmvlval;
	}

	public void setEaiquecrtcnmvlval(BigDecimal eaiquecrtcnmvlval) {
		this.eaiquecrtcnmvlval = eaiquecrtcnmvlval;
	}

	public String getQueusagdstcd() {
		return this.queusagdstcd;
	}

	public void setQueusagdstcd(String queusagdstcd) {
		this.queusagdstcd = queusagdstcd;
	}

	public String getQueuseyn() {
		return this.queuseyn;
	}

	public void setQueuseyn(String queuseyn) {
		this.queuseyn = queuseyn;
	}

}