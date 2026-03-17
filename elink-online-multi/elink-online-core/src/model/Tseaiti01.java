package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaiti01 database table.
 * 
 */
@Entity
@Table(name="tseaiti01")
@NamedQuery(name="Tseaiti01.findAll", query="SELECT t FROM Tseaiti01 t")
public class Tseaiti01 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=30)
	private String eaictrlname;

	@Column(length=17)
	private String ctrlprcssyms;

	@Column(length=100)
	private String eaictrldsticctnt;

	@Column(length=1)
	private String eaictrlnamedstcd;

	@Column(length=8)
	private String tranctrlprcssname;

	public Tseaiti01() {
	}

	public String getEaictrlname() {
		return this.eaictrlname;
	}

	public void setEaictrlname(String eaictrlname) {
		this.eaictrlname = eaictrlname;
	}

	public String getCtrlprcssyms() {
		return this.ctrlprcssyms;
	}

	public void setCtrlprcssyms(String ctrlprcssyms) {
		this.ctrlprcssyms = ctrlprcssyms;
	}

	public String getEaictrldsticctnt() {
		return this.eaictrldsticctnt;
	}

	public void setEaictrldsticctnt(String eaictrldsticctnt) {
		this.eaictrldsticctnt = eaictrldsticctnt;
	}

	public String getEaictrlnamedstcd() {
		return this.eaictrlnamedstcd;
	}

	public void setEaictrlnamedstcd(String eaictrlnamedstcd) {
		this.eaictrlnamedstcd = eaictrlnamedstcd;
	}

	public String getTranctrlprcssname() {
		return this.tranctrlprcssname;
	}

	public void setTranctrlprcssname(String tranctrlprcssname) {
		this.tranctrlprcssname = tranctrlprcssname;
	}

}