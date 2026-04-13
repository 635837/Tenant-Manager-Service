package com.mars.tenantmanager.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mars.tenantmanager.contract.UserStaffCombinedVO;
import com.mars.tenantmanager.model.AuditLogEntity;
import com.mars.tenantmanager.repository.AuditLogRepository;
import com.mars.tenantmanager.repository.UserRepository;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.maximus.mars.crm.multitenant.service.DateTimeProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import static com.mars.tenantmanager.util.TenantManagerConstants.AUDIT_ACTION_TYPE_CREATE;
import static com.mars.tenantmanager.util.TenantManagerConstants.AUDIT_ACTION_TYPE_UPDATE;
import static com.mars.tenantmanager.util.TenantManagerConstants.AUDIT_EVENT_TYPE_USER_ROLE;
import static com.mars.tenantmanager.util.TenantManagerConstants.PROJECT_ROLE_SAVE_EVENT;
import static com.mars.tenantmanager.util.TenantManagerConstants.PROJECT_ROLE_UPDATE_EVENT;
import static com.mars.tenantmanager.util.TenantManagerConstants.STAFF_UPDATE_EVENT;
import static com.mars.tenantmanager.util.TenantManagerConstants.USER_UPDATE_EVENT;

@Slf4j
@Service
@RequiredArgsConstructor
public class TMAuditService {

	private final AuditLogRepository auditLogRepository;

	private final UserRepository userRepository;

	private final ObjectMapper mapper;

	public void generateAuditEvent(Object eventData, String eventName, String projectName, String createdBy,
			String updatedBy) {

		String auditAction;

		try {

			if (PROJECT_ROLE_SAVE_EVENT.equalsIgnoreCase(eventName) || PROJECT_ROLE_UPDATE_EVENT.equalsIgnoreCase(
					eventName) || USER_UPDATE_EVENT.equalsIgnoreCase(eventName) || STAFF_UPDATE_EVENT.equalsIgnoreCase(
					eventName)) {

				auditAction = PROJECT_ROLE_SAVE_EVENT.equalsIgnoreCase(eventName)
						? AUDIT_ACTION_TYPE_CREATE
						: AUDIT_ACTION_TYPE_UPDATE;
				String actionedBy = auditAction.equalsIgnoreCase(AUDIT_ACTION_TYPE_CREATE) ? createdBy : updatedBy;
				saveAuditLog(AUDIT_EVENT_TYPE_USER_ROLE, auditAction, projectName, null, actionedBy,
						mapper.writeValueAsString(eventData));
			}

		} catch (JsonProcessingException e) {

			log.error("Exception in generateEvent() -> ", e);
		}
	}

	public void saveAuditLog(String auditType, String action, String projectName, String clientIpAddress,
			String actionedBy, String data) {

		AuditLogEntity auditLogEntity = new AuditLogEntity();

		try {

			auditLogEntity.setAuditEventType(auditType);
			auditLogEntity.setAuditActionType(action);
			auditLogEntity.setProjectName(projectName);
			auditLogEntity.setClientIPAddress(clientIpAddress);
			auditLogEntity.setData(data);

			if (StringUtils.isNumeric(actionedBy)) {

				UserStaffCombinedVO userStaff = userRepository.fetchUserAndStaffByApplicationType(
						Long.parseLong(actionedBy), TenantManagerConstants.APPLICATION_TYPE_TM).orElse(null);
				auditLogEntity.setActionedBy(userStaff != null ? userStaff.getMaxId() : null);
			}

			auditLogEntity.setActionedOn(DateTimeProvider.get().timeNow());
			auditLogRepository.save(auditLogEntity);
			log.info("Success capturing Audit log for {}, {}, {}, {} ", auditType, action, projectName, actionedBy);

		} catch (Exception ex) {

			log.error("Error capturing Audit log for {}, {}, {}, {} with exception", auditType, action, projectName,
					actionedBy, ex);
		}
	}

}
