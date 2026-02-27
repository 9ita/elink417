package com.eactive.eai.common.routing.loader;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Order;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.routing.Routing;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class RoutingLoader extends AbstractDataLoader<Routing, String, RoutingLoaderRepository> {

	@Transactional(readOnly = true)
	public List<Routing> findAllByOrderByDefault() {
		try (Stream<Routing> routingStream = repository.loadAll(sortByDefault())) {
			return routingStream.collect(Collectors.toList());
		}
	}

	private Sort sortByDefault() {
		List<Order> orders = new ArrayList<>();
		orders.add(Order.asc("routname"));
		orders.add(Order.desc("layerdstcd"));
		return Sort.by(orders);
	}

}
