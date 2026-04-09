package com.eactive.eai.data.entity.onl.stdmessage;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.TableGenerator;

import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@DynamicInsert
@DynamicUpdate
@Table(name = "std_msg_lout_hist")
@org.hibernate.annotations.Table(appliesTo = "std_msg_lout_hist", comment = "표준전문 레이아웃 히스토리")
public class StandardMessageLayoutHistory extends AbstractEntity<Integer> {

	private static final long serialVersionUID = 1L;

	@Id
	@TableGenerator(name = "StandardMessageLayoutHistory", table = "TSEAISQ01", initialValue = 1, allocationSize = 1 )
	@GeneratedValue(strategy = GenerationType.TABLE, generator = "StandardMessageLayoutHistory")
	@Column(name = "operation_seq", nullable = false)
	private int operationSeq;

	@Column(name = "layout_name", length = 500, nullable = false)
	private String layoutName;
	@Column(name = "layout_desc", length = 1000)
	private String layoutDesc;
	@Column(name = "operation_type", length = 100, nullable = false)
	private String operationType;

	@CreatedBy
	@Column(name = "operator_name", length = 1000, nullable = false)
	private String operatorName;

	@CreatedDate
	@Column(name = "operation_datetime", nullable = false)
	private LocalDateTime operationDatetime;
	
//	@Lob
	//@Column(name = "item_list_data") // for oracle
	@Column(name = "item_list_data", columnDefinition = "TEXT")
	private String itemListData;

	@Override
	public @NonNull Integer getId() {
		return operationSeq;
	}

}
