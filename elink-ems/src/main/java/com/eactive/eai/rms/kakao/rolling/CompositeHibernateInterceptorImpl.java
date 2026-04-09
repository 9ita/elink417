package com.eactive.eai.rms.kakao.rolling;

import org.hibernate.resource.jdbc.spi.StatementInspector;

import java.util.ArrayList;
import java.util.List;

public class CompositeHibernateInterceptorImpl implements CompositeHibernateInterceptor {

	private final List<StatementInspector> inspectors = new ArrayList<>();

	@Override
	public void addInspector(StatementInspector inspector) {
		inspectors.add(inspector);
	}

	@Override
	public String inspect(String sql) {
		String current = sql;
		for (StatementInspector inspector : inspectors) {
			String next = inspector.inspect(current);
			if (next != null)
				current = next;
		}
		return current;
	}
}
