package com.mars.tenantmanager.events;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CommonEventStructureTest {

	@Test
	void getterSetterTest() {

		CommonEventStructure event = new CommonEventStructure();
		Object obj = new Object();
		event.setDataObject(obj);

		assertEquals(obj, event.getDataObject());
	}

}
