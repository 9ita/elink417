package com.eactive.eai.data.entity.onl.logger;

import com.eactive.eai.data.entity.AbstractEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.Comment;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@DynamicInsert
@DynamicUpdate
@Table(name = "http_adapter_extra_log")
@org.hibernate.annotations.Table(appliesTo = "http_adapter_extra_log", comment = "http 헤더 로그")
public class HttpAdapterExtraLog extends AbstractEntity<HttpAdapterExtraLogId> {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private HttpAdapterExtraLogId id;

	@Column(name = "adapter_group_name", nullable = false, length = 500)
	@Comment("어댑터 그룹 명")
	private String adapterGroupName;

	@Column(name = "adapter_name", length = 500)
	@Comment("어댑터 명")
	private String adapterName;

	@Column(name = "url", length = 2000)
	@Comment("요청 혹은 응답 URL")
	private String url;

	@Column(name = "http_method", length = 100)
	@Comment("요청 혹은 응답 Method")
	private String httpMethod;

	@Column(name = "http_status")
	@Comment("HTTP 응답 상태 코드(200,404,500...)")
	private Integer httpStatus;

	@Lob
	@Column(name = "header_content",columnDefinition = "TEXT") // oracle 적용시 주석 처리
	private String headerContent;

}
