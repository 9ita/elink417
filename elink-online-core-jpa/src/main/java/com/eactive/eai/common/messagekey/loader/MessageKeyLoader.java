package com.eactive.eai.common.messagekey.loader;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.messagekey.MessageKey;
import com.eactive.eai.data.entity.onl.messagekey.MessageKeyId;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class MessageKeyLoader extends AbstractDataLoader<MessageKey, MessageKeyId, MessageKeyLoaderRepository> {
	@Transactional(readOnly = true)
	public List<MessageKey> loadAllByOrderByDefault() {
		try (Stream<MessageKey> stream = repository.loadAll(sortByDefault())) {
			return stream.collect(Collectors.toList());
		}
	}

	private Sort sortByDefault() {
		return Sort.by(
			      Sort.Order.asc("id.adptrbzwkgroupname"),
			      Sort.Order.asc("id.msgdstcd"),
			      Sort.Order.asc("id.iodstcd"),
			      Sort.Order.asc("id.groupinorno"),
			      Sort.Order.asc("id.fldprcssno")
			    );
	}
	
	public List<MessageKey> selectMessageKeyByNameAndIoDstCode(String adptrbzwkgroupname,String iodstcd) {
		return repository.selectMessageKeyByNameAndIoDstCode(adptrbzwkgroupname, iodstcd);
	}
}
