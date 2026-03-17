package com.eactive.eai.rms.common.base;

import org.apache.log4j.Logger;

/**
 * 아이바티스 + 스프링 연동을 통해 
 * SqlMapClientTemplate객체를 얻기 위한 
 * DAO 최상위 클래스입니다.
 * 아이바티스로 개발하는 모든 Dao클래스는 본 클래스를 
 * 상속받아 구현 바랍니다.
 * 
 */
public class SqlMapClientBaseTemplateDao {

	protected final Logger logger = Logger.getLogger(getClass());
}
