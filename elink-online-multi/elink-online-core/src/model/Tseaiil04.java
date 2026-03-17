package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaiil04 database table.
 * 
 */
@Entity
@Table(name="tseaiil04")
@NamedQuery(name="Tseaiil04.findAll", query="SELECT t FROM Tseaiil04 t")
public class Tseaiil04 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=4)
	private String eaicardbzwkdstcd;

	@Column(length=4)
	private String eaibzwkdstcd;

	public Tseaiil04() {
	}

	public String getEaicardbzwkdstcd() {
		return this.eaicardbzwkdstcd;
	}

	public void setEaicardbzwkdstcd(String eaicardbzwkdstcd) {
		this.eaicardbzwkdstcd = eaicardbzwkdstcd;
	}

	public String getEaibzwkdstcd() {
		return this.eaibzwkdstcd;
	}

	public void setEaibzwkdstcd(String eaibzwkdstcd) {
		this.eaibzwkdstcd = eaibzwkdstcd;
	}

}