package com.eactive.eai.data.entity.onl.transformer.transform;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;

import com.eactive.eai.data.converter.LocalDateTimeToStringConverter14;
import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaitr01")
@org.hibernate.annotations.Table(appliesTo = "tseaitr01", comment = "변환 마스터")
public class TransformEntity extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique = true, nullable = false, length = 50)
	@Comment("변환명")
	private String cnvsnname;

	@Column(length = 4000)
	@Comment("변환설명")
	private String cnvsndesc;

	@Column(length = 16)
	@Comment("최종수정시각")
	@Convert(converter = LocalDateTimeToStringConverter14.class)
	@LastModifiedDate
	private LocalDateTime lastamndhms;

	@Column(length = 20)
	@Comment("담당자")
	@LastModifiedBy
	private String author;

	@Column(length = 1)
	@Comment("EAI서버구분코드")
	private String eaisevrdstcd;

	@Column(length = 1)
	@Comment("변경관리상태구분코드")
	private String modfimgtstusdstcd;

	@Column(length = 1)
	@Comment("사용여부")
	@ColumnDefault("'1'")
	private String useyn;

	@Column(length = 5)
	@Comment("버전정보")
	@ColumnDefault("'00000'")
	private String verinfo;

	@Override
	public @NonNull String getId() {
		return cnvsnname;
	}

	@OneToMany(mappedBy = "transformEntity", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<TransformTypeEntity> transformTypeEntities;

	@OneToMany(mappedBy = "transformEntity", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("cnvsnitemserno, cnvsnrsultitempathname")
	private List<TransformItemEntity> transformItemEntities;

}