package com.kbstar.eai.common.businessday.loader;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.businessday.BusinessDayEvent;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class BusinessDayEventLoader extends AbstractDataLoader<BusinessDayEvent, String, BusinessDayEventLoaderRepository> {

}
