package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaidc03 database table.
 * 
 */
@Entity
@Table(name="tseaidc03")
@NamedQuery(name="Tseaidc03.findAll", query="SELECT t FROM Tseaidc03 t")
public class Tseaidc03 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaidc03PK id;

	@Column(length=14)
	private String evntprcssrsultdpstyms;

	@Column(length=1)
	private String prcssrsultyn;

	public Tseaidc03() {
	}

	public Tseaidc03PK getId() {
		return this.id;
	}

	public void setId(Tseaidc03PK id) {
		this.id = id;
	}

	public String getEvntprcssrsultdpstyms() {
		return this.evntprcssrsultdpstyms;
	}

	public void setEvntprcssrsultdpstyms(String evntprcssrsultdpstyms) {
		this.evntprcssrsultdpstyms = evntprcssrsultdpstyms;
	}

	public String getPrcssrsultyn() {
		return this.prcssrsultyn;
	}

	public void setPrcssrsultyn(String prcssrsultyn) {
		this.prcssrsultyn = prcssrsultyn;
	}

}