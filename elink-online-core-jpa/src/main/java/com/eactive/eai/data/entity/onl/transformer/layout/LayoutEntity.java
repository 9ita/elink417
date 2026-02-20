package com.eactive.eai.data.entity.onl.transformer.layout;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;

import com.eactive.eai.data.converter.LocalDateTimeToStringConverter16;
import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)

@Entity
@Table(name = "tseaitr07")
@org.hibernate.annotations.Table(appliesTo = "tseaitr07", comment = "변환 레이아웃")
public class LayoutEntity extends AbstractEntity<String> implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@EqualsAndHashCode.Include
	@Column(unique = true, nullable = false, length = 50)
	@Comment("레이아웃 명")
	private String loutname;

	@Column(length = 20)
	@Comment("레이아웃 유형 명")
	private String loutptrnname;

	@Column(length = 4000)
	@Comment("레이아웃 설명")
	private String loutdesc;

	@Column(length = 16)
	@Comment("최종 수정 시각")
	@Convert(converter = LocalDateTimeToStringConverter16.class)
	@LastModifiedDate
	private LocalDateTime lastamndhms;

	@Column(length = 4)
	@Comment("업무구분명(코드)")
	private String eaibzwkdstcd;

	@Column(length = 50)
	@Comment("어플리케이션명")
	private String uapplname;

	@Column(length = 50)
	@Comment("시스템인터페이스명")
	private String sysintfacname;

	@Column(length = 20)
	@Comment("작성자")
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
		return loutname;
	}
	
	@OneToMany(mappedBy = "layoutEntity", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("loutitemidname")
	private List<LayoutItemEntity> layoutItemEntities;
	
	@OneToOne
	@JoinColumn(name = "loutptrnname", insertable = false, updatable = false)
	private LayoutTypeEntity layoutTypeEntity;

}