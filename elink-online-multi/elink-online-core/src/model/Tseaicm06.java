package model;

import java.io.Serializable;
import jakarta.persistence.*;
import java.math.BigDecimal;


/**
 * The persistent class for the tseaicm06 database table.
 * 
 */
@Entity
@Table(name="tseaicm06")
@NamedQuery(name="Tseaicm06.findAll", query="SELECT t FROM Tseaicm06 t")
public class Tseaicm06 implements Serializable {
	private static final long serialVersionUID = 1L;

	private double gridserno;

	@Column(precision=10)
	private BigDecimal loutitemlencnt;

	@Column(nullable=false, length=50)
	private String loutitemname;

	private double loutitemptrnserno;

	@Column(nullable=false, length=3)
	private String loutitemserno;

	@Column(length=3)
	private String loutitemtype;

	@Column(nullable=false, length=50)
	private String loutname;

	@Column(nullable=false, length=3)
	private String menudstcd;

	@Column(nullable=false, length=1)
	private String msgiodstcd;

	@Column(nullable=false, length=30)
	private String smltormsgname;

	private double smltormsgserno;

	@Column(length=4000)
	private String testitemctnt;

	@Column(nullable=false, length=1)
	private String testitemmandanyn;

	public Tseaicm06() {
	}

	public double getGridserno() {
		return this.gridserno;
	}

	public void setGridserno(double gridserno) {
		this.gridserno = gridserno;
	}

	public BigDecimal getLoutitemlencnt() {
		return this.loutitemlencnt;
	}

	public void setLoutitemlencnt(BigDecimal loutitemlencnt) {
		this.loutitemlencnt = loutitemlencnt;
	}

	public String getLoutitemname() {
		return this.loutitemname;
	}

	public void setLoutitemname(String loutitemname) {
		this.loutitemname = loutitemname;
	}

	public double getLoutitemptrnserno() {
		return this.loutitemptrnserno;
	}

	public void setLoutitemptrnserno(double loutitemptrnserno) {
		this.loutitemptrnserno = loutitemptrnserno;
	}

	public String getLoutitemserno() {
		return this.loutitemserno;
	}

	public void setLoutitemserno(String loutitemserno) {
		this.loutitemserno = loutitemserno;
	}

	public String getLoutitemtype() {
		return this.loutitemtype;
	}

	public void setLoutitemtype(String loutitemtype) {
		this.loutitemtype = loutitemtype;
	}

	public String getLoutname() {
		return this.loutname;
	}

	public void setLoutname(String loutname) {
		this.loutname = loutname;
	}

	public String getMenudstcd() {
		return this.menudstcd;
	}

	public void setMenudstcd(String menudstcd) {
		this.menudstcd = menudstcd;
	}

	public String getMsgiodstcd() {
		return this.msgiodstcd;
	}

	public void setMsgiodstcd(String msgiodstcd) {
		this.msgiodstcd = msgiodstcd;
	}

	public String getSmltormsgname() {
		return this.smltormsgname;
	}

	public void setSmltormsgname(String smltormsgname) {
		this.smltormsgname = smltormsgname;
	}

	public double getSmltormsgserno() {
		return this.smltormsgserno;
	}

	public void setSmltormsgserno(double smltormsgserno) {
		this.smltormsgserno = smltormsgserno;
	}

	public String getTestitemctnt() {
		return this.testitemctnt;
	}

	public void setTestitemctnt(String testitemctnt) {
		this.testitemctnt = testitemctnt;
	}

	public String getTestitemmandanyn() {
		return this.testitemmandanyn;
	}

	public void setTestitemmandanyn(String testitemmandanyn) {
		this.testitemmandanyn = testitemmandanyn;
	}

}