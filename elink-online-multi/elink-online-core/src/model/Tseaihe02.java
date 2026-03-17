package model;

import java.io.Serializable;
import jakarta.persistence.*;
import java.math.BigDecimal;


/**
 * The persistent class for the tseaihe02 database table.
 * 
 */
@Entity
@Table(name="tseaihe02")
@NamedQuery(name="Tseaihe02.findAll", query="SELECT t FROM Tseaihe02 t")
public class Tseaihe02 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(length=1)
	private String bascrspnschngeonot;

	@Column(length=50)
	private String bascrspnschngmsgidname;

	@Column(length=20)
	private String bascrspnsmsgcmprctnt;

	@Column(length=1)
	private String chngeonot;

	@Column(length=50)
	private String chngmsgidname;

	@Column(length=20)
	private String cmpensvcprcssdsticname;

	@Column(nullable=false, length=30)
	private String eaisvcname;

	@Column(length=1)
	private String errrspnschngeonot;

	@Column(length=50)
	private String errrspnschngmsgidname;

	@Column(length=20)
	private String errrspnsmsgcmprctnt;

	@Column(length=1)
	private String flovryn;

	@Column(length=2)
	private String hdrctrldstcd;

	@Column(length=100)
	private String hdrrefclsname;

	private Integer nextsvcprcssno;

	@Column(length=50)
	private String outbndroutname;

	@Column(length=4)
	private String psvintfacdsticname;

	@Column(length=50)
	private String psvsysadptrbzwkgroupname;

	@Column(length=4)
	private String psvsysbzwkdstcd;

	@Column(length=12)
	private String psvsysidname;

	@Column(length=20)
	private String psvsyssvcdsticname;

	@Column(length=1000)
	private String restoption;

	@Column(length=1)
	private String suppldelyn;

	@Column(nullable=false)
	private Integer svcprcssno;

	@Column(length=2)
	private String timeoutcode;

	@Column(precision=10)
	private BigDecimal toutval;

	public Tseaihe02() {
	}

	public String getBascrspnschngeonot() {
		return this.bascrspnschngeonot;
	}

	public void setBascrspnschngeonot(String bascrspnschngeonot) {
		this.bascrspnschngeonot = bascrspnschngeonot;
	}

	public String getBascrspnschngmsgidname() {
		return this.bascrspnschngmsgidname;
	}

	public void setBascrspnschngmsgidname(String bascrspnschngmsgidname) {
		this.bascrspnschngmsgidname = bascrspnschngmsgidname;
	}

	public String getBascrspnsmsgcmprctnt() {
		return this.bascrspnsmsgcmprctnt;
	}

	public void setBascrspnsmsgcmprctnt(String bascrspnsmsgcmprctnt) {
		this.bascrspnsmsgcmprctnt = bascrspnsmsgcmprctnt;
	}

	public String getChngeonot() {
		return this.chngeonot;
	}

	public void setChngeonot(String chngeonot) {
		this.chngeonot = chngeonot;
	}

	public String getChngmsgidname() {
		return this.chngmsgidname;
	}

	public void setChngmsgidname(String chngmsgidname) {
		this.chngmsgidname = chngmsgidname;
	}

	public String getCmpensvcprcssdsticname() {
		return this.cmpensvcprcssdsticname;
	}

	public void setCmpensvcprcssdsticname(String cmpensvcprcssdsticname) {
		this.cmpensvcprcssdsticname = cmpensvcprcssdsticname;
	}

	public String getEaisvcname() {
		return this.eaisvcname;
	}

	public void setEaisvcname(String eaisvcname) {
		this.eaisvcname = eaisvcname;
	}

	public String getErrrspnschngeonot() {
		return this.errrspnschngeonot;
	}

	public void setErrrspnschngeonot(String errrspnschngeonot) {
		this.errrspnschngeonot = errrspnschngeonot;
	}

	public String getErrrspnschngmsgidname() {
		return this.errrspnschngmsgidname;
	}

	public void setErrrspnschngmsgidname(String errrspnschngmsgidname) {
		this.errrspnschngmsgidname = errrspnschngmsgidname;
	}

	public String getErrrspnsmsgcmprctnt() {
		return this.errrspnsmsgcmprctnt;
	}

	public void setErrrspnsmsgcmprctnt(String errrspnsmsgcmprctnt) {
		this.errrspnsmsgcmprctnt = errrspnsmsgcmprctnt;
	}

	public String getFlovryn() {
		return this.flovryn;
	}

	public void setFlovryn(String flovryn) {
		this.flovryn = flovryn;
	}

	public String getHdrctrldstcd() {
		return this.hdrctrldstcd;
	}

	public void setHdrctrldstcd(String hdrctrldstcd) {
		this.hdrctrldstcd = hdrctrldstcd;
	}

	public String getHdrrefclsname() {
		return this.hdrrefclsname;
	}

	public void setHdrrefclsname(String hdrrefclsname) {
		this.hdrrefclsname = hdrrefclsname;
	}

	public Integer getNextsvcprcssno() {
		return this.nextsvcprcssno;
	}

	public void setNextsvcprcssno(Integer nextsvcprcssno) {
		this.nextsvcprcssno = nextsvcprcssno;
	}

	public String getOutbndroutname() {
		return this.outbndroutname;
	}

	public void setOutbndroutname(String outbndroutname) {
		this.outbndroutname = outbndroutname;
	}

	public String getPsvintfacdsticname() {
		return this.psvintfacdsticname;
	}

	public void setPsvintfacdsticname(String psvintfacdsticname) {
		this.psvintfacdsticname = psvintfacdsticname;
	}

	public String getPsvsysadptrbzwkgroupname() {
		return this.psvsysadptrbzwkgroupname;
	}

	public void setPsvsysadptrbzwkgroupname(String psvsysadptrbzwkgroupname) {
		this.psvsysadptrbzwkgroupname = psvsysadptrbzwkgroupname;
	}

	public String getPsvsysbzwkdstcd() {
		return this.psvsysbzwkdstcd;
	}

	public void setPsvsysbzwkdstcd(String psvsysbzwkdstcd) {
		this.psvsysbzwkdstcd = psvsysbzwkdstcd;
	}

	public String getPsvsysidname() {
		return this.psvsysidname;
	}

	public void setPsvsysidname(String psvsysidname) {
		this.psvsysidname = psvsysidname;
	}

	public String getPsvsyssvcdsticname() {
		return this.psvsyssvcdsticname;
	}

	public void setPsvsyssvcdsticname(String psvsyssvcdsticname) {
		this.psvsyssvcdsticname = psvsyssvcdsticname;
	}

	public String getRestoption() {
		return this.restoption;
	}

	public void setRestoption(String restoption) {
		this.restoption = restoption;
	}

	public String getSuppldelyn() {
		return this.suppldelyn;
	}

	public void setSuppldelyn(String suppldelyn) {
		this.suppldelyn = suppldelyn;
	}

	public Integer getSvcprcssno() {
		return this.svcprcssno;
	}

	public void setSvcprcssno(Integer svcprcssno) {
		this.svcprcssno = svcprcssno;
	}

	public String getTimeoutcode() {
		return this.timeoutcode;
	}

	public void setTimeoutcode(String timeoutcode) {
		this.timeoutcode = timeoutcode;
	}

	public BigDecimal getToutval() {
		return this.toutval;
	}

	public void setToutval(BigDecimal toutval) {
		this.toutval = toutval;
	}

}