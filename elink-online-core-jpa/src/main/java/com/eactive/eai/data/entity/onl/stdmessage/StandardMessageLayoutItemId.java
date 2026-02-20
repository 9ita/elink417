package com.eactive.eai.data.entity.onl.stdmessage;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import lombok.Data;

@Data

@Embeddable
public class StandardMessageLayoutItemId implements Serializable {

	private static final long serialVersionUID = 1L;

	@Column(name = "layout_name", nullable = false, length = 500)
	private String layoutName;

	@Column(name = "item_no", nullable = false)
	private int itemNo;

}
