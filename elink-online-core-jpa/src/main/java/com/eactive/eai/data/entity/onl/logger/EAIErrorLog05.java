package com.eactive.eai.data.entity.onl.logger;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseailg35")
@org.hibernate.annotations.Table(appliesTo = "tseailg35", comment = "에러거래 로그")
public class EAIErrorLog05 extends EAIErrorLog {

	private static final long serialVersionUID = 1L;

}
