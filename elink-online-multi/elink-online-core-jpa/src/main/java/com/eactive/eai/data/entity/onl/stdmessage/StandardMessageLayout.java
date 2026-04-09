package com.eactive.eai.data.entity.onl.stdmessage;

import java.time.LocalDateTime;
import java.util.Collection;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.annotation.CreatedBy;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@DynamicInsert
@DynamicUpdate
@Table(name = "std_msg_lout")
@org.hibernate.annotations.Table(appliesTo = "std_msg_lout", comment = "표준전문 레이아웃")
public class StandardMessageLayout extends AbstractEntity<String> {

	private static final long serialVersionUID = 1L;

	@Id
	@Column(name = "layout_name", unique = true, nullable = false, length = 500)
	private String layoutName;

	@Column(name = "layout_desc", length = 1000)
	private String layoutDesc;

	@Column(name = "writer_name", nullable = false, length = 1000)
	@CreatedBy
	private String writerName;

	@Column(name = "create_datetime", nullable = false)
	@CreationTimestamp
	private LocalDateTime createDatetime;

	@Column(name = "update_datetime", nullable = false)
	@UpdateTimestamp
	private LocalDateTime updateDatetime;

	@OneToMany(mappedBy = "standardMessageLayout", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("item_no")
	private Collection<StandardMessageLayoutItem> standardMessageLayoutItems;
	
	@Override
	public String getId() {
		return layoutName;
	}

}
