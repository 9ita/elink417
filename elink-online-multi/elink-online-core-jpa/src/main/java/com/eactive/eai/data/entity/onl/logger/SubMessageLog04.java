package com.eactive.eai.data.entity.onl.logger;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseailg44")
@org.hibernate.annotations.Table(appliesTo = "tseailg44", comment = "SUB메시지헤더로그")
public class SubMessageLog04 extends SubMessageLog {

	private static final long serialVersionUID = 1L;

}
