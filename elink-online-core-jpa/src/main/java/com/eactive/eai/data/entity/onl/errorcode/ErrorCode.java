package com.eactive.eai.data.entity.onl.errorcode;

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
@Table(name = "tseaims01")
@org.hibernate.annotations.Table(appliesTo = "tseaims01", comment = "에러코드 정보")
public class ErrorCode extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique = true, nullable = false, length = 12)
	@Comment("메시지 코드")
	private String msg;

	@Column(length = 400)
	@Comment("메시지 텍스트")
	private String msgctnt;
	
	@Column(length = 400)
	@Comment("조치 방법")
	private String treatmatrctnt;
	
	@Override
	public @NonNull String getId() {
		return msg;
	}

}