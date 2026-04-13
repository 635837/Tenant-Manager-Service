package com.mars.tenantmanager.exception;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.context.request.WebRequest;

@ExtendWith({ MockitoExtension.class })
class TMExceptionHandlerTest {

	@Mock
	WebRequest request;

	@InjectMocks
	TMExceptionHandler tmExceptionHandler;

	@Mock
	InvalidDataAccessException ex;

	@Test
	void handleInvalidDataAccessExceptionTest() {

		tmExceptionHandler.handleInvalidDataAccessException(ex, request);
	}

}
