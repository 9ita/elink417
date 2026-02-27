package com.eactive.eai.data.entity.onl.restrict;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name="tseaiti01")
@org.hibernate.annotations.Table(appliesTo = "tseaiti01", comment = "거래통제 정보")
public class RestrictInfo extends AbstractEntity<String> implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=30)
	@Comment("EAI통제명")
	private String eaictrlname;

	@Column(length=1)
	@Comment("EAI통제명구분코드")
	private String eaictrlnamedstcd;
	
	@Column(length=100)
	@Comment("EAI통제구분내용")
	private String eaictrldsticctnt;

	@Column(length=17)
	@Comment("통제처리일시")
	private String ctrlprcssyms;

	@Column(length=8)
	@Comment("거래제어처리명")
	private String tranctrlprcssname;

	@Override
	public @NonNull String getId() {
		return eaictrlname;
	}
}
