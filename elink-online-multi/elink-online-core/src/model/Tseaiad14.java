package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaiad14 database table.
 * 
 */
@Entity
@Table(name="tseaiad14")
@NamedQuery(name="Tseaiad14.findAll", query="SELECT t FROM Tseaiad14 t")
public class Tseaiad14 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=50)
	private String prptygroupname;

	@Column(length=200)
	private String prptygroupdesc;

	public Tseaiad14() {
	}

	public String getPrptygroupname() {
		return this.prptygroupname;
	}

	public void setPrptygroupname(String prptygroupname) {
		this.prptygroupname = prptygroupname;
	}

	public String getPrptygroupdesc() {
		return this.prptygroupdesc;
	}

	public void setPrptygroupdesc(String prptygroupdesc) {
		this.prptygroupdesc = prptygroupdesc;
	}

}