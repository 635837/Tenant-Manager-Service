package com.mars.tenantmanager.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OperationErrorExceptionTest {

	@Test
	void exceptionThrownTest() throws OperationErrorException {

		OperationErrorException thrown = assertThrows(OperationErrorException.class, () -> {

			throw new OperationErrorException("Operation errored out");
		});

		assertEquals("Operation error outOperation errored out", thrown.getMessage());
	}

}
