package com.mars.tenantmanager.events;

import com.mars.tenantmanager.contract.StaffEventVO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class StaffEventTest {

	@Test
	void getterSetterTest() {

		StaffEvent event = new StaffEvent();
		event.setDataObject(new StaffEventVO());

		Assertions.assertEquals(new StaffEventVO(), event.getDataObject());
	}

}
