package model;

import java.io.Serializable;
import jakarta.persistence.*;
import java.sql.Timestamp;


/**
 * The persistent class for the std_msg_lout_hist database table.
 * 
 */
@Entity
@Table(name="std_msg_lout_hist")
@NamedQuery(name="StdMsgLoutHist.findAll", query="SELECT s FROM StdMsgLoutHist s")
public class StdMsgLoutHist implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(name="operation_seq", unique=true, nullable=false)
	private Integer operationSeq;

	@Column(name="item_list_data", length=2147483647)
	private String itemListData;

	@Column(name="layout_desc", length=1000)
	private String layoutDesc;

	@Column(name="layout_name", nullable=false, length=500)
	private String layoutName;

	@Column(name="operation_datetime", nullable=false)
	private Timestamp operationDatetime;

	@Column(name="operation_type", nullable=false, length=100)
	private String operationType;

	@Column(name="operator_name", nullable=false, length=1000)
	private String operatorName;

	public StdMsgLoutHist() {
	}

	public Integer getOperationSeq() {
		return this.operationSeq;
	}

	public void setOperationSeq(Integer operationSeq) {
		this.operationSeq = operationSeq;
	}

	public String getItemListData() {
		return this.itemListData;
	}

	public void setItemListData(String itemListData) {
		this.itemListData = itemListData;
	}

	public String getLayoutDesc() {
		return this.layoutDesc;
	}

	public void setLayoutDesc(String layoutDesc) {
		this.layoutDesc = layoutDesc;
	}

	public String getLayoutName() {
		return this.layoutName;
	}

	public void setLayoutName(String layoutName) {
		this.layoutName = layoutName;
	}

	public Timestamp getOperationDatetime() {
		return this.operationDatetime;
	}

	public void setOperationDatetime(Timestamp operationDatetime) {
		this.operationDatetime = operationDatetime;
	}

	public String getOperationType() {
		return this.operationType;
	}

	public void setOperationType(String operationType) {
		this.operationType = operationType;
	}

	public String getOperatorName() {
		return this.operatorName;
	}

	public void setOperatorName(String operatorName) {
		this.operatorName = operatorName;
	}

}