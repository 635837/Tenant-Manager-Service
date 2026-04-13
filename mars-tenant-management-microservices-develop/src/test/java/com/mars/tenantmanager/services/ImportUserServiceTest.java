package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.ImportUserVO;
import com.mars.tenantmanager.contract.MUser;
import com.mars.tenantmanager.contract.StaffSaveResponse;
import com.mars.tenantmanager.model.StaffEntity;
import com.mars.tenantmanager.model.TransactionsEntity;
import com.mars.tenantmanager.model.v2.ProjectEntityV2;
import com.mars.tenantmanager.model.v2.ProjectRoleEntityV2;
import com.mars.tenantmanager.repository.StaffRepository;
import com.mars.tenantmanager.repository.TransactionsRepository;
import com.mars.tenantmanager.repository.v2.ProjectRepositoryV2;
import com.mars.tenantmanager.repository.v2.ProjectRoleRepositoryV2;
import com.mars.tenantmanager.util.ADAuthentication;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.mars.tenantmanager.util.UpdateUtility;
import com.maximus.mars.contract.BaseResponse;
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
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import javax.sql.DataSource;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
@EnableAutoConfiguration(exclude = { FlywayAutoConfiguration.class, DataSourceAutoConfiguration.class })
@ActiveProfiles("test")
@TestPropertySource(properties = { "spring.jpa.database=mysql",
		"spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver", "spring.jpa.hibernate.ddl-auto=none",
		"spring.jmx.default-domain= test2", "mars.s3.s3-file-path=DEV" })
class ImportUserServiceTest {

	@Mock
	@SuppressWarnings("unused")
	UpdateUtility utility;

	@Mock
	@SuppressWarnings("unused")
	DataSource dataSource;

	@Mock
	private StaffRepository staffRepository;

	@Mock
	private UserServicesImpl userServices;

	@Mock
	private ProjectRoleRepositoryV2 projectRoleRepositoryV2;

	@Mock
	private ProjectRepositoryV2 projectRepositoryV2;

	@Mock
	@SuppressWarnings("unused")
	private TenantManagerService tenantManagerService;

	@Mock
	private TransactionsRepository transactionsRepository;

	@Mock
	private ADAuthentication adAuthentication;

	MockedStatic<DateTimeProvider> mockedApp;

	@InjectMocks
	ImportUserService importUserService;

	@BeforeEach
	@SuppressWarnings("ResultOfMethodCallIgnored")
	void init() {

		mockedApp = Mockito.mockStatic(DateTimeProvider.class);
		DateTimeProvider mm = mock(DateTimeProvider.class);
		mockedApp.when(DateTimeProvider::get).thenReturn(mm);
		Mockito.lenient().when(mm.timeNow()).thenReturn(ZonedDateTime.parse("2025-03-03T10:15:30+01:00[Europe/Paris]"));
	}

	@AfterEach
	void cleanup() {

		mockedApp.close();
	}

	@Test
	void updateTransactionStatusTest() {
		// Arrange
		List<ImportUserVO> userList = new ArrayList<>();
		ImportUserVO importUserVO = new ImportUserVO();
		importUserVO.setStatus("ACTIVE");
		importUserVO.setEmail("p@maximus.com");
		importUserVO.setProjectId(1L);
		userList.add(importUserVO);

		TransactionsEntity transactionsEntity = new TransactionsEntity();
		transactionsEntity.setTransactionId(1L);
		transactionsEntity.setTransactionType("ACTIVE");
		transactionsEntity.setMessage("TransactionStatus");

		when(transactionsRepository.getTransactionDetailById("transactionId")).thenReturn(Optional.of(transactionsEntity));

		// Act
		importUserService.updateTransactionStatus(userList, "ACTIVE", "transactionId");

		// Assert
		// The message should be a JSON string containing the userList
		assertEquals("ACTIVE", transactionsEntity.getStatus());
		assertNotNull(transactionsEntity.getMessage());
		// Optionally, check that save was called
		verify(transactionsRepository).save(transactionsEntity);
	}

	@Test
	void validateAndImportUserListTest() {
		// Arrange
		List<StaffEntity> allUsers = new ArrayList<>();
		StaffEntity staffEntity = new StaffEntity();
		staffEntity.setStaffId(1L);
		staffEntity.setEmail("prem@maximus.com");
		staffEntity.setFirstName("prem");
		staffEntity.setMaxId("340368");
		allUsers.add(staffEntity);
		when(staffRepository.getAllUsersByProjectId(Mockito.anyLong())).thenReturn(allUsers);

		List<ProjectRoleEntityV2> allRoles = new ArrayList<>();
		ProjectRoleEntityV2 projectRoleEntityV2 = new ProjectRoleEntityV2();
		projectRoleEntityV2.setProjectRoleId(1L);
		projectRoleEntityV2.setRoleName("Approver");
		projectRoleEntityV2.setProjectId(1L);
		projectRoleEntityV2.setRoleDesc("Approves");
		allRoles.add(projectRoleEntityV2);
		when(projectRoleRepositoryV2.findByProjectId(Mockito.anyLong())).thenReturn(allRoles);

		ProjectEntityV2 projectEntity = new ProjectEntityV2();
		projectEntity.setProjectId(1L);
		projectEntity.setProjectName("TenantManager");
		projectEntity.setContractId("contactId");
		Optional<ProjectEntityV2> project = Optional.of(projectEntity);
		when(projectRepositoryV2.findById(Mockito.anyLong())).thenReturn(project);

		MUser mUser = new MUser();
		mUser.setStatus(TenantManagerConstants.SUCCESS);
		mUser.setEmail("p@maximus.com");
		mUser.setFirstName("Pragati");
		mUser.setLastName("TestLastName");
		when(adAuthentication.activeDirectoryLookup(Mockito.anyString())).thenReturn(mUser);

		List<ImportUserVO> userList = new ArrayList<>();
		ImportUserVO importUserVO = new ImportUserVO();
		importUserVO.setProjectId(1L);
		importUserVO.setFirstName("Pragati");
		importUserVO.setLastName("TestLastName");
		importUserVO.setEmail("pragatidixit@maximus.com");
		importUserVO.setRoleName("Approver");
		importUserVO.setStatus("ACTIVE");
		importUserVO.setIsMaximusInternalEmployee("Yes");
		importUserVO.setMaxId("340369");
		importUserVO.setMiddleInitial("P");
		importUserVO.setStartDate(LocalDate.now());
		userList.add(importUserVO);

		StaffSaveResponse staffSaveResponse = new StaffSaveResponse();
		staffSaveResponse.setStatus(TenantManagerConstants.SUCCESS);
		when(userServices.saveStaff(Mockito.any(), Mockito.anyString(), Mockito.any())).thenReturn(staffSaveResponse);

		TransactionsEntity transactionsEntity = new TransactionsEntity();
		transactionsEntity.setTransactionId(1L);
		transactionsEntity.setTransactionType("ACTIVE");
		transactionsEntity.setMessage("TransactionStatus");
		when(transactionsRepository.getTransactionDetailById(Mockito.anyString())).thenReturn(Optional.of(transactionsEntity));

		// Act
		importUserService.validateAndImportUserList(userList, 1L, "transactionId", "traceId", "userId");

		// Assert
		assertEquals(TenantManagerConstants.TRANSACTION_STATUS_COMPLETED, transactionsEntity.getStatus());
		assertNotNull(transactionsEntity.getMessage());
		verify(transactionsRepository).save(transactionsEntity);
	}

	@Test
	void validateAndImportUserListTestWithNegativeScenario() {

		List<StaffEntity> allUsers = new ArrayList<>();
		StaffEntity staffEntity = new StaffEntity();
		staffEntity.setStaffId(1L);
		staffEntity.setEmail("prem@maximus.com");
		staffEntity.setFirstName("prem");
		staffEntity.setMaxId("340368");
		allUsers.add(staffEntity);

		when(staffRepository.getAllUsersByProjectId(Mockito.any())).thenReturn(allUsers);

		List<ProjectRoleEntityV2> allRoles = new ArrayList<>();
		ProjectRoleEntityV2 projectRoleEntityV2 = new ProjectRoleEntityV2();
		projectRoleEntityV2.setProjectRoleId(1L);
		projectRoleEntityV2.setRoleName("Approver");
		projectRoleEntityV2.setProjectId(1L);
		projectRoleEntityV2.setRoleDesc("Approves");
		allRoles.add(projectRoleEntityV2);

		when(projectRoleRepositoryV2.findByProjectId(Mockito.any())).thenReturn(allRoles);

		ProjectEntityV2 projectEntity = new ProjectEntityV2();
		projectEntity.setProjectId(1L);
		projectEntity.setProjectName("TenantManager");
		projectEntity.setContractId("contactId");
		Optional<ProjectEntityV2> project = Optional.of(projectEntity);
		when(projectRepositoryV2.findById(Mockito.any())).thenReturn(project);

		List<ImportUserVO> userList = new ArrayList<>();
		ImportUserVO importUserVO = new ImportUserVO();
		importUserVO.setRoleName("");
		importUserVO.setEmail("");
		userList.add(importUserVO);

		TransactionsEntity transactionsEntity = new TransactionsEntity();
		transactionsEntity.setTransactionId(1L);
		transactionsEntity.setTransactionType("ACTIVE");
		transactionsEntity.setMessage("TransactionStatus");
		when(transactionsRepository.getTransactionDetailById(Mockito.any())).thenReturn(Optional.of(transactionsEntity));

		importUserService.validateAndImportUserList(userList, 1L, "transactionId", "traceId", "userId");
	}

