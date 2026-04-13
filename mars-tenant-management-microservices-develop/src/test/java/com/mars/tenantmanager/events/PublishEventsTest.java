package com.mars.tenantmanager.events;

import com.mars.tenantmanager.contract.ConfiguredProjects;
import com.mars.tenantmanager.contract.ProjectEventVO;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.maximus.mars.crm.event.library.publisher.JMSMessageSender;
import com.maximus.mars.crm.event.library.util.InvalidEventNameException;
import com.maximus.mars.crm.event.library.util.InvalidPayloadException;
import com.maximus.mars.crm.event.library.util.InvalidProjectNameException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class PublishEventsTest {

	@InjectMocks
	PublishEvents publishEvents;

	@Mock
	@SuppressWarnings("unused")
	JMSMessageSender messageSender;

	@Mock
	ConfiguredProjects configuredProjects;

	@Test
	void testPublishEventsToTopic()
			throws InvalidProjectNameException, InvalidEventNameException, InvalidPayloadException {

		ProjectEventVO projectEventVO = getProjectEventVO();
		Mockito.when(configuredProjects.getConfiguredTenants()).thenReturn(getTenantsList());
		ReflectionTestUtils.setField(publishEvents, "defaultTenant", "BLCRM");

		publishEvents.publishEventsToTopic(projectEventVO, 1L, TenantManagerConstants.PROJECT_SAVE_EVENT, "TestProject",
				"testCorrelationId");

		Mockito.verify(messageSender).sendWithMultiTenantSupport(Mockito.any(), // MarsEvent instance
				Mockito.eq("BLCRM") // tenant
		);
	}

	@Test
	void testGetTenantValid() {

		Mockito.when(configuredProjects.getConfiguredTenants()).thenReturn(getTenantsList());

		String tenant = publishEvents.getTenant("NJ-SBE");

		Assertions.assertEquals("NJ-SBE", tenant);
	}

	@Test
	void testGetTenantInvalid() {

		ReflectionTestUtils.setField(publishEvents, "defaultTenant", "BLCRM");
		Mockito.when(configuredProjects.getConfiguredTenants()).thenReturn(getTenantsList());

		String tenant = publishEvents.getTenant("TestProject");

		Assertions.assertEquals("BLCRM", tenant);
	}

	private ProjectEventVO getProjectEventVO() {

		ProjectEventVO projectEventVO = new ProjectEventVO();
		projectEventVO.setProjectId(1L);
		projectEventVO.setProjectName("TestProject");

		return projectEventVO;
	}

	private List<String> getTenantsList() {

		List<String> tenants = new ArrayList<>();
		tenants.add("BLCRM");
		tenants.add("CoverVA");
		tenants.add("NJ-SBE");
		tenants.add("IN-EB");
		return tenants;
	}

}
