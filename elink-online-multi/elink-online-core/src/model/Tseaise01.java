package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaise01 database table.
 * 
 */
@Entity
@Table(name="tseaise01")
@NamedQuery(name="Tseaise01.findAll", query="SELECT t FROM Tseaise01 t")
public class Tseaise01 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable=false, length=200)
	private String eaisvcdesc;

	@Column(nullable=false, length=30)
	private String eaisvcname;

	@Column(nullable=false, length=50)
	private String gstatsysadptrbzwkgroupname;

	@Column(nullable=false, length=30)
	private String instiname;

	@Column(nullable=false, length=30)
	private String kbbzwkrsempname;

	@Column(nullable=false, length=50)
	private String psvsysadptrbzwkgroupname;

	@Column(nullable=false, length=15)
	private String recvtranname;

	public Tseaise01() {
	}

	public String getEaisvcdesc() {
		return this.eaisvcdesc;
	}

	public void setEaisvcdesc(String eaisvcdesc) {
		this.eaisvcdesc = eaisvcdesc;
	}

	public String getEaisvcname() {
		return this.eaisvcname;
	}

	public void setEaisvcname(String eaisvcname) {
		this.eaisvcname = eaisvcname;
	}

	public String getGstatsysadptrbzwkgroupname() {
		return this.gstatsysadptrbzwkgroupname;
	}

	public void setGstatsysadptrbzwkgroupname(String gstatsysadptrbzwkgroupname) {
		this.gstatsysadptrbzwkgroupname = gstatsysadptrbzwkgroupname;
	}

	public String getInstiname() {
		return this.instiname;
	}

	public void setInstiname(String instiname) {
		this.instiname = instiname;
	}

	public String getKbbzwkrsempname() {
		return this.kbbzwkrsempname;
	}

	public void setKbbzwkrsempname(String kbbzwkrsempname) {
		this.kbbzwkrsempname = kbbzwkrsempname;
	}

	public String getPsvsysadptrbzwkgroupname() {
		return this.psvsysadptrbzwkgroupname;
	}

	public void setPsvsysadptrbzwkgroupname(String psvsysadptrbzwkgroupname) {
		this.psvsysadptrbzwkgroupname = psvsysadptrbzwkgroupname;
	}

	public String getRecvtranname() {
		return this.recvtranname;
	}

	public void setRecvtranname(String recvtranname) {
		this.recvtranname = recvtranname;
	}

}