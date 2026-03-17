package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaicm02 database table.
 * 
 */
@Entity
@Table(name="tseaicm02")
@NamedQuery(name="Tseaicm02.findAll", query="SELECT t FROM Tseaicm02 t")
public class Tseaicm02 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=50)
	private String prptygroupname;

	@Column(length=200)
	private String prptygroupdesc;

	public Tseaicm02() {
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