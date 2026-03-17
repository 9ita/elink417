package org.springframework.orm.ibatis;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.Properties;

import javax.sql.DataSource;

import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy;
import org.springframework.jdbc.support.lob.LobHandler;
import org.springframework.util.ObjectUtils;

import com.ibatis.common.xml.NodeletException;
import com.ibatis.sqlmap.client.SqlMapClient;
import com.ibatis.sqlmap.engine.builder.xml.SqlMapConfigParser;
import com.ibatis.sqlmap.engine.builder.xml.SqlMapParser;
import com.ibatis.sqlmap.engine.builder.xml.XmlParserState;
import com.ibatis.sqlmap.engine.impl.ExtendedSqlMapClient;
import com.ibatis.sqlmap.engine.impl.SqlMapExecutorDelegate;
import com.ibatis.sqlmap.engine.transaction.TransactionConfig;
import com.ibatis.sqlmap.engine.transaction.TransactionManager;
import com.ibatis.sqlmap.engine.transaction.external.ExternalTransactionConfig;

// 2026.03.13 Spring 6 호환성: 구형 spring-orm-ibatis jar의 FactoryBean을 웹앱 소스로 덮어써 제거된 NestedIOException 의존을 끊는다.
public class SqlMapClientFactoryBean implements FactoryBean<SqlMapClient>, InitializingBean {

	private static final ThreadLocal<LobHandler> configTimeLobHandlerHolder = new ThreadLocal<>();

	private Resource[] configLocations;
	private Resource[] mappingLocations;
	private Properties sqlMapClientProperties;
	private DataSource dataSource;
	private boolean useTransactionAwareDataSource = true;
	private Class<? extends TransactionConfig> transactionConfigClass = ExternalTransactionConfig.class;
	private Properties transactionConfigProperties = new Properties();
	private LobHandler lobHandler;
	private SqlMapClient sqlMapClient;

	public SqlMapClientFactoryBean() {
		transactionConfigProperties.setProperty("SetAutoCommitAllowed", "false");
	}

	public static LobHandler getConfigTimeLobHandler() {
		return configTimeLobHandlerHolder.get();
	}

	public void setConfigLocation(Resource configLocation) {
		this.configLocations = (configLocation != null ? new Resource[] { configLocation } : null);
	}

	public void setConfigLocations(Resource[] configLocations) {
		this.configLocations = configLocations;
	}

	public void setMappingLocations(Resource[] mappingLocations) {
		this.mappingLocations = mappingLocations;
	}

	public void setSqlMapClientProperties(Properties sqlMapClientProperties) {
		this.sqlMapClientProperties = sqlMapClientProperties;
	}

	public void setDataSource(DataSource dataSource) {
		this.dataSource = dataSource;
	}

	public void setUseTransactionAwareDataSource(boolean useTransactionAwareDataSource) {
		this.useTransactionAwareDataSource = useTransactionAwareDataSource;
	}

	public void setTransactionConfigClass(Class<? extends TransactionConfig> transactionConfigClass) {
		if (transactionConfigClass == null || !TransactionConfig.class.isAssignableFrom(transactionConfigClass)) {
			throw new IllegalArgumentException(
					"Invalid transactionConfigClass: does not implement com.ibatis.sqlmap.engine.transaction.TransactionConfig");
		}
		this.transactionConfigClass = transactionConfigClass;
	}

	public void setTransactionConfigProperties(Properties transactionConfigProperties) {
		this.transactionConfigProperties = transactionConfigProperties;
	}

	public void setLobHandler(LobHandler lobHandler) {
		this.lobHandler = lobHandler;
	}

	@Override
	public void afterPropertiesSet() throws Exception {
		try {
			if (lobHandler != null) {
				configTimeLobHandlerHolder.set(lobHandler);
			}

			sqlMapClient = buildSqlMapClient(configLocations, mappingLocations, sqlMapClientProperties);

			if (dataSource != null) {
				TransactionConfig transactionConfig = transactionConfigClass.getDeclaredConstructor().newInstance();
				DataSource dataSourceToUse = dataSource;
				if (useTransactionAwareDataSource && !(dataSource instanceof TransactionAwareDataSourceProxy)) {
					dataSourceToUse = new TransactionAwareDataSourceProxy(dataSource);
				}
				transactionConfig.setDataSource(dataSourceToUse);
				transactionConfig.initialize(transactionConfigProperties);
				applyTransactionConfig(sqlMapClient, transactionConfig);
			}
		}
		finally {
			if (lobHandler != null) {
				configTimeLobHandlerHolder.remove();
			}
		}
	}

	protected SqlMapClient buildSqlMapClient(Resource[] configLocations, Resource[] mappingLocations, Properties properties)
			throws IOException {
		if (ObjectUtils.isEmpty(configLocations)) {
			throw new IllegalArgumentException("At least 1 'configLocation' entry is required");
		}

		SqlMapClient client = null;
		SqlMapConfigParser configParser = new SqlMapConfigParser();

		for (Resource configLocation : configLocations) {
			try (InputStream is = configLocation.getInputStream()) {
				client = configParser.parse(is, properties);
			}
			catch (RuntimeException ex) {
				throw new IOException("Failed to parse config resource: " + configLocation, ex.getCause());
			}
		}

		if (mappingLocations != null) {
			SqlMapParser mapParser = createSqlMapParser(configParser);
			for (Resource mappingLocation : mappingLocations) {
				try (InputStream is = mappingLocation.getInputStream()) {
					mapParser.parse(is);
				}
				catch (NodeletException ex) {
					throw new IOException("Failed to parse mapping resource: " + mappingLocation, ex);
				}
			}
		}

		return client;
	}

	protected void applyTransactionConfig(SqlMapClient sqlMapClient, TransactionConfig transactionConfig) {
		if (!(sqlMapClient instanceof ExtendedSqlMapClient extendedClient)) {
			throw new IllegalArgumentException(
					"Cannot set TransactionConfig with DataSource for SqlMapClient if not of type ExtendedSqlMapClient: "
							+ sqlMapClient);
		}

		SqlMapExecutorDelegate delegate = extendedClient.getDelegate();
		transactionConfig.setMaximumConcurrentTransactions(delegate.getMaxTransactions());
		delegate.setTxManager(new TransactionManager(transactionConfig));
	}

	@Override
	public SqlMapClient getObject() {
		return sqlMapClient;
	}

	@Override
	public Class<? extends SqlMapClient> getObjectType() {
		return (sqlMapClient != null ? sqlMapClient.getClass() : SqlMapClient.class);
	}

	@Override
	public boolean isSingleton() {
		return true;
	}

	// 2026.03.13 iBATIS 호환성: mappingLocations 추가 파싱을 위해 내부 parser state를 reflection으로 꺼낸다.
	private static SqlMapParser createSqlMapParser(SqlMapConfigParser configParser) {
		try {
			Field stateField = SqlMapConfigParser.class.getDeclaredField("state");
			stateField.setAccessible(true);
			XmlParserState state = (XmlParserState) stateField.get(configParser);
			return new SqlMapParser(state);
		}
		catch (Exception ex) {
			throw new IllegalStateException(
					"iBATIS 2.3.2 'state' field not found in SqlMapConfigParser class - please upgrade to IBATIS 2.3.2 or higher in order to use the new 'mappingLocations' feature. "
							+ ex);
		}
	}
}
