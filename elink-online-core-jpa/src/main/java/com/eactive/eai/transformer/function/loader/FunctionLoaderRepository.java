package com.eactive.eai.transformer.function.loader;

import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.transformer.function.Function;
import com.eactive.eai.data.jpa.BaseRepository;

interface FunctionLoaderRepository extends DataLoaderRepository<Function>, BaseRepository<Function, String>,
		QuerydslPredicateExecutor<Function> {

}
