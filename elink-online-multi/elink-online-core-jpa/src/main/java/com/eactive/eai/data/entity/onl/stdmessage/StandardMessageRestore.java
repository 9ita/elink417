package com.eactive.eai.data.entity.onl.stdmessage;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name="tseaihs02")
@org.hibernate.annotations.Table(appliesTo = "tseaihs02", comment = "내부표준전문 복원정보")
public class StandardMessageRestore extends AbstractEntity<StandardMessageRestoreId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	@Comment("비표준메시지 서비스키")
	private StandardMessageRestoreId id;

	@Column(length=4000)
	@Comment("표준메시지헤더")
	private String msghdrctnt;
	
	@Column(length=8)
	@Comment("저장일시")
	private String eaimsgstorgymd;	
}
