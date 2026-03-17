package com.eactive.eai.rms.data.entity.onl.errorcode;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.errorcode.ErrorCode;
import com.eactive.eai.data.entity.onl.errorcode.QErrorCode;
import com.eactive.eai.data.jpa.AbstractDataService;
import com.querydsl.core.types.dsl.BooleanExpression;

/**
 * 
@formatter:off
@startuml

interface "DataService<T,I>" as DataService_T_I_ [[java:com.eactive.eai.data.DataService]] {
	save(entity: S): S
	saveAll(entities: Iterable): List<S>
	findById(id: I): Optional<T>
	existsById(id: I): boolean
	findAll(): List<T>
	findAll(sort: Sort): List<T>
	findAll(pageable: Pageable): Page<T>
	findAll(example: Example<T>): List<T>
	findAll(example: Example<T>, sort: Sort): List<T>
	findAll(example: Example<T>, pageable: Pageable): Page<T>
	findAllById(ids: Iterable<I>): List<T>
	count(): long
	deleteById(id: I): void
	delete(entity: T): void
	deleteAll(entities: Iterable<? extends T>): void
	getById(id: I): T
}
class ErrorCodeServiceImpl [[java:com.eactive.eai.rms.data.entity.onl.errorcode.ErrorCodeServiceImpl]] {
	+findAll(pageable: Pageable, searchMsg: String, searchMsgDesc: String): Page<ErrorCode>
}
AbstractDataService_ErrorCode_String_ErrorCodeRepository_ <|-- ErrorCodeServiceImpl
interface ErrorCodeService {
}
class "AbstractDataService<ErrorCode,String,ErrorCodeRepository>" as AbstractDataService_ErrorCode_String_ErrorCodeRepository_ {
}
interface ErrorCodeRepository {
}

ErrorCodeService <|.. ErrorCodeServiceImpl
DataService_T_I_ <|-- ErrorCodeService
DataService_T_I_ <|.. AbstractDataService_ErrorCode_String_ErrorCodeRepository_
ErrorCodeServiceImpl .> ErrorCodeRepository

@enduml
@formatter:on
 * 
 * 
 */
@Service
@Transactional
public class ErrorCodeServiceImpl extends AbstractDataService<ErrorCode, String, ErrorCodeRepository>
		implements ErrorCodeService {

	@Override
	public Page<ErrorCode> findAll(Pageable pageable, String searchMsg, String searchMsgDesc) {
		QErrorCode qErrorCode = QErrorCode.errorCode;

		BooleanExpression predicate = qErrorCode.msg
				.containsIgnoreCase(searchMsg)
				.and(qErrorCode.msgctnt.containsIgnoreCase(searchMsgDesc));

		return repository.findAll(predicate, pageable);
	}
}
