package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaihs02 database table.
 * 
 */
@Entity
@Table(name="tseaihs02")
@NamedQuery(name="Tseaihs02.findAll", query="SELECT t FROM Tseaihs02 t")
public class Tseaihs02 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaihs02PK id;

	@Column(length=8)
	private String eaimsgstorgymd;

	@Column(length=4000)
	private String msghdrctnt;

	public Tseaihs02() {
	}

	public Tseaihs02PK getId() {
		return this.id;
	}

	public void setId(Tseaihs02PK id) {
		this.id = id;
	}

	public String getEaimsgstorgymd() {
		return this.eaimsgstorgymd;
	}

	public void setEaimsgstorgymd(String eaimsgstorgymd) {
		this.eaimsgstorgymd = eaimsgstorgymd;
	}

	public String getMsghdrctnt() {
		return this.msghdrctnt;
	}

	public void setMsghdrctnt(String msghdrctnt) {
		this.msghdrctnt = msghdrctnt;
	}

}