package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaist01 database table.
 * 
 */
@Entity
@Table(name="tseaist01")
@NamedQuery(name="Tseaist01.findAll", query="SELECT t FROM Tseaist01 t")
public class Tseaist01 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaist01PK id;

	@Column(length=4000)
	private String errmsg;

	@Column(length=16)
	private String statcjobendhms;

	@Column(nullable=false, length=16)
	private String statcjobstarthms;

	@Column(length=1)
	private String sucssyn;

	public Tseaist01() {
	}

	public Tseaist01PK getId() {
		return this.id;
	}

	public void setId(Tseaist01PK id) {
		this.id = id;
	}

	public String getErrmsg() {
		return this.errmsg;
	}

	public void setErrmsg(String errmsg) {
		this.errmsg = errmsg;
	}

	public String getStatcjobendhms() {
		return this.statcjobendhms;
	}

	public void setStatcjobendhms(String statcjobendhms) {
		this.statcjobendhms = statcjobendhms;
	}

	public String getStatcjobstarthms() {
		return this.statcjobstarthms;
	}

	public void setStatcjobstarthms(String statcjobstarthms) {
		this.statcjobstarthms = statcjobstarthms;
	}

	public String getSucssyn() {
		return this.sucssyn;
	}

	public void setSucssyn(String sucssyn) {
		this.sucssyn = sucssyn;
	}

}