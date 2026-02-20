package com.eactive.eai.common.submessage.loader;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.submessage.SubMessageInfo;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class SubMessageInfoLoader
		extends AbstractDataLoader<SubMessageInfo, String, SubMessageInfoLoaderRepository> {
	public List<SubMessageInfo> selectAll() {
		try (Stream<SubMessageInfo> stream = repository.loadAll()) {
			return stream.collect(Collectors.toList());
		}
	}
}
