package model;

import java.io.Serializable;
import jakarta.persistence.*;
import java.math.BigDecimal;


/**
 * The persistent class for the tseaism02 database table.
 * 
 */
@Entity
@Table(name="tseaism02")
@NamedQuery(name="Tseaism02.findAll", query="SELECT t FROM Tseaism02 t")
public class Tseaism02 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable=false, length=150)
	private String guid;

	@Column(name="push_datetime", length=14)
	private String pushDatetime;

	@Column(name="push_dvsn_cd", length=1)
	private String pushDvsnCd;

	@Column(name="push_target", length=1000)
	private String pushTarget;

	@Column(name="push_target_count", precision=10)
	private BigDecimal pushTargetCount;

	public Tseaism02() {
	}

	public String getGuid() {
		return this.guid;
	}

	public void setGuid(String guid) {
		this.guid = guid;
	}

	public String getPushDatetime() {
		return this.pushDatetime;
	}

	public void setPushDatetime(String pushDatetime) {
		this.pushDatetime = pushDatetime;
	}

	public String getPushDvsnCd() {
		return this.pushDvsnCd;
	}

	public void setPushDvsnCd(String pushDvsnCd) {
		this.pushDvsnCd = pushDvsnCd;
	}

	public String getPushTarget() {
		return this.pushTarget;
	}

	public void setPushTarget(String pushTarget) {
		this.pushTarget = pushTarget;
	}

	public BigDecimal getPushTargetCount() {
		return this.pushTargetCount;
	}

	public void setPushTargetCount(BigDecimal pushTargetCount) {
		this.pushTargetCount = pushTargetCount;
	}

}