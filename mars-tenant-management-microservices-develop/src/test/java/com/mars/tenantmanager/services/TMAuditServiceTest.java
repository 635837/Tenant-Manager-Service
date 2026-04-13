package com.mars.tenantmanager.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mars.tenantmanager.contract.UserStaffCombinedVO;
import com.mars.tenantmanager.model.AuditLogEntity;
import com.mars.tenantmanager.repository.AuditLogRepository;
import com.mars.tenantmanager.repository.UserRepository;
import com.maximus.mars.crm.multitenant.service.DateTimeProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

import java.time.ZonedDateTime;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
@ActiveProfiles("test")
class TMAuditServiceTest {

	@InjectMocks
	TMAuditService tmAuditService;

	@Mock
	private AuditLogRepository auditLogRepository;

	@Mock
	private UserRepository userRepository;

	@Spy
	private ObjectMapper mapper;

	MockedStatic<DateTimeProvider> mockedDateTimeProvider;

	@BeforeEach
	@SuppressWarnings("ResultOfMethodCallIgnored")
	void init() {

		mockedDateTimeProvider = Mockito.mockStatic(DateTimeProvider.class);
		DateTimeProvider mm = mock(DateTimeProvider.class);
		mockedDateTimeProvider.when(DateTimeProvider::get).thenReturn(mm);
		Mockito.lenient().when(mm.timeNow()).thenReturn(ZonedDateTime.now());
	}

	@AfterEach
	void tearDown() {

		mockedDateTimeProvider.close();
	}

	@ParameterizedTest
	@ValueSource(strings = { "PROJECT_ROLE_SAVE_EVENT", "PROJECT_ROLE_UPDATE_EVENT", "USER_UPDATE_EVENT",
			"STAFF_UPDATE_EVENT" })
	void generateAuditEvent_success_test(String eventName) throws JsonProcessingException {

		// ARRANGE
		Object eventData = new Object();
		String projectName = "TestProject";
		String createdBy = "123";
		String updatedBy = "456";
		doReturn("{}").when(mapper).writeValueAsString(any());

		// ACT
		tmAuditService.generateAuditEvent(eventData, eventName, projectName, createdBy, updatedBy);

		// ASSERT
		verify(auditLogRepository).save(any(AuditLogEntity.class));
	}

	@Test
	void generateAuditEvent_nonMatchingEvent_noAuditLog_test() {

		// ARRANGE
		Object eventData = new Object();
		String eventName = "OTHER_EVENT";
		String projectName = "TestProject";
		String createdBy = "123";
		String updatedBy = "456";

		// ACT
		tmAuditService.generateAuditEvent(eventData, eventName, projectName, createdBy, updatedBy);

		// ASSERT
		verify(auditLogRepository, never()).save(any(AuditLogEntity.class));
	}

	@Test
	void generateAuditEvent_jsonProcessingException_logged_test() throws Exception {

		// ARRANGE
		Object eventData = new Object();
		String eventName = "PROJECT_ROLE_SAVE_EVENT";
		String projectName = "TestProject";
		String createdBy = "123";
		String updatedBy = "456";
		doThrow(new JsonProcessingException("error") {

		}).when(mapper).writeValueAsString(any());

		// ACT
		tmAuditService.generateAuditEvent(eventData, eventName, projectName, createdBy, updatedBy);

		// ASSERT
		verify(auditLogRepository, never()).save(any(AuditLogEntity.class));
	}

	@Test
	void saveAuditLog_numericActionedBy_userFound_test() {

		// ARRANGE
		String auditType = "type";
		String action = "action";
		String projectName = "project";
		String clientIpAddress = "127.0.0.1";
		String actionedBy = "123";
		String data = "{}";
		UserStaffCombinedVO userStaff = new UserStaffCombinedVO();
		userStaff.setMaxId("999");
		when(userRepository.fetchUserAndStaffByApplicationType(anyLong(), anyString())).thenReturn(Optional.of(userStaff));

		// ACT
		tmAuditService.saveAuditLog(auditType, action, projectName, clientIpAddress, actionedBy, data);

		// ASSERT
		verify(auditLogRepository).save(any(AuditLogEntity.class));
	}

	@Test
	void saveAuditLog_numericActionedBy_userNotFound_test() {

		// ARRANGE
		String auditType = "type";
		String action = "action";
		String projectName = "project";
		String clientIpAddress = "127.0.0.1";
		String actionedBy = "123";
		String data = "{}";
		when(userRepository.fetchUserAndStaffByApplicationType(anyLong(), anyString())).thenReturn(Optional.empty());

		// ACT
		tmAuditService.saveAuditLog(auditType, action, projectName, clientIpAddress, actionedBy, data);

		// ASSERT
		verify(auditLogRepository).save(any(AuditLogEntity.class));
	}

	@Test
	void saveAuditLog_nonNumericActionedBy_test() {

		// ARRANGE
		String auditType = "type";
		String action = "action";
		String projectName = "project";
		String clientIpAddress = "127.0.0.1";
		String actionedBy = "notANumber";
		String data = "{}";

		// ACT
		tmAuditService.saveAuditLog(auditType, action, projectName, clientIpAddress, actionedBy, data);

		// ASSERT
		verify(auditLogRepository).save(any(AuditLogEntity.class));
		verify(userRepository, never()).fetchUserAndStaffByApplicationType(anyLong(), anyString());
	}

	@Test
	void saveAuditLog_exception_logged_test() {

		// ARRANGE
		String auditType = "type";
		String action = "action";
		String projectName = "project";
		String clientIpAddress = "127.0.0.1";
		String actionedBy = "notANumber";
		String data = "{}";
		doThrow(new RuntimeException("error")).when(auditLogRepository).save(any(AuditLogEntity.class));

		// ACT
		tmAuditService.saveAuditLog(auditType, action, projectName, clientIpAddress, actionedBy, data);

		// ASSERT
		verify(auditLogRepository).save(any(AuditLogEntity.class));
	}

}
