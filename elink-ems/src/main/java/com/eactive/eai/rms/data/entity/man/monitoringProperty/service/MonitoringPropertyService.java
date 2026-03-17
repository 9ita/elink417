package com.eactive.eai.rms.data.entity.man.monitoringProperty.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.jpa.AbstractDataService;
import com.eactive.eai.rms.data.entity.man.monitoringProperty.MonitoringProperty;
import com.eactive.eai.rms.data.entity.man.monitoringProperty.MonitoringPropertyId;
import com.eactive.eai.rms.data.entity.man.monitoringProperty.QMonitoringProperty;
import com.eactive.eai.rms.data.entity.man.monitoringProperty.repository.MonitoringPropertyRepository;
import com.querydsl.core.types.dsl.BooleanExpression;

@Service
@Transactional
public class MonitoringPropertyService
		extends AbstractDataService<MonitoringProperty, MonitoringPropertyId, MonitoringPropertyRepository> {

	public String findPrpty2ValById(String prptyGroupName, String key) {
		MonitoringPropertyId id = new MonitoringPropertyId();
		id.setPrptyGroupName(prptyGroupName);
		id.setPrptyGroupName(key);

		Optional<MonitoringProperty> property = repository.findById(id);
		return property.map(MonitoringProperty::getPrpty2Val).orElse(null);
	}

	public Iterable<MonitoringProperty> findAllByIdPrptyName(String prptyName) {
		BooleanExpression predicate = QMonitoringProperty.monitoringProperty.id.prptyName.eq(prptyName);
		return repository.findAll(predicate);
	}

	public void refresh(MonitoringProperty p) {
		repository.refresh(p);
	}

}
