package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseairm14 database table.
 * 
 */
@Entity
@Table(name="tseairm14")
@NamedQuery(name="Tseairm14.findAll", query="SELECT t FROM Tseairm14 t")
public class Tseairm14 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseairm14PK id;

	@Column(length=50)
	private String eaiinstitestctnt;

	@Column(nullable=false, length=1)
	private String eaiinstitestyn;

	public Tseairm14() {
	}

	public Tseairm14PK getId() {
		return this.id;
	}

	public void setId(Tseairm14PK id) {
		this.id = id;
	}

	public String getEaiinstitestctnt() {
		return this.eaiinstitestctnt;
	}

	public void setEaiinstitestctnt(String eaiinstitestctnt) {
		this.eaiinstitestctnt = eaiinstitestctnt;
	}

	public String getEaiinstitestyn() {
		return this.eaiinstitestyn;
	}

	public void setEaiinstitestyn(String eaiinstitestyn) {
		this.eaiinstitestyn = eaiinstitestyn;
	}

}