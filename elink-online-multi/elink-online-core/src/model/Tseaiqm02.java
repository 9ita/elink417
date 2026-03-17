package model;

import java.io.Serializable;
import jakarta.persistence.*;
import java.math.BigDecimal;


/**
 * The persistent class for the tseaiqm02 database table.
 * 
 */
@Entity
@Table(name="tseaiqm02")
@NamedQuery(name="Tseaiqm02.findAll", query="SELECT t FROM Tseaiqm02 t")
public class Tseaiqm02 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=100)
	private String quercvername;

	@Column(length=1)
	private String bascquercveryn;

	@Column(length=20)
	private String eaisevrinstncname;

	@Column(length=100)
	private String nonsyncztranobstclquename;

	@Column(length=100)
	private String nonsyncztranquename;

	@Column(length=1000)
	private String quemsgselctctnt;

	@Column(precision=10)
	private BigDecimal quercvercnt;

	@Column(length=200)
	private String quercverdtalsctnt;

	@Column(precision=10)
	private BigDecimal senddlayttmval;

	private Integer sendretralnotms;

	public Tseaiqm02() {
	}

	public String getQuercvername() {
		return this.quercvername;
	}

	public void setQuercvername(String quercvername) {
		this.quercvername = quercvername;
	}

	public String getBascquercveryn() {
		return this.bascquercveryn;
	}

	public void setBascquercveryn(String bascquercveryn) {
		this.bascquercveryn = bascquercveryn;
	}

	public String getEaisevrinstncname() {
		return this.eaisevrinstncname;
	}

	public void setEaisevrinstncname(String eaisevrinstncname) {
		this.eaisevrinstncname = eaisevrinstncname;
	}

	public String getNonsyncztranobstclquename() {
		return this.nonsyncztranobstclquename;
	}

	public void setNonsyncztranobstclquename(String nonsyncztranobstclquename) {
		this.nonsyncztranobstclquename = nonsyncztranobstclquename;
	}

	public String getNonsyncztranquename() {
		return this.nonsyncztranquename;
	}

	public void setNonsyncztranquename(String nonsyncztranquename) {
		this.nonsyncztranquename = nonsyncztranquename;
	}

	public String getQuemsgselctctnt() {
		return this.quemsgselctctnt;
	}

	public void setQuemsgselctctnt(String quemsgselctctnt) {
		this.quemsgselctctnt = quemsgselctctnt;
	}

	public BigDecimal getQuercvercnt() {
		return this.quercvercnt;
	}

	public void setQuercvercnt(BigDecimal quercvercnt) {
		this.quercvercnt = quercvercnt;
	}

	public String getQuercverdtalsctnt() {
		return this.quercverdtalsctnt;
	}

	public void setQuercverdtalsctnt(String quercverdtalsctnt) {
		this.quercverdtalsctnt = quercverdtalsctnt;
	}

	public BigDecimal getSenddlayttmval() {
		return this.senddlayttmval;
	}

	public void setSenddlayttmval(BigDecimal senddlayttmval) {
		this.senddlayttmval = senddlayttmval;
	}

	public Integer getSendretralnotms() {
		return this.sendretralnotms;
	}

	public void setSendretralnotms(Integer sendretralnotms) {
		this.sendretralnotms = sendretralnotms;
	}

}