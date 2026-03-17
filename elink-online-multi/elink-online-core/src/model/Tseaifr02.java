package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaifr02 database table.
 * 
 */
@Entity
@Table(name="tseaifr02")
@NamedQuery(name="Tseaifr02.findAll", query="SELECT t FROM Tseaifr02 t")
public class Tseaifr02 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=50)
	private String routname;

	@Column(length=3)
	private String adptrcd;

	@Column(length=1)
	private String layerdstcd;

	@Column(length=200)
	private String motivrouturiname;

	@Column(length=200)
	private String nonmotivrouturiname;

	public Tseaifr02() {
	}

	public String getRoutname() {
		return this.routname;
	}

	public void setRoutname(String routname) {
		this.routname = routname;
	}

	public String getAdptrcd() {
		return this.adptrcd;
	}

	public void setAdptrcd(String adptrcd) {
		this.adptrcd = adptrcd;
	}

	public String getLayerdstcd() {
		return this.layerdstcd;
	}

	public void setLayerdstcd(String layerdstcd) {
		this.layerdstcd = layerdstcd;
	}

	public String getMotivrouturiname() {
		return this.motivrouturiname;
	}

	public void setMotivrouturiname(String motivrouturiname) {
		this.motivrouturiname = motivrouturiname;
	}

	public String getNonmotivrouturiname() {
		return this.nonmotivrouturiname;
	}

	public void setNonmotivrouturiname(String nonmotivrouturiname) {
		this.nonmotivrouturiname = nonmotivrouturiname;
	}

}