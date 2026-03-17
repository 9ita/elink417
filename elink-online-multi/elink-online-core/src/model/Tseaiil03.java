package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaiil03 database table.
 * 
 */
@Entity
@Table(name="tseaiil03")
@NamedQuery(name="Tseaiil03.findAll", query="SELECT t FROM Tseaiil03 t")
public class Tseaiil03 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable=false, length=3)
	private String chmnerrcd;

	@Column(nullable=false, length=100)
	private String chmnerrcdhanglname;

	public Tseaiil03() {
	}

	public String getChmnerrcd() {
		return this.chmnerrcd;
	}

	public void setChmnerrcd(String chmnerrcd) {
		this.chmnerrcd = chmnerrcd;
	}

	public String getChmnerrcdhanglname() {
		return this.chmnerrcdhanglname;
	}

	public void setChmnerrcdhanglname(String chmnerrcdhanglname) {
		this.chmnerrcdhanglname = chmnerrcdhanglname;
	}

}