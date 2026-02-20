package com.eactive.eai.data.entity.onl.transformer.layout;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Comment;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@NoArgsConstructor
@RequiredArgsConstructor

@Entity
@Table(name = "tseaitr08")
@org.hibernate.annotations.Table(appliesTo = "tseaitr08", comment = "변환 레이아웃 항목")
public class LayoutItemEntity extends AbstractEntity<LayoutItemEntityId> implements Serializable {

	private static final long serialVersionUID = 1L;

	@NonNull
	@EmbeddedId
	@EqualsAndHashCode.Include
	private LayoutItemEntityId id;

	@Comment("레이아웃항목ID명")
	@ColumnDefault("0")
	private Integer loutitemidname;

	@Comment("부모레이아웃항목ID명")
	@ColumnDefault("0")
	private Integer parntloutitemidname;

	@Column(length = 400)
	@Comment("레이아웃항목설명")
	private String loutitemdesc;

	@Comment("레이아웃항목노드유형ID명")
	@ColumnDefault("0")
	private Integer loutitemnodeptrnidname;

	@Comment("레이아웃항목유형ID명")
	@ColumnDefault("0")
	private Integer loutitemptrnidname;

	@Column(length = 200)
	@Comment("레이아웃항목경로명")
	private String loutitempathname;

	@Comment("레이아웃항목길이수")
	@ColumnDefault("0")
	private Integer loutitemlencnt;

	@Column(length = 200)
	@Comment("레이아웃항목참조정보")
	private String loutitemrefinfo;

	@Column(length = 200)
	@Comment("레이아웃항목참조정보2")
	private String loutitemrefinfo2;

	@Column(length = 5)
	@Comment("레이아웃항목발생유형구분코드")
	private String loutitemoccurptrndstcd;

	@Comment("레이아웃항목최대발생건수")
	@ColumnDefault("0")
	private Integer loutitemmaxoccurnoitm;

	@Comment("레이아웃항목최소발생건수")
	@ColumnDefault("0")
	private Integer loutitemminoccurnoitm;

	@Column(length = 200)
	@Comment("레이아웃항목기본값")
	private String loutitembascval;

	@Column(length = 1)
	@Comment("레이아웃항목마스크여부")
	private String loutitemmskyn;

	@Comment("depth")
	@ColumnDefault("0")
	private Integer loutdptcnt;

	@Comment("소수점길이")
	@ColumnDefault("0")
	private Integer decptlencnt;

	@Column(length = 20)
	@Comment("데이터타입")
	private String loutitemrefptrnidname;

	@Column(precision = 10)
	@Comment("레이아웃항목마스크길이")
	@ColumnDefault("0")
	private Integer loutitemmasklength;

	@Column(precision = 10)
	@Comment("마스킹위치")
	private Integer loutitemmaskoffset;

	@Column(length = 20)
	@Comment("국제화")
	private String multilang;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "LOUTNAME", insertable = false, updatable = false )
	@ToString.Exclude
	private LayoutEntity layoutEntity;

}