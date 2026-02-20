package com.eactive.eai.common.dao;

import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

import javax.sql.DataSource;

import com.eactive.eai.common.exception.ExceptionUtil;
import com.eactive.eai.common.util.Logger;
import com.eactive.eai.common.util.ServiceLocator;

public abstract class BaseDAO {
	protected Connection conn;
	protected PreparedStatement preparedStatement;
	protected String jndiName;
	static Logger logger;
	protected static boolean application;

	static {
		application = false;
	}

	public BaseDAO() {
		this.jndiName = Keys.EAI_DATASOURCE;
	}

	protected void setJNDIName(String jndiDataSource) {
		this.jndiName = jndiDataSource;
	}

	protected void connect(String query) throws DAOException {
		DataSource dataSource = null;
		try {
			if (!application) {
				ServiceLocator sl = ServiceLocator.getInstance();
				dataSource = sl.getDataSource(jndiName);
				conn = dataSource.getConnection();
			} else {
				if (conn == null || conn.isClosed())
					conn = getJDBCConnection(query);
			}
			preparedStatement = conn.prepareStatement(query);
		} catch (Exception e) {
			throw new DAOException(ExceptionUtil.getErrorCode(e, "RECEAICDA101"), e);
		}
	}

	protected void connect(String providerURL, String query) throws DAOException {
		DataSource dataSource = null;
		try {
			ServiceLocator sl = ServiceLocator.getInstance();
			dataSource = sl.getRemoteDataSource(providerURL, jndiName);
			if (dataSource == null) {
				throw new Exception("datasource not found : " + jndiName);
			}
			conn = dataSource.getConnection();
			preparedStatement = conn.prepareStatement(query);
		} catch (Exception e) {
			throw new DAOException(ExceptionUtil.getErrorCode(e, "RECEAICDA101"), e);
		}
	}

	protected ResultSet executeQuery() throws DAOException {
		try {
			ResultSet rs = preparedStatement.executeQuery();
			return rs;
		} catch (SQLException e) {
			throw new DAOException(ExceptionUtil.getErrorCode(e, "RECEAICDA102"), e);
		}
	}

	protected int executeUpdate() throws DAOException {
		try {
			int result = preparedStatement.executeUpdate();
			return result;
		} catch (SQLException e) {
			throw new DAOException(ExceptionUtil.getErrorCode(e, "RECEAICDA103"), e);
		}
	}

	protected void prepareStatement(String query) throws DAOException {
		try {
			closeStatement();
			preparedStatement = conn.prepareStatement(query);
		} catch (Exception e) {
			throw new DAOException(ExceptionUtil.getErrorCode(e, "RECEAICDA104"), e);
		}
	}

	protected void disconnect() throws DAOException {
		closeStatement();
		closeConnection();
	}

	protected void closeStatement() throws DAOException {
		if (preparedStatement != null) {
			try {
				preparedStatement.close();
			} catch (Exception e) {
				logger.warn("preparedStatement close error");
			}
		}
	}

	protected void closeConnection() throws DAOException {
		try {
			if (application) {
				return;
			}
			if ((!application) && (conn != null)) {
				conn.close();
			}
		} catch (Exception e) {
			logger.warn("connection close error");
		}
	}

	private Connection getJDBCConnection(String query) throws SQLException {
		try {
			InputStream in = this.getClass().getClassLoader()
					.getResourceAsStream("data/transform/config/config.properties");
			Properties p = new Properties();

			if (in == null) {
				throw new SQLException(
						"BaseDAO] Cannot find the jdbc configuration file. - data/transform/config/config.properties");
			}

			p.load(in);
			Class.forName(p.getProperty("jdbc.driver"));

			Connection con = DriverManager.getConnection(p.getProperty("jdbc.url"), p.getProperty("jdbc.username"),
					p.getProperty("jdbc.password"));

			if (logger.isDebug())
				logger.debug("BaseDAO ] getJDBCConnection - JDBCConnection URL : " + p.getProperty("jdbc.url"));

			return con;
		} catch (Exception e) {
			throw new SQLException("BaseDAO] Cannot create a JDBC Connection. - " + e.getMessage());
		}
	}

	protected int convertInt(Object o) {
		if (o instanceof Integer) {
			return (Integer) o;
		} else if (o instanceof BigDecimal) {
			return ((BigDecimal) o).intValue();
		} else {
			return 0;
		}
	}
}
