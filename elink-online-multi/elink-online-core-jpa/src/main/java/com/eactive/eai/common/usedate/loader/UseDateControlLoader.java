package com.eactive.eai.common.usedate.loader;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.useDate.QUseDateControl;
import com.eactive.eai.data.entity.onl.useDate.UseDateControl;
import com.eactive.eai.data.entity.onl.useDate.UseDateControlId;
import com.eactive.eai.data.jpa.AbstractDataLoader;
import com.querydsl.jpa.impl.JPAQueryFactory;

@Service
@Transactional
public class UseDateControlLoader
		extends AbstractDataLoader<UseDateControl, UseDateControlId, UseDateControlLoaderRepository> {
    
	public List<UseDateControl> findUseDateByType(String sType) {
		return repository.findUseDateByType(sType);
	}
	
	public List<UseDateControl> findUseDateByTypeDSL(String sType) {
		JPAQueryFactory queryFactory = getJPAQueryFactory();
	    QUseDateControl control = QUseDateControl.useDateControl;
	    return queryFactory
	    		.select(control)
	    		.from(control)
	    		.where(control.id.type.eq(sType))
	    		.fetch() ;
	}
	
}
