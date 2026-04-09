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
@Table(name = "tseaimx06")
@org.hibernate.annotations.Table(appliesTo = "tseaimx06", comment = "梨꾨꼸 ?먮윭肄붾뱶")
public class ChannelErrorCode extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique = true, nullable = false, length = 36)
	@Comment("?쒖??ㅻ쪟肄붾뱶ID")
	private String OBJ_ID;

	@Column(length = 10)
	@Comment("?쒖??ㅻ쪟肄붾뱶")
	private String STD_ERR_CD;

	@Column(length = 3)
	@Comment("?몄뼱援щ텇肄붾뱶")
	private String ERR_TLG_LAN_DSCD;

	@Column(length = 1)
	@Comment("?ㅻ쪟?좏삎肄붾뱶")
	private String ERR_TP_CD;

	@Column(length = 4)
	@Comment("梨꾨꼸?좏삎肄붾뱶")
	private String CHNL_TP_CD;

	@Column(length = 1)
	@Comment("梨꾨꼸肄붾뱶?ъ슜?щ?")
	private String ERR_CD_US_YN;

	@Column(length = 10)
	@Comment("梨꾨꼸?ㅻ쪟肄붾뱶")
	private String CHNL_ERR_CD;
	@Column(length = 3)
	@Comment("梨꾨꼸?몃?肄붾뱶")
	private String CHNL_DTLS_CLCD;

	@Column(length = 200)
	@Comment("梨꾨꼸?ㅻ쪟硫붿떆吏?댁슜")
	private String CHNL_ERR_MSG_CTS;

	@Column(length = 10)
	@Comment("?먮윭肄붾뱶?곸슜?쇱옄")
	private String ERR_CD_APL_DT;

	@Column(length = 36)
	@Comment("梨꾨꼸?ㅻ쪟肄붾뱶?쁎BJ_ID")
	private String CHNL_ID;

	@Column(length = 10)
	@Comment("議곗튂肄붾뱶")
	private String ACTN_CD;

	@Column(length = 36)
	@Comment("議곗튂肄붾뱶??OBJ_ID")
	private String OF_ACTN_CD;

	@Column(name = "CHNG_DTTM", nullable = false)
	@CreationTimestamp
	private LocalDateTime createDatetime;

	@Column(length = 1)
	@Comment("??젣?щ?")
	private String DEL_YN;

	@Column(name = "MOD_DTTM", nullable = false)
	@UpdateTimestamp
	private LocalDateTime updateDatetime;

	@Override
	public @NonNull String getId() {
		return OBJ_ID;
	}
}
