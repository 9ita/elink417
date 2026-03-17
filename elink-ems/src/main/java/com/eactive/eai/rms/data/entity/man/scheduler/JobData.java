package com.eactive.eai.rms.data.entity.man.scheduler;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import com.eactive.eai.data.entity.AbstractEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)

@Entity
@Table(name = "TSEAIRM22")
public class JobData extends AbstractEntity<JobDataId> implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private JobDataId id;

	@Column(name = "DATAVALUE")
	private String dataValue;

	@ManyToOne
	@JoinColumn(name = "JOBNAME", insertable = false, updatable = false)
	@ToString.Exclude
	private JobInfo jobInfo;

}