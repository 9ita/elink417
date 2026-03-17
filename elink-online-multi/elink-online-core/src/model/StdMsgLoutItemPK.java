package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the std_msg_lout_item database table.
 * 
 */
@Embeddable
public class StdMsgLoutItemPK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(name="layout_name", unique=true, nullable=false, length=500)
	private String layoutName;

	@Column(name="item_no", unique=true, nullable=false)
	private Integer itemNo;

	public StdMsgLoutItemPK() {
	}
	public String getLayoutName() {
		return this.layoutName;
	}
	public void setLayoutName(String layoutName) {
		this.layoutName = layoutName;
	}
	public Integer getItemNo() {
		return this.itemNo;
	}
	public void setItemNo(Integer itemNo) {
		this.itemNo = itemNo;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof StdMsgLoutItemPK)) {
			return false;
		}
		StdMsgLoutItemPK castOther = (StdMsgLoutItemPK)other;
		return 
			this.layoutName.equals(castOther.layoutName)
			&& this.itemNo.equals(castOther.itemNo);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.layoutName.hashCode();
		hash = hash * prime + this.itemNo.hashCode();
		
		return hash;
	}
}