	@Test
	void validateAndImportUserListTestWithFalseScenario() {

		List<StaffEntity> allUsers = new ArrayList<>();
		StaffEntity staffEntity = new StaffEntity();
		staffEntity.setStaffId(1L);
		staffEntity.setEmail("pragatidixit@maximus.com");
		staffEntity.setFirstName("prem");
		staffEntity.setMaxId("340368");
		allUsers.add(staffEntity);

		when(staffRepository.getAllUsersByProjectId(Mockito.anyLong())).thenReturn(allUsers);

		List<ProjectRoleEntityV2> allRoles = new ArrayList<>();
		ProjectRoleEntityV2 projectRoleEntityV2 = new ProjectRoleEntityV2();
		projectRoleEntityV2.setProjectRoleId(1L);
		projectRoleEntityV2.setRoleName("Approver");
		projectRoleEntityV2.setProjectId(1L);
		projectRoleEntityV2.setRoleDesc("Approves");
		allRoles.add(projectRoleEntityV2);

		when(projectRoleRepositoryV2.findByProjectId(Mockito.anyLong())).thenReturn(allRoles);

		ProjectEntityV2 projectEntity = new ProjectEntityV2();
		projectEntity.setProjectId(1L);
		projectEntity.setProjectName("TenantManager");
		projectEntity.setContractId("contactId");
		Optional<ProjectEntityV2> project = Optional.of(projectEntity);
		when(projectRepositoryV2.findById(Mockito.anyLong())).thenReturn(project);

		MUser mUser = new MUser();
		mUser.setStatus(TenantManagerConstants.SUCCESS);
		mUser.setEmail("p@maximus.com");
		mUser.setFirstName("Pragati");
		mUser.setLastName("TestLastName");
		when(adAuthentication.activeDirectoryLookup(Mockito.anyString())).thenReturn(mUser);

		List<ImportUserVO> userList = new ArrayList<>();
		ImportUserVO importUserVO = new ImportUserVO();
		importUserVO.setProjectId(1L);
		importUserVO.setFirstName("Pragati Prakash");
		importUserVO.setLastName("Pragati TestLastName");
		importUserVO.setEmail("pragatidixit@maximus.com");
		importUserVO.setRoleName("Tester");
		importUserVO.setStatus("ACTIVE");
		importUserVO.setIsMaximusInternalEmployee("Yes");
		importUserVO.setMaxId("340369Pragati");
		importUserVO.setMiddleInitial("Pragati D");
		importUserVO.setStartDate(LocalDate.now());
		importUserVO.setEndDate(LocalDate.now().minusDays(10));
		importUserVO.setStartDateString("2022-03-12");
		importUserVO.setEndDateString("2022-03-12");
		userList.add(importUserVO);

		TransactionsEntity transactionsEntity = new TransactionsEntity();
		transactionsEntity.setTransactionId(1L);
		transactionsEntity.setTransactionType("ACTIVE");
		transactionsEntity.setMessage("TransactionStatus");

		importUserService.validateAndImportUserList(userList, 1L, "transactionId", "traceId", "userId");
	}

	@Test
	void validateAndImportUserListTest1() throws IOException {

		String expectedHeaders = "First Name,Middle Name,Last Name,Email,Maximus ID,Is Maximus Employee,Start Date,,End Date,Status,Role Name,Application Type";
		MockMultipartFile firstFile = new MockMultipartFile("data", "filename.csv", "text/plain",
				expectedHeaders.getBytes());
		BaseResponse baseResponse = new BaseResponse();
		TransactionsEntity transactionsEntity = new TransactionsEntity();
		transactionsEntity.setTransactionId(1L);
		transactionsEntity.setCorelationId("testCorrelationId");

		when(transactionsRepository.getTransactionDetailById("testCorrelationId")).thenReturn(Optional.of(transactionsEntity));

		importUserService.validateAndImportUserList(firstFile, baseResponse, 1L, "testCorrelationId", "414578", "testTraceId");
	}

	@Test
	void validateAndImportUserListTestN1() throws IOException {

		MockMultipartFile firstFile = new MockMultipartFile("data", "filename.csv", "text/plain", " ".getBytes());
		BaseResponse baseResponse = new BaseResponse();
		TransactionsEntity transactionsEntity = new TransactionsEntity();
		transactionsEntity.setTransactionId(1L);
		transactionsEntity.setCorelationId("testCorrelationId");

		when(transactionsRepository.getTransactionDetailById("testCorrelationId")).thenReturn(Optional.of(transactionsEntity));

		importUserService.validateAndImportUserList(firstFile, baseResponse, 1L, "testCorrelationId", "414578", "testTraceId");
	}

}
