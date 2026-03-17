package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaitl02 database table.
 * 
 */
@Entity
@Table(name="tseaitl02")
@NamedQuery(name="Tseaitl02.findAll", query="SELECT t FROM Tseaitl02 t")
public class Tseaitl02 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaitl02PK id;

	@Column(length=1)
	private String eaictrlnamedstcd;

	@Column(length=12)
	private String eaiosidinsticd;

	@Column(length=20)
	private String eaisevrinstncname;

	@Column(length=30)
	private String eaisvcname;

	public Tseaitl02() {
	}

	public Tseaitl02PK getId() {
		return this.id;
	}

	public void setId(Tseaitl02PK id) {
		this.id = id;
	}

	public String getEaictrlnamedstcd() {
		return this.eaictrlnamedstcd;
	}

	public void setEaictrlnamedstcd(String eaictrlnamedstcd) {
		this.eaictrlnamedstcd = eaictrlnamedstcd;
	}

	public String getEaiosidinsticd() {
		return this.eaiosidinsticd;
	}

	public void setEaiosidinsticd(String eaiosidinsticd) {
		this.eaiosidinsticd = eaiosidinsticd;
	}

	public String getEaisevrinstncname() {
		return this.eaisevrinstncname;
	}

	public void setEaisevrinstncname(String eaisevrinstncname) {
		this.eaisevrinstncname = eaisevrinstncname;
	}

	public String getEaisvcname() {
		return this.eaisvcname;
	}

	public void setEaisvcname(String eaisvcname) {
		this.eaisvcname = eaisvcname;
	}

}