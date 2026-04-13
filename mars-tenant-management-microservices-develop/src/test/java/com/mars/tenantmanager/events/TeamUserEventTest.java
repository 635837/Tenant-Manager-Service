package com.mars.tenantmanager.events;

import com.mars.tenantmanager.contract.TeamUserVO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TeamUserEventTest {

	@Test
	void getterSetterTest() {

		TeamUserEvent event = new TeamUserEvent();
		event.setDataObject(new TeamUserVO());

		assertEquals(new TeamUserVO(), event.getDataObject());
	}

}
