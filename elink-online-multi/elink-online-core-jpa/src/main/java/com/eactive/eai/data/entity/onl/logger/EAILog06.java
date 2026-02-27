package com.eactive.eai.data.entity.onl.logger;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseailg16")
@org.hibernate.annotations.Table(appliesTo = "tseailg16", comment = "로그마스터")
public class EAILog06 extends EAILog {

	private static final long serialVersionUID = 1L;

}
