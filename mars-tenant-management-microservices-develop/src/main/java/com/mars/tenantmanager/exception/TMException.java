package com.mars.tenantmanager.exception;

public class TMException extends RuntimeException {

	public TMException(String errorMsg) {

		super("Exception occurred in TM with error message " + errorMsg);
	}

}
