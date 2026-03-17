package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaism04 database table.
 * 
 */
@Entity
@Table(name="tseaism04")
@NamedQuery(name="Tseaism04.findAll", query="SELECT t FROM Tseaism04 t")
public class Tseaism04 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(name="terminal_no", unique=true, nullable=false, length=30)
	private String terminalNo;

	@Column(name="brn_cd", length=10)
	private String brnCd;

	@Column(name="brn_name", length=200)
	private String brnName;

	@Column(name="create_time", length=14)
	private String createTime;

	@Column(name="rofc_cd", length=10)
	private String rofcCd;

	@Column(name="soc_instance", length=30)
	private String socInstance;

	@Column(name="soc_remote_addr", length=40)
	private String socRemoteAddr;

	@Column(name="soc_session_status", length=10)
	private String socSessionStatus;

	public Tseaism04() {
	}

	public String getTerminalNo() {
		return this.terminalNo;
	}

	public void setTerminalNo(String terminalNo) {
		this.terminalNo = terminalNo;
	}

	public String getBrnCd() {
		return this.brnCd;
	}

	public void setBrnCd(String brnCd) {
		this.brnCd = brnCd;
	}

	public String getBrnName() {
		return this.brnName;
	}

	public void setBrnName(String brnName) {
		this.brnName = brnName;
	}

	public String getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(String createTime) {
		this.createTime = createTime;
	}

	public String getRofcCd() {
		return this.rofcCd;
	}

	public void setRofcCd(String rofcCd) {
		this.rofcCd = rofcCd;
	}

	public String getSocInstance() {
		return this.socInstance;
	}

	public void setSocInstance(String socInstance) {
		this.socInstance = socInstance;
	}

	public String getSocRemoteAddr() {
		return this.socRemoteAddr;
	}

	public void setSocRemoteAddr(String socRemoteAddr) {
		this.socRemoteAddr = socRemoteAddr;
	}

	public String getSocSessionStatus() {
		return this.socSessionStatus;
	}

	public void setSocSessionStatus(String socSessionStatus) {
		this.socSessionStatus = socSessionStatus;
	}

}