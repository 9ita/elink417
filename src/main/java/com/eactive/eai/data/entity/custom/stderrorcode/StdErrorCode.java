package com.eactive.eai.data.entity.custom.stderrorcode;

import java.io.Serializable;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.Comment;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaimx03")
@org.hibernate.annotations.Table(appliesTo = "tseaimx03", comment = "표준전문 에러코드")
public class StdErrorCode extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique = true, nullable = false, length = 36)
	@Comment("표준오류코드ID")
	private String OBJ_ID;

	@Column(length = 1)
	@Comment("표준오류코드여부")
	private String STD_ERR_CD_YN;

	@Column(length = 10)
	@Comment("표준오류코드")
	private String ERR_CD;

	@Column(length = 10)
	@Comment("ASIS오류코드")
	private String STSY_ERR_CD;

	@Column(length = 3)
	@Comment("언어구분코드")
	private String ERR_TLG_LAN_DSCD;

	@Column(length = 1)
	@Comment("메시지구분")
	private String MSG_DIT;

	@Column(length = 1)
	@Comment("오류유형코드")
	private String ERR_TP_CD;

	@Column(length = 1)
	@Comment("오류코드사용여부")
	private String ERR_CD_US_YN;

	@Column(length = 1)
	@Comment("부적정메시지여부")
	private String IPT_MSG_CD_YN;

	@Column(length = 200)
	@Comment("오류메시지내용")
	private String ISD_ERR_CAS_CTS;

	@Column(length = 200)
	@Comment("고객메시지오류원인내용")
	private String OSD_ERR_CAS_CTS;

	@Column(length = 10)
	@Comment("에러코드적용일자")
	private String ERR_CD_APL_DT;

	@Column(length = 10)
	@Comment("조치코드")
	private String ACTN_CD;

	@Column(length = 36)
	@Comment("조치코드의 OBJ_ID")
	private String OF_ACTN_CD;

	@Column(name = "CHNG_DTTM", nullable = false)
	@CreationTimestamp
	private LocalDateTime createDatetime;

	@Column(length = 1)
	@Comment("삭제여부")
	private String DEL_YN;

	@Column(name = "MOD_DTTM", nullable = false)
	@UpdateTimestamp
	private LocalDateTime updateDatetime;

	@Override
	public @NonNull String getId() {
		return OBJ_ID;
	}

}