package com.eactive.eai.transformer.function.loader;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.transformer.function.Function;
import com.eactive.eai.data.entity.onl.transformer.function.QFunction;
import com.eactive.eai.data.jpa.AbstractDataLoader;

@Service
@Transactional
public class FunctionLoaderImpl extends AbstractDataLoader<Function, String, FunctionLoaderRepository>
		implements FunctionLoader {

	@Override
	public List<Function> findAll() {
		QFunction qFunction = QFunction.function;
		List<Function> functions = new ArrayList<>();
		repository
				.findAll(qFunction.cnvsnfuntnptrnidname.desc(), qFunction.cnvsnfuntnname.asc())
				.forEach(functions::add);

		return functions;
	}
}
