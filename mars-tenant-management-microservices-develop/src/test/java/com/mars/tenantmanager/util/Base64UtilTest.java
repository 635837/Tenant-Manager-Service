package com.mars.tenantmanager.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class Base64UtilTest {

	private static final String TEXT = "Text";

	@Test
	void getBase64EncodeTest() {

		String encodedDecoded = Base64Util.getBase64Decode(Base64Util.getBase64Encode(TEXT));
		assertNotNull(encodedDecoded);
	}

}
