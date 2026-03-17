package model;

import java.io.Serializable;
import jakarta.persistence.*;
import java.math.BigDecimal;


/**
 * The persistent class for the tseaist04 database table.
 * 
 */
@Entity
@Table(name="tseaist04")
@NamedQuery(name="Tseaist04.findAll", query="SELECT t FROM Tseaist04 t")
public class Tseaist04 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaist04PK id;

	@Column(precision=10)
	private BigDecimal s10mnerrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s10mnrspnsavgval;

	@Column(precision=10)
	private BigDecimal s10mntrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s11mnerrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s11mnrspnsavgval;

	@Column(precision=10)
	private BigDecimal s11mntrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s12mnerrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s12mnrspnsavgval;

	@Column(precision=10)
	private BigDecimal s12mntrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s1mnerrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s1mnrspnsavgval;

	@Column(precision=10)
	private BigDecimal s1mntrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s2mnerrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s2mnrspnsavgval;

	@Column(precision=10)
	private BigDecimal s2mntrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s3mnerrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s3mnrspnsavgval;

	@Column(precision=10)
	private BigDecimal s3mntrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s4mnerrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s4mnrspnsavgval;

	@Column(precision=10)
	private BigDecimal s4mntrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s5mnerrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s5mnrspnsavgval;

	@Column(precision=10)
	private BigDecimal s5mntrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s6mnerrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s6mnrspnsavgval;

	@Column(precision=10)
	private BigDecimal s6mntrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s7mnerrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s7mnrspnsavgval;

	@Column(precision=10)
	private BigDecimal s7mntrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s8mnerrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s8mnrspnsavgval;

	@Column(precision=10)
	private BigDecimal s8mntrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s9mnerrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s9mnrspnsavgval;

	@Column(precision=10)
	private BigDecimal s9mntrsmtnoitm;

	public Tseaist04() {
	}

	public Tseaist04PK getId() {
		return this.id;
	}

	public void setId(Tseaist04PK id) {
		this.id = id;
	}

	public BigDecimal getS10mnerrnoitm() {
		return this.s10mnerrnoitm;
	}

	public void setS10mnerrnoitm(BigDecimal s10mnerrnoitm) {
		this.s10mnerrnoitm = s10mnerrnoitm;
	}

	public BigDecimal getS10mnrspnsavgval() {
		return this.s10mnrspnsavgval;
	}

	public void setS10mnrspnsavgval(BigDecimal s10mnrspnsavgval) {
		this.s10mnrspnsavgval = s10mnrspnsavgval;
	}

	public BigDecimal getS10mntrsmtnoitm() {
		return this.s10mntrsmtnoitm;
	}

	public void setS10mntrsmtnoitm(BigDecimal s10mntrsmtnoitm) {
		this.s10mntrsmtnoitm = s10mntrsmtnoitm;
	}

	public BigDecimal getS11mnerrnoitm() {
		return this.s11mnerrnoitm;
	}

	public void setS11mnerrnoitm(BigDecimal s11mnerrnoitm) {
		this.s11mnerrnoitm = s11mnerrnoitm;
	}

	public BigDecimal getS11mnrspnsavgval() {
		return this.s11mnrspnsavgval;
	}

	public void setS11mnrspnsavgval(BigDecimal s11mnrspnsavgval) {
		this.s11mnrspnsavgval = s11mnrspnsavgval;
	}

	public BigDecimal getS11mntrsmtnoitm() {
		return this.s11mntrsmtnoitm;
	}

	public void setS11mntrsmtnoitm(BigDecimal s11mntrsmtnoitm) {
		this.s11mntrsmtnoitm = s11mntrsmtnoitm;
	}

	public BigDecimal getS12mnerrnoitm() {
		return this.s12mnerrnoitm;
	}

	public void setS12mnerrnoitm(BigDecimal s12mnerrnoitm) {
		this.s12mnerrnoitm = s12mnerrnoitm;
	}

	public BigDecimal getS12mnrspnsavgval() {
		return this.s12mnrspnsavgval;
	}

	public void setS12mnrspnsavgval(BigDecimal s12mnrspnsavgval) {
		this.s12mnrspnsavgval = s12mnrspnsavgval;
	}

	public BigDecimal getS12mntrsmtnoitm() {
		return this.s12mntrsmtnoitm;
	}

	public void setS12mntrsmtnoitm(BigDecimal s12mntrsmtnoitm) {
		this.s12mntrsmtnoitm = s12mntrsmtnoitm;
	}

	public BigDecimal getS1mnerrnoitm() {
		return this.s1mnerrnoitm;
	}

	public void setS1mnerrnoitm(BigDecimal s1mnerrnoitm) {
		this.s1mnerrnoitm = s1mnerrnoitm;
	}

	public BigDecimal getS1mnrspnsavgval() {
		return this.s1mnrspnsavgval;
	}

	public void setS1mnrspnsavgval(BigDecimal s1mnrspnsavgval) {
		this.s1mnrspnsavgval = s1mnrspnsavgval;
	}

	public BigDecimal getS1mntrsmtnoitm() {
		return this.s1mntrsmtnoitm;
	}

	public void setS1mntrsmtnoitm(BigDecimal s1mntrsmtnoitm) {
		this.s1mntrsmtnoitm = s1mntrsmtnoitm;
	}

	public BigDecimal getS2mnerrnoitm() {
		return this.s2mnerrnoitm;
	}

	public void setS2mnerrnoitm(BigDecimal s2mnerrnoitm) {
		this.s2mnerrnoitm = s2mnerrnoitm;
	}

	public BigDecimal getS2mnrspnsavgval() {
		return this.s2mnrspnsavgval;
	}

	public void setS2mnrspnsavgval(BigDecimal s2mnrspnsavgval) {
		this.s2mnrspnsavgval = s2mnrspnsavgval;
	}

	public BigDecimal getS2mntrsmtnoitm() {
		return this.s2mntrsmtnoitm;
	}

	public void setS2mntrsmtnoitm(BigDecimal s2mntrsmtnoitm) {
		this.s2mntrsmtnoitm = s2mntrsmtnoitm;
	}

	public BigDecimal getS3mnerrnoitm() {
		return this.s3mnerrnoitm;
	}

	public void setS3mnerrnoitm(BigDecimal s3mnerrnoitm) {
		this.s3mnerrnoitm = s3mnerrnoitm;
	}

	public BigDecimal getS3mnrspnsavgval() {
		return this.s3mnrspnsavgval;
	}

	public void setS3mnrspnsavgval(BigDecimal s3mnrspnsavgval) {
		this.s3mnrspnsavgval = s3mnrspnsavgval;
	}

	public BigDecimal getS3mntrsmtnoitm() {
		return this.s3mntrsmtnoitm;
	}

	public void setS3mntrsmtnoitm(BigDecimal s3mntrsmtnoitm) {
		this.s3mntrsmtnoitm = s3mntrsmtnoitm;
	}

	public BigDecimal getS4mnerrnoitm() {
		return this.s4mnerrnoitm;
	}

	public void setS4mnerrnoitm(BigDecimal s4mnerrnoitm) {
		this.s4mnerrnoitm = s4mnerrnoitm;
	}

	public BigDecimal getS4mnrspnsavgval() {
		return this.s4mnrspnsavgval;
	}

	public void setS4mnrspnsavgval(BigDecimal s4mnrspnsavgval) {
		this.s4mnrspnsavgval = s4mnrspnsavgval;
	}

	public BigDecimal getS4mntrsmtnoitm() {
		return this.s4mntrsmtnoitm;
	}

	public void setS4mntrsmtnoitm(BigDecimal s4mntrsmtnoitm) {
		this.s4mntrsmtnoitm = s4mntrsmtnoitm;
	}

	public BigDecimal getS5mnerrnoitm() {
		return this.s5mnerrnoitm;
	}

	public void setS5mnerrnoitm(BigDecimal s5mnerrnoitm) {
		this.s5mnerrnoitm = s5mnerrnoitm;
	}

	public BigDecimal getS5mnrspnsavgval() {
		return this.s5mnrspnsavgval;
	}

	public void setS5mnrspnsavgval(BigDecimal s5mnrspnsavgval) {
		this.s5mnrspnsavgval = s5mnrspnsavgval;
	}

	public BigDecimal getS5mntrsmtnoitm() {
		return this.s5mntrsmtnoitm;
	}

	public void setS5mntrsmtnoitm(BigDecimal s5mntrsmtnoitm) {
		this.s5mntrsmtnoitm = s5mntrsmtnoitm;
	}

	public BigDecimal getS6mnerrnoitm() {
		return this.s6mnerrnoitm;
	}

	public void setS6mnerrnoitm(BigDecimal s6mnerrnoitm) {
		this.s6mnerrnoitm = s6mnerrnoitm;
	}

	public BigDecimal getS6mnrspnsavgval() {
		return this.s6mnrspnsavgval;
	}

	public void setS6mnrspnsavgval(BigDecimal s6mnrspnsavgval) {
		this.s6mnrspnsavgval = s6mnrspnsavgval;
	}

	public BigDecimal getS6mntrsmtnoitm() {
		return this.s6mntrsmtnoitm;
	}

	public void setS6mntrsmtnoitm(BigDecimal s6mntrsmtnoitm) {
		this.s6mntrsmtnoitm = s6mntrsmtnoitm;
	}

	public BigDecimal getS7mnerrnoitm() {
		return this.s7mnerrnoitm;
	}

	public void setS7mnerrnoitm(BigDecimal s7mnerrnoitm) {
		this.s7mnerrnoitm = s7mnerrnoitm;
	}

	public BigDecimal getS7mnrspnsavgval() {
		return this.s7mnrspnsavgval;
	}

	public void setS7mnrspnsavgval(BigDecimal s7mnrspnsavgval) {
		this.s7mnrspnsavgval = s7mnrspnsavgval;
	}

	public BigDecimal getS7mntrsmtnoitm() {
		return this.s7mntrsmtnoitm;
	}

	public void setS7mntrsmtnoitm(BigDecimal s7mntrsmtnoitm) {
		this.s7mntrsmtnoitm = s7mntrsmtnoitm;
	}

	public BigDecimal getS8mnerrnoitm() {
		return this.s8mnerrnoitm;
	}

	public void setS8mnerrnoitm(BigDecimal s8mnerrnoitm) {
		this.s8mnerrnoitm = s8mnerrnoitm;
	}

	public BigDecimal getS8mnrspnsavgval() {
		return this.s8mnrspnsavgval;
	}

	public void setS8mnrspnsavgval(BigDecimal s8mnrspnsavgval) {
		this.s8mnrspnsavgval = s8mnrspnsavgval;
	}

	public BigDecimal getS8mntrsmtnoitm() {
		return this.s8mntrsmtnoitm;
	}

	public void setS8mntrsmtnoitm(BigDecimal s8mntrsmtnoitm) {
		this.s8mntrsmtnoitm = s8mntrsmtnoitm;
	}

	public BigDecimal getS9mnerrnoitm() {
		return this.s9mnerrnoitm;
	}

	public void setS9mnerrnoitm(BigDecimal s9mnerrnoitm) {
		this.s9mnerrnoitm = s9mnerrnoitm;
	}

	public BigDecimal getS9mnrspnsavgval() {
		return this.s9mnrspnsavgval;
	}

	public void setS9mnrspnsavgval(BigDecimal s9mnrspnsavgval) {
		this.s9mnrspnsavgval = s9mnrspnsavgval;
	}

	public BigDecimal getS9mntrsmtnoitm() {
		return this.s9mntrsmtnoitm;
	}

	public void setS9mntrsmtnoitm(BigDecimal s9mntrsmtnoitm) {
		this.s9mntrsmtnoitm = s9mntrsmtnoitm;
	}

}