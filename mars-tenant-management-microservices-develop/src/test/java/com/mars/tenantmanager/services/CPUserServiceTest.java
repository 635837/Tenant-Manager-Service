package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.CPUserBaseResponse;
import com.mars.tenantmanager.contract.CPUserReport;
import com.mars.tenantmanager.contract.CPUserReportProjectIdList;
import com.mars.tenantmanager.contract.CPUserRequest;
import com.mars.tenantmanager.contract.ConfigProperties;
import com.mars.tenantmanager.model.v2.ProjectEntityV2;
import com.mars.tenantmanager.model.v2.UserEntityV2;
import com.mars.tenantmanager.repository.v2.ProjectRepositoryV2;
import com.mars.tenantmanager.repository.v2.UserActivityDetailsRepositoryV2;
import com.mars.tenantmanager.repository.v2.UserRepositoryV2;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.maximus.mars.common.credentials.service.AWSS3ManagerService;
import com.maximus.mars.crm.multitenant.service.DateTimeProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;
import software.amazon.awssdk.services.s3.S3Client;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
@ActiveProfiles("test")
class CPUserServiceTest {

	@InjectMocks
	CPUserService cpUserService;

	@Mock
	private UserActivityDetailsRepositoryV2 userActivityDetailsRepositoryV2;

	@Mock
	private UserRepositoryV2 userRepositoryV2;

	@Mock
	private ProjectRepositoryV2 projectRepositoryV2;

	@Mock
	private CPUserReportProjectIdList projectIdList;

	@Mock
	private ConfigProperties configProperties;

	@Mock
	private AWSS3ManagerService awsS3ManagerService;

	MockedStatic<DateTimeProvider> mockedApp;

	@BeforeEach
	@SuppressWarnings("ResultOfMethodCallIgnored")
	void beforeClass() {

		mockedApp = Mockito.mockStatic(DateTimeProvider.class);
		DateTimeProvider mm = mock(DateTimeProvider.class);
		mockedApp.when(DateTimeProvider::get).thenReturn(mm);
		Mockito.lenient().when(mm.timeNow()).thenReturn(ZonedDateTime.parse("2025-03-03T10:15:30+01:00[Europe/Paris]"));

		int reportGenerationDate = 25;
		Double userActiveMaxTime = 6.0;
		String s3path = "user-report/DEV/";

		String region = "us-west-2";
		String externalId = "testExternalId";
		String assumeRole = "arn:aws:iam::640090792064:role/max-connection-point-config-drops-access-role";
		String assumeRoleSessionName = "pcfsession";
		String bucket = "max-connection-point-config-drops";
		String environment = "DEV/";
		int assumeRoleSessionDuration = 3600;

		configProperties.setRegion(region);
		configProperties.setExternalId(externalId);
		configProperties.setAssumeRole(assumeRole);
		configProperties.setAssumeRoleSessionName(assumeRoleSessionName);
		configProperties.setBucket(bucket);
		configProperties.setEnvironment(environment);
		configProperties.setAssumeRoleSessionDuration(assumeRoleSessionDuration);

		ReflectionTestUtils.setField(cpUserService, "reportGenerationDate", reportGenerationDate);
		ReflectionTestUtils.setField(cpUserService, "userActiveMaxTime", userActiveMaxTime);
		ReflectionTestUtils.setField(cpUserService, "s3path", s3path);
	}

	@AfterEach
	void cleanup() {

		mockedApp.close();
	}

