package model;

import java.io.Serializable;
import jakarta.persistence.*;
import java.math.BigDecimal;


/**
 * The persistent class for the tseaist03 database table.
 * 
 */
@Entity
@Table(name="tseaist03")
@NamedQuery(name="Tseaist03.findAll", query="SELECT t FROM Tseaist03 t")
public class Tseaist03 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaist03PK id;

	@Column(precision=10)
	private BigDecimal s10dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s10ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s10ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s11dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s11ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s11ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s12dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s12ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s12ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s13dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s13ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s13ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s14dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s14ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s14ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s15dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s15ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s15ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s16dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s16ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s16ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s17dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s17ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s17ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s18dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s18ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s18ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s19dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s19ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s19ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s1dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s1ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s1ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s20dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s20ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s20ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s21dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s21ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s21ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s22dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s22ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s22ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s23dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s23ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s23ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s24dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s24ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s24ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s25dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s25ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s25ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s26dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s26ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s26ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s27dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s27ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s27ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s28dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s28ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s28ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s29dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s29ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s29ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s2dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s2ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s2ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s30dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s30ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s30ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s31dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s31ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s31ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s3dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s3ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s3ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s4dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s4ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s4ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s5dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s5ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s5ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s6dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s6ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s6ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s7dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s7ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s7ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s8dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s8ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s8ddtrsmtnoitm;

	@Column(precision=10)
	private BigDecimal s9dderrnoitm;

	@Column(precision=10, scale=3)
	private BigDecimal s9ddrspnsavgval;

	@Column(precision=10)
	private BigDecimal s9ddtrsmtnoitm;

	public Tseaist03() {
	}

	public Tseaist03PK getId() {
		return this.id;
	}

	public void setId(Tseaist03PK id) {
		this.id = id;
	}

	public BigDecimal getS10dderrnoitm() {
		return this.s10dderrnoitm;
	}

	public void setS10dderrnoitm(BigDecimal s10dderrnoitm) {
		this.s10dderrnoitm = s10dderrnoitm;
	}

	public BigDecimal getS10ddrspnsavgval() {
		return this.s10ddrspnsavgval;
	}

	public void setS10ddrspnsavgval(BigDecimal s10ddrspnsavgval) {
		this.s10ddrspnsavgval = s10ddrspnsavgval;
	}

	public BigDecimal getS10ddtrsmtnoitm() {
		return this.s10ddtrsmtnoitm;
	}

	public void setS10ddtrsmtnoitm(BigDecimal s10ddtrsmtnoitm) {
		this.s10ddtrsmtnoitm = s10ddtrsmtnoitm;
	}

	public BigDecimal getS11dderrnoitm() {
		return this.s11dderrnoitm;
	}

	public void setS11dderrnoitm(BigDecimal s11dderrnoitm) {
		this.s11dderrnoitm = s11dderrnoitm;
	}

	public BigDecimal getS11ddrspnsavgval() {
		return this.s11ddrspnsavgval;
	}

	public void setS11ddrspnsavgval(BigDecimal s11ddrspnsavgval) {
		this.s11ddrspnsavgval = s11ddrspnsavgval;
	}

	public BigDecimal getS11ddtrsmtnoitm() {
		return this.s11ddtrsmtnoitm;
	}

	public void setS11ddtrsmtnoitm(BigDecimal s11ddtrsmtnoitm) {
		this.s11ddtrsmtnoitm = s11ddtrsmtnoitm;
	}

	public BigDecimal getS12dderrnoitm() {
		return this.s12dderrnoitm;
	}

	public void setS12dderrnoitm(BigDecimal s12dderrnoitm) {
		this.s12dderrnoitm = s12dderrnoitm;
	}

	public BigDecimal getS12ddrspnsavgval() {
		return this.s12ddrspnsavgval;
	}

	public void setS12ddrspnsavgval(BigDecimal s12ddrspnsavgval) {
		this.s12ddrspnsavgval = s12ddrspnsavgval;
	}

	public BigDecimal getS12ddtrsmtnoitm() {
		return this.s12ddtrsmtnoitm;
	}

	public void setS12ddtrsmtnoitm(BigDecimal s12ddtrsmtnoitm) {
		this.s12ddtrsmtnoitm = s12ddtrsmtnoitm;
	}

	public BigDecimal getS13dderrnoitm() {
		return this.s13dderrnoitm;
	}

	public void setS13dderrnoitm(BigDecimal s13dderrnoitm) {
		this.s13dderrnoitm = s13dderrnoitm;
	}

	public BigDecimal getS13ddrspnsavgval() {
		return this.s13ddrspnsavgval;
	}

	public void setS13ddrspnsavgval(BigDecimal s13ddrspnsavgval) {
		this.s13ddrspnsavgval = s13ddrspnsavgval;
	}

	public BigDecimal getS13ddtrsmtnoitm() {
		return this.s13ddtrsmtnoitm;
	}

	public void setS13ddtrsmtnoitm(BigDecimal s13ddtrsmtnoitm) {
		this.s13ddtrsmtnoitm = s13ddtrsmtnoitm;
	}

	public BigDecimal getS14dderrnoitm() {
		return this.s14dderrnoitm;
	}

	public void setS14dderrnoitm(BigDecimal s14dderrnoitm) {
		this.s14dderrnoitm = s14dderrnoitm;
	}

	public BigDecimal getS14ddrspnsavgval() {
		return this.s14ddrspnsavgval;
	}

	public void setS14ddrspnsavgval(BigDecimal s14ddrspnsavgval) {
		this.s14ddrspnsavgval = s14ddrspnsavgval;
	}

	public BigDecimal getS14ddtrsmtnoitm() {
		return this.s14ddtrsmtnoitm;
	}

	public void setS14ddtrsmtnoitm(BigDecimal s14ddtrsmtnoitm) {
		this.s14ddtrsmtnoitm = s14ddtrsmtnoitm;
	}

	public BigDecimal getS15dderrnoitm() {
		return this.s15dderrnoitm;
	}

	public void setS15dderrnoitm(BigDecimal s15dderrnoitm) {
		this.s15dderrnoitm = s15dderrnoitm;
	}

	public BigDecimal getS15ddrspnsavgval() {
		return this.s15ddrspnsavgval;
	}

	public void setS15ddrspnsavgval(BigDecimal s15ddrspnsavgval) {
		this.s15ddrspnsavgval = s15ddrspnsavgval;
	}

	public BigDecimal getS15ddtrsmtnoitm() {
		return this.s15ddtrsmtnoitm;
	}

	public void setS15ddtrsmtnoitm(BigDecimal s15ddtrsmtnoitm) {
		this.s15ddtrsmtnoitm = s15ddtrsmtnoitm;
	}

	public BigDecimal getS16dderrnoitm() {
		return this.s16dderrnoitm;
	}

	public void setS16dderrnoitm(BigDecimal s16dderrnoitm) {
		this.s16dderrnoitm = s16dderrnoitm;
	}

	public BigDecimal getS16ddrspnsavgval() {
		return this.s16ddrspnsavgval;
	}

	public void setS16ddrspnsavgval(BigDecimal s16ddrspnsavgval) {
		this.s16ddrspnsavgval = s16ddrspnsavgval;
	}

	public BigDecimal getS16ddtrsmtnoitm() {
		return this.s16ddtrsmtnoitm;
	}

	public void setS16ddtrsmtnoitm(BigDecimal s16ddtrsmtnoitm) {
		this.s16ddtrsmtnoitm = s16ddtrsmtnoitm;
	}

	public BigDecimal getS17dderrnoitm() {
		return this.s17dderrnoitm;
	}

	public void setS17dderrnoitm(BigDecimal s17dderrnoitm) {
		this.s17dderrnoitm = s17dderrnoitm;
	}

	public BigDecimal getS17ddrspnsavgval() {
		return this.s17ddrspnsavgval;
	}

	public void setS17ddrspnsavgval(BigDecimal s17ddrspnsavgval) {
		this.s17ddrspnsavgval = s17ddrspnsavgval;
	}

	public BigDecimal getS17ddtrsmtnoitm() {
		return this.s17ddtrsmtnoitm;
	}

	public void setS17ddtrsmtnoitm(BigDecimal s17ddtrsmtnoitm) {
		this.s17ddtrsmtnoitm = s17ddtrsmtnoitm;
	}

	public BigDecimal getS18dderrnoitm() {
		return this.s18dderrnoitm;
	}

	public void setS18dderrnoitm(BigDecimal s18dderrnoitm) {
		this.s18dderrnoitm = s18dderrnoitm;
	}

	public BigDecimal getS18ddrspnsavgval() {
		return this.s18ddrspnsavgval;
	}

	public void setS18ddrspnsavgval(BigDecimal s18ddrspnsavgval) {
		this.s18ddrspnsavgval = s18ddrspnsavgval;
	}

	public BigDecimal getS18ddtrsmtnoitm() {
		return this.s18ddtrsmtnoitm;
	}

	public void setS18ddtrsmtnoitm(BigDecimal s18ddtrsmtnoitm) {
		this.s18ddtrsmtnoitm = s18ddtrsmtnoitm;
	}

	public BigDecimal getS19dderrnoitm() {
		return this.s19dderrnoitm;
	}

	public void setS19dderrnoitm(BigDecimal s19dderrnoitm) {
		this.s19dderrnoitm = s19dderrnoitm;
	}

	public BigDecimal getS19ddrspnsavgval() {
		return this.s19ddrspnsavgval;
	}

	public void setS19ddrspnsavgval(BigDecimal s19ddrspnsavgval) {
		this.s19ddrspnsavgval = s19ddrspnsavgval;
	}

	public BigDecimal getS19ddtrsmtnoitm() {
		return this.s19ddtrsmtnoitm;
	}

	public void setS19ddtrsmtnoitm(BigDecimal s19ddtrsmtnoitm) {
		this.s19ddtrsmtnoitm = s19ddtrsmtnoitm;
	}

	public BigDecimal getS1dderrnoitm() {
		return this.s1dderrnoitm;
	}

	public void setS1dderrnoitm(BigDecimal s1dderrnoitm) {
		this.s1dderrnoitm = s1dderrnoitm;
	}

	public BigDecimal getS1ddrspnsavgval() {
		return this.s1ddrspnsavgval;
	}

	public void setS1ddrspnsavgval(BigDecimal s1ddrspnsavgval) {
		this.s1ddrspnsavgval = s1ddrspnsavgval;
	}

	public BigDecimal getS1ddtrsmtnoitm() {
		return this.s1ddtrsmtnoitm;
	}

	public void setS1ddtrsmtnoitm(BigDecimal s1ddtrsmtnoitm) {
		this.s1ddtrsmtnoitm = s1ddtrsmtnoitm;
	}

	public BigDecimal getS20dderrnoitm() {
		return this.s20dderrnoitm;
	}

	public void setS20dderrnoitm(BigDecimal s20dderrnoitm) {
		this.s20dderrnoitm = s20dderrnoitm;
	}

	public BigDecimal getS20ddrspnsavgval() {
		return this.s20ddrspnsavgval;
	}

	public void setS20ddrspnsavgval(BigDecimal s20ddrspnsavgval) {
		this.s20ddrspnsavgval = s20ddrspnsavgval;
	}

	public BigDecimal getS20ddtrsmtnoitm() {
		return this.s20ddtrsmtnoitm;
	}

	public void setS20ddtrsmtnoitm(BigDecimal s20ddtrsmtnoitm) {
		this.s20ddtrsmtnoitm = s20ddtrsmtnoitm;
	}

	public BigDecimal getS21dderrnoitm() {
		return this.s21dderrnoitm;
	}

	public void setS21dderrnoitm(BigDecimal s21dderrnoitm) {
		this.s21dderrnoitm = s21dderrnoitm;
	}

	public BigDecimal getS21ddrspnsavgval() {
		return this.s21ddrspnsavgval;
	}

	public void setS21ddrspnsavgval(BigDecimal s21ddrspnsavgval) {
		this.s21ddrspnsavgval = s21ddrspnsavgval;
	}

	public BigDecimal getS21ddtrsmtnoitm() {
		return this.s21ddtrsmtnoitm;
	}

	public void setS21ddtrsmtnoitm(BigDecimal s21ddtrsmtnoitm) {
		this.s21ddtrsmtnoitm = s21ddtrsmtnoitm;
	}

	public BigDecimal getS22dderrnoitm() {
		return this.s22dderrnoitm;
	}

	public void setS22dderrnoitm(BigDecimal s22dderrnoitm) {
		this.s22dderrnoitm = s22dderrnoitm;
	}

	public BigDecimal getS22ddrspnsavgval() {
		return this.s22ddrspnsavgval;
	}

	public void setS22ddrspnsavgval(BigDecimal s22ddrspnsavgval) {
		this.s22ddrspnsavgval = s22ddrspnsavgval;
	}

	public BigDecimal getS22ddtrsmtnoitm() {
		return this.s22ddtrsmtnoitm;
	}

	public void setS22ddtrsmtnoitm(BigDecimal s22ddtrsmtnoitm) {
		this.s22ddtrsmtnoitm = s22ddtrsmtnoitm;
	}

	public BigDecimal getS23dderrnoitm() {
		return this.s23dderrnoitm;
	}

	public void setS23dderrnoitm(BigDecimal s23dderrnoitm) {
		this.s23dderrnoitm = s23dderrnoitm;
	}

	public BigDecimal getS23ddrspnsavgval() {
		return this.s23ddrspnsavgval;
	}

	public void setS23ddrspnsavgval(BigDecimal s23ddrspnsavgval) {
		this.s23ddrspnsavgval = s23ddrspnsavgval;
	}

	public BigDecimal getS23ddtrsmtnoitm() {
		return this.s23ddtrsmtnoitm;
	}

	public void setS23ddtrsmtnoitm(BigDecimal s23ddtrsmtnoitm) {
		this.s23ddtrsmtnoitm = s23ddtrsmtnoitm;
	}

	public BigDecimal getS24dderrnoitm() {
		return this.s24dderrnoitm;
	}

	public void setS24dderrnoitm(BigDecimal s24dderrnoitm) {
		this.s24dderrnoitm = s24dderrnoitm;
	}

	public BigDecimal getS24ddrspnsavgval() {
		return this.s24ddrspnsavgval;
	}

	public void setS24ddrspnsavgval(BigDecimal s24ddrspnsavgval) {
		this.s24ddrspnsavgval = s24ddrspnsavgval;
	}

	public BigDecimal getS24ddtrsmtnoitm() {
		return this.s24ddtrsmtnoitm;
	}

	public void setS24ddtrsmtnoitm(BigDecimal s24ddtrsmtnoitm) {
		this.s24ddtrsmtnoitm = s24ddtrsmtnoitm;
	}

	public BigDecimal getS25dderrnoitm() {
		return this.s25dderrnoitm;
	}

	public void setS25dderrnoitm(BigDecimal s25dderrnoitm) {
		this.s25dderrnoitm = s25dderrnoitm;
	}

	public BigDecimal getS25ddrspnsavgval() {
		return this.s25ddrspnsavgval;
	}

	public void setS25ddrspnsavgval(BigDecimal s25ddrspnsavgval) {
		this.s25ddrspnsavgval = s25ddrspnsavgval;
	}

	public BigDecimal getS25ddtrsmtnoitm() {
		return this.s25ddtrsmtnoitm;
	}

	public void setS25ddtrsmtnoitm(BigDecimal s25ddtrsmtnoitm) {
		this.s25ddtrsmtnoitm = s25ddtrsmtnoitm;
	}

	public BigDecimal getS26dderrnoitm() {
		return this.s26dderrnoitm;
	}

	public void setS26dderrnoitm(BigDecimal s26dderrnoitm) {
		this.s26dderrnoitm = s26dderrnoitm;
	}

	public BigDecimal getS26ddrspnsavgval() {
		return this.s26ddrspnsavgval;
	}

	public void setS26ddrspnsavgval(BigDecimal s26ddrspnsavgval) {
		this.s26ddrspnsavgval = s26ddrspnsavgval;
	}

	public BigDecimal getS26ddtrsmtnoitm() {
		return this.s26ddtrsmtnoitm;
	}

	public void setS26ddtrsmtnoitm(BigDecimal s26ddtrsmtnoitm) {
		this.s26ddtrsmtnoitm = s26ddtrsmtnoitm;
	}

	public BigDecimal getS27dderrnoitm() {
		return this.s27dderrnoitm;
	}

	public void setS27dderrnoitm(BigDecimal s27dderrnoitm) {
		this.s27dderrnoitm = s27dderrnoitm;
	}

	public BigDecimal getS27ddrspnsavgval() {
		return this.s27ddrspnsavgval;
	}

	public void setS27ddrspnsavgval(BigDecimal s27ddrspnsavgval) {
		this.s27ddrspnsavgval = s27ddrspnsavgval;
	}

	public BigDecimal getS27ddtrsmtnoitm() {
		return this.s27ddtrsmtnoitm;
	}

	public void setS27ddtrsmtnoitm(BigDecimal s27ddtrsmtnoitm) {
		this.s27ddtrsmtnoitm = s27ddtrsmtnoitm;
	}

	public BigDecimal getS28dderrnoitm() {
		return this.s28dderrnoitm;
	}

	public void setS28dderrnoitm(BigDecimal s28dderrnoitm) {
		this.s28dderrnoitm = s28dderrnoitm;
	}

	public BigDecimal getS28ddrspnsavgval() {
		return this.s28ddrspnsavgval;
	}

	public void setS28ddrspnsavgval(BigDecimal s28ddrspnsavgval) {
		this.s28ddrspnsavgval = s28ddrspnsavgval;
	}

	public BigDecimal getS28ddtrsmtnoitm() {
		return this.s28ddtrsmtnoitm;
	}

	public void setS28ddtrsmtnoitm(BigDecimal s28ddtrsmtnoitm) {
		this.s28ddtrsmtnoitm = s28ddtrsmtnoitm;
	}

	public BigDecimal getS29dderrnoitm() {
		return this.s29dderrnoitm;
	}

	public void setS29dderrnoitm(BigDecimal s29dderrnoitm) {
		this.s29dderrnoitm = s29dderrnoitm;
	}

	public BigDecimal getS29ddrspnsavgval() {
		return this.s29ddrspnsavgval;
	}

	public void setS29ddrspnsavgval(BigDecimal s29ddrspnsavgval) {
		this.s29ddrspnsavgval = s29ddrspnsavgval;
	}

	public BigDecimal getS29ddtrsmtnoitm() {
		return this.s29ddtrsmtnoitm;
	}

	public void setS29ddtrsmtnoitm(BigDecimal s29ddtrsmtnoitm) {
		this.s29ddtrsmtnoitm = s29ddtrsmtnoitm;
	}

	public BigDecimal getS2dderrnoitm() {
		return this.s2dderrnoitm;
	}

	public void setS2dderrnoitm(BigDecimal s2dderrnoitm) {
		this.s2dderrnoitm = s2dderrnoitm;
	}

	public BigDecimal getS2ddrspnsavgval() {
		return this.s2ddrspnsavgval;
	}

	public void setS2ddrspnsavgval(BigDecimal s2ddrspnsavgval) {
		this.s2ddrspnsavgval = s2ddrspnsavgval;
	}

	public BigDecimal getS2ddtrsmtnoitm() {
		return this.s2ddtrsmtnoitm;
	}

	public void setS2ddtrsmtnoitm(BigDecimal s2ddtrsmtnoitm) {
		this.s2ddtrsmtnoitm = s2ddtrsmtnoitm;
	}

	public BigDecimal getS30dderrnoitm() {
		return this.s30dderrnoitm;
	}

	public void setS30dderrnoitm(BigDecimal s30dderrnoitm) {
		this.s30dderrnoitm = s30dderrnoitm;
	}

	public BigDecimal getS30ddrspnsavgval() {
		return this.s30ddrspnsavgval;
	}

	public void setS30ddrspnsavgval(BigDecimal s30ddrspnsavgval) {
		this.s30ddrspnsavgval = s30ddrspnsavgval;
	}

	public BigDecimal getS30ddtrsmtnoitm() {
		return this.s30ddtrsmtnoitm;
	}

	public void setS30ddtrsmtnoitm(BigDecimal s30ddtrsmtnoitm) {
		this.s30ddtrsmtnoitm = s30ddtrsmtnoitm;
	}

	public BigDecimal getS31dderrnoitm() {
		return this.s31dderrnoitm;
	}

	public void setS31dderrnoitm(BigDecimal s31dderrnoitm) {
		this.s31dderrnoitm = s31dderrnoitm;
	}

	public BigDecimal getS31ddrspnsavgval() {
		return this.s31ddrspnsavgval;
	}

	public void setS31ddrspnsavgval(BigDecimal s31ddrspnsavgval) {
		this.s31ddrspnsavgval = s31ddrspnsavgval;
	}

	public BigDecimal getS31ddtrsmtnoitm() {
		return this.s31ddtrsmtnoitm;
	}

	public void setS31ddtrsmtnoitm(BigDecimal s31ddtrsmtnoitm) {
		this.s31ddtrsmtnoitm = s31ddtrsmtnoitm;
	}

	public BigDecimal getS3dderrnoitm() {
		return this.s3dderrnoitm;
	}

	public void setS3dderrnoitm(BigDecimal s3dderrnoitm) {
		this.s3dderrnoitm = s3dderrnoitm;
	}

	public BigDecimal getS3ddrspnsavgval() {
		return this.s3ddrspnsavgval;
	}

	public void setS3ddrspnsavgval(BigDecimal s3ddrspnsavgval) {
		this.s3ddrspnsavgval = s3ddrspnsavgval;
	}

	public BigDecimal getS3ddtrsmtnoitm() {
		return this.s3ddtrsmtnoitm;
	}

	public void setS3ddtrsmtnoitm(BigDecimal s3ddtrsmtnoitm) {
		this.s3ddtrsmtnoitm = s3ddtrsmtnoitm;
	}

	public BigDecimal getS4dderrnoitm() {
		return this.s4dderrnoitm;
	}

	public void setS4dderrnoitm(BigDecimal s4dderrnoitm) {
		this.s4dderrnoitm = s4dderrnoitm;
	}

	public BigDecimal getS4ddrspnsavgval() {
		return this.s4ddrspnsavgval;
	}

	public void setS4ddrspnsavgval(BigDecimal s4ddrspnsavgval) {
		this.s4ddrspnsavgval = s4ddrspnsavgval;
	}

	public BigDecimal getS4ddtrsmtnoitm() {
		return this.s4ddtrsmtnoitm;
	}

	public void setS4ddtrsmtnoitm(BigDecimal s4ddtrsmtnoitm) {
		this.s4ddtrsmtnoitm = s4ddtrsmtnoitm;
	}

	public BigDecimal getS5dderrnoitm() {
		return this.s5dderrnoitm;
	}

	public void setS5dderrnoitm(BigDecimal s5dderrnoitm) {
		this.s5dderrnoitm = s5dderrnoitm;
	}

	public BigDecimal getS5ddrspnsavgval() {
		return this.s5ddrspnsavgval;
	}

	public void setS5ddrspnsavgval(BigDecimal s5ddrspnsavgval) {
		this.s5ddrspnsavgval = s5ddrspnsavgval;
	}

	public BigDecimal getS5ddtrsmtnoitm() {
		return this.s5ddtrsmtnoitm;
	}

	public void setS5ddtrsmtnoitm(BigDecimal s5ddtrsmtnoitm) {
		this.s5ddtrsmtnoitm = s5ddtrsmtnoitm;
	}

	public BigDecimal getS6dderrnoitm() {
		return this.s6dderrnoitm;
	}

	public void setS6dderrnoitm(BigDecimal s6dderrnoitm) {
		this.s6dderrnoitm = s6dderrnoitm;
	}

	public BigDecimal getS6ddrspnsavgval() {
		return this.s6ddrspnsavgval;
	}

	public void setS6ddrspnsavgval(BigDecimal s6ddrspnsavgval) {
		this.s6ddrspnsavgval = s6ddrspnsavgval;
	}

	public BigDecimal getS6ddtrsmtnoitm() {
		return this.s6ddtrsmtnoitm;
	}

	public void setS6ddtrsmtnoitm(BigDecimal s6ddtrsmtnoitm) {
		this.s6ddtrsmtnoitm = s6ddtrsmtnoitm;
	}

	public BigDecimal getS7dderrnoitm() {
		return this.s7dderrnoitm;
	}

	public void setS7dderrnoitm(BigDecimal s7dderrnoitm) {
		this.s7dderrnoitm = s7dderrnoitm;
	}

	public BigDecimal getS7ddrspnsavgval() {
		return this.s7ddrspnsavgval;
	}

	public void setS7ddrspnsavgval(BigDecimal s7ddrspnsavgval) {
		this.s7ddrspnsavgval = s7ddrspnsavgval;
	}

	public BigDecimal getS7ddtrsmtnoitm() {
		return this.s7ddtrsmtnoitm;
	}

	public void setS7ddtrsmtnoitm(BigDecimal s7ddtrsmtnoitm) {
		this.s7ddtrsmtnoitm = s7ddtrsmtnoitm;
	}

	public BigDecimal getS8dderrnoitm() {
		return this.s8dderrnoitm;
	}

	public void setS8dderrnoitm(BigDecimal s8dderrnoitm) {
		this.s8dderrnoitm = s8dderrnoitm;
	}

	public BigDecimal getS8ddrspnsavgval() {
		return this.s8ddrspnsavgval;
	}

	public void setS8ddrspnsavgval(BigDecimal s8ddrspnsavgval) {
		this.s8ddrspnsavgval = s8ddrspnsavgval;
	}

	public BigDecimal getS8ddtrsmtnoitm() {
		return this.s8ddtrsmtnoitm;
	}

	public void setS8ddtrsmtnoitm(BigDecimal s8ddtrsmtnoitm) {
		this.s8ddtrsmtnoitm = s8ddtrsmtnoitm;
	}

	public BigDecimal getS9dderrnoitm() {
		return this.s9dderrnoitm;
	}

	public void setS9dderrnoitm(BigDecimal s9dderrnoitm) {
		this.s9dderrnoitm = s9dderrnoitm;
	}

	public BigDecimal getS9ddrspnsavgval() {
		return this.s9ddrspnsavgval;
	}

	public void setS9ddrspnsavgval(BigDecimal s9ddrspnsavgval) {
		this.s9ddrspnsavgval = s9ddrspnsavgval;
	}

	public BigDecimal getS9ddtrsmtnoitm() {
		return this.s9ddtrsmtnoitm;
	}

	public void setS9ddtrsmtnoitm(BigDecimal s9ddtrsmtnoitm) {
		this.s9ddtrsmtnoitm = s9ddtrsmtnoitm;
	}

}