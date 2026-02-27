package com.eactive.eai.data.entity.onl.stdmessage;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import org.hibernate.annotations.Comment;
import org.springframework.data.annotation.LastModifiedDate;

import com.eactive.eai.data.converter.LocalDateTimeToStringConverter17;
import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaihs04")
@org.hibernate.annotations.Table(appliesTo = "tseaihs04", comment = "내부표준전문 매핑정보")
public class StandardMessageInfo extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique = true, nullable = false, length = 200)
	@Comment("비표준메시지 서비스키")
	private String bzwksvckeyname;

	@Column(length = 40)
	@Comment("서비스코드")
	private String eaisvcname;

	@Column(length = 24)
	@Comment("EAI거래코드")
	private String eaitranname;

	@Column(length = 1)
	@Comment("송수신구분코드")
	private String eaisendrecv;

	@Column(length = 1)
	@Comment("내외부구분코드")
	private String eaidirection;

	@Column(length = 1)
	@Comment("EAI서버기능구분코드")
	private String eaisevrdstcd;

	@Column(length = 1)
	@Comment("수정상태구분코드")
	private String modfimgtstusdstcd;

	@Column(length = 17)
	@Comment("최종수정시간")
	@Convert(converter = LocalDateTimeToStringConverter17.class)
	@LastModifiedDate
	private LocalDateTime eailastamndyms;

	@Override
	public @NonNull String getId() {
		return bzwksvckeyname;
	}

	@OneToMany(mappedBy = "standardMessageInfo", cascade = CascadeType.ALL)
	private List<StandardMessageItem> standardMessageItems;
}
