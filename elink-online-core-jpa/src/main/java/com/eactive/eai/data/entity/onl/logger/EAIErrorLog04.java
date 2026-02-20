package com.eactive.eai.data.entity.onl.logger;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseailg34")
@org.hibernate.annotations.Table(appliesTo = "tseailg34", comment = "에러거래 로그")
public class EAIErrorLog04 extends EAIErrorLog {

	private static final long serialVersionUID = 1L;

}
