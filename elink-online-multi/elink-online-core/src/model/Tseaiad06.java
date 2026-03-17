package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaiad06 database table.
 * 
 */
@Entity
@Table(name="tseaiad06")
@NamedQuery(name="Tseaiad06.findAll", query="SELECT t FROM Tseaiad06 t")
public class Tseaiad06 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaiad06PK id;

	@Column(length=1)
	private String bkupluyn;

	@Column(length=10)
	private String loglvelname;

	@Column(length=1)
	private String loguseyn;

	@Column(length=16)
	private String luamndhms;

	@Column(length=16)
	private String luinforegihms;

	private Integer maxlogfileval;

	@Column(length=1)
	private String rmtluyn;

	@Column(length=1)
	private String sndrcvdstcd;

	@Column(length=10)
	private String uapplidname;

	public Tseaiad06() {
	}

	public Tseaiad06PK getId() {
		return this.id;
	}

	public void setId(Tseaiad06PK id) {
		this.id = id;
	}

	public String getBkupluyn() {
		return this.bkupluyn;
	}

	public void setBkupluyn(String bkupluyn) {
		this.bkupluyn = bkupluyn;
	}

	public String getLoglvelname() {
		return this.loglvelname;
	}

	public void setLoglvelname(String loglvelname) {
		this.loglvelname = loglvelname;
	}

	public String getLoguseyn() {
		return this.loguseyn;
	}

	public void setLoguseyn(String loguseyn) {
		this.loguseyn = loguseyn;
	}

	public String getLuamndhms() {
		return this.luamndhms;
	}

	public void setLuamndhms(String luamndhms) {
		this.luamndhms = luamndhms;
	}

	public String getLuinforegihms() {
		return this.luinforegihms;
	}

	public void setLuinforegihms(String luinforegihms) {
		this.luinforegihms = luinforegihms;
	}

	public Integer getMaxlogfileval() {
		return this.maxlogfileval;
	}

	public void setMaxlogfileval(Integer maxlogfileval) {
		this.maxlogfileval = maxlogfileval;
	}

	public String getRmtluyn() {
		return this.rmtluyn;
	}

	public void setRmtluyn(String rmtluyn) {
		this.rmtluyn = rmtluyn;
	}

	public String getSndrcvdstcd() {
		return this.sndrcvdstcd;
	}

	public void setSndrcvdstcd(String sndrcvdstcd) {
		this.sndrcvdstcd = sndrcvdstcd;
	}

	public String getUapplidname() {
		return this.uapplidname;
	}

	public void setUapplidname(String uapplidname) {
		this.uapplidname = uapplidname;
	}

}