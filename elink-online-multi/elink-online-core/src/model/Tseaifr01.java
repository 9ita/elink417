package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaifr01 database table.
 * 
 */
@Entity
@Table(name="tseaifr01")
@NamedQuery(name="Tseaifr01.findAll", query="SELECT t FROM Tseaifr01 t")
public class Tseaifr01 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaifr01PK id;

	@Column(length=20)
	private String cmprctnt;

	private Integer rsultprcssno;

	@Column(length=50)
	private String rulefldgroupname;

	@Column(length=50)
	private String rulefldname;

	public Tseaifr01() {
	}

	public Tseaifr01PK getId() {
		return this.id;
	}

	public void setId(Tseaifr01PK id) {
		this.id = id;
	}

	public String getCmprctnt() {
		return this.cmprctnt;
	}

	public void setCmprctnt(String cmprctnt) {
		this.cmprctnt = cmprctnt;
	}

	public Integer getRsultprcssno() {
		return this.rsultprcssno;
	}

	public void setRsultprcssno(Integer rsultprcssno) {
		this.rsultprcssno = rsultprcssno;
	}

	public String getRulefldgroupname() {
		return this.rulefldgroupname;
	}

	public void setRulefldgroupname(String rulefldgroupname) {
		this.rulefldgroupname = rulefldgroupname;
	}

	public String getRulefldname() {
		return this.rulefldname;
	}

	public void setRulefldname(String rulefldname) {
		this.rulefldname = rulefldname;
	}

}