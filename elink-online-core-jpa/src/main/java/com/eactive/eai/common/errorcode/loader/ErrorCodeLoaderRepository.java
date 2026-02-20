package com.eactive.eai.common.errorcode.loader;

import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.errorcode.ErrorCode;
import com.eactive.eai.data.jpa.BaseRepository;

interface ErrorCodeLoaderRepository extends DataLoaderRepository<ErrorCode>, BaseRepository<ErrorCode, String>,
		QuerydslPredicateExecutor<ErrorCode> {

}
