package com.eactive.eai.rms.data.entity.onl.errorcode;

import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import com.eactive.eai.data.entity.onl.errorcode.ErrorCode;
import com.eactive.eai.data.jpa.BaseRepository;

/**
 *
@formatter:off
@startuml
interface ErrorCodeRepository [[java:com.eactive.eai.rms.data.entity.onl.errorcode.ErrorCodeRepository]] {
}
interface "BaseRepository<ErrorCode,String>" as BaseRepository_ErrorCode_String_ extends JpaRepository {
}
BaseRepository_ErrorCode_String_ <|-- ErrorCodeRepository
interface "QuerydslPredicateExecutor<ErrorCode>" as QuerydslPredicateExecutor_ErrorCode_ {
	findOne(Predicate predicate) : Optional<T>
	findAll(Predicate predicate) : Iterable<T>
	findAll(Predicate predicate, Sort sort) : Iterable<T>
	findAll(Predicate predicate, OrderSpecifier<?>... orders) : Iterable<T>
	findAll(OrderSpecifier<?>... orders) : Iterable<T>
	findAll(Predicate predicate, Pageable pageable) : Page<T>
	count(Predicate predicate) : long
	exists(Predicate predicate) : boolean
	findBy(Predicate predicate, Function queryFunction) : <S extends T, R> R
}
interface JpaRepository<T, I> extends PagingAndSortingRepository {
	findAll() : List<T>
	findAllById(Iterable<ID> ids) : List<T>
	saveAll(Iterable entities) : List<S> 
	flush()
	saveAndFlush(S entity) : <S extends T> S 
	saveAllAndFlush(Iterable entities) : List<T>  
	deleteAllInBatch(Iterable<T> entities)
	deleteAllByIdInBatch(Iterable<ID> ids)
	deleteAllInBatch()
	getOne(ID id) : T 
	getById(ID id) : T
	getReferenceById(ID id) : T
	findAll(Example example) : List<T>  
	findAll(Example example, Sort sort) : List<T> 
}

interface PagingAndSortingRepository<T, I> extends CrudRepository {
	findAll(Sort sort) : Iterable<T> 
	findAll(Pageable pageable) : Page<T> 
}

interface CrudRepository<T, I> extends Repository {
	save(S entity) : <S extends T> S
	saveAll(Iterable entities) : <S extends T> Iterable<S> 
	findById(ID id) : Optional<T>
	existsById(ID id) : boolean
	findAll() : Iterable<T>
	Iterable<T> findAllById(Iterable<ID> ids) : Iterable<T>
	count() : long
	deleteById(ID id);
	delete(T entity);
	deleteAllById(Iterable<? extends ID> ids);
	deleteAll(Iterable<? extends T> entities);
	deleteAll();
}

interface Repository<T, I> {
}
QuerydslPredicateExecutor_ErrorCode_ <|-- ErrorCodeRepository
JpaRepository -down[hidden]-|> PagingAndSortingRepository

@enduml
@formatter:on
 *
 */
interface ErrorCodeRepository extends BaseRepository<ErrorCode, String>, QuerydslPredicateExecutor<ErrorCode> {

}
