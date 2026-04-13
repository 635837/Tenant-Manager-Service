package com.mars.tenantmanager.events;

import org.junit.jupiter.api.Test;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BaseEventTest {

	private static final Long PROJECT_ID = Long.valueOf("5");

	private static final String PROJECT_NAME = "Some Project";

	private static final String ACTION = "Event Action";

	private static final String RECORD_TYPE = "Record Type";

	private static final ZonedDateTime EVENT_CREATED_ON = ZonedDateTime.now(ZoneOffset.UTC);

	@Test
	void getterSetterTest() {

		BaseEvent event = new BaseEvent();
		event.setAction("Event Action");
		event.setEventCreatedOn(EVENT_CREATED_ON);
		event.setProjectId(5L);
		event.setProjectName("Some Project");
		event.setRecordType("Record Type");

		assertEquals(ACTION, event.getAction());
		assertEquals(EVENT_CREATED_ON, event.getEventCreatedOn());
		assertEquals(PROJECT_ID, event.getProjectId());
		assertEquals(PROJECT_NAME, event.getProjectName());
		assertEquals(RECORD_TYPE, event.getRecordType());
	}

}
