package com.eactive.eai.rms.data.entity.onl.statistics;

import lombok.*;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class StatsYearlyId implements Serializable {

	@Column(length = 30, nullable = false)
	private String psvbzwksysname;

	@Column(length = 4, nullable = false)
	private String statcy;

	@Column(length = 4, nullable = false)
	private String eaibzwkdstcd;

	@Column(length = 30, nullable = false)
	private String eaisvcname;
}
