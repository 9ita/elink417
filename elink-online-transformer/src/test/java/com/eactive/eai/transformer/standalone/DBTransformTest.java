package com.eactive.eai.transformer.standalone;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.transformer.dao.jdbc.FunctionJdbcDao;
import com.eactive.eai.transformer.dao.jdbc.LayoutJdbcDao;
import com.eactive.eai.transformer.dao.jdbc.LayoutTypeJdbcDao;
import com.eactive.eai.transformer.dao.jdbc.TransformJdbcDao;
import com.eactive.eai.transformer.function.FunctionManager;
import com.eactive.eai.transformer.layout.LayoutManager;
import com.eactive.eai.transformer.layout.LayoutTypeManager;
import com.eactive.eai.transformer.transform.TransformManager;

@DataJpaTest
@Transactional(readOnly = true)
@ContextConfiguration(classes = { TransformJPADataSourceTestConfiguration.class })
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(properties = {
	    "spring.jpa.hibernate.ddl-auto=none",
	    "spring.sql.init.mode=never"
	})
@TestPropertySource(properties = { "spring.main.allow-bean-definition-overriding=true" })
public class DBTransformTest {
    
	@Autowired
    private DataSource dataSource;
    

	@BeforeAll
	public static void setup() {
		//System.setProperty("module", "EXCEL_LOADER");
	}

	@Autowired
	FunctionJdbcDao functionJdbcDao;

	@Autowired
	FunctionManager functionManager;

	@Autowired
	LayoutTypeJdbcDao layoutTypeJdbcDao;

	@Autowired
	LayoutTypeManager layoutTypeManager;

	@Autowired
	LayoutJdbcDao layoutJdbcDao;

	@Autowired
	LayoutManager layoutManager;

	@Autowired
	TransformJdbcDao transformJdbcDao;	

	@Autowired
	TransformManager transformManager;	

	@Configuration
	class Config {

	}

	@Test
	void testLoad() throws Exception {
		// function
		functionJdbcDao.load();
		functionManager.reload();
		functionManager.start();

		// layout type
		layoutTypeJdbcDao.load();
		layoutTypeManager.reload();
		layoutTypeManager.start();

		layoutJdbcDao.load();
		layoutManager.reload();
		layoutManager.start();

		transformJdbcDao.load();
		transformManager.reload();
		transformManager.start();
		
		System.out.println("-------------------");

	}
}
