package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaims02 database table.
 * 
 */
@Entity
@Table(name="tseaims02")
@NamedQuery(name="Tseaims02.findAll", query="SELECT t FROM Tseaims02 t")
public class Tseaims02 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaims02PK id;

	@Column(length=50)
	private String refmsgidname;

	public Tseaims02() {
	}

	public Tseaims02PK getId() {
		return this.id;
	}

	public void setId(Tseaims02PK id) {
		this.id = id;
	}

	public String getRefmsgidname() {
		return this.refmsgidname;
	}

	public void setRefmsgidname(String refmsgidname) {
		this.refmsgidname = refmsgidname;
	}

}