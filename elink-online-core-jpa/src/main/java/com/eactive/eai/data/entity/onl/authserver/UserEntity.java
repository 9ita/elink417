package com.eactive.eai.data.entity.onl.authserver;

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
@Table(name = "tseaiau02")
@org.hibernate.annotations.Table(appliesTo = "tseaiau02", comment = "사용자 정보")
public class UserEntity extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique = true, nullable = false, length = 100)
	@Comment("사용자ID")
	private String userid;

	@Column(length = 256)
	@Comment("권한")
	private String authorities;

	@Column(length = 100)
	@Comment("이메일주소")
	private String email;

	@Column(length = 50)
	@Comment("휴대폰번호")
	private String mobile;

	@Column(length = 8)
	@Comment("수정인")
	private String modifiedby;

	@Column(length = 14)
	@Comment("수정일시")
	private String modifiedon;

	@Column(length = 50)
	@Comment("사용자명")
	private String name;

	@Column(length = 256)
	@Comment("부점코드")
	private String organizationid;

	@Column(length = 256)
	@Comment("비밀번호")
	private String password;

	@Column(length = 20)
	@Comment("상태")
	private String status;

	@Column(length = 2)
	@Comment("사용자유형")
	private String usertype;

	@Override
	public @NonNull String getId() {
		return userid;
	}
}
