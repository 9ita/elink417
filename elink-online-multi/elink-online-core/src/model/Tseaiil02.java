package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaiil02 database table.
 * 
 */
@Entity
@Table(name="tseaiil02")
@NamedQuery(name="Tseaiil02.findAll", query="SELECT t FROM Tseaiil02 t")
public class Tseaiil02 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable=false, length=30)
	private String aplychngmsgfldname;

	@Column(nullable=false, length=50)
	private String bascrspnschngmsgidname;

	@Column(nullable=false, length=50)
	private String chngmsgidname;

	@Column(nullable=false, length=30)
	private String eaisvcname;

	@Column(nullable=false, length=50)
	private String errrspnschngmsgidname;

	@Column(nullable=false, length=10)
	private String psvintfacdsticname;

	public Tseaiil02() {
	}

	public String getAplychngmsgfldname() {
		return this.aplychngmsgfldname;
	}

	public void setAplychngmsgfldname(String aplychngmsgfldname) {
		this.aplychngmsgfldname = aplychngmsgfldname;
	}

	public String getBascrspnschngmsgidname() {
		return this.bascrspnschngmsgidname;
	}

	public void setBascrspnschngmsgidname(String bascrspnschngmsgidname) {
		this.bascrspnschngmsgidname = bascrspnschngmsgidname;
	}

	public String getChngmsgidname() {
		return this.chngmsgidname;
	}

	public void setChngmsgidname(String chngmsgidname) {
		this.chngmsgidname = chngmsgidname;
	}

	public String getEaisvcname() {
		return this.eaisvcname;
	}

	public void setEaisvcname(String eaisvcname) {
		this.eaisvcname = eaisvcname;
	}

	public String getErrrspnschngmsgidname() {
		return this.errrspnschngmsgidname;
	}

	public void setErrrspnschngmsgidname(String errrspnschngmsgidname) {
		this.errrspnschngmsgidname = errrspnschngmsgidname;
	}

	public String getPsvintfacdsticname() {
		return this.psvintfacdsticname;
	}

	public void setPsvintfacdsticname(String psvintfacdsticname) {
		this.psvintfacdsticname = psvintfacdsticname;
	}

}