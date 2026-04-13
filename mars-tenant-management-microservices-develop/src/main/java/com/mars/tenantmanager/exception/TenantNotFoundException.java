package com.mars.tenantmanager.exception;

import java.io.Serial;

public class TenantNotFoundException extends Exception {

	@Serial
	private static final long serialVersionUID = 5785395465180665169L;

	public TenantNotFoundException(String msg) {

		super(msg);
	}

}
