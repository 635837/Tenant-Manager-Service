package com.mars.tenantmanager.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TMExceptionTests {

	@Test
	void constructorTest() {

		// Arrange
		String errorMsg = "Test error message";

		// Act
		TMException tmException = new TMException(errorMsg);

		// Assert
		assertEquals("Exception occurred in TM with error message " + errorMsg, tmException.getMessage());
	}

}
