package com.eactive.eai.common.bizkey.loader;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Order;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.bizkey.BizKey;
import com.eactive.eai.data.entity.onl.bizkey.BizKeyId;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class BizKeyLoader extends AbstractDataLoader<BizKey, BizKeyId, BizKeyLoaderRepository> {

	@Transactional(readOnly = true)
	public List<BizKey> findAllOrderByDefault() {
		try (Stream<BizKey> stream = repository.loadAll(sortByDefault())) {
			return stream.collect(Collectors.toList());
		}
	}

	@Transactional(readOnly = true)
	public Collection<BizKey> findByIdEaisvcnameAndIdEtractdstcd(String eaiSvcCd, String exrClsNm) {
		return repository.findByIdEaisvcnameAndIdEtractdstcd(eaiSvcCd, exrClsNm, sortByDefault());
	}

	protected Sort sortByDefault() {
		List<Order> orders = new ArrayList<>();
		orders.add(Order.asc("id.eaisvcname"));
		orders.add(Order.asc("id.etractdstcd"));
		orders.add(Order.asc("id.fldprcssno"));
		return Sort.by(orders);
	}
}
