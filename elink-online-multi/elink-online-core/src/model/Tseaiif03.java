package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaiif03 database table.
 * 
 */
@Entity
@Table(name="tseaiif03")
@NamedQuery(name="Tseaiif03.findAll", query="SELECT t FROM Tseaiif03 t")
public class Tseaiif03 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaiif03PK id;

	@Column(length=42)
	private String bzwkcontactname;

	@Column(length=52)
	private String bzwkcontactperson;

	@Column(length=42)
	private String bzwkname;

	@Column(length=52)
	private String companyitcontactname;

	@Column(length=16)
	private String companyitcontacttelno;

	@Column(length=42)
	private String companyname;

	@Column(length=20)
	private String connetinsticode;

	@Column(length=42)
	private String connetinsticodename;

	@Column(length=42)
	private String itcontactpointname;

	@Column(length=52)
	private String itcontactpointperson1;

	@Column(length=52)
	private String itcontactpointperson2;

	@Column(length=1)
	private String onlineyn;

	public Tseaiif03() {
	}

	public Tseaiif03PK getId() {
		return this.id;
	}

	public void setId(Tseaiif03PK id) {
		this.id = id;
	}

	public String getBzwkcontactname() {
		return this.bzwkcontactname;
	}

	public void setBzwkcontactname(String bzwkcontactname) {
		this.bzwkcontactname = bzwkcontactname;
	}

	public String getBzwkcontactperson() {
		return this.bzwkcontactperson;
	}

	public void setBzwkcontactperson(String bzwkcontactperson) {
		this.bzwkcontactperson = bzwkcontactperson;
	}

	public String getBzwkname() {
		return this.bzwkname;
	}

	public void setBzwkname(String bzwkname) {
		this.bzwkname = bzwkname;
	}

	public String getCompanyitcontactname() {
		return this.companyitcontactname;
	}

	public void setCompanyitcontactname(String companyitcontactname) {
		this.companyitcontactname = companyitcontactname;
	}

	public String getCompanyitcontacttelno() {
		return this.companyitcontacttelno;
	}

	public void setCompanyitcontacttelno(String companyitcontacttelno) {
		this.companyitcontacttelno = companyitcontacttelno;
	}

	public String getCompanyname() {
		return this.companyname;
	}

	public void setCompanyname(String companyname) {
		this.companyname = companyname;
	}

	public String getConnetinsticode() {
		return this.connetinsticode;
	}

	public void setConnetinsticode(String connetinsticode) {
		this.connetinsticode = connetinsticode;
	}

	public String getConnetinsticodename() {
		return this.connetinsticodename;
	}

	public void setConnetinsticodename(String connetinsticodename) {
		this.connetinsticodename = connetinsticodename;
	}

	public String getItcontactpointname() {
		return this.itcontactpointname;
	}

	public void setItcontactpointname(String itcontactpointname) {
		this.itcontactpointname = itcontactpointname;
	}

	public String getItcontactpointperson1() {
		return this.itcontactpointperson1;
	}

	public void setItcontactpointperson1(String itcontactpointperson1) {
		this.itcontactpointperson1 = itcontactpointperson1;
	}

	public String getItcontactpointperson2() {
		return this.itcontactpointperson2;
	}

	public void setItcontactpointperson2(String itcontactpointperson2) {
		this.itcontactpointperson2 = itcontactpointperson2;
	}

	public String getOnlineyn() {
		return this.onlineyn;
	}

	public void setOnlineyn(String onlineyn) {
		this.onlineyn = onlineyn;
	}

}