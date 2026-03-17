package com.eactive.eai.rms.onl.manage.rule.header.vo;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(of = { "operationSeq" })
public class StandardMessageLayoutHistoryVo {

	private int operationSeq;

	private String layoutName;

	private String layoutDesc;

	private String operationType;

	private String operatorName;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime operationDatetime;

}
