package com.eactive.eai.data.entity.onl.adapter;

import java.io.Serializable;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import org.hibernate.annotations.Comment;
import org.hibernate.envers.AuditOverride;
import org.hibernate.envers.Audited;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseaiad02")
@org.hibernate.annotations.Table(appliesTo = "tseaiad02", comment = "어뎁터 정보")
@Audited
public class Adapter extends AbstractEntity<AdapterId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	@AuditOverride(name = "id", isAudited = true)
    private AdapterId id;

	@Column(length = 300)
	@Comment("EAI 서버인스턴스 명")
	private String eaisevrinstncname;

	@Column(length = 100)
	@Comment("리스너 클래스 명")
	private String lstnerclsname;

	@Column(length = 100)
	@Comment("테스트 클래스 명")
	private String testclsname;

	@Column(length = 50)
	@Comment("프라퍼티 그룹 명")
	private String prptygroupname;

	@Column(length = 200)
	@Comment("어댑터 설명")
	private String adptrdesc;

	@ManyToOne
	@JoinColumn(name = "ADPTRBZWKGROUPNAME", insertable = false, updatable = false)
	@ToString.Exclude
	private AdapterGroup adapterGroup;

	@OneToOne(cascade = CascadeType.ALL, optional = true, fetch = FetchType.LAZY)
	@JoinColumn(name = "PRPTYGROUPNAME", insertable = false, updatable = false)
	@ToString.Exclude
	private AdapterPropGroup adapterPropGroup;
}