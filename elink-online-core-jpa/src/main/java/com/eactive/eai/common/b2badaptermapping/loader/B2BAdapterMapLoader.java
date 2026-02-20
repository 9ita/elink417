package com.eactive.eai.common.b2badaptermapping.loader;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Order;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.b2badaptermapping.B2BAdapterMap;
import com.eactive.eai.data.entity.onl.b2badaptermapping.B2BAdapterMapId;
import com.eactive.eai.data.jpa.AbstractDataLoader;


@Service
@Transactional
public class B2BAdapterMapLoader extends AbstractDataLoader<B2BAdapterMap, B2BAdapterMapId, B2BAdapterMapLoaderRepository> {

	@Transactional(readOnly = true)
	public List<B2BAdapterMap> findByIdEaisevrinstncnameOrderByDefault(String eaiSevrInstncName) {
		
		List<Order> orders = new ArrayList<>();
		orders.add(Order.asc("id.eaisvcname"));
		orders.add(Order.asc("id.extnlinstiidnfiname"));
		orders.add(Order.asc("id.dmnddtalsbzwkdsticname"));
		Sort sort = Sort.by(orders);
		
		return repository.findByIdEaisevrinstncname(eaiSevrInstncName, sort);
	}

	@Transactional(readOnly = true)
	public Collection<B2BAdapterMap> findByIdEaisevrinstncnameAndIdEaisvcname(String eaiInstCd, String eaiSvcCd) {
		List<Order> orders = new ArrayList<>();
		orders.add(Order.asc("id.eaisvcname"));
		orders.add(Order.asc("id.dmnddtalsbzwkdsticname"));
		Sort sort = Sort.by(orders);
		
		return repository.findByIdEaisevrinstncnameAndIdEaisvcname(eaiInstCd, eaiSvcCd, sort);
	}

}
