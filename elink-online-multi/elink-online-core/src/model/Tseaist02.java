package model;

import java.io.Serializable;
import jakarta.persistence.*;
import java.math.BigDecimal;


/**
 * The persistent class for the tseaist02 database table.
 * 
 */
@Entity
@Table(name="tseaist02")
@NamedQuery(name="Tseaist02.findAll", query="SELECT t FROM Tseaist02 t")
public class Tseaist02 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaist02PK id;

	@Column(precision=10)
	private BigDecimal s0hherrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s0hhrspnsavgval;

	@Column(precision=10, scale=3)
	private BigDecimal s0hhrspnsmaxval;

	@Column(precision=10)
	private BigDecimal s0hhtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s10hherrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s10hhrspnsavgval;

	@Column(precision=10, scale=3)
	private BigDecimal s10hhrspnsmaxval;

	@Column(precision=10)
	private BigDecimal s10hhtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s11hherrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s11hhrspnsavgval;

	@Column(precision=10, scale=3)
	private BigDecimal s11hhrspnsmaxval;

	@Column(precision=10)
	private BigDecimal s11hhtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s12hherrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s12hhrspnsavgval;

	@Column(precision=10, scale=3)
	private BigDecimal s12hhrspnsmaxval;

	@Column(precision=10)
	private BigDecimal s12hhtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s13hherrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s13hhrspnsavgval;

	@Column(precision=10, scale=3)
	private BigDecimal s13hhrspnsmaxval;

	@Column(precision=10)
	private BigDecimal s13hhtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s14hherrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s14hhrspnsavgval;

	@Column(precision=10, scale=3)
	private BigDecimal s14hhrspnsmaxval;

	@Column(precision=10)
	private BigDecimal s14hhtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s15hherrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s15hhrspnsavgval;

	@Column(precision=10, scale=3)
	private BigDecimal s15hhrspnsmaxval;

	@Column(precision=10)
	private BigDecimal s15hhtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s16hherrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s16hhrspnsavgval;

	@Column(precision=10, scale=3)
	private BigDecimal s16hhrspnsmaxval;

	@Column(precision=10)
	private BigDecimal s16hhtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s17hherrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s17hhrspnsavgval;

	@Column(precision=10, scale=3)
	private BigDecimal s17hhrspnsmaxval;

	@Column(precision=10)
	private BigDecimal s17hhtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s18hherrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s18hhrspnsavgval;

	@Column(precision=10, scale=3)
	private BigDecimal s18hhrspnsmaxval;

	@Column(precision=10)
	private BigDecimal s18hhtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s19hherrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s19hhrspnsavgval;

	@Column(precision=10, scale=3)
	private BigDecimal s19hhrspnsmaxval;

	@Column(precision=10)
	private BigDecimal s19hhtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s1hherrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s1hhrspnsavgval;

	@Column(precision=10, scale=3)
	private BigDecimal s1hhrspnsmaxval;

	@Column(precision=10)
	private BigDecimal s1hhtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s20hherrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s20hhrspnsavgval;

	@Column(precision=10, scale=3)
	private BigDecimal s20hhrspnsmaxval;

	@Column(precision=10)
	private BigDecimal s20hhtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s21hherrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s21hhrspnsavgval;

	@Column(precision=10, scale=3)
	private BigDecimal s21hhrspnsmaxval;

	@Column(precision=10)
	private BigDecimal s21hhtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s22hherrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s22hhrspnsavgval;

	@Column(precision=10, scale=3)
	private BigDecimal s22hhrspnsmaxval;

	@Column(precision=10)
	private BigDecimal s22hhtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s23hherrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s23hhrspnsavgval;

	@Column(precision=10, scale=3)
	private BigDecimal s23hhrspnsmaxval;

	@Column(precision=10)
	private BigDecimal s23hhtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s2hherrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s2hhrspnsavgval;

	@Column(precision=10, scale=3)
	private BigDecimal s2hhrspnsmaxval;

	@Column(precision=10)
	private BigDecimal s2hhtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s3hherrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s3hhrspnsavgval;

	@Column(precision=10, scale=3)
	private BigDecimal s3hhrspnsmaxval;

	@Column(precision=10)
	private BigDecimal s3hhtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s4hherrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s4hhrspnsavgval;

	@Column(precision=10, scale=3)
	private BigDecimal s4hhrspnsmaxval;

	@Column(precision=10)
	private BigDecimal s4hhtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s5hherrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s5hhrspnsavgval;

	@Column(precision=10, scale=3)
	private BigDecimal s5hhrspnsmaxval;

	@Column(precision=10)
	private BigDecimal s5hhtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s6hherrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s6hhrspnsavgval;

	@Column(precision=10, scale=3)
	private BigDecimal s6hhrspnsmaxval;

	@Column(precision=10)
	private BigDecimal s6hhtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s7hherrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s7hhrspnsavgval;

	@Column(precision=10, scale=3)
	private BigDecimal s7hhrspnsmaxval;

	@Column(precision=10)
	private BigDecimal s7hhtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s8hherrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s8hhrspnsavgval;

	@Column(precision=10, scale=3)
	private BigDecimal s8hhrspnsmaxval;

	@Column(precision=10)
	private BigDecimal s8hhtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s9hherrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s9hhrspnsavgval;

	@Column(precision=10, scale=3)
	private BigDecimal s9hhrspnsmaxval;

	@Column(precision=10)
	private BigDecimal s9hhtrsmtnoitm;

	public Tseaist02() {
	}

	public Tseaist02PK getId() {
		return this.id;
	}

	public void setId(Tseaist02PK id) {
		this.id = id;
	}

	public BigDecimal getS0hherrnoitm() {
		return this.s0hherrnoitm;
	}

	public void setS0hherrnoitm(BigDecimal s0hherrnoitm) {
		this.s0hherrnoitm = s0hherrnoitm;
	}

	public BigDecimal getS0hhrspnsavgval() {
		return this.s0hhrspnsavgval;
	}

	public void setS0hhrspnsavgval(BigDecimal s0hhrspnsavgval) {
		this.s0hhrspnsavgval = s0hhrspnsavgval;
	}

	public BigDecimal getS0hhrspnsmaxval() {
		return this.s0hhrspnsmaxval;
	}

	public void setS0hhrspnsmaxval(BigDecimal s0hhrspnsmaxval) {
		this.s0hhrspnsmaxval = s0hhrspnsmaxval;
	}

	public BigDecimal getS0hhtrsmtnoitm() {
		return this.s0hhtrsmtnoitm;
	}

	public void setS0hhtrsmtnoitm(BigDecimal s0hhtrsmtnoitm) {
		this.s0hhtrsmtnoitm = s0hhtrsmtnoitm;
	}

	public BigDecimal getS10hherrnoitm() {
		return this.s10hherrnoitm;
	}

	public void setS10hherrnoitm(BigDecimal s10hherrnoitm) {
		this.s10hherrnoitm = s10hherrnoitm;
	}

	public BigDecimal getS10hhrspnsavgval() {
		return this.s10hhrspnsavgval;
	}

	public void setS10hhrspnsavgval(BigDecimal s10hhrspnsavgval) {
		this.s10hhrspnsavgval = s10hhrspnsavgval;
	}

	public BigDecimal getS10hhrspnsmaxval() {
		return this.s10hhrspnsmaxval;
	}

	public void setS10hhrspnsmaxval(BigDecimal s10hhrspnsmaxval) {
		this.s10hhrspnsmaxval = s10hhrspnsmaxval;
	}

	public BigDecimal getS10hhtrsmtnoitm() {
		return this.s10hhtrsmtnoitm;
	}

	public void setS10hhtrsmtnoitm(BigDecimal s10hhtrsmtnoitm) {
		this.s10hhtrsmtnoitm = s10hhtrsmtnoitm;
	}

	public BigDecimal getS11hherrnoitm() {
		return this.s11hherrnoitm;
	}

	public void setS11hherrnoitm(BigDecimal s11hherrnoitm) {
		this.s11hherrnoitm = s11hherrnoitm;
	}

	public BigDecimal getS11hhrspnsavgval() {
		return this.s11hhrspnsavgval;
	}

	public void setS11hhrspnsavgval(BigDecimal s11hhrspnsavgval) {
		this.s11hhrspnsavgval = s11hhrspnsavgval;
	}

	public BigDecimal getS11hhrspnsmaxval() {
		return this.s11hhrspnsmaxval;
	}

	public void setS11hhrspnsmaxval(BigDecimal s11hhrspnsmaxval) {
		this.s11hhrspnsmaxval = s11hhrspnsmaxval;
	}

	public BigDecimal getS11hhtrsmtnoitm() {
		return this.s11hhtrsmtnoitm;
	}

	public void setS11hhtrsmtnoitm(BigDecimal s11hhtrsmtnoitm) {
		this.s11hhtrsmtnoitm = s11hhtrsmtnoitm;
	}

	public BigDecimal getS12hherrnoitm() {
		return this.s12hherrnoitm;
	}

	public void setS12hherrnoitm(BigDecimal s12hherrnoitm) {
		this.s12hherrnoitm = s12hherrnoitm;
	}

	public BigDecimal getS12hhrspnsavgval() {
		return this.s12hhrspnsavgval;
	}

	public void setS12hhrspnsavgval(BigDecimal s12hhrspnsavgval) {
		this.s12hhrspnsavgval = s12hhrspnsavgval;
	}

	public BigDecimal getS12hhrspnsmaxval() {
		return this.s12hhrspnsmaxval;
	}

	public void setS12hhrspnsmaxval(BigDecimal s12hhrspnsmaxval) {
		this.s12hhrspnsmaxval = s12hhrspnsmaxval;
	}

	public BigDecimal getS12hhtrsmtnoitm() {
		return this.s12hhtrsmtnoitm;
	}

	public void setS12hhtrsmtnoitm(BigDecimal s12hhtrsmtnoitm) {
		this.s12hhtrsmtnoitm = s12hhtrsmtnoitm;
	}

	public BigDecimal getS13hherrnoitm() {
		return this.s13hherrnoitm;
	}

	public void setS13hherrnoitm(BigDecimal s13hherrnoitm) {
		this.s13hherrnoitm = s13hherrnoitm;
	}

	public BigDecimal getS13hhrspnsavgval() {
		return this.s13hhrspnsavgval;
	}

	public void setS13hhrspnsavgval(BigDecimal s13hhrspnsavgval) {
		this.s13hhrspnsavgval = s13hhrspnsavgval;
	}

	public BigDecimal getS13hhrspnsmaxval() {
		return this.s13hhrspnsmaxval;
	}

	public void setS13hhrspnsmaxval(BigDecimal s13hhrspnsmaxval) {
		this.s13hhrspnsmaxval = s13hhrspnsmaxval;
	}

	public BigDecimal getS13hhtrsmtnoitm() {
		return this.s13hhtrsmtnoitm;
	}

	public void setS13hhtrsmtnoitm(BigDecimal s13hhtrsmtnoitm) {
		this.s13hhtrsmtnoitm = s13hhtrsmtnoitm;
	}

	public BigDecimal getS14hherrnoitm() {
		return this.s14hherrnoitm;
	}

	public void setS14hherrnoitm(BigDecimal s14hherrnoitm) {
		this.s14hherrnoitm = s14hherrnoitm;
	}

	public BigDecimal getS14hhrspnsavgval() {
		return this.s14hhrspnsavgval;
	}

	public void setS14hhrspnsavgval(BigDecimal s14hhrspnsavgval) {
		this.s14hhrspnsavgval = s14hhrspnsavgval;
	}

	public BigDecimal getS14hhrspnsmaxval() {
		return this.s14hhrspnsmaxval;
	}

	public void setS14hhrspnsmaxval(BigDecimal s14hhrspnsmaxval) {
		this.s14hhrspnsmaxval = s14hhrspnsmaxval;
	}

	public BigDecimal getS14hhtrsmtnoitm() {
		return this.s14hhtrsmtnoitm;
	}

	public void setS14hhtrsmtnoitm(BigDecimal s14hhtrsmtnoitm) {
		this.s14hhtrsmtnoitm = s14hhtrsmtnoitm;
	}

	public BigDecimal getS15hherrnoitm() {
		return this.s15hherrnoitm;
	}

	public void setS15hherrnoitm(BigDecimal s15hherrnoitm) {
		this.s15hherrnoitm = s15hherrnoitm;
	}

	public BigDecimal getS15hhrspnsavgval() {
		return this.s15hhrspnsavgval;
	}

	public void setS15hhrspnsavgval(BigDecimal s15hhrspnsavgval) {
		this.s15hhrspnsavgval = s15hhrspnsavgval;
	}

	public BigDecimal getS15hhrspnsmaxval() {
		return this.s15hhrspnsmaxval;
	}

	public void setS15hhrspnsmaxval(BigDecimal s15hhrspnsmaxval) {
		this.s15hhrspnsmaxval = s15hhrspnsmaxval;
	}

	public BigDecimal getS15hhtrsmtnoitm() {
		return this.s15hhtrsmtnoitm;
	}

	public void setS15hhtrsmtnoitm(BigDecimal s15hhtrsmtnoitm) {
		this.s15hhtrsmtnoitm = s15hhtrsmtnoitm;
	}

	public BigDecimal getS16hherrnoitm() {
		return this.s16hherrnoitm;
	}

	public void setS16hherrnoitm(BigDecimal s16hherrnoitm) {
		this.s16hherrnoitm = s16hherrnoitm;
	}

	public BigDecimal getS16hhrspnsavgval() {
		return this.s16hhrspnsavgval;
	}

	public void setS16hhrspnsavgval(BigDecimal s16hhrspnsavgval) {
		this.s16hhrspnsavgval = s16hhrspnsavgval;
	}

	public BigDecimal getS16hhrspnsmaxval() {
		return this.s16hhrspnsmaxval;
	}

	public void setS16hhrspnsmaxval(BigDecimal s16hhrspnsmaxval) {
		this.s16hhrspnsmaxval = s16hhrspnsmaxval;
	}

	public BigDecimal getS16hhtrsmtnoitm() {
		return this.s16hhtrsmtnoitm;
	}

	public void setS16hhtrsmtnoitm(BigDecimal s16hhtrsmtnoitm) {
		this.s16hhtrsmtnoitm = s16hhtrsmtnoitm;
	}

	public BigDecimal getS17hherrnoitm() {
		return this.s17hherrnoitm;
	}

	public void setS17hherrnoitm(BigDecimal s17hherrnoitm) {
		this.s17hherrnoitm = s17hherrnoitm;
	}

	public BigDecimal getS17hhrspnsavgval() {
		return this.s17hhrspnsavgval;
	}

	public void setS17hhrspnsavgval(BigDecimal s17hhrspnsavgval) {
		this.s17hhrspnsavgval = s17hhrspnsavgval;
	}

	public BigDecimal getS17hhrspnsmaxval() {
		return this.s17hhrspnsmaxval;
	}

	public void setS17hhrspnsmaxval(BigDecimal s17hhrspnsmaxval) {
		this.s17hhrspnsmaxval = s17hhrspnsmaxval;
	}

	public BigDecimal getS17hhtrsmtnoitm() {
		return this.s17hhtrsmtnoitm;
	}

	public void setS17hhtrsmtnoitm(BigDecimal s17hhtrsmtnoitm) {
		this.s17hhtrsmtnoitm = s17hhtrsmtnoitm;
	}

	public BigDecimal getS18hherrnoitm() {
		return this.s18hherrnoitm;
	}

	public void setS18hherrnoitm(BigDecimal s18hherrnoitm) {
		this.s18hherrnoitm = s18hherrnoitm;
	}

	public BigDecimal getS18hhrspnsavgval() {
		return this.s18hhrspnsavgval;
	}

	public void setS18hhrspnsavgval(BigDecimal s18hhrspnsavgval) {
		this.s18hhrspnsavgval = s18hhrspnsavgval;
	}

	public BigDecimal getS18hhrspnsmaxval() {
		return this.s18hhrspnsmaxval;
	}

	public void setS18hhrspnsmaxval(BigDecimal s18hhrspnsmaxval) {
		this.s18hhrspnsmaxval = s18hhrspnsmaxval;
	}

	public BigDecimal getS18hhtrsmtnoitm() {
		return this.s18hhtrsmtnoitm;
	}

	public void setS18hhtrsmtnoitm(BigDecimal s18hhtrsmtnoitm) {
		this.s18hhtrsmtnoitm = s18hhtrsmtnoitm;
	}

	public BigDecimal getS19hherrnoitm() {
		return this.s19hherrnoitm;
	}

	public void setS19hherrnoitm(BigDecimal s19hherrnoitm) {
		this.s19hherrnoitm = s19hherrnoitm;
	}

	public BigDecimal getS19hhrspnsavgval() {
		return this.s19hhrspnsavgval;
	}

	public void setS19hhrspnsavgval(BigDecimal s19hhrspnsavgval) {
		this.s19hhrspnsavgval = s19hhrspnsavgval;
	}

	public BigDecimal getS19hhrspnsmaxval() {
		return this.s19hhrspnsmaxval;
	}

	public void setS19hhrspnsmaxval(BigDecimal s19hhrspnsmaxval) {
		this.s19hhrspnsmaxval = s19hhrspnsmaxval;
	}

	public BigDecimal getS19hhtrsmtnoitm() {
		return this.s19hhtrsmtnoitm;
	}

	public void setS19hhtrsmtnoitm(BigDecimal s19hhtrsmtnoitm) {
		this.s19hhtrsmtnoitm = s19hhtrsmtnoitm;
	}

	public BigDecimal getS1hherrnoitm() {
		return this.s1hherrnoitm;
	}

	public void setS1hherrnoitm(BigDecimal s1hherrnoitm) {
		this.s1hherrnoitm = s1hherrnoitm;
	}

	public BigDecimal getS1hhrspnsavgval() {
		return this.s1hhrspnsavgval;
	}

	public void setS1hhrspnsavgval(BigDecimal s1hhrspnsavgval) {
		this.s1hhrspnsavgval = s1hhrspnsavgval;
	}

	public BigDecimal getS1hhrspnsmaxval() {
		return this.s1hhrspnsmaxval;
	}

	public void setS1hhrspnsmaxval(BigDecimal s1hhrspnsmaxval) {
		this.s1hhrspnsmaxval = s1hhrspnsmaxval;
	}

	public BigDecimal getS1hhtrsmtnoitm() {
		return this.s1hhtrsmtnoitm;
	}

	public void setS1hhtrsmtnoitm(BigDecimal s1hhtrsmtnoitm) {
		this.s1hhtrsmtnoitm = s1hhtrsmtnoitm;
	}

	public BigDecimal getS20hherrnoitm() {
		return this.s20hherrnoitm;
	}

	public void setS20hherrnoitm(BigDecimal s20hherrnoitm) {
		this.s20hherrnoitm = s20hherrnoitm;
	}

	public BigDecimal getS20hhrspnsavgval() {
		return this.s20hhrspnsavgval;
	}

	public void setS20hhrspnsavgval(BigDecimal s20hhrspnsavgval) {
		this.s20hhrspnsavgval = s20hhrspnsavgval;
	}

	public BigDecimal getS20hhrspnsmaxval() {
		return this.s20hhrspnsmaxval;
	}

	public void setS20hhrspnsmaxval(BigDecimal s20hhrspnsmaxval) {
		this.s20hhrspnsmaxval = s20hhrspnsmaxval;
	}

	public BigDecimal getS20hhtrsmtnoitm() {
		return this.s20hhtrsmtnoitm;
	}

	public void setS20hhtrsmtnoitm(BigDecimal s20hhtrsmtnoitm) {
		this.s20hhtrsmtnoitm = s20hhtrsmtnoitm;
	}

	public BigDecimal getS21hherrnoitm() {
		return this.s21hherrnoitm;
	}

	public void setS21hherrnoitm(BigDecimal s21hherrnoitm) {
		this.s21hherrnoitm = s21hherrnoitm;
	}

	public BigDecimal getS21hhrspnsavgval() {
		return this.s21hhrspnsavgval;
	}

	public void setS21hhrspnsavgval(BigDecimal s21hhrspnsavgval) {
		this.s21hhrspnsavgval = s21hhrspnsavgval;
	}

	public BigDecimal getS21hhrspnsmaxval() {
		return this.s21hhrspnsmaxval;
	}

	public void setS21hhrspnsmaxval(BigDecimal s21hhrspnsmaxval) {
		this.s21hhrspnsmaxval = s21hhrspnsmaxval;
	}

	public BigDecimal getS21hhtrsmtnoitm() {
		return this.s21hhtrsmtnoitm;
	}

	public void setS21hhtrsmtnoitm(BigDecimal s21hhtrsmtnoitm) {
		this.s21hhtrsmtnoitm = s21hhtrsmtnoitm;
	}

	public BigDecimal getS22hherrnoitm() {
		return this.s22hherrnoitm;
	}

	public void setS22hherrnoitm(BigDecimal s22hherrnoitm) {
		this.s22hherrnoitm = s22hherrnoitm;
	}

	public BigDecimal getS22hhrspnsavgval() {
		return this.s22hhrspnsavgval;
	}

	public void setS22hhrspnsavgval(BigDecimal s22hhrspnsavgval) {
		this.s22hhrspnsavgval = s22hhrspnsavgval;
	}

	public BigDecimal getS22hhrspnsmaxval() {
		return this.s22hhrspnsmaxval;
	}

	public void setS22hhrspnsmaxval(BigDecimal s22hhrspnsmaxval) {
		this.s22hhrspnsmaxval = s22hhrspnsmaxval;
	}

	public BigDecimal getS22hhtrsmtnoitm() {
		return this.s22hhtrsmtnoitm;
	}

	public void setS22hhtrsmtnoitm(BigDecimal s22hhtrsmtnoitm) {
		this.s22hhtrsmtnoitm = s22hhtrsmtnoitm;
	}

	public BigDecimal getS23hherrnoitm() {
		return this.s23hherrnoitm;
	}

	public void setS23hherrnoitm(BigDecimal s23hherrnoitm) {
		this.s23hherrnoitm = s23hherrnoitm;
	}

	public BigDecimal getS23hhrspnsavgval() {
		return this.s23hhrspnsavgval;
	}

	public void setS23hhrspnsavgval(BigDecimal s23hhrspnsavgval) {
		this.s23hhrspnsavgval = s23hhrspnsavgval;
	}

	public BigDecimal getS23hhrspnsmaxval() {
		return this.s23hhrspnsmaxval;
	}

	public void setS23hhrspnsmaxval(BigDecimal s23hhrspnsmaxval) {
		this.s23hhrspnsmaxval = s23hhrspnsmaxval;
	}

	public BigDecimal getS23hhtrsmtnoitm() {
		return this.s23hhtrsmtnoitm;
	}

	public void setS23hhtrsmtnoitm(BigDecimal s23hhtrsmtnoitm) {
		this.s23hhtrsmtnoitm = s23hhtrsmtnoitm;
	}

	public BigDecimal getS2hherrnoitm() {
		return this.s2hherrnoitm;
	}

	public void setS2hherrnoitm(BigDecimal s2hherrnoitm) {
		this.s2hherrnoitm = s2hherrnoitm;
	}

	public BigDecimal getS2hhrspnsavgval() {
		return this.s2hhrspnsavgval;
	}

	public void setS2hhrspnsavgval(BigDecimal s2hhrspnsavgval) {
		this.s2hhrspnsavgval = s2hhrspnsavgval;
	}

	public BigDecimal getS2hhrspnsmaxval() {
		return this.s2hhrspnsmaxval;
	}

	public void setS2hhrspnsmaxval(BigDecimal s2hhrspnsmaxval) {
		this.s2hhrspnsmaxval = s2hhrspnsmaxval;
	}

	public BigDecimal getS2hhtrsmtnoitm() {
		return this.s2hhtrsmtnoitm;
	}

	public void setS2hhtrsmtnoitm(BigDecimal s2hhtrsmtnoitm) {
		this.s2hhtrsmtnoitm = s2hhtrsmtnoitm;
	}

	public BigDecimal getS3hherrnoitm() {
		return this.s3hherrnoitm;
	}

	public void setS3hherrnoitm(BigDecimal s3hherrnoitm) {
		this.s3hherrnoitm = s3hherrnoitm;
	}

	public BigDecimal getS3hhrspnsavgval() {
		return this.s3hhrspnsavgval;
	}

	public void setS3hhrspnsavgval(BigDecimal s3hhrspnsavgval) {
		this.s3hhrspnsavgval = s3hhrspnsavgval;
	}

	public BigDecimal getS3hhrspnsmaxval() {
		return this.s3hhrspnsmaxval;
	}

	public void setS3hhrspnsmaxval(BigDecimal s3hhrspnsmaxval) {
		this.s3hhrspnsmaxval = s3hhrspnsmaxval;
	}

	public BigDecimal getS3hhtrsmtnoitm() {
		return this.s3hhtrsmtnoitm;
	}

	public void setS3hhtrsmtnoitm(BigDecimal s3hhtrsmtnoitm) {
		this.s3hhtrsmtnoitm = s3hhtrsmtnoitm;
	}

	public BigDecimal getS4hherrnoitm() {
		return this.s4hherrnoitm;
	}

	public void setS4hherrnoitm(BigDecimal s4hherrnoitm) {
		this.s4hherrnoitm = s4hherrnoitm;
	}

	public BigDecimal getS4hhrspnsavgval() {
		return this.s4hhrspnsavgval;
	}

	public void setS4hhrspnsavgval(BigDecimal s4hhrspnsavgval) {
		this.s4hhrspnsavgval = s4hhrspnsavgval;
	}

	public BigDecimal getS4hhrspnsmaxval() {
		return this.s4hhrspnsmaxval;
	}

	public void setS4hhrspnsmaxval(BigDecimal s4hhrspnsmaxval) {
		this.s4hhrspnsmaxval = s4hhrspnsmaxval;
	}

	public BigDecimal getS4hhtrsmtnoitm() {
		return this.s4hhtrsmtnoitm;
	}

	public void setS4hhtrsmtnoitm(BigDecimal s4hhtrsmtnoitm) {
		this.s4hhtrsmtnoitm = s4hhtrsmtnoitm;
	}

	public BigDecimal getS5hherrnoitm() {
		return this.s5hherrnoitm;
	}

	public void setS5hherrnoitm(BigDecimal s5hherrnoitm) {
		this.s5hherrnoitm = s5hherrnoitm;
	}

	public BigDecimal getS5hhrspnsavgval() {
		return this.s5hhrspnsavgval;
	}

	public void setS5hhrspnsavgval(BigDecimal s5hhrspnsavgval) {
		this.s5hhrspnsavgval = s5hhrspnsavgval;
	}

	public BigDecimal getS5hhrspnsmaxval() {
		return this.s5hhrspnsmaxval;
	}

	public void setS5hhrspnsmaxval(BigDecimal s5hhrspnsmaxval) {
		this.s5hhrspnsmaxval = s5hhrspnsmaxval;
	}

	public BigDecimal getS5hhtrsmtnoitm() {
		return this.s5hhtrsmtnoitm;
	}

	public void setS5hhtrsmtnoitm(BigDecimal s5hhtrsmtnoitm) {
		this.s5hhtrsmtnoitm = s5hhtrsmtnoitm;
	}

	public BigDecimal getS6hherrnoitm() {
		return this.s6hherrnoitm;
	}

	public void setS6hherrnoitm(BigDecimal s6hherrnoitm) {
		this.s6hherrnoitm = s6hherrnoitm;
	}

	public BigDecimal getS6hhrspnsavgval() {
		return this.s6hhrspnsavgval;
	}

	public void setS6hhrspnsavgval(BigDecimal s6hhrspnsavgval) {
		this.s6hhrspnsavgval = s6hhrspnsavgval;
	}

	public BigDecimal getS6hhrspnsmaxval() {
		return this.s6hhrspnsmaxval;
	}

	public void setS6hhrspnsmaxval(BigDecimal s6hhrspnsmaxval) {
		this.s6hhrspnsmaxval = s6hhrspnsmaxval;
	}

	public BigDecimal getS6hhtrsmtnoitm() {
		return this.s6hhtrsmtnoitm;
	}

	public void setS6hhtrsmtnoitm(BigDecimal s6hhtrsmtnoitm) {
		this.s6hhtrsmtnoitm = s6hhtrsmtnoitm;
	}

	public BigDecimal getS7hherrnoitm() {
		return this.s7hherrnoitm;
	}

	public void setS7hherrnoitm(BigDecimal s7hherrnoitm) {
		this.s7hherrnoitm = s7hherrnoitm;
	}

	public BigDecimal getS7hhrspnsavgval() {
		return this.s7hhrspnsavgval;
	}

	public void setS7hhrspnsavgval(BigDecimal s7hhrspnsavgval) {
		this.s7hhrspnsavgval = s7hhrspnsavgval;
	}

	public BigDecimal getS7hhrspnsmaxval() {
		return this.s7hhrspnsmaxval;
	}

	public void setS7hhrspnsmaxval(BigDecimal s7hhrspnsmaxval) {
		this.s7hhrspnsmaxval = s7hhrspnsmaxval;
	}

	public BigDecimal getS7hhtrsmtnoitm() {
		return this.s7hhtrsmtnoitm;
	}

	public void setS7hhtrsmtnoitm(BigDecimal s7hhtrsmtnoitm) {
		this.s7hhtrsmtnoitm = s7hhtrsmtnoitm;
	}

	public BigDecimal getS8hherrnoitm() {
		return this.s8hherrnoitm;
	}

	public void setS8hherrnoitm(BigDecimal s8hherrnoitm) {
		this.s8hherrnoitm = s8hherrnoitm;
	}

	public BigDecimal getS8hhrspnsavgval() {
		return this.s8hhrspnsavgval;
	}

	public void setS8hhrspnsavgval(BigDecimal s8hhrspnsavgval) {
		this.s8hhrspnsavgval = s8hhrspnsavgval;
	}

	public BigDecimal getS8hhrspnsmaxval() {
		return this.s8hhrspnsmaxval;
	}

	public void setS8hhrspnsmaxval(BigDecimal s8hhrspnsmaxval) {
		this.s8hhrspnsmaxval = s8hhrspnsmaxval;
	}

	public BigDecimal getS8hhtrsmtnoitm() {
		return this.s8hhtrsmtnoitm;
	}

	public void setS8hhtrsmtnoitm(BigDecimal s8hhtrsmtnoitm) {
		this.s8hhtrsmtnoitm = s8hhtrsmtnoitm;
	}

	public BigDecimal getS9hherrnoitm() {
		return this.s9hherrnoitm;
	}

	public void setS9hherrnoitm(BigDecimal s9hherrnoitm) {
		this.s9hherrnoitm = s9hherrnoitm;
	}

	public BigDecimal getS9hhrspnsavgval() {
		return this.s9hhrspnsavgval;
	}

	public void setS9hhrspnsavgval(BigDecimal s9hhrspnsavgval) {
		this.s9hhrspnsavgval = s9hhrspnsavgval;
	}

	public BigDecimal getS9hhrspnsmaxval() {
		return this.s9hhrspnsmaxval;
	}

	public void setS9hhrspnsmaxval(BigDecimal s9hhrspnsmaxval) {
		this.s9hhrspnsmaxval = s9hhrspnsmaxval;
	}

	public BigDecimal getS9hhtrsmtnoitm() {
		return this.s9hhtrsmtnoitm;
	}

	public void setS9hhtrsmtnoitm(BigDecimal s9hhtrsmtnoitm) {
		this.s9hhtrsmtnoitm = s9hhtrsmtnoitm;
	}

}