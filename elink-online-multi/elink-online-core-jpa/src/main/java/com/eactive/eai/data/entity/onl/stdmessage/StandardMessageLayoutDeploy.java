package com.eactive.eai.data.entity.onl.stdmessage;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "std_msg_lout_deploy")
@org.hibernate.annotations.Table(appliesTo = "std_msg_lout_deploy", comment = "표준전문 레이아웃 배포목록")
public class StandardMessageLayoutDeploy extends AbstractEntity<String> {

	private static final long serialVersionUID = 1L;
	
	@Id
    @Column(name = "layout_name", nullable = false, length = 500)
    private String layoutName;

	@Override
	public String getId() {
		return layoutName;
	}

}
