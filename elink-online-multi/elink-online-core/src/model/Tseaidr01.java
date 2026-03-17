package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaidr01 database table.
 * 
 */
@Entity
@Table(name="tseaidr01")
@NamedQuery(name="Tseaidr01.findAll", query="SELECT t FROM Tseaidr01 t")
public class Tseaidr01 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaidr01PK id;

	@Column(length=15)
	private String mcitrancd;

	@Column(length=100)
	private String screnname;

	public Tseaidr01() {
	}

	public Tseaidr01PK getId() {
		return this.id;
	}

	public void setId(Tseaidr01PK id) {
		this.id = id;
	}

	public String getMcitrancd() {
		return this.mcitrancd;
	}

	public void setMcitrancd(String mcitrancd) {
		this.mcitrancd = mcitrancd;
	}

	public String getScrenname() {
		return this.screnname;
	}

	public void setScrenname(String screnname) {
		this.screnname = screnname;
	}

}