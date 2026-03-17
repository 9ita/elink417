package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaism01 database table.
 * 
 */
@Entity
@Table(name="tseaism01")
@NamedQuery(name="Tseaism01.findAll", query="SELECT t FROM Tseaism01 t")
public class Tseaism01 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=30)
	private String userid;

	@Column(name="brn_cd", length=10)
	private String brnCd;

	@Column(name="brn_name", length=200)
	private String brnName;

	@Column(name="create_time", length=14)
	private String createTime;

	@Column(name="rofc_cd", length=10)
	private String rofcCd;

	@Column(name="session_id", length=150)
	private String sessionId;

	@Column(name="session_status", length=10)
	private String sessionStatus;

	@Column(name="terminal_id", length=30)
	private String terminalId;

	@Column(name="user_name", length=30)
	private String userName;

	@Column(name="wsoc_instance", length=30)
	private String wsocInstance;

	@Column(name="wsoc_remote_addr", length=40)
	private String wsocRemoteAddr;

	@Column(name="wsoc_session_status", length=10)
	private String wsocSessionStatus;

	public Tseaism01() {
	}

	public String getUserid() {
		return this.userid;
	}

	public void setUserid(String userid) {
		this.userid = userid;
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

	public String getSessionId() {
		return this.sessionId;
	}

	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}

	public String getSessionStatus() {
		return this.sessionStatus;
	}

	public void setSessionStatus(String sessionStatus) {
		this.sessionStatus = sessionStatus;
	}

	public String getTerminalId() {
		return this.terminalId;
	}

	public void setTerminalId(String terminalId) {
		this.terminalId = terminalId;
	}

	public String getUserName() {
		return this.userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getWsocInstance() {
		return this.wsocInstance;
	}

	public void setWsocInstance(String wsocInstance) {
		this.wsocInstance = wsocInstance;
	}

	public String getWsocRemoteAddr() {
		return this.wsocRemoteAddr;
	}

	public void setWsocRemoteAddr(String wsocRemoteAddr) {
		this.wsocRemoteAddr = wsocRemoteAddr;
	}

	public String getWsocSessionStatus() {
		return this.wsocSessionStatus;
	}

	public void setWsocSessionStatus(String wsocSessionStatus) {
		this.wsocSessionStatus = wsocSessionStatus;
	}

}