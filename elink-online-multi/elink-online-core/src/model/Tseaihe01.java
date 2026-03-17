package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaihe01 database table.
 * 
 */
@Entity
@Table(name="tseaihe01")
@NamedQuery(name="Tseaihe01.findAll", query="SELECT t FROM Tseaihe01 t")
public class Tseaihe01 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(length=20)
	private String author;

	@Column(length=50)
	private String dmnderrchngidname;

	@Column(length=50)
	private String dmnderrfldname;

	@Column(length=4)
	private String eaibzwkdstcd;

	@Column(length=3)
	private String eaigroupcocd;

	@Column(length=17)
	private String eailastamndyms;

	@Column(length=1)
	private String eaisevrdstcd;

	@Column(length=400)
	private String eaisvcdesc;

	@Column(nullable=false, length=30)
	private String eaisvcname;

	@Column(length=30)
	private String erreaisvcname;

	@Column(length=5)
	private String extbizcd;

	@Column(length=50)
	private String flowctrlroutname;

	@Column(length=50)
	private String gstatsysadptrbzwkgroupname;

	@Column(length=1)
	private String internalexternaldvcd;

	@Column(length=6)
	private String intgradsticname;

	@Column(length=1)
	private String modfimgtstusdstcd;

	@Column(length=200)
	private String refkey;

	@Column(length=50)
	private String rspnserrchngidname;

	@Column(length=50)
	private String rspnserrfldname;

	private Integer sevrloglvelno;

	@Column(length=1)
	private String svcbfclmnlogyn;

	@Column(length=1)
	private String svchmseonot;

	private Integer svcloglvelno;

	@Column(length=4)
	private String svcmotivusedstcd;

	@Column(length=10)
	private String svcprcesdsticname;

	@Column(length=1)
	private String trantype;

	@Column(length=20)
	private String txid;

	@Column(length=1)
	private String useyn;

	@Column(length=5)
	private String verinfo;

	public Tseaihe01() {
	}

	public String getAuthor() {
		return this.author;
	}

	public void setAuthor(String author) {
		this.author = author;
	}

	public String getDmnderrchngidname() {
		return this.dmnderrchngidname;
	}

	public void setDmnderrchngidname(String dmnderrchngidname) {
		this.dmnderrchngidname = dmnderrchngidname;
	}

	public String getDmnderrfldname() {
		return this.dmnderrfldname;
	}

	public void setDmnderrfldname(String dmnderrfldname) {
		this.dmnderrfldname = dmnderrfldname;
	}

	public String getEaibzwkdstcd() {
		return this.eaibzwkdstcd;
	}

	public void setEaibzwkdstcd(String eaibzwkdstcd) {
		this.eaibzwkdstcd = eaibzwkdstcd;
	}

	public String getEaigroupcocd() {
		return this.eaigroupcocd;
	}

	public void setEaigroupcocd(String eaigroupcocd) {
		this.eaigroupcocd = eaigroupcocd;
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

	public String getErreaisvcname() {
		return this.erreaisvcname;
	}

	public void setErreaisvcname(String erreaisvcname) {
		this.erreaisvcname = erreaisvcname;
	}

	public String getExtbizcd() {
		return this.extbizcd;
	}

	public void setExtbizcd(String extbizcd) {
		this.extbizcd = extbizcd;
	}

	public String getFlowctrlroutname() {
		return this.flowctrlroutname;
	}

	public void setFlowctrlroutname(String flowctrlroutname) {
		this.flowctrlroutname = flowctrlroutname;
	}

	public String getGstatsysadptrbzwkgroupname() {
		return this.gstatsysadptrbzwkgroupname;
	}

	public void setGstatsysadptrbzwkgroupname(String gstatsysadptrbzwkgroupname) {
		this.gstatsysadptrbzwkgroupname = gstatsysadptrbzwkgroupname;
	}

	public String getInternalexternaldvcd() {
		return this.internalexternaldvcd;
	}

	public void setInternalexternaldvcd(String internalexternaldvcd) {
		this.internalexternaldvcd = internalexternaldvcd;
	}

	public String getIntgradsticname() {
		return this.intgradsticname;
	}

	public void setIntgradsticname(String intgradsticname) {
		this.intgradsticname = intgradsticname;
	}

	public String getModfimgtstusdstcd() {
		return this.modfimgtstusdstcd;
	}

	public void setModfimgtstusdstcd(String modfimgtstusdstcd) {
		this.modfimgtstusdstcd = modfimgtstusdstcd;
	}

	public String getRefkey() {
		return this.refkey;
	}

	public void setRefkey(String refkey) {
		this.refkey = refkey;
	}

	public String getRspnserrchngidname() {
		return this.rspnserrchngidname;
	}

	public void setRspnserrchngidname(String rspnserrchngidname) {
		this.rspnserrchngidname = rspnserrchngidname;
	}

	public String getRspnserrfldname() {
		return this.rspnserrfldname;
	}

	public void setRspnserrfldname(String rspnserrfldname) {
		this.rspnserrfldname = rspnserrfldname;
	}

	public Integer getSevrloglvelno() {
		return this.sevrloglvelno;
	}

	public void setSevrloglvelno(Integer sevrloglvelno) {
		this.sevrloglvelno = sevrloglvelno;
	}

	public String getSvcbfclmnlogyn() {
		return this.svcbfclmnlogyn;
	}

	public void setSvcbfclmnlogyn(String svcbfclmnlogyn) {
		this.svcbfclmnlogyn = svcbfclmnlogyn;
	}

	public String getSvchmseonot() {
		return this.svchmseonot;
	}

	public void setSvchmseonot(String svchmseonot) {
		this.svchmseonot = svchmseonot;
	}

	public Integer getSvcloglvelno() {
		return this.svcloglvelno;
	}

	public void setSvcloglvelno(Integer svcloglvelno) {
		this.svcloglvelno = svcloglvelno;
	}

	public String getSvcmotivusedstcd() {
		return this.svcmotivusedstcd;
	}

	public void setSvcmotivusedstcd(String svcmotivusedstcd) {
		this.svcmotivusedstcd = svcmotivusedstcd;
	}

	public String getSvcprcesdsticname() {
		return this.svcprcesdsticname;
	}

	public void setSvcprcesdsticname(String svcprcesdsticname) {
		this.svcprcesdsticname = svcprcesdsticname;
	}

	public String getTrantype() {
		return this.trantype;
	}

	public void setTrantype(String trantype) {
		this.trantype = trantype;
	}

	public String getTxid() {
		return this.txid;
	}

	public void setTxid(String txid) {
		this.txid = txid;
	}

	public String getUseyn() {
		return this.useyn;
	}

	public void setUseyn(String useyn) {
		this.useyn = useyn;
	}

	public String getVerinfo() {
		return this.verinfo;
	}

	public void setVerinfo(String verinfo) {
		this.verinfo = verinfo;
	}

}