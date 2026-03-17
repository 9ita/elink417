package com.eactive.eai.rms.data.entity.man.mmilog;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseairm26")
@org.hibernate.annotations.Table(appliesTo = "tseairm26", comment = "EIMS 배포 이력")
public class MMILog extends AbstractEntity<MMILogId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private MMILogId id;

	@Column(length = 5)
	@Comment("버전정보")
	private String verinfo;

	@Column(length = 1)
	@Comment("액션유형 (U:업로드, D:삭제)")
	private String actionType;

	@Column(length = 10)
	@Comment("배포자 ID")
	private String deployId;

	@Lob
	@Column
	@Comment("원본 데이터")
	private String content;

	@Column(length = 10)
	@Comment("처리결과코드")
	private String resultCd;

	@Column(length = 500)
	@Comment("처리결과메시지")
	private String resultMsg;

}
