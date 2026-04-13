package com.mars.tenantmanager.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LocalDateGsonAdapterTest {

	@Test
	void serializeTest() {

		LocalDateGsonAdapter localDateGsonAdapter = new LocalDateGsonAdapter();
		LocalDate src = LocalDate.of(2024, 6, 7);
		String expected = "2024-06-07";

		// Serialize and get the result as a string
		String result = localDateGsonAdapter.serialize(src, null, null).getAsString();

		assertEquals(expected, result);
	}

}
