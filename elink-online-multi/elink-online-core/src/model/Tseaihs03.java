package model;

import java.io.Serializable;
import jakarta.persistence.*;
import java.math.BigDecimal;


/**
 * The persistent class for the tseaihs03 database table.
 * 
 */
@Entity
@Table(name="tseaihs03")
@NamedQuery(name="Tseaihs03.findAll", query="SELECT t FROM Tseaihs03 t")
public class Tseaihs03 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=50)
	private String columnname;

	@Column(length=200)
	private String columndefault;

	@Column(length=400)
	private String columndesc;

	@Column(precision=10)
	private BigDecimal columnlength;

	@Column(precision=10)
	private BigDecimal combodepth;

	@Column(length=40)
	private String comboname;

	@Column(length=1)
	private String isinterface;

	@Column(length=1)
	private String iskey;

	@Column(precision=10)
	private BigDecimal keyseq;

	@Column(precision=10)
	private BigDecimal orderseq;

	public Tseaihs03() {
	}

	public String getColumnname() {
		return this.columnname;
	}

	public void setColumnname(String columnname) {
		this.columnname = columnname;
	}

	public String getColumndefault() {
		return this.columndefault;
	}

	public void setColumndefault(String columndefault) {
		this.columndefault = columndefault;
	}

	public String getColumndesc() {
		return this.columndesc;
	}

	public void setColumndesc(String columndesc) {
		this.columndesc = columndesc;
	}

	public BigDecimal getColumnlength() {
		return this.columnlength;
	}

	public void setColumnlength(BigDecimal columnlength) {
		this.columnlength = columnlength;
	}

	public BigDecimal getCombodepth() {
		return this.combodepth;
	}

	public void setCombodepth(BigDecimal combodepth) {
		this.combodepth = combodepth;
	}

	public String getComboname() {
		return this.comboname;
	}

	public void setComboname(String comboname) {
		this.comboname = comboname;
	}

	public String getIsinterface() {
		return this.isinterface;
	}

	public void setIsinterface(String isinterface) {
		this.isinterface = isinterface;
	}

	public String getIskey() {
		return this.iskey;
	}

	public void setIskey(String iskey) {
		this.iskey = iskey;
	}

	public BigDecimal getKeyseq() {
		return this.keyseq;
	}

	public void setKeyseq(BigDecimal keyseq) {
		this.keyseq = keyseq;
	}

	public BigDecimal getOrderseq() {
		return this.orderseq;
	}

	public void setOrderseq(BigDecimal orderseq) {
		this.orderseq = orderseq;
	}

}