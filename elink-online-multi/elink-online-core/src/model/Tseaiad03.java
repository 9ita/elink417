package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaiad03 database table.
 * 
 */
@Entity
@Table(name="tseaiad03")
@NamedQuery(name="Tseaiad03.findAll", query="SELECT t FROM Tseaiad03 t")
public class Tseaiad03 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=3)
	private String adptrcd;

	@Column(length=50)
	private String adptrname;

	public Tseaiad03() {
	}

	public String getAdptrcd() {
		return this.adptrcd;
	}

	public void setAdptrcd(String adptrcd) {
		this.adptrcd = adptrcd;
	}

	public String getAdptrname() {
		return this.adptrname;
	}

	public void setAdptrname(String adptrname) {
		this.adptrname = adptrname;
	}

}