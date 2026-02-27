package com.eactive.eai.data.entity.onl.adapter;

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
public class AdapterId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable = false, length = 50)
	@Comment("어댑터 업무그룹명")
	private String adptrbzwkgroupname;

	@Column(nullable = false, length = 50)
	@Comment("어댑터 업무명")
	private String adptrbzwkname;

}