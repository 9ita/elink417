package com.eactive.eai.data.entity.onl.duplication;

import java.io.Serializable;

import jakarta.persistence.*;

import org.hibernate.annotations.Comment;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "duplication_guid_data")
@org.hibernate.annotations.Table(appliesTo = "duplication_guid_data", comment = "guid 중복 데이터(히스토리성)")
public class DuplicationGuidData extends AbstractEntity<DuplicationGuidDataId> {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private DuplicationGuidDataId id;
	
	@Column(name = "channel_code", nullable = false, length = 3)
	@Comment("채널코드")
	private String channel_code;

	@Column(name = "guid", nullable = false, length = 500)
	@Comment("트랜잭션 별 Unique ID")
	private String guid;

	@Column(name = "instance_name", nullable = false, length = 300)
	@Comment("인스턴스명")
	private String instance_name;

	@Column(name = "eaisvcname", nullable = true, length = 30)
	@Comment("EAI서비스명")
	private String eaisvcname;

	@Column(name = "encode", nullable = true, length = 10)
	@Comment("엔코드")
	private String encode;

	//@Column(name = "biz_data", nullable = true)
	@Column(name = "biz_data", nullable = true, columnDefinition = "TEXT")
	@Comment("업무데이터")
	@Lob
	private String biz_data;

}