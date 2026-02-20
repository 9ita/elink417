package com.eactive.eai.common.b2bextractor.loader;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Order;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.b2bextractor.B2BExtract;
import com.eactive.eai.data.entity.onl.b2bextractor.B2BExtractId;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class B2BExtractLoader extends AbstractDataLoader<B2BExtract, B2BExtractId, B2BExtractLoaderRepository> {

	public List<B2BExtract> findAllOrderByEaisvcname() {
		try (Stream<B2BExtract> b2bStream = repository.loadAll(sortByEaisvcname())) {
			return b2bStream.collect(Collectors.toList());
		}
	}

	private Sort sortByEaisvcname() {
		List<Order> orders = new ArrayList<>();
		orders.add(Order.asc("id.eaisvcname"));
		return Sort.by(orders);
	}

	public B2BExtract findByIdEaisvcname(String eaisvcname) {
		return repository.findByIdEaisvcname(eaisvcname);
	}

}
