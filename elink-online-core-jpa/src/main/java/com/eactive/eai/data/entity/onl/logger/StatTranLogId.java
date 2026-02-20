package com.eactive.eai.data.entity.onl.logger;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import lombok.Data;

@Data
@Embeddable
public class StatTranLogId implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable = false, length = 8)
	private String baseymd;

	@Column(nullable = false, length = 2)
	private String basehh;

	@Column(nullable = false, length = 4)
	private String basehhmm;

	@Column(nullable = false, length = 4)
	private String eaibzwkdstcd;

	@Column(nullable = false, length = 30)
	private String eaisvcname;

	@Column(nullable = false, length = 100)
	private String intfacsendtrancd;

	@Column(nullable = false, length = 300)
	private String eaisevrinstncname;

}