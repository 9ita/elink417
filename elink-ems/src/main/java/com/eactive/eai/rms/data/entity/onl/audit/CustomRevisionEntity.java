package com.eactive.eai.rms.data.entity.onl.audit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

import org.hibernate.annotations.Comment;
import org.hibernate.envers.RevisionEntity;
import org.hibernate.envers.RevisionNumber;
import org.hibernate.envers.RevisionTimestamp;

import lombok.Data;

@Data

@Entity
@Table(name = "REVINFO")
@RevisionEntity(CustomRevisionListener.class)
@SequenceGenerator(name = "revision_seq", sequenceName = "revision_info_seq", allocationSize = 1)
public class CustomRevisionEntity {

    @Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "revision_seq")
	@RevisionNumber
	@Column(name = "REV")
	private long rev;

	@RevisionTimestamp
	@Column(name = "REVTSTMP")
	@Comment("revision생성날짜")
	private long revTstmp;

	@Column(name = "USERID")
	@Comment("변경자ID")
	private String userId;

}