package com.mars.tenantmanager.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mars.tenantmanager.contract.ImportUserVO;
import com.mars.tenantmanager.contract.MUser;
import com.mars.tenantmanager.contract.StaffSaveResponse;
import com.mars.tenantmanager.contract.StaffVO;
import com.mars.tenantmanager.contract.User;
import com.mars.tenantmanager.contract.UserProjectRole;
import com.mars.tenantmanager.model.StaffEntity;
import com.mars.tenantmanager.model.TransactionsEntity;
import com.mars.tenantmanager.model.v2.ProjectEntityV2;
import com.mars.tenantmanager.model.v2.ProjectRoleEntityV2;
import com.mars.tenantmanager.repository.StaffRepository;
import com.mars.tenantmanager.repository.TransactionsRepository;
import com.mars.tenantmanager.repository.v2.ProjectRepositoryV2;
import com.mars.tenantmanager.repository.v2.ProjectRoleRepositoryV2;
import com.mars.tenantmanager.util.ADAuthentication;
import com.mars.tenantmanager.util.UpdateUtility;
import com.maximus.mars.contract.BaseResponse;
import com.maximus.mars.contract.ErrorResponse;
import com.maximus.mars.crm.multitenant.service.DateTimeProvider;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static com.mars.tenantmanager.util.TenantManagerConstants.FAIL;
import static com.mars.tenantmanager.util.TenantManagerConstants.FILE_EXTENSION_CSV_CHECK;
import static com.mars.tenantmanager.util.TenantManagerConstants.SUCCESS;
import static com.mars.tenantmanager.util.TenantManagerConstants.TRANSACTION_ID_INVALID;
import static com.mars.tenantmanager.util.TenantManagerConstants.TRANSACTION_STATUS_COMPLETED;
import static com.mars.tenantmanager.util.TenantManagerConstants.TRANSACTION_STATUS_FAILED;
import static com.mars.tenantmanager.util.TenantManagerConstants.TRANSACTION_STATUS_PARTIAL_SUCCESS;

@Service
@Slf4j
@RequiredArgsConstructor
public class ImportUserService {

	private final StaffRepository staffRepository;

	private final ProjectRoleRepositoryV2 projectRoleRepositoryV2;

	private final ProjectRepositoryV2 projectRepositoryV2;

	private final UserServicesImpl userServices;

	private final TransactionsRepository transactionsRepository;

	private final ADAuthentication adAuthentication;

	private final UpdateUtility utility;

	private final ExecutorService executor = Executors.newSingleThreadExecutor();

	private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("M/d/yyyy");

	private static final Pattern VALID_EMAIL_ADDRESS_REGEX = Pattern.compile(
			"^[A-Z0-9._%#+-]+@[A-Z0-9.-]+\\.[A-Z]{2,6}$", Pattern.CASE_INSENSITIVE);

	private final Pattern fileNamePattern = Pattern.compile("^[A-Za-z0-9_-]+\\.csv$");

	private static final String FIRST_NAME = "First Name";

	private static final String LAST_NAME = "Last Name";

	private static final String EMAIL = "Email";

	private static final String ROLE_NAME = "Role Name";

	private static final String STATUS = "Status";

	private static final String IS_MAXIMUS_EMPLOYEE = "Is Maximus Employee";

	private static final String MAXIMUS_ID = "Maximus ID";

	private static final String IMPORT_SUCCESSFUL = "Import successful!";

	@Transactional
	public void validateAndImportUserList(MultipartFile file, BaseResponse response, Long projectId,
			String transactionId, String userId, String traceId) throws IOException {

		String filename = Optional.ofNullable(file.getOriginalFilename()).orElse("");
		log.info("Import user list request received for projectId={}, transactionId={}, userId={}", projectId,
				transactionId, userId);

		TransactionsEntity transactionsEntity = transactionsRepository.getTransactionDetailById(transactionId).orElse(null);

		if (Objects.isNull(transactionsEntity)) {

			setErrorResponse(response, TRANSACTION_ID_INVALID);

			throw new IOException(TRANSACTION_ID_INVALID);
		}

		/* Validate the statement to prevent access to anything but CSV files */
		if (fileNamePattern.matcher(filename).matches()) {

			validateAccess(response, file, projectId, transactionId, traceId, userId);

		} else {

			log.info("Uploaded user list file is not a csv file!");
			setErrorResponse(response, FILE_EXTENSION_CSV_CHECK);
			response.getErrorResponse().setErrorMessage(FILE_EXTENSION_CSV_CHECK);
		}

		if (FAIL.equals(response.getStatus())) {

			String errorMessage =
					response.getErrorResponse() == null ? "" : response.getErrorResponse().getErrorMessage();
			updateTransactionStatus(errorMessage, TRANSACTION_STATUS_FAILED, transactionId);
		}
	}

