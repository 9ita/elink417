package com.eactive.eai.rms.data.entity.onl.audit;

import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import com.eactive.eai.data.jpa.BaseRepository;

public interface CustomRevisionEntityRepository
		extends BaseRepository<CustomRevisionEntity, Long>, QuerydslPredicateExecutor<CustomRevisionEntity> {
}
