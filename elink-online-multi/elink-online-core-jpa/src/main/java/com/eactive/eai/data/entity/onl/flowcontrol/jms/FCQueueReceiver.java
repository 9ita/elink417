package com.eactive.eai.data.entity.onl.flowcontrol.jms;

import java.io.Serializable;
import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaiqm02")
@org.hibernate.annotations.Table(appliesTo = "tseaiqm02", comment = "비동기큐 리스너")
public class FCQueueReceiver extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique = true, nullable = false, length = 100)
	@Comment("큐수신자")
	private String quercvername;

	@Column(length = 1)
	@Comment("기본큐수신자여부")
	private String bascquercveryn;

	@Column(length = 300)
	@Comment("서버인스턴스명")
	private String eaisevrinstncname;

	@Column(length = 100)
	@Comment("비동기거래에러큐명")
	private String nonsyncztranobstclquename;

	@Column(length = 100)
	@Comment("비동기거래큐명")
	private String nonsyncztranquename;

	@Column(length = 1000)
	@Comment("큐메시지선택내용")
	private String quemsgselctctnt;

	@Column(precision = 10)
	@Comment("큐수신자수")
	@ColumnDefault("0")
	private BigDecimal quercvercnt;

	@Column(length = 200)
	@Comment("큐설명")
	private String quercverdtalsctnt;

	@Column(precision = 10)
	@Comment("에러 발생 delay시간")
	@ColumnDefault("0")
	private BigDecimal senddlayttmval;

	@Comment("에러큐 retry수")
	@ColumnDefault("0")
	private Integer sendretralnotms;

	@Override
	public @NonNull String getId() {
		return quercvername;
	}
}
