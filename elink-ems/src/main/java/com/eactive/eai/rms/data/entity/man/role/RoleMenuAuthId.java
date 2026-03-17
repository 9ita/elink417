package com.eactive.eai.rms.data.entity.man.role;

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
public class RoleMenuAuthId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable = false, length = 40)
	@Comment("역할ID")
	private String roleId;

	@Column(nullable = false, length = 40)
	@Comment("메뉴ID")
	private String menuId;

   @Column(nullable = false, length = 40)
   @Comment("표현 서비스타입")
   private String serviceType;

}
