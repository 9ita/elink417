package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaism03 database table.
 * 
 */
@Entity
@Table(name="tseaism03")
@NamedQuery(name="Tseaism03.findAll", query="SELECT t FROM Tseaism03 t")
public class Tseaism03 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(name="error_content", length=4000)
	private String errorContent;

	@Column(nullable=false, length=150)
	private String guid;

	@Column(name="instance_id", length=30)
	private String instanceId;

	@Column(name="push_datetime", length=14)
	private String pushDatetime;

	@Column(name="push_result", length=10)
	private String pushResult;

	@Column(name="session_id", length=150)
	private String sessionId;

	@Column(length=30)
	private String userid;

	@Column(name="wsoc_remote_addr", length=40)
	private String wsocRemoteAddr;

	public Tseaism03() {
	}

	public String getErrorContent() {
		return this.errorContent;
	}

	public void setErrorContent(String errorContent) {
		this.errorContent = errorContent;
	}

	public String getGuid() {
		return this.guid;
	}

	public void setGuid(String guid) {
		this.guid = guid;
	}

	public String getInstanceId() {
		return this.instanceId;
	}

	public void setInstanceId(String instanceId) {
		this.instanceId = instanceId;
	}

	public String getPushDatetime() {
		return this.pushDatetime;
	}

	public void setPushDatetime(String pushDatetime) {
		this.pushDatetime = pushDatetime;
	}

	public String getPushResult() {
		return this.pushResult;
	}

	public void setPushResult(String pushResult) {
		this.pushResult = pushResult;
	}

	public String getSessionId() {
		return this.sessionId;
	}

	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}

	public String getUserid() {
		return this.userid;
	}

	public void setUserid(String userid) {
		this.userid = userid;
	}

	public String getWsocRemoteAddr() {
		return this.wsocRemoteAddr;
	}

	public void setWsocRemoteAddr(String wsocRemoteAddr) {
		this.wsocRemoteAddr = wsocRemoteAddr;
	}

}