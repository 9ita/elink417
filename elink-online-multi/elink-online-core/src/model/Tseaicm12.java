package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaicm12 database table.
 * 
 */
@Entity
@Table(name="tseaicm12")
@NamedQuery(name="Tseaicm12.findAll", query="SELECT t FROM Tseaicm12 t")
public class Tseaicm12 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(length=50)
	private String loutitemname;

	@Column(length=3)
	private String loutitemserno;

	@Column(length=50)
	private String loutname;

	@Column(length=3)
	private String menudstcd;

	@Column(length=1)
	private String msgiodstcd;

	@Column(length=30)
	private String smltormsgname;

	private double smltormsgserno;

	@Column(length=4000)
	private String testitemctnt;

	@Column(length=1)
	private String testitemmandanyn;

	private double testitemserno;

	public Tseaicm12() {
	}

	public String getLoutitemname() {
		return this.loutitemname;
	}

	public void setLoutitemname(String loutitemname) {
		this.loutitemname = loutitemname;
	}

	public String getLoutitemserno() {
		return this.loutitemserno;
	}

	public void setLoutitemserno(String loutitemserno) {
		this.loutitemserno = loutitemserno;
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

	public double getTestitemserno() {
		return this.testitemserno;
	}

	public void setTestitemserno(double testitemserno) {
		this.testitemserno = testitemserno;
	}

}