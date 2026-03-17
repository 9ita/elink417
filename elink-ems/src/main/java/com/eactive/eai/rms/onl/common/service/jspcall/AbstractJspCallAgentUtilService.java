package com.eactive.eai.rms.onl.common.service.jspcall;

public abstract class AbstractJspCallAgentUtilService implements JspCallAgentUtilService {

	/** FROM OnlAgentUtilServiceImpl **/
	protected final static String SERVLET_URL = "/WebAgent";

	protected final static String FIELD_URL = "URL";
	protected final static String FIELD_INST_NAME = "INST_NAME";
	protected final static String FIELD_INTERNAL_URL = "INTERNAL_URL";
	protected final static String FIELD_IS_CLOUD_PROXY = "IS_CLOUD_PROXY";

	protected final static int DEFAULT_CONNECT_TIME_OUT = 3000;

}