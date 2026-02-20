package com.eactive.eai.data.entity.onl.logger;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.MappedSuperclass;

import org.hibernate.annotations.Comment;

import com.eactive.eai.data.RollingTable;
import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@MappedSuperclass
public class EAIErrorLog extends AbstractEntity<EAIErrorLogId> implements Serializable, RollingTable {

	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private EAIErrorLogId id;

	@Column(length = 30)
	@Comment("EAI서비스명")
	private String eaisvcname;

	@Column(length = 50)
	@Comment("기동시스템어댑터업무그룹명")
	private String gstatsysadptrbzwkgroupname;

	@Column(length = 50)
	@Comment("수동시스템어댑터업무그룹명")
	private String psvsysadptrbzwkgroupname;

	@Column(length = 12)
	@Comment("EAI에러코드")
	private String eaierrcd;

	@Column(length = 4000)
	@Comment("EAI에러내용")
	private String eaierrctnt;

	@Column(length = 300)
	@Comment("EAI서버인스턴스명")
	private String eaisevrinstncname;

	@Column(length = 17)
	@Comment("메시지처리일시")
	private String msgprcssyms;

	@Column(length = 3)
	@Comment("EAI그룹회사코드")
	private String eaigroupcodstcd;

	@Column(length = 300)
	@Comment("")
	private String lgingsysid;

	@Column(length = 12)
	@Comment("")
	private String rspnserrcdname;

}