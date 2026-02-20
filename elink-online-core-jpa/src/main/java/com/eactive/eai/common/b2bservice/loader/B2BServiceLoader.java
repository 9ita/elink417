package com.eactive.eai.common.b2bservice.loader;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Order;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.b2bservice.B2BService;
import com.eactive.eai.data.entity.onl.b2bservice.B2BServiceId;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class B2BServiceLoader extends AbstractDataLoader<B2BService, B2BServiceId, B2BServiceLoaderRepository> {

	@Transactional(readOnly = true)
	public List<B2BService> findByUseynOrderByDefault(String useyn) {
		return repository.findByUseyn(useyn, sortByDefault());
	}

	@Transactional(readOnly = true)
	public Collection<B2BService> findByIdExtnlinstiidnfinameOrderByDefault(String extnlinstiidnfiname) {
		return repository.findByIdExtnlinstiidnfiname(extnlinstiidnfiname, sortByDefault());
	}

	private Sort sortByDefault() {
		List<Order> orders = new ArrayList<>();
		orders.add(Order.asc("id.extnlinstiidnfiname"));
		orders.add(Order.asc("id.svcprcssno"));
		return Sort.by(orders);
	}
}
