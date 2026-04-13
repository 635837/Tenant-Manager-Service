package com.mars.tenantmanager.events;

import com.mars.tenantmanager.contract.ProjectEventVO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProjectEventTest {

	@Test
	void getterSetterTest() {

		ProjectEvent event = new ProjectEvent();
		event.setDataObject(new ProjectEventVO());

		assertEquals(new ProjectEventVO(), event.getDataObject());
	}

}
