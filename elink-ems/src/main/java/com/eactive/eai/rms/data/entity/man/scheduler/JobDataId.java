package com.eactive.eai.rms.data.entity.man.scheduler;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

@Embeddable
public class JobDataId implements Serializable {

	private static final long serialVersionUID = 1L;

	@Column(name = "JOBNAME")
	private String jobName;

	@Column(name = "DATAKEY")
	private String dataKey;

}