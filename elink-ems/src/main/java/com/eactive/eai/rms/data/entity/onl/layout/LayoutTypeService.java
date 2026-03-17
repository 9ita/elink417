package com.eactive.eai.rms.data.entity.onl.layout;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.transformer.layout.LayoutTypeEntity;
import com.eactive.eai.data.jpa.AbstractDataService;

@Service
@Transactional
public class LayoutTypeService extends AbstractDataService<LayoutTypeEntity, String, LayoutTypeEMSRepository> {

}
