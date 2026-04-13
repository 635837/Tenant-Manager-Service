package com.mars.tenantmanager.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InvalidDataAccessExceptionTest {

	@Test
	void exceptionThrownTest() throws InvalidDataAccessException {

		InvalidDataAccessException thrown = assertThrows(InvalidDataAccessException.class, () -> {

			throw new InvalidDataAccessException("Found duplicates on");
		});

		assertEquals("Found duplicates on Found duplicates on", thrown.getMessage());
	}

}
