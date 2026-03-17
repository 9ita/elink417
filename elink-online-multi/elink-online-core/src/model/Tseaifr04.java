package model;

import java.io.Serializable;
import jakarta.persistence.*;
import java.math.BigDecimal;


/**
 * The persistent class for the tseaifr04 database table.
 * 
 */
@Entity
@Table(name="tseaifr04")
@NamedQuery(name="Tseaifr04.findAll", query="SELECT t FROM Tseaifr04 t")
public class Tseaifr04 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaifr04PK id;

	@Column(length=400)
	private String bzwkfldname;

	@Column(length=100)
	private String clsname;

	private Integer msgfldlen;

	@Column(precision=10)
	private BigDecimal msgfldstartsituval;

	@Column(length=50)
	private String nomalprcssctnt;

	public Tseaifr04() {
	}

	public Tseaifr04PK getId() {
		return this.id;
	}

	public void setId(Tseaifr04PK id) {
		this.id = id;
	}

	public String getBzwkfldname() {
		return this.bzwkfldname;
	}

	public void setBzwkfldname(String bzwkfldname) {
		this.bzwkfldname = bzwkfldname;
	}

	public String getClsname() {
		return this.clsname;
	}

	public void setClsname(String clsname) {
		this.clsname = clsname;
	}

	public Integer getMsgfldlen() {
		return this.msgfldlen;
	}

	public void setMsgfldlen(Integer msgfldlen) {
		this.msgfldlen = msgfldlen;
	}

	public BigDecimal getMsgfldstartsituval() {
		return this.msgfldstartsituval;
	}

	public void setMsgfldstartsituval(BigDecimal msgfldstartsituval) {
		this.msgfldstartsituval = msgfldstartsituval;
	}

	public String getNomalprcssctnt() {
		return this.nomalprcssctnt;
	}

	public void setNomalprcssctnt(String nomalprcssctnt) {
		this.nomalprcssctnt = nomalprcssctnt;
	}

}