package com.eactive.eai.data.entity.onl.logger;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)

@Entity
@Table(name = "tseailg12")
@org.hibernate.annotations.Table(appliesTo = "tseailg12", comment = "로그마스터")
public class EAILog02 extends EAILog {

	private static final long serialVersionUID = 1L;

}
