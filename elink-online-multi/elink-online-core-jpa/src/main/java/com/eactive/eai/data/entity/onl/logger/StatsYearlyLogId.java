package com.eactive.eai.data.entity.onl.logger;

import lombok.*;
import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class StatsYearlyLogId implements Serializable {

	@Column(length = 30, nullable = false)
	private String psvbzwksysname;

	@Column(length = 4, nullable = false)
	private String statcy;

	@Column(length = 4, nullable = false)
	private String eaibzwkdstcd;

	@Column(length = 30, nullable = false)
	private String eaisvcname;
}
