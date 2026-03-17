package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseairm06 database table.
 * 
 */
@Entity
@Table(name="tseairm06")
@NamedQuery(name="Tseairm06.findAll", query="SELECT t FROM Tseairm06 t")
public class Tseairm06 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseairm06PK id;

	@Column(length=1)
	private String savetype;

	public Tseairm06() {
	}

	public Tseairm06PK getId() {
		return this.id;
	}

	public void setId(Tseairm06PK id) {
		this.id = id;
	}

	public String getSavetype() {
		return this.savetype;
	}

	public void setSavetype(String savetype) {
		this.savetype = savetype;
	}

}