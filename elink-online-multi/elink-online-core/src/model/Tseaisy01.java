package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaisy01 database table.
 * 
 */
@Entity
@Table(name="tseaisy01")
@NamedQuery(name="Tseaisy01.findAll", query="SELECT t FROM Tseaisy01 t")
public class Tseaisy01 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=12)
	private String sysdomnname;

	@Column(length=400)
	private String sysdomndesc;

	public Tseaisy01() {
	}

	public String getSysdomnname() {
		return this.sysdomnname;
	}

	public void setSysdomnname(String sysdomnname) {
		this.sysdomnname = sysdomnname;
	}

	public String getSysdomndesc() {
		return this.sysdomndesc;
	}

	public void setSysdomndesc(String sysdomndesc) {
		this.sysdomndesc = sysdomndesc;
	}

}