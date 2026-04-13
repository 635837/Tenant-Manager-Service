package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.ConfiguredProjects;
import com.mars.tenantmanager.events.PublishEvents;
import com.mars.tenantmanager.model.ProjectEntity;
import com.maximus.mars.crm.event.library.model.MarsEvent;
import com.maximus.mars.crm.event.library.publisher.JMSMessageSender;
import com.maximus.mars.crm.event.library.util.InvalidEventNameException;
import com.maximus.mars.crm.event.library.util.InvalidPayloadException;
import com.maximus.mars.crm.event.library.util.InvalidProjectNameException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
@AutoConfigureMockMvc
class EventServiceTest {

	@InjectMocks
	PublishEvents publishEvents;

	@Mock
	JMSMessageSender messageSender;

	@Mock
	ConfiguredProjects configuredProjects;

	@Test
	void publishEventTest() throws InvalidEventNameException, InvalidPayloadException, InvalidProjectNameException {

		ProjectEntity eventData = new ProjectEntity();
		eventData.setProjectId(1L);
		String traceId = "testTraceId";
		String eventName = "SOME_EVENT";
		String projectName = "blcrm";
		String createdBy = "414578";
		String updatedBy = "414578";
		Long projectId = 1L;
		eventData.setCorrelationId(traceId);
		eventData.setProjectName(projectName);
		eventData.setCreatedBy(createdBy);
		eventData.setUpdatedBy(updatedBy);
		List<String> tenants  = new ArrayList<>();
		tenants.add("BLCRM");

		when(configuredProjects.getConfiguredTenants()).thenReturn(tenants);
		when(messageSender.sendWithMultiTenantSupport(ArgumentMatchers.any(MarsEvent.class), Mockito.anyString()))
				.thenReturn(true);

		publishEvents.publishEventsToTopic(eventData, projectId, eventName, projectName, traceId);

		verify(messageSender).sendWithMultiTenantSupport(ArgumentMatchers.any(MarsEvent.class), Mockito.anyString());
	}

}
