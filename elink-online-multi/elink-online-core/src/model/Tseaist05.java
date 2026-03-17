package model;

import java.io.Serializable;
import jakarta.persistence.*;
import java.math.BigDecimal;


/**
 * The persistent class for the tseaist05 database table.
 * 
 */
@Entity
@Table(name="tseaist05")
@NamedQuery(name="Tseaist05.findAll", query="SELECT t FROM Tseaist05 t")
public class Tseaist05 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=16)
	private String statcgathrhms;

	@Column(precision=10)
	private BigDecimal cpusysuseval;

	@Column(precision=10)
	private BigDecimal cpuuseruseval;

	@Column(precision=10)
	private BigDecimal cpuwaitval;

	@Column(length=20)
	private String eaisevrinstncname;

	@Column(precision=10)
	private BigDecimal mmryinspcval;

	@Column(precision=10)
	private BigDecimal mmryitrchval;

	@Column(precision=10)
	private BigDecimal mmryretunval;

	public Tseaist05() {
	}

	public String getStatcgathrhms() {
		return this.statcgathrhms;
	}

	public void setStatcgathrhms(String statcgathrhms) {
		this.statcgathrhms = statcgathrhms;
	}

	public BigDecimal getCpusysuseval() {
		return this.cpusysuseval;
	}

	public void setCpusysuseval(BigDecimal cpusysuseval) {
		this.cpusysuseval = cpusysuseval;
	}

	public BigDecimal getCpuuseruseval() {
		return this.cpuuseruseval;
	}

	public void setCpuuseruseval(BigDecimal cpuuseruseval) {
		this.cpuuseruseval = cpuuseruseval;
	}

	public BigDecimal getCpuwaitval() {
		return this.cpuwaitval;
	}

	public void setCpuwaitval(BigDecimal cpuwaitval) {
		this.cpuwaitval = cpuwaitval;
	}

	public String getEaisevrinstncname() {
		return this.eaisevrinstncname;
	}

	public void setEaisevrinstncname(String eaisevrinstncname) {
		this.eaisevrinstncname = eaisevrinstncname;
	}

	public BigDecimal getMmryinspcval() {
		return this.mmryinspcval;
	}

	public void setMmryinspcval(BigDecimal mmryinspcval) {
		this.mmryinspcval = mmryinspcval;
	}

	public BigDecimal getMmryitrchval() {
		return this.mmryitrchval;
	}

	public void setMmryitrchval(BigDecimal mmryitrchval) {
		this.mmryitrchval = mmryitrchval;
	}

	public BigDecimal getMmryretunval() {
		return this.mmryretunval;
	}

	public void setMmryretunval(BigDecimal mmryretunval) {
		this.mmryretunval = mmryretunval;
	}

}