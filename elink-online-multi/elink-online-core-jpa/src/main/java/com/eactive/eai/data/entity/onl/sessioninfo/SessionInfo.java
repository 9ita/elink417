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
@Table(name = "tseaism01")
@org.hibernate.annotations.Table(appliesTo = "tseaism01", comment = "세션정보")
public class SessionInfo extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique = true, nullable = false, length = 100)
	@Comment("로그인아이디")
	private String userid;

	@Column(name = "brn_cd", length = 10)
	@Comment("부서코드")
	private String brnCd;

	@Column(name = "brn_name", length = 200)
	@Comment("지점코드")
	private String brnName;

	@Column(name = "create_time", length = 14)
	@Comment("생성시간")
	private String createTime;

	@Column(name = "rofc_cd", length = 10)
	@Comment("메시지 코드")
	private String rofcCd;

	@Column(name = "session_id", length = 150)
	@Comment("세션ID")
	private String sessionId;

	@Column(name = "session_status", length = 10)
	@Comment("세션상태")
	private String sessionStatus;

	@Column(name = "terminal_id", length = 30)
	@Comment("터미널ID")
	private String terminalId;

	@Column(name = "user_name", length = 30)
	@Comment("사용자 이름")
	private String userName;

	@Column(name = "wsoc_instance", length = 30)
	@Comment("웹소켓 인스턴스")
	private String wsocInstance;

	@Column(name = "wsoc_remote_addr", length = 40)
	@Comment("웹소켓 원격IP")
	private String wsocRemoteAddr;

	@Column(name = "wsoc_session_status", length = 10)
	@Comment("웹소켓 세션상태")
	private String wsocSessionStatus;

	@Override
	public @NonNull String getId() {
		return userid;
	}

}
