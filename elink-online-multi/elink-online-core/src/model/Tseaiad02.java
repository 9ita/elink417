package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaiad02 database table.
 * 
 */
@Entity
@Table(name="tseaiad02")
@NamedQuery(name="Tseaiad02.findAll", query="SELECT t FROM Tseaiad02 t")
public class Tseaiad02 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaiad02PK id;

	@Column(length=200)
	private String adptrdesc;

	@Column(length=300)
	private String eaisevrinstncname;

	@Column(length=100)
	private String lstnerclsname;

	@Column(length=50)
	private String prptygroupname;

	@Column(length=100)
	private String testclsname;

	public Tseaiad02() {
	}

	public Tseaiad02PK getId() {
		return this.id;
	}

	public void setId(Tseaiad02PK id) {
		this.id = id;
	}

	public String getAdptrdesc() {
		return this.adptrdesc;
	}

	public void setAdptrdesc(String adptrdesc) {
		this.adptrdesc = adptrdesc;
	}

	public String getEaisevrinstncname() {
		return this.eaisevrinstncname;
	}

	public void setEaisevrinstncname(String eaisevrinstncname) {
		this.eaisevrinstncname = eaisevrinstncname;
	}

	public String getLstnerclsname() {
		return this.lstnerclsname;
	}

	public void setLstnerclsname(String lstnerclsname) {
		this.lstnerclsname = lstnerclsname;
	}

	public String getPrptygroupname() {
		return this.prptygroupname;
	}

	public void setPrptygroupname(String prptygroupname) {
		this.prptygroupname = prptygroupname;
	}

	public String getTestclsname() {
		return this.testclsname;
	}

	public void setTestclsname(String testclsname) {
		this.testclsname = testclsname;
	}

}