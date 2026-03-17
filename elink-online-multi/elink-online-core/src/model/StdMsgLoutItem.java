package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the std_msg_lout_item database table.
 * 
 */
@Entity
@Table(name="std_msg_lout_item")
@NamedQuery(name="StdMsgLoutItem.findAll", query="SELECT s FROM StdMsgLoutItem s")
public class StdMsgLoutItem implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private StdMsgLoutItemPK id;

	@Column(name="array_size", nullable=false)
	private Integer arraySize;

	@Column(name="data_length")
	private Integer dataLength;

	@Column(name="data_type", nullable=false)
	private Integer dataType;

	@Column(name="default_value", length=1000)
	private String defaultValue;

	@Column(name="field_type", nullable=false)
	private Integer fieldType;

	@Column(name="item_desc", nullable=false, length=1000)
	private String itemDesc;

	@Column(name="item_level", nullable=false)
	private Integer itemLevel;

	@Column(name="item_name", nullable=false, length=500)
	private String itemName;

	@Column(name="item_type", nullable=false)
	private Integer itemType;

	@Column(name="ref_field_path", length=1000)
	private String refFieldPath;

	@Column(name="ref_value", length=1000)
	private String refValue;

	public StdMsgLoutItem() {
	}

	public StdMsgLoutItemPK getId() {
		return this.id;
	}

	public void setId(StdMsgLoutItemPK id) {
		this.id = id;
	}

	public Integer getArraySize() {
		return this.arraySize;
	}

	public void setArraySize(Integer arraySize) {
		this.arraySize = arraySize;
	}

	public Integer getDataLength() {
		return this.dataLength;
	}

	public void setDataLength(Integer dataLength) {
		this.dataLength = dataLength;
	}

	public Integer getDataType() {
		return this.dataType;
	}

	public void setDataType(Integer dataType) {
		this.dataType = dataType;
	}

	public String getDefaultValue() {
		return this.defaultValue;
	}

	public void setDefaultValue(String defaultValue) {
		this.defaultValue = defaultValue;
	}

	public Integer getFieldType() {
		return this.fieldType;
	}

	public void setFieldType(Integer fieldType) {
		this.fieldType = fieldType;
	}

	public String getItemDesc() {
		return this.itemDesc;
	}

	public void setItemDesc(String itemDesc) {
		this.itemDesc = itemDesc;
	}

	public Integer getItemLevel() {
		return this.itemLevel;
	}

	public void setItemLevel(Integer itemLevel) {
		this.itemLevel = itemLevel;
	}

	public String getItemName() {
		return this.itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public Integer getItemType() {
		return this.itemType;
	}

	public void setItemType(Integer itemType) {
		this.itemType = itemType;
	}

	public String getRefFieldPath() {
		return this.refFieldPath;
	}

	public void setRefFieldPath(String refFieldPath) {
		this.refFieldPath = refFieldPath;
	}

	public String getRefValue() {
		return this.refValue;
	}

	public void setRefValue(String refValue) {
		this.refValue = refValue;
	}

}