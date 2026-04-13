package com.mars.tenantmanager.exception;

@SuppressWarnings("serial")
public class OperationErrorException extends RuntimeException {

	private final String errorMsg;

	public OperationErrorException(String errorMsg) {

		super("Operation error out" + errorMsg);
		this.errorMsg = errorMsg;
	}

	public String getErrorMsg() {

		return errorMsg;
	}

}
