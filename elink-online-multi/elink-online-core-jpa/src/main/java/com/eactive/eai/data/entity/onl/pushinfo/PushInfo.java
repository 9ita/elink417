package com.eactive.eai.data.entity.onl.pushinfo;

import java.io.Serializable;
import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaism02")
@org.hibernate.annotations.Table(appliesTo = "tseaism02", comment = "PUSH 정보")
public class PushInfo extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique = true, nullable = false, length = 150)
	@Comment("GUID")
	private String guid;

	@Column(name = "push_datetime", length = 14)
	@Comment("PUSH 발생시간")
	private String pushDatetime;

	@Column(name = "push_dvsn_cd", length = 1)
	@Comment("PUSH 구분코드")
	private String pushDvsnCd;

	@Column(name = "push_target", length = 1000)
	@Comment("PUSH 수신자리스트")
	private String pushTarget;

	@Column(name = "push_target_count", precision = 10)
	@Comment("PUSH 수신자수")
	@ColumnDefault("0")
	private BigDecimal pushTargetCount;
	
	@Override
	public @NonNull String getId() {
		return guid;
	}
}
