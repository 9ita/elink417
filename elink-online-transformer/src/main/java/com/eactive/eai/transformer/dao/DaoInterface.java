package com.eactive.eai.transformer.dao;

import java.util.Map;

public interface DaoInterface<D> {

	public Map<String, D> load();

}