	@Test
	void createCPActiveTimeReport() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);
		ZonedDateTime zdtNow = ldNow.atStartOfDay(ZoneOffset.UTC);
		Date now = Date.from(zdtNow.toInstant());

		List<UserEntityV2> userEntityList = new ArrayList<>();
		UserEntityV2 userEntityV2 = new UserEntityV2();
		userEntityV2.setUserId(1L);
		userEntityV2.setCreatedBy("createdBy");
		userEntityV2.setCreatedOn(now);
		userEntityV2.setCorrelationId("correlationId");
		userEntityV2.setProjectId(1L);
		userEntityV2.setAccountAuthorization("Authorize");
		userEntityV2.setAccountAuthorizationdate(ldNow);
		userEntityV2.setAccountType("AccountType");
		userEntityV2.setUuid("uuIID");
		userEntityV2.setUserStatus("ACTIVE");
		userEntityList.add(userEntityV2);
		when(userRepositoryV2.getUsersByProject(Mockito.anyLong())).thenReturn(userEntityList);
		List<CPUserReport> userReportList = new ArrayList<>();
		CPUserReport cpUserReport = new CPUserReport();
		cpUserReport.setUserId(1L);
		cpUserReport.setActionId("actionId");
		cpUserReport.setActivityId(1L);
		cpUserReport.setSessionTime(zdtNow);
		cpUserReport.setDate(LocalDate.now(ZoneOffset.UTC));
		cpUserReport.setDay(4);
		cpUserReport.setMonth(1);
		cpUserReport.setFirstName("Prem");
		cpUserReport.setLastName("P");
		cpUserReport.setEmail("premp@maximus.com");
		userReportList.add(cpUserReport);
		when(userActivityDetailsRepositoryV2.getActiveUserReport(Mockito.anyLong(), Mockito.anyLong(), Mockito.any(),
				Mockito.any())).thenReturn(userReportList);
		CPUserRequest cpUserRequest = new CPUserRequest();
		cpUserRequest.setProjectId(1L);
		cpUserRequest.setStartDate(ldNow);
		cpUserRequest.setEndDate(ldNow);
		CPUserBaseResponse cpUserBaseResponse = cpUserService.createCPActiveTimeReport(cpUserRequest);

		assertNotNull(cpUserBaseResponse);
	}

	@Test
	void initiateActiveUserReportGenerationTest(@Mock S3Client s3) {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);

		List<Long> projectIds = new ArrayList<>();
		projectIds.add(1L);
		when(projectIdList.getProjectId()).thenReturn(projectIds);
		List<UserEntityV2> userEntityList = new ArrayList<>();
		UserEntityV2 userEntityV2 = new UserEntityV2();
		userEntityV2.setUserId(1L);
		userEntityV2.setUserStatus("ACTIVE");
		userEntityV2.setStaffId(1L);
		userEntityList.add(userEntityV2);

		when(userRepositoryV2.getUsersByProject(Mockito.anyLong())).thenReturn(userEntityList);

		ProjectEntityV2 projectEntity = new ProjectEntityV2();
		projectEntity.setProjectName("TM");
		projectEntity.setProjectId(1L);
		when(projectRepositoryV2.findById(Mockito.any())).thenReturn(Optional.of(projectEntity));

		List<CPUserReport> userReportList = new ArrayList<>();
		CPUserReport cpUserReport = new CPUserReport();
		cpUserReport.setUserId(1L);
		cpUserReport.setFirstName("prem");
		cpUserReport.setLastName("p");
		cpUserReport.setEmail("prem@maximus.com");
		cpUserReport.setDate(ldNow);
		userReportList.add(cpUserReport);

		when(userActivityDetailsRepositoryV2.getActiveUserReport(Mockito.anyLong(), Mockito.anyLong(), Mockito.any(),
				Mockito.any())).thenReturn(userReportList);
		when(awsS3ManagerService.awsS3ClientWithAssumedRole(Mockito.anyString(), Mockito.anyString(), Mockito.anyInt(),
				Mockito.anyString(), Mockito.anyString())).thenReturn(s3);

		cpUserService.initiateActiveUserReportGeneration();

		verify(projectIdList, times(2)).getProjectId();
	}

	@Test
	void createCPActiveTimeReportTest(@Mock S3Client s3) {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);

		CPUserRequest cpUserRequest = new CPUserRequest();
		cpUserRequest.setProjectId(1L);
		cpUserRequest.setStartDate(ldNow);
		cpUserRequest.setEndDate(ldNow.plusDays(1));

		List<UserEntityV2> userEntityList = new ArrayList<>();
		UserEntityV2 userEntityV2 = new UserEntityV2();
		userEntityV2.setUserId(1L);
		userEntityV2.setUserStatus("ACTIVE");
		userEntityList.add(userEntityV2);

		when(userRepositoryV2.getUsersByProject(Mockito.anyLong())).thenReturn(userEntityList);

		List<CPUserReport> userReportList = new ArrayList<>();
		CPUserReport cpUserReport = new CPUserReport();
		cpUserReport.setUserId(1L);
		cpUserReport.setFirstName("prem");
		cpUserReport.setLastName("p");
		cpUserReport.setEmail("prem@maximus.com");
		cpUserReport.setDate(ldNow);
		userReportList.add(cpUserReport);

		when(userActivityDetailsRepositoryV2.getActiveUserReport(Mockito.anyLong(), Mockito.anyLong(), Mockito.any(),
				Mockito.any())).thenReturn(userReportList);

		ProjectEntityV2 projectEntity = new ProjectEntityV2();
		projectEntity.setProjectName("TM");
		projectEntity.setProjectId(1L);
		when(projectRepositoryV2.findById(Mockito.any())).thenReturn(Optional.of(projectEntity));

		when(awsS3ManagerService.awsS3ClientWithAssumedRole(configProperties.getAssumeRole(),
				configProperties.getAssumeRoleSessionName(), configProperties.getAssumeRoleSessionDuration(),
				configProperties.getRegion(), configProperties.getExternalId())).thenReturn(s3);

		CPUserBaseResponse response = cpUserService.createCPActiveTimeReport(cpUserRequest);

		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
	}

	@Test
	void createCPActiveTimeReportWithNegativeScenario() {

		LocalDate ldNow = LocalDate.now(ZoneOffset.UTC);

		CPUserRequest cpUserRequest = new CPUserRequest();
		cpUserRequest.setProjectId(1L);
		cpUserRequest.setStartDate(ldNow);
		cpUserRequest.setEndDate(ldNow.plusDays(1));

		when(userRepositoryV2.getUsersByProject(Mockito.anyLong())).thenReturn(null);

		CPUserBaseResponse response = cpUserService.createCPActiveTimeReport(cpUserRequest);

		assertEquals(TenantManagerConstants.FAIL, response.getStatus());
	}

}
