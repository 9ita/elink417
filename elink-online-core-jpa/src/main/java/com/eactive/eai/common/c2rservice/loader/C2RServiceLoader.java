package com.eactive.eai.common.c2rservice.loader;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Order;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.c2rservice.C2RService;
import com.eactive.eai.data.entity.onl.c2rservice.C2RServiceId;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class C2RServiceLoader extends AbstractDataLoader<C2RService, C2RServiceId, C2RServiceLoaderRepository> {

	@Transactional(readOnly = true)
	public List<C2RService> findByUseynOrderByDefault(String string) {

		return repository.findByUseyn("1", sortByDefault());
	}

	public C2RService findByIdExtnlinstiidnfinameOrderByDefault(String c2rExtnlInstiCd) {
		return repository.findByIdExtnlinstiidnfiname(c2rExtnlInstiCd, sortByDefault());
	}

	private Sort sortByDefault() {
		List<Order> orders = new ArrayList<>();
		orders.add(Order.asc("id.extnlinstiidnfiname"));
		orders.add(Order.asc("id.svcprcssno"));
		return Sort.by(orders);
	}
}
