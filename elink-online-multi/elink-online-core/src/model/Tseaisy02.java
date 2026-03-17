package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaisy02 database table.
 * 
 */
@Entity
@Table(name="tseaisy02")
@NamedQuery(name="Tseaisy02.findAll", query="SELECT t FROM Tseaisy02 t")
public class Tseaisy02 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(length=500)
	private String cloudrouterurl;

	@Column(length=300)
	private String eaisevrinstncname;

	@Column(length=50)
	private String eaisevrip;

	@Column(length=20)
	private String flovrsevrname;

	@Column(length=300)
	private String hostname;

	@Column(length=5)
	private String sevrlsnportname;

	public Tseaisy02() {
	}

	public String getCloudrouterurl() {
		return this.cloudrouterurl;
	}

	public void setCloudrouterurl(String cloudrouterurl) {
		this.cloudrouterurl = cloudrouterurl;
	}

	public String getEaisevrinstncname() {
		return this.eaisevrinstncname;
	}

	public void setEaisevrinstncname(String eaisevrinstncname) {
		this.eaisevrinstncname = eaisevrinstncname;
	}

	public String getEaisevrip() {
		return this.eaisevrip;
	}

	public void setEaisevrip(String eaisevrip) {
		this.eaisevrip = eaisevrip;
	}

	public String getFlovrsevrname() {
		return this.flovrsevrname;
	}

	public void setFlovrsevrname(String flovrsevrname) {
		this.flovrsevrname = flovrsevrname;
	}

	public String getHostname() {
		return this.hostname;
	}

	public void setHostname(String hostname) {
		this.hostname = hostname;
	}

	public String getSevrlsnportname() {
		return this.sevrlsnportname;
	}

	public void setSevrlsnportname(String sevrlsnportname) {
		this.sevrlsnportname = sevrlsnportname;
	}

}