package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaicl01 database table.
 * 
 */
@Entity
@Table(name="tseaicl01")
@NamedQuery(name="Tseaicl01.findAll", query="SELECT t FROM Tseaicl01 t")
public class Tseaicl01 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaicl01PK id;

	@Column(length=50)
	private String modfiafeaisevrname;

	@Column(length=50)
	private String modfibfeaisevrname;

	public Tseaicl01() {
	}

	public Tseaicl01PK getId() {
		return this.id;
	}

	public void setId(Tseaicl01PK id) {
		this.id = id;
	}

	public String getModfiafeaisevrname() {
		return this.modfiafeaisevrname;
	}

	public void setModfiafeaisevrname(String modfiafeaisevrname) {
		this.modfiafeaisevrname = modfiafeaisevrname;
	}

	public String getModfibfeaisevrname() {
		return this.modfibfeaisevrname;
	}

	public void setModfibfeaisevrname(String modfibfeaisevrname) {
		this.modfibfeaisevrname = modfibfeaisevrname;
	}

}