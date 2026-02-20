package com.eactive.eai.data.entity.onl.messagekey;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaifr04")
@org.hibernate.annotations.Table(appliesTo = "tseaifr04", comment = "메시지키 추출 정보")
public class MessageKey extends AbstractEntity<MessageKeyId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	@OrderBy 
	private MessageKeyId id;

	@Column(length = 400)
	@Comment("업무필드명")
	private String bzwkfldname;

	@Column(length = 100)
	@Comment("클래스명")
	private String clsname;
	
	@Comment("필드길이")
	@ColumnDefault("0")
	private Integer msgfldlen;

	@Column(precision = 10)
	@Comment("필드시작위치")
	@ColumnDefault("0")
	private Integer msgfldstartsituval;

	@Column(length = 50)
	@Comment("정상값")
	private String nomalprcssctnt;
}
