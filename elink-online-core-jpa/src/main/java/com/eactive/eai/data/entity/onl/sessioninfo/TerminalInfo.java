package com.eactive.eai.data.entity.onl.sessioninfo;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaism04")
@org.hibernate.annotations.Table(appliesTo = "tseaism04", comment = "단말정보")
public class TerminalInfo extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(name = "terminal_no", unique = true, nullable = false, length = 30)
	@Comment("단말번호")
	private String terminalNo;

	@Column(name = "brn_cd", length = 10)
	@Comment("부서코드")
	private String brnCd;

	@Column(name = "brn_name", length = 200)
	@Comment("부서명")
	private String brnName;

	@Column(name = "create_time", length = 14)
	@Comment("생성시간")
	private String createTime;

	@Column(name = "rofc_cd", length = 10)
	@Comment("ROFC번호")
	private String rofcCd;

	@Column(name = "soc_instance", length = 30)
	@Comment("소켓인스턴스")
	private String socInstance;

	@Column(name = "soc_remote_addr", length = 40)
	@Comment("소켓 원격IP")
	private String socRemoteAddr;

	@Column(name = "soc_session_status", length = 10)
	@Comment("소켓 세션상태")
	private String socSessionStatus;

	@Override
	public @NonNull String getId() {
		return terminalNo;
	}
}
