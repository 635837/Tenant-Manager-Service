package com.mars.tenantmanager.services.v2;

import com.maximus.mars.contract.BaseResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HelperTest {

	@Test
	void testLogError() {

		Helper helper = new Helper();
		RuntimeException exception = new RuntimeException("Runtime Exception occurred");
		BaseResponse response = new BaseResponse();
		helper.logError(exception, response);

		assertEquals("fail", response.getStatus());
	}

}
