package com.eactive.eai.rms.common.datasource;

public class EmptyDataSourceTypeWarnning extends RuntimeException {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public EmptyDataSourceTypeWarnning() {
        super();
    }

    public EmptyDataSourceTypeWarnning(String message, Throwable cause) {
        super(message, cause);
    }

    public EmptyDataSourceTypeWarnning(String message) {
        super(message);
    }

    public EmptyDataSourceTypeWarnning(Throwable cause) {
        super(cause);
    }

}