	private void validateAccess(BaseResponse response, MultipartFile file, Long projectId, String transactionId,
			String traceId, String userId) throws IOException {

		InputStream inputStream = file.getInputStream();
		Stream<String> lines = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8)).lines();
		List<ImportUserVO> userList = new ArrayList<>();
		AtomicInteger counter = new AtomicInteger();
		AtomicBoolean validHeader = new AtomicBoolean(false);

		lines.forEach(line -> {

			if (line.endsWith(",")) {

				line = line + " "; // add a blank space if the last value is not present.
			}

			if (counter.get() == 0) {

				validateHeader(line, response);
				validHeader.set(SUCCESS.equals(response.getStatus()));

			} else {

				if (validHeader.get()) {

					// if there are errors with the header, no need to parse the remaining file.
					parseLine(line, userList, projectId, response);
				}
			}

			counter.incrementAndGet();
		});

		if (SUCCESS.equals(response.getStatus())) {

			if (CollectionUtils.isEmpty(userList)) {

				setErrorResponse(response, "Import User file is empty!");

			} else {

				executor.submit(() -> {

					utility.resetMultiTenantRequestContext();
					String threadName = Thread.currentThread().getName();
					Thread.currentThread().setName(transactionId);
					validateAndImportUserList(userList, projectId, transactionId, traceId, userId);
					Thread.currentThread().setName(threadName);
				});
			}
		}
	}

	@CacheEvict(cacheNames = { "usersByProject" }, allEntries = true, cacheManager = "tenantUnawareCacheManager")
	public void validateAndImportUserList(List<ImportUserVO> userList, Long projectId, String transactionId,
			String traceId, String userId) {

		try {

			log.info("Starting import user list. Number of users to import {} and projectID is {}", userList.size(),
					projectId);
			List<StaffEntity> allUsers = staffRepository.getAllUsersByProjectId(projectId);
			List<ProjectRoleEntityV2> allRoles = projectRoleRepositoryV2.findByProjectId(projectId);
			Optional<ProjectEntityV2> project = projectRepositoryV2.findById(projectId);

			AtomicInteger importedUserCount = new AtomicInteger();

			userList.forEach(user -> {

				validateUser(user, allUsers, allRoles, project);

				if (CollectionUtils.isEmpty(user.getMessages())) {

					try {

						// at this point, because of validation, the project will always be present
						ProjectEntityV2 projectEntity = project.orElse(new ProjectEntityV2());

						StaffSaveResponse staffSaveResponse = userServices.saveStaff(
								getStaffRequest(user, userId, projectEntity, getRole(user.getRoleName(), allRoles)),
								projectEntity.getProjectName(), traceId);

						if (SUCCESS.equals(staffSaveResponse.getStatus())) {

							importedUserCount.incrementAndGet();
							user.getMessages().add(IMPORT_SUCCESSFUL);

						} else {

							user.getMessages().add(staffSaveResponse.getErrorResponse().getErrorMessage());
						}

					} catch (Exception ex) {

						log.error("Exception occurred during import user {}", ex.getLocalizedMessage(), ex);
						user.getMessages().add("Exception occurred during saveStaff " + ex.getLocalizedMessage());
					}
				}
			});

			userList.forEach(user -> log.info("Result = {}", user));

			if (importedUserCount.get() == 0) {

				log.info("Import was failed!");
				updateTransactionStatus(userList, TRANSACTION_STATUS_FAILED, transactionId);

			} else if (importedUserCount.get() < userList.size()) {

				log.info("Import was partially successful!");
				updateTransactionStatus(userList, TRANSACTION_STATUS_PARTIAL_SUCCESS, transactionId);

			} else {

				updateTransactionStatus(userList, TRANSACTION_STATUS_COMPLETED, transactionId);
				log.info("Import is successful");
			}

		} catch (Exception ex) {

			log.error("Exception occurred during import users {}", ex.getLocalizedMessage(), ex);
			updateTransactionStatus(userList, TRANSACTION_STATUS_FAILED, transactionId);
		}
	}

	private ProjectRoleEntityV2 getRole(String roleName, List<ProjectRoleEntityV2> allRoles) {

		ProjectRoleEntityV2 role = null;

		if (CollectionUtils.isNotEmpty(allRoles)) {

			role = allRoles.stream().filter(roleEntityV2 -> roleEntityV2.getRoleName().equalsIgnoreCase(roleName))
					.findFirst().orElse(null);
		}

		return role;
	}

	private StaffVO getStaffRequest(ImportUserVO user, String userId, ProjectEntityV2 project,
			ProjectRoleEntityV2 role) {

		StaffVO request = new StaffVO();
		request.setCreatedBy(userId);
		request.setCreatedOn(DateTimeProvider.get().timeNow().withZoneSameInstant(ZoneOffset.UTC));
		request.setEmail(user.getEmail());
		request.setFirstName(user.getFirstName());
		request.setIsMaximusInternalEmployee(user.getIsMaximusInternalEmployee());
		request.setLastName(user.getLastName());
		request.setMaxId(user.getMaxId());
		request.setMiddleName(user.getMiddleInitial());
		request.setProjectId(project.getProjectId());

		User userVO = new User();
		userVO.setAccountType("Individual - maximus");
		userVO.setCreatedBy(userId);
		userVO.setCreatedOn(DateTimeProvider.get().timeNow().withZoneSameInstant(ZoneOffset.UTC));
		userVO.setInactivateImmediately(false);
		userVO.setOverrideAuthorization("No");
		userVO.setRequirePIIAccess("No");
		userVO.setRequirePHIAccess("No");
		userVO.setUserStatus(user.getStatus());
		userVO.setProjectId(project.getProjectId());
		userVO.setApplicationType(
				StringUtils.isBlank(user.getApplicationType()) ? "ConnectionPoint" : user.getApplicationType());
		userVO.setStartDate(user.getStartDate());
		userVO.setEndDate(user.getEndDate());
		request.setUser(userVO);

		List<UserProjectRole> userProjectRoles = new ArrayList<>();
		UserProjectRole projectRole = new UserProjectRole();
		projectRole.setEndDate(user.getEndDate());
		projectRole.setStartDate(user.getStartDate());
		projectRole.setProjectRoleId(role.getProjectRoleId());
		projectRole.setCreatedBy(userId);
		projectRole.setCreatedOn(DateTimeProvider.get().timeNow().withZoneSameInstant(ZoneOffset.UTC));
		projectRole.setIsDefault(true);
		userProjectRoles.add(projectRole);
		request.setUserProjectRole(userProjectRoles);

		return request;
	}

	private void validateUser(ImportUserVO user, List<StaffEntity> allUsers, List<ProjectRoleEntityV2> allRoles,
			Optional<ProjectEntityV2> project) {

		validateMaxId(user);
		validateRequiredField(user.getLastName(), LAST_NAME, user);
		validateRequiredField(user.getFirstName(), FIRST_NAME, user);
		validateRequiredField(user.getEmail(), EMAIL, user);

		if (!"System".equalsIgnoreCase(user.getLastName())) {

			validateRequiredField(user.getRoleName(), ROLE_NAME, user);
		}

		validateRequiredField(user.getStatus(), STATUS, user);
		convertDates(user);
		validateRequiredField(user.getIsMaximusInternalEmployee(), IS_MAXIMUS_EMPLOYEE, user);

		if ("Yes".equals(user.getIsMaximusInternalEmployee())) {

			validateRequiredField(user.getMaxId(), MAXIMUS_ID, user);
		}

		if (!("Yes".equals(user.getIsMaximusInternalEmployee()) || "No".equals(user.getIsMaximusInternalEmployee()))) {

			user.getMessages()
					.add("Is Maximus Employee [" + user.getIsMaximusInternalEmployee() + "] has to be Yes or No.");
		}

		if (!("ACTIVE".equals(user.getStatus()) || "INACTIVE".equals(user.getStatus()))) {

			user.getMessages().add("Status [" + user.getStatus() + "] has to be ACTIVE or INACTIVE.");
		}

		if (user.getStartDate() == null) {

			user.getMessages().add("Start Date is required.");
		}

		if (project.isEmpty()) {

			user.getMessages().add("Could not find project entity for given project id.");
		}

		if (StringUtils.isNotBlank(user.getMiddleInitial()) && user.getMiddleInitial().length() != 1) {

			user.getMessages().add("Middle Name [" + user.getMiddleInitial() + "] has to be one character only.");
		}

		if ("Yes".equals(user.getIsMaximusInternalEmployee()) && StringUtils.isNotBlank(user.getMaxId())
				&& !StringUtils.isNumeric(user.getMaxId())) {

			user.getMessages().add("Maximus ID [" + user.getMaxId() + "] has to be numeric.");
		}

		if (!validRoleName(user, allRoles)) {

			user.getMessages().add("Role Name [" + user.getRoleName() + "] does not exist for given project");
		}

		if (StringUtils.isNotBlank(user.getMaxId()) && maxIdAlreadyExists(user.getMaxId(), allUsers)) {

			user.getMessages().add("User exists with given Maximus ID [" + user.getMaxId() + "] for given project");
		}

		validateEmail(user, allUsers);
	}

	private void validateEmail(ImportUserVO user, List<StaffEntity> allUsers) {

		if (StringUtils.isNotBlank(user.getEmail())) {

			Matcher matcher = VALID_EMAIL_ADDRESS_REGEX.matcher(user.getEmail());

			if (!matcher.find()) {

				user.getMessages().add("Email [" + user.getEmail() + "] is invalid.");
			}
		}

		if (emailIdAlreadyExists(user.getEmail(), allUsers)) {

			user.getMessages().add("User exists with given Email [" + user.getEmail() + "] for given project");
		}
	}

	private void convertDates(ImportUserVO user) {

		try {

			if (StringUtils.isNotBlank(user.getStartDateString())) {

				user.setStartDate(getDate(user.getStartDateString()));
			}

		} catch (DateTimeParseException e) {

			user.getMessages().add("Start Date is invalid. Date needs to be in mm/dd/yyyy format.\n");
		}

		try {

			if (StringUtils.isNotBlank(user.getEndDateString())) {

				user.setEndDate(getDate(user.getEndDateString()));
			}

		} catch (DateTimeParseException e) {

			user.getMessages().add("End Date is invalid. Date needs to be in mm/dd/yyyy format.\n");
		}

		if (user.getEndDate() != null && user.getEndDate().isBefore(DateTimeProvider.get().timeNow().toLocalDate())) {

			user.getMessages().add("End date cannot be in past.\n");
		}
	}

	private void validateMaxId(ImportUserVO user) {

		if ("Yes".equalsIgnoreCase(user.getIsMaximusInternalEmployee())) {

			MUser mUser = adAuthentication.activeDirectoryLookup(user.getMaxId());
			log.info("MUser returned from AD lookup status={}, validationErrors={}", mUser.getStatus(),
					mUser.getValidationList());

			if (FAIL.equals(mUser.getStatus())) {

				user.getMessages().add("Max ID [" + user.getMaxId() + "] is not valid.");

			} else {

				user.setFirstName(mUser.getFirstName());
				user.setLastName(mUser.getLastName());
				user.setEmail(mUser.getEmail());
			}
		} else {

			user.setMaxId(null); //empty string causes unique constraint violation exception
		}
	}

	private boolean emailIdAlreadyExists(String email, List<StaffEntity> allUsers) {

		boolean emailExists = false;

		if (CollectionUtils.isNotEmpty(allUsers)) {

			emailExists = allUsers.stream().anyMatch(staff -> email.equals(staff.getEmail()));
		}

		return emailExists;
	}

	private boolean maxIdAlreadyExists(String maxId, List<StaffEntity> allUsers) {

		boolean maxIdExists = false;

		if (CollectionUtils.isNotEmpty(allUsers)) {

			maxIdExists = allUsers.stream().anyMatch(staff -> maxId.equals(staff.getMaxId()));
		}

		return maxIdExists;
	}

	private boolean validRoleName(ImportUserVO user, List<ProjectRoleEntityV2> allRoles) {

		boolean validRoleName = false;

		if ("System".equalsIgnoreCase(user.getLastName())) {

			validRoleName = true; // skip role name check for system users

		} else if (CollectionUtils.isNotEmpty(allRoles)) {

			validRoleName = allRoles.stream().anyMatch(role -> user.getRoleName().equalsIgnoreCase(role.getRoleName()));
		}

		return validRoleName;
	}

	private void validateRequiredField(String value, String field, ImportUserVO user) {

		if (StringUtils.isBlank(value)) {

			user.getMessages().add(field + " is Required.");
		}
	}

	private void parseLine(String line, List<ImportUserVO> userList, Long projectId, BaseResponse response) {

		log.info("User record from user import file is {}", line);
		String[] fields = line.split(",");
		boolean notBlankLine = Arrays.stream(fields).anyMatch(StringUtils::isNotBlank);

		if (notBlankLine) {

			if (fields.length != 11) {

				String errorMessage =
						response.getErrorResponse() == null ? "" : response.getErrorResponse().getErrorMessage();
				errorMessage += "Unable to parse line [" + line + "]. It could be because of missing column values. \n";
				setErrorResponse(response, errorMessage);

			} else {

				ImportUserVO user = new ImportUserVO();
				user.setFirstName(fields[0]);
				user.setMiddleInitial(fields[1]);
				user.setLastName(fields[2]);
				user.setEmail(fields[3]);
				user.setMaxId(fields[4]);
				user.setIsMaximusInternalEmployee(fields[5]);
				user.setStartDateString(fields[6]);
				user.setEndDateString(fields[7]);
				user.setStatus(StringUtils.isBlank(fields[8]) ? fields[8] : fields[8].toUpperCase());
				user.setRoleName(fields[9]);
				user.setApplicationType(fields[10]);
				user.setProjectId(projectId);
				userList.add(user);
			}
		}
	}

	private LocalDate getDate(String date) {

		if (StringUtils.isNotBlank(date)) {

			log.info("Converting {} to date", date);

			return LocalDate.parse(date, dateTimeFormatter);
		}

		return null;
	}

	private void validateHeader(String headerLine, BaseResponse response) {

		List<String> errorMessages = new ArrayList<>();

		if (StringUtils.isNotBlank(headerLine)) {

			String[] headers = headerLine.split(",");
			String[] expectedHeaders = { FIRST_NAME, "Middle Name", LAST_NAME, EMAIL, MAXIMUS_ID, IS_MAXIMUS_EMPLOYEE,
					"Start Date", "End Date", STATUS, ROLE_NAME, "Application Type" };

			List<String> actualHeaders = Arrays.asList(headers);
			List<String> missingHeaders = new ArrayList<>(Arrays.asList(expectedHeaders));
			missingHeaders.removeAll(actualHeaders);
			missingHeaders.removeIf(StringUtils::isBlank);
			log.info("actualHeaders {}", actualHeaders);

			if (!missingHeaders.isEmpty()) {

				errorMessages.add("Uploaded file does not contain expected number of header columns\n"
						+ " Header with column name\n" + missingHeaders + "is missing ");

			} else {

				log.info("Header Line from user import file is {}", headerLine);
				checkHeader(headers, 0, FIRST_NAME, "Expected first column to be 'First Name', but found : ",
						errorMessages);
				checkHeader(headers, 1, "Middle Name", "Expected second column to be 'Middle Name', but found : ",
						errorMessages);
				checkHeader(headers, 2, LAST_NAME, "Expected third column to be 'Last Name', but found : ",
						errorMessages);
				checkHeader(headers, 3, EMAIL, "Expected fourth column to be 'Email', but found : ", errorMessages);
				checkHeader(headers, 4, MAXIMUS_ID, "Expected fifth column to be 'Maximus ID', but found : ",
						errorMessages);
				checkHeader(headers, 5, IS_MAXIMUS_EMPLOYEE,
						"Expected sixth column to be 'Is Maximus Employee', but found : ", errorMessages);
				checkHeader(headers, 6, "Start Date", "Expected seventh column to be 'Start Date', but found : ",
						errorMessages);
				checkHeader(headers, 7, "End Date", "Expected eighth column to be 'End Date', but found : ",
						errorMessages);
				checkHeader(headers, 8, STATUS, "Expected ninth column to be 'Status', but found : ", errorMessages);
				checkHeader(headers, 9, ROLE_NAME, "Expected tenth column to be 'Role Name', but found : ",
						errorMessages);
				checkHeader(headers, 10, "Application Type",
						"Expected eleventh column to be 'Application Type', but found : ", errorMessages);
			}

		} else {

			errorMessages.add("User import csv file is empty!!!");
		}

		if (CollectionUtils.isNotEmpty(errorMessages)) {

			setErrorResponse(response, String.join("\n", errorMessages));
		}
	}

	private void checkHeader(String[] headers, int i, String expectedHeaderName, String message,
			List<String> errorMessage) {

		if (Objects.isNull(headers[i])) {

			errorMessage.add(message + " null");

		} else {

			if (!expectedHeaderName.equalsIgnoreCase(headers[i].trim())) {

				errorMessage.add(message + headers[i]);
			}
		}
	}

	private void setErrorResponse(BaseResponse response, String message) {

		if (response.getErrorResponse() == null) {

			response.setErrorResponse(new ErrorResponse());
		}

		response.getErrorResponse().setErrorMessage(message);
		response.setStatus(FAIL);
	}

	public void updateTransactionStatus(List<ImportUserVO> userList, String status, String transactionId) {

		String message = null;

		try {

			message = getJsonString(userList);
			log.info("Result of import user list : {}", message);

			if (message.length() > 20000) {

				message = message.substring(0, 19999);
			}

		} catch (JsonProcessingException e) {

			log.error("Unable to convert userList to json string {}", e.getMessage(), e);
		}

		updateTransactionStatus(message, status, transactionId);
	}

	public void updateTransactionStatus(String message, String status, String transactionId) {

		TransactionsEntity transactionsEntity = transactionsRepository.getTransactionDetailById(transactionId).orElse(null);

		if (transactionsEntity != null) {

			log.info("updateTransactionStatus message {} ", message);
			transactionsEntity.setStatus(status);
			transactionsEntity.setMessage(message);

			transactionsRepository.save(transactionsEntity);
		}
	}

	protected String getJsonString(List<ImportUserVO> importUserVOS) throws JsonProcessingException {

		ObjectMapper objectMapper = new ObjectMapper();
		objectMapper.registerModule(new JavaTimeModule());
		objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
		List<ImportUserVO> failedUsers = importUserVOS.stream()
				.filter(userVO -> (!userVO.getMessages().contains(IMPORT_SUCCESSFUL))).toList();

		return objectMapper.writeValueAsString(failedUsers);
	}

	@PreDestroy
	public void shutdown() {

		// needed to avoid resource leak
		executor.shutdown();
	}

}
