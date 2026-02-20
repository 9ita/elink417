package com.eactive.eai.data.entity.onl.messagekey;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import org.hibernate.annotations.Comment;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

@Embeddable
public class MessageKeyId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable = false, length = 50)
	@Comment("어댑터명")
	private String adptrbzwkgroupname;

	@Column(nullable = false, length = 3)
	@Comment("메시지유형")
	private String msgdstcd;

	@Column(nullable = false, length = 1)
	@Comment("기능구분")
	private String iodstcd;

	@Column(nullable = false)
	@Comment("메시지키 그룹")
	private Integer groupinorno;

	@Column(nullable = false)
	@Comment("필드처리 순번")
	private Integer fldprcssno;
}
