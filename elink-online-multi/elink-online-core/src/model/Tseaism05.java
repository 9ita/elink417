package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaism05 database table.
 * 
 */
@Entity
@Table(name="tseaism05")
@NamedQuery(name="Tseaism05.findAll", query="SELECT t FROM Tseaism05 t")
public class Tseaism05 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=40)
	private String historyid;

	@Column(length=1000)
	private String body;

	@Column(length=38)
	private String guid;

	@Column(length=10)
	private String historydstcd;

	@Column(length=1)
	private String rspnsrsltdvsn;

	@Column(length=20)
	private String trantime;

	@Column(length=20)
	private String userid;

	@Column(length=40)
	private String uuid;

	public Tseaism05() {
	}

	public String getHistoryid() {
		return this.historyid;
	}

	public void setHistoryid(String historyid) {
		this.historyid = historyid;
	}

	public String getBody() {
		return this.body;
	}

	public void setBody(String body) {
		this.body = body;
	}

	public String getGuid() {
		return this.guid;
	}

	public void setGuid(String guid) {
		this.guid = guid;
	}

	public String getHistorydstcd() {
		return this.historydstcd;
	}

	public void setHistorydstcd(String historydstcd) {
		this.historydstcd = historydstcd;
	}

	public String getRspnsrsltdvsn() {
		return this.rspnsrsltdvsn;
	}

	public void setRspnsrsltdvsn(String rspnsrsltdvsn) {
		this.rspnsrsltdvsn = rspnsrsltdvsn;
	}

	public String getTrantime() {
		return this.trantime;
	}

	public void setTrantime(String trantime) {
		this.trantime = trantime;
	}

	public String getUserid() {
		return this.userid;
	}

	public void setUserid(String userid) {
		this.userid = userid;
	}

	public String getUuid() {
		return this.uuid;
	}

	public void setUuid(String uuid) {
		this.uuid = uuid;
	}

}