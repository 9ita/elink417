package com.eactive.eai.rms.data.entity.man.monitoringProperty;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import org.hibernate.annotations.Comment;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

@Embeddable
public class MonitoringPropertyId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable = false, length = 50)
	@Comment("프라퍼티그룹명")
	private String prptyGroupName;

	@Column(nullable = false, length = 100)
	@Comment("프라퍼티명")
	private String prptyName;

}
