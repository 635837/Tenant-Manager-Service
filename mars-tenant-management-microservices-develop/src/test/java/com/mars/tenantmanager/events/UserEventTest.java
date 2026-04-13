package com.mars.tenantmanager.events;

import com.mars.tenantmanager.contract.UserEventVO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserEventTest {

	@Test
	void getterSetterTest() {

		UserEvent event = new UserEvent();
		event.setDataObject(new UserEventVO());

		assertEquals(new UserEventVO(), event.getDataObject());
	}

}
