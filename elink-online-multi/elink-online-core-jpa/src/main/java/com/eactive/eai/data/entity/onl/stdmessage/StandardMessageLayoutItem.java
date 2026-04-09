package com.eactive.eai.data.entity.onl.stdmessage;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@DynamicInsert
@DynamicUpdate
@Table(name = "std_msg_lout_item")
@org.hibernate.annotations.Table(appliesTo = "std_msg_lout_item", comment = "표준전문 레이아웃 항목")
public class StandardMessageLayoutItem extends AbstractEntity<StandardMessageLayoutItemId> implements Serializable {

	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private StandardMessageLayoutItemId id;

	@Column(name = "item_name", nullable = false, length = 500)
	private String itemName;

	@Column(name = "item_desc", nullable = false, length = 1000)
	private String itemDesc;

	@Column(name = "item_level", nullable = false)
	private int itemLevel;

	@Column(name = "item_type", nullable = false)
	@ColumnDefault("2")
	private int itemType;

	@Column(name = "array_size", nullable = false)
	@ColumnDefault("1")
	private int arraySize;

	@Column(name = "field_type", nullable = false)
	@ColumnDefault("1")
	private int fieldType;

	@Column(name = "data_length")
	private int dataLength;

	@Column(name = "data_type", nullable = false)
	@ColumnDefault("1")
	private int dataType;

	@Column(name = "ref_field_path", length = 1000)
	private String refFieldPath;

	@Column(name = "ref_value", length = 1000)
	private String refValue;

	@Column(name = "default_value", length = 1000)
	private String defaultValue;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "LAYOUT_NAME", insertable = false, updatable = false)
	@ToString.Exclude
	private StandardMessageLayout standardMessageLayout;
}
