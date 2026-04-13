package com.mars.tenantmanager.events;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.mars.tenantmanager.contract.ConfiguredProjects;
import com.maximus.mars.crm.event.library.model.EventStatusEnum;
import com.maximus.mars.crm.event.library.model.MarsEvent;
import com.maximus.mars.crm.event.library.publisher.JMSMessageSender;
import com.maximus.mars.crm.event.library.util.InvalidEventNameException;
import com.maximus.mars.crm.event.library.util.InvalidPayloadException;
import com.maximus.mars.crm.event.library.util.InvalidProjectNameException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class PublishEvents {

	private final JMSMessageSender messageSender;

	private final ConfiguredProjects configuredProjects;

	@Value("${mars.multitenant.defaultTenant}")
	String defaultTenant;

	public void publishEventsToTopic(Object data, Long projectId, String eventName, String projectName,
			String correlationId) {

		try {

			MarsEvent marsEvent = new MarsEvent(data, eventName, EventStatusEnum.SUCCESS);
			marsEvent.setProjectId(projectId);
			marsEvent.setProjectName(projectName);
			marsEvent.setCorrelationId(correlationId);
			boolean sent = messageSender.sendWithMultiTenantSupport(marsEvent, getTenant(projectName));
			log.info("Event {} publish is success = {}", eventName, sent);

		} catch (InvalidEventNameException | InvalidPayloadException | InvalidProjectNameException e) {

			log.error("Unable to sent build event for projectName: {}, error: {}", projectName,
					ExceptionUtils.getRootCauseMessage(e));
		}
	}

	protected String getTenant(String projectName) {
		return configuredProjects.getConfiguredTenants()
				.stream()
				.anyMatch(t -> t.equalsIgnoreCase(projectName)) ? projectName : defaultTenant;
	}

}
