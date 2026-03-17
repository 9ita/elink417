package com.eactive.eai.rms.data.entity.man.monitoringCode;

import java.io.Serializable;
import java.time.LocalDateTime;

import jakarta.persistence.Cacheable;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;

import com.eactive.eai.data.converter.LocalDateTimeToStringConverter14;
import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Cacheable
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
@Entity
@Table(name = "tseairm28")
@org.hibernate.annotations.Table(appliesTo = "tseairm28", comment = "monitoring 코드")
public class MonitoringCode extends AbstractEntity<MonitoringCodeId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private MonitoringCodeId id;

	@Column(nullable = false, length = 100)
	@Comment("코드명")
	private String codeName;

	@Column(length = 50)
	@Comment("extra 1")
	private String ext1;

	@Column(length = 50)
	@Comment("extra 2")
	private String ext2;

	@Column(length = 50)
	@Comment("extra 3")
	private String ext3;

	@Column(length = 50)
	@Comment("extra 4")
	private String ext4;

	@Column(length = 50)
	@Comment("extra 5")
	private String ext5;

	@Column(length = 50)
	@Comment("상위 코드")
	private String parentCode;

	@Column(length = 50)
	@Comment("상위 코드 그룹")
	private String parentCodeGroup;

	@Column(nullable = false, precision = 10)
	@Comment("정렬순서")
	private Integer seq;

	@Column(nullable = false, length = 8)
	@Comment("생성자")
	@CreatedBy
	private String createBy;

	@Column(nullable = false, length = 14)
	@Comment("생성 일시")
	@CreatedDate
	@Convert(converter = LocalDateTimeToStringConverter14.class)
	private LocalDateTime createOn;
	
	@Column(nullable = false, length = 8)
	@Comment("수정자")
	@LastModifiedBy
	private String updateBy;

	@Column(nullable = false, length = 14)
	@Comment("수정 일시")
	@Convert(converter = LocalDateTimeToStringConverter14.class)
	@LastModifiedDate
	private LocalDateTime updateOn;

	@Column(nullable = false, length = 1)
	@Comment("사용여부")
	private String useYn;

	@ManyToOne
	@JoinColumn(name = "codeGroup", insertable = false, updatable = false)
	@ToString.Exclude
	private MonitoringCodeGroup monitoringCodeGroup;

}