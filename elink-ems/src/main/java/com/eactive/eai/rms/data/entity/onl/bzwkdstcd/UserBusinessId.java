package com.eactive.eai.rms.data.entity.onl.bzwkdstcd;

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
public class UserBusinessId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable = false, length = 20, name = "USERID")
	@Comment("사용자 ID")
	private String userId;

	@Column(nullable = false, length = 4, name = "EAIBZWKDSTCD")
	@Comment("업무코드")
	private String eaiBzwkDstcd;

}