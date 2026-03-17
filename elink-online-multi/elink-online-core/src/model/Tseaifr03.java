package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaifr03 database table.
 * 
 */
@Entity
@Table(name="tseaifr03")
@NamedQuery(name="Tseaifr03.findAll", query="SELECT t FROM Tseaifr03 t")
public class Tseaifr03 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaifr03PK id;

	@Column(length=200)
	private String bzwkfldname;

	@Column(length=17)
	private String eailastamndyms;

	@Column(length=1)
	private String eaisevrdstcd;

	@Column(length=1)
	private String modfimgtstusdstcd;

	@Column(length=3)
	private String msgdstcd;

	public Tseaifr03() {
	}

	public Tseaifr03PK getId() {
		return this.id;
	}

	public void setId(Tseaifr03PK id) {
		this.id = id;
	}

	public String getBzwkfldname() {
		return this.bzwkfldname;
	}

	public void setBzwkfldname(String bzwkfldname) {
		this.bzwkfldname = bzwkfldname;
	}

	public String getEailastamndyms() {
		return this.eailastamndyms;
	}

	public void setEailastamndyms(String eailastamndyms) {
		this.eailastamndyms = eailastamndyms;
	}

	public String getEaisevrdstcd() {
		return this.eaisevrdstcd;
	}

	public void setEaisevrdstcd(String eaisevrdstcd) {
		this.eaisevrdstcd = eaisevrdstcd;
	}

	public String getModfimgtstusdstcd() {
		return this.modfimgtstusdstcd;
	}

	public void setModfimgtstusdstcd(String modfimgtstusdstcd) {
		this.modfimgtstusdstcd = modfimgtstusdstcd;
	}

	public String getMsgdstcd() {
		return this.msgdstcd;
	}

	public void setMsgdstcd(String msgdstcd) {
		this.msgdstcd = msgdstcd;
	}

}