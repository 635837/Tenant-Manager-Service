package com.mars.tenantmanager.events;

import com.mars.tenantmanager.contract.BusinessUnitVO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BusinessEventTest {

	@Test
	void getterSetterTest() {

		BusinessEvent event = new BusinessEvent();
		BusinessUnitVO obj = new BusinessUnitVO();
		event.setDataObject(obj);
		assertEquals(obj, event.getDataObject());
	}

}
