package com.mars.tenantmanager.exception;

@SuppressWarnings("serial")
public class InvalidDataAccessException extends RuntimeException {

	public InvalidDataAccessException(String msg) {

		super("Found duplicates on " + msg);
	}

}
