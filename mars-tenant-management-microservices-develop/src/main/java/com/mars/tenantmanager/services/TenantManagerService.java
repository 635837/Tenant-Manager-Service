package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.ActiveUserResponse;
import com.mars.tenantmanager.contract.AutoCompleteResponse;
import com.mars.tenantmanager.contract.CommonResponse;
import com.mars.tenantmanager.contract.PaginatedResponse;
import com.mars.tenantmanager.contract.ProjectBaseResponse;
import com.mars.tenantmanager.contract.ProjectContact;
import com.mars.tenantmanager.contract.ProjectList;
import com.mars.tenantmanager.contract.ProjectRequest;
import com.mars.tenantmanager.contract.ProjectResponse;
import com.mars.tenantmanager.contract.ProjectStandaloneResponse;
import com.mars.tenantmanager.contract.ProjectStatus;
import com.mars.tenantmanager.contract.StaffResponse;
import com.mars.tenantmanager.contract.StaffSaveResponse;
import com.mars.tenantmanager.contract.StaffSearchResponse;
import com.mars.tenantmanager.contract.StaffVO;
import com.mars.tenantmanager.contract.TMUserResponse;
import com.mars.tenantmanager.contract.TeamUserAutoCompleteRequest;
import com.mars.tenantmanager.contract.TeamUserAutoCompleteResponse;
import com.mars.tenantmanager.contract.TeamUserSaveRequest;
import com.mars.tenantmanager.contract.TeamUserSaveResponse;
import com.mars.tenantmanager.contract.TeamUserVO;
import com.mars.tenantmanager.contract.TenantBaseResponse;
import com.mars.tenantmanager.contract.User;
import com.mars.tenantmanager.contract.UserActivityDetailsVO;
import com.mars.tenantmanager.contract.UserAutoCompleteRequest;
import com.mars.tenantmanager.contract.UserDetails;
import com.mars.tenantmanager.contract.UserDetailsResponse;
import com.mars.tenantmanager.contract.UserDisplayNameResponse;
import com.mars.tenantmanager.contract.UserIdList;
import com.mars.tenantmanager.contract.UserInfo;
import com.mars.tenantmanager.contract.UserInfoRequest;
import com.mars.tenantmanager.contract.UserInfoResponse;
import com.mars.tenantmanager.contract.UserListResponse;
import com.mars.tenantmanager.contract.UserPermissionGroupRequest;
import com.mars.tenantmanager.contract.UserProjectRole;
import com.mars.tenantmanager.contract.UserResponseAutoComplete;
import com.mars.tenantmanager.contract.UserStaffCombinedVO;
import com.mars.tenantmanager.contract.UserVO;
import com.mars.tenantmanager.events.EventPublisher;
import com.mars.tenantmanager.model.BusinessUnitEntity;
import com.mars.tenantmanager.model.ProjectContactEntity;
import com.mars.tenantmanager.model.ProjectEntity;
import com.mars.tenantmanager.model.ProjectRoleEntity;
import com.mars.tenantmanager.model.ProjectStatusEntity;
import com.mars.tenantmanager.model.StaffEntity;
import com.mars.tenantmanager.model.TeamUserEntity;
import com.mars.tenantmanager.model.UserActivityDetailsEntity;
import com.mars.tenantmanager.model.UserEntity;
import com.mars.tenantmanager.model.UserHistory;
import com.mars.tenantmanager.model.UserProjectRoleEntity;
import com.mars.tenantmanager.repository.BusinessUnitRepository;
import com.mars.tenantmanager.repository.ProjectContactEntityRepository;
import com.mars.tenantmanager.repository.ProjectRepository;
import com.mars.tenantmanager.repository.ProjectRoleRepository;
import com.mars.tenantmanager.repository.ProjectSpecification;
import com.mars.tenantmanager.repository.StaffRepository;
import com.mars.tenantmanager.repository.StaffSpecification;
import com.mars.tenantmanager.repository.TeamRepository;
import com.mars.tenantmanager.repository.TeamUserRepository;
import com.mars.tenantmanager.repository.UserActivityDetailsRepository;
import com.mars.tenantmanager.repository.UserHistoryRepository;
import com.mars.tenantmanager.repository.UserProjectRoleRepository;
import com.mars.tenantmanager.repository.UserRepository;
import com.mars.tenantmanager.util.ConversionUtility;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.mars.tenantmanager.util.UpdateUtility;
import com.maximus.mars.contract.BaseResponse;
import com.maximus.mars.contract.ErrorResponse;
import com.maximus.mars.contract.MarsContext;
import com.maximus.mars.crm.multitenant.service.DateTimeProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.mars.tenantmanager.util.ConversionUtility.dateToZonedDateTime;
import static com.mars.tenantmanager.util.TenantManagerConstants.APPLICATION_TYPE_CP;
import static java.util.Comparator.comparing;

@Transactional(propagation = Propagation.REQUIRED, noRollbackFor = Exception.class)
@Service
@Slf4j
@RequiredArgsConstructor
public class TenantManagerService {

	private final TMDozerMapper dozerMapperJava8;

	private final ProjectRepository projectRepository;

	private final StaffRepository staffRepository;

	private final UserProjectRoleRepository userProjectRoleRepository;

	private final ProjectRoleRepository projectRoleRepository;

	private final UserRepository userRepository;

	private final TeamUserRepository teamUserRepository;

	private final UserHistoryRepository userHistoryRepository;

	private final UserActivityDetailsRepository userActivityDetailsRepository;

	private final TeamRepository teamRepository;

	private final ConversionUtility cUtility;

	private final ProjectContactEntityRepository projectContactRepository;

	private final EventPublisher eventPublisher;

	private final BusinessUnitRepository businessUnitRepository;

	@CacheEvict(cacheNames = { "allProjects" }, allEntries = true, cacheManager = "tenantUnawareCacheManager")
	public TenantBaseResponse saveTenant(ProjectRequest projectRequest, String traceId) {

		TenantBaseResponse tenantBaseResponse = new TenantBaseResponse();

		try {

			if (!projectRequest.getProjectName().matches("^([a-zA-Z0-9-_]*)$")) {

				ErrorResponse errorResponse = new ErrorResponse();
				errorResponse.setErrorMessage(TenantManagerConstants.INVALID_PROJECT_NAME);
				tenantBaseResponse.setErrorResponse(errorResponse);
				tenantBaseResponse.setStatus(TenantManagerConstants.FAIL);
				tenantBaseResponse.setErrorResponse(errorResponse);
				log.info("Invalid project name");

			} else {

				tenantBaseResponse = checkDuplicateProjectCreation(projectRequest);
			}

			if (!TenantManagerConstants.FAIL.equals(tenantBaseResponse.getStatus())) {

				checkDuplicateProjectContacts(projectRequest, tenantBaseResponse);
			}

			if (tenantBaseResponse.getStatus() == null || !tenantBaseResponse.getStatus()
					.equals(TenantManagerConstants.FAIL)) {

				log.info("Inside saving project after validation");
				ProjectEntity projectEntity = null;

				if (projectRequest.getProjectId() == null && tenantBaseResponse.getStatus() == null) {

					projectEntity = createProjectRecord(projectRequest, Optional.empty());

					for (ProjectStatusEntity projectStatusEntity : projectEntity.getProvisioningStatus()) {

						projectStatusEntity.setProjectId(projectEntity.getProjectId());
						log.info("Status {}", projectStatusEntity.getProjectId());
					}

				} else if (projectRequest.getProjectId() != null && tenantBaseResponse.getStatus() == null) {

					projectEntity = createProjectRecord(projectRequest,
							projectRepository.findById(projectRequest.getProjectId()));
				}

				publishEvents(projectEntity, tenantBaseResponse, projectRequest, traceId);
			}

		} catch (Exception ex) {

			log.error("Save tenant error = {}", ex.getLocalizedMessage());
			ErrorResponse errResponse = new ErrorResponse();
			errResponse.setErrorMessage(ex.getMessage());
			tenantBaseResponse.setErrorResponse(errResponse);
			tenantBaseResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return tenantBaseResponse;
	}

	private void publishEvents(ProjectEntity projectEntity, TenantBaseResponse tenantBaseResponse,
			ProjectRequest projectRequest, String traceId) {

		if (projectEntity != null) {

			ProjectStandaloneResponse projectStandaloneResponse = new ProjectStandaloneResponse();
			dozerMapperJava8.map(projectEntity, projectStandaloneResponse, true);
			projectStandaloneResponse.setProvisioningStatus(projectEntity.getProvisioningStatus());
			projectStandaloneResponse.setProjectContacts(projectEntity.getProjectContacts());
			ProjectResponse projectResponse = new ProjectResponse();
			projectResponse.setProjectRequest(projectStandaloneResponse);
			tenantBaseResponse.setProjectResponse(projectResponse);
			tenantBaseResponse.setStatus(TenantManagerConstants.SUCCESS);
			eventPublisher.tenantSaveUpdateEvent(tenantBaseResponse, projectRequest, projectResponse, traceId,
					projectEntity);
		}
	}

	private void checkDuplicateProjectContacts(ProjectRequest projectRequest, TenantBaseResponse tenantBaseResponse) {

		Set<String> duplicateEmails = checkDuplicateContacts(projectRequest);

		if (!duplicateEmails.isEmpty()) {

			String duplicateEmail = String.join(",", duplicateEmails);
			ErrorResponse errResponse = new ErrorResponse();
			errResponse.setErrorMessage("Email " + duplicateEmail + " already exists");
			tenantBaseResponse.setErrorResponse(errResponse);
			tenantBaseResponse.setStatus(TenantManagerConstants.FAIL);
			log.info("Duplicate contact found {}", "Email " + duplicateEmail + " already exists");
		}
	}

	private ProjectEntity createProjectRecord(ProjectRequest projectRequest,
			Optional<ProjectEntity> existingProjectEntity) {

		ProjectEntity projectEntity = existingProjectEntity.orElse(new ProjectEntity());
		populateProjectEntity(projectRequest, projectEntity);

		List<ProjectContactEntity> contactEntities = getProjectContacts(projectRequest, projectEntity);
		projectEntity.setProjectContacts(contactEntities);

		log.info("before Project entity {}", projectEntity);
		projectEntity = projectRepository.saveAndFlush(projectEntity);
		log.info("Saved Project entity {}", projectEntity);

		return projectEntity;
	}

	private void populateProjectEntity(ProjectRequest projectRequest, ProjectEntity projectEntity) {

		projectEntity.setProjectName(projectRequest.getProjectName());
		projectEntity.setCountry(projectRequest.getCountry());
		projectEntity.setContractId(projectRequest.getContractId());
		projectEntity.setCorrelationId(projectRequest.getCorrelationId());
		projectEntity.setContractEndDate(projectRequest.getContractEndDate());
		projectEntity.setContractStartDate(projectRequest.getContractStartDate());
		projectEntity.setGenericFieldDate1(projectRequest.getGenericField1Date());
		projectEntity.setGenericFieldDate2(projectRequest.getGenericField2Date());
		projectEntity.setGenericFieldDate3(projectRequest.getGenericField3Date());
		projectEntity.setGenericFieldDate4(projectRequest.getGenericField4Date());
		projectEntity.setGenericFieldNumber1(projectRequest.getGenericField1Num());
		projectEntity.setGenericFieldNumber2(projectRequest.getGenericField2Num());
		projectEntity.setGenericFieldNumber3(projectRequest.getGenericField3Num());
		projectEntity.setGenericFieldNumber4(projectRequest.getGenericField4Num());
		projectEntity.setGenericFieldText1(projectRequest.getGenericField1Txt());
		projectEntity.setGenericFieldText2(projectRequest.getGenericField2Txt());
		projectEntity.setGenericFieldText3(projectRequest.getGenericField3Txt());
		projectEntity.setGenericFieldText4(projectRequest.getGenericField4Txt());
		projectEntity.setGoLiveDate(projectRequest.getGoLiveDate());
		projectEntity.setProductId(projectRequest.getProductId());
		projectEntity.setProgramName(projectRequest.getProgramName());
		projectEntity.setState(projectRequest.getState());
		projectEntity.setStateAgencyName(projectRequest.getStateAgencyName());
		projectEntity.setTimeZone(projectRequest.getTimeZone());
		projectEntity.setUiid(projectRequest.getUuid());

		ProjectStatusEntity projectStatusEntity;

		if (CollectionUtils.isNotEmpty(projectEntity.getProvisioningStatus())) {

			projectStatusEntity = projectEntity.getProvisioningStatus().getFirst();

		} else {

			projectStatusEntity = new ProjectStatusEntity();
		}

		projectStatusEntity.setCorrelationId(projectRequest.getProjectStatus().getCorrelationId());
		projectStatusEntity.setUiid(projectRequest.getProjectStatus().getUuid());
		projectStatusEntity.setProvisioningStatus(projectRequest.getProjectStatus().getProvisioningStatus());
		projectStatusEntity.setEffectiveEndDate(projectRequest.getProjectStatus().getEffectiveEndDate());
		projectStatusEntity.setEffectiveStartDate(projectRequest.getProjectStatus().getEffectiveStartDate());
		projectStatusEntity.setGenericFieldDate1(projectRequest.getProjectStatus().getGenericFieldDate1());
		projectStatusEntity.setGenericFieldDate2(projectRequest.getProjectStatus().getGenericFieldDate2());
		projectStatusEntity.setGenericFieldDate3(projectRequest.getProjectStatus().getGenericFieldDate3());
		projectStatusEntity.setGenericFieldDate4(projectRequest.getProjectStatus().getGenericFieldDate4());
		projectStatusEntity.setGenericFieldNumber1(projectRequest.getProjectStatus().getGenericFieldNumber1());
		projectStatusEntity.setGenericFieldNumber2(projectRequest.getProjectStatus().getGenericFieldNumber2());
		projectStatusEntity.setGenericFieldNumber3(projectRequest.getProjectStatus().getGenericFieldNumber3());
		projectStatusEntity.setGenericFieldNumber4(projectRequest.getProjectStatus().getGenericFieldNumber4());
		projectStatusEntity.setGenericFieldText1(projectRequest.getProjectStatus().getGenericFieldText1());
		projectStatusEntity.setGenericFieldText2(projectRequest.getProjectStatus().getGenericFieldText2());
		projectStatusEntity.setGenericFieldText3(projectRequest.getProjectStatus().getGenericFieldText3());
		projectStatusEntity.setGenericFieldText4(projectRequest.getProjectStatus().getGenericFieldText4());
		List<ProjectStatusEntity> statusEntities = new ArrayList<>();
		statusEntities.add(projectStatusEntity);
		projectEntity.setProvisioningStatus(statusEntities);
	}

	private List<ProjectContactEntity> getProjectContacts(ProjectRequest projectRequest, ProjectEntity projectEntity) {

		List<ProjectContactEntity> contactEntities = new ArrayList<>();

		if (projectRequest.getProjectContact() != null) {

			for (ProjectContact contact : projectRequest.getProjectContact()) {

				ProjectContactEntity contactEntity = contact.getProjectContactId() == null
						? new ProjectContactEntity()
						: projectContactRepository.findById(contact.getProjectContactId())
								.orElse(new ProjectContactEntity());
				populateProjectContactEntity(contact, contactEntity);
				contactEntity.setProjectId(projectEntity.getProjectId());
				log.info("contact entity {}", contactEntity);
				contactEntities.add(contactEntity);
			}
		}

		addMissingContacts(projectEntity, contactEntities);
		log.info("contact entity size{}", contactEntities.size());

		return contactEntities;
	}

	private void populateProjectContactEntity(ProjectContact contact, ProjectContactEntity contactEntity) {

		contactEntity.setCorrelationId(contact.getCorrelationId());
		contactEntity.setContactEmail(contact.getContactEmail());
		contactEntity.setContactFirstName(contact.getContactFirstName());
		contactEntity.setContactLastName(contact.getContactLastName());
		contactEntity.setContactMiddleName(contact.getContactMiddleName());
		contactEntity.setContactPhoneNumber(contact.getContactPhoneNumber());
		contactEntity.setProjectRole(contact.getProjectRole());
		contactEntity.setUiid(contact.getUuid());
	}

	private void addMissingContacts(ProjectEntity projectEntity, List<ProjectContactEntity> contactEntities) {

		if (projectEntity.getProjectContacts() != null) {

			List<ProjectContactEntity> projectContactEntities = projectEntity.getProjectContacts();

			for (ProjectContactEntity projectContactEntity : projectContactEntities) {

				boolean status = true;

				for (ProjectContactEntity contactEntity : contactEntities) {

					if (contactEntity.getProjectContactId() != null && contactEntity.getProjectContactId()
							.equals(projectContactEntity.getProjectContactId())) {

						status = false;

						break;
					}
				}

				if (status) {

					contactEntities.add(projectContactEntity);
				}
			}
		}
	}

	private Set<String> checkDuplicateContacts(ProjectRequest projectRequest) {

		Set<String> duplicateEmails = new HashSet<>();
		List<String> emailList = new ArrayList<>();

		if (projectRequest.getProjectId() != null) {

			List<ProjectContactEntity> contactList = projectContactRepository.findProjectContactEntitiesByProjectId(
					projectRequest.getProjectId());
			contactList.forEach(projectContact -> {

				emailList.add(projectContact.getContactEmail());
				log.info("All emails {}", emailList);
			});
		}

		if (projectRequest.getProjectContact() != null) {

			projectRequest.getProjectContact().forEach(projectContact -> {

				if (projectContact.getProjectContactId() == null) {

					emailList.add(projectContact.getContactEmail());
				}

				if (projectContact.getProjectContactId() != null) {

					ProjectContactEntity contactListValidate = projectContactRepository.findProjectContactEntitiesByEmailAndContactId(
							projectContact.getContactEmail(), projectContact.getProjectContactId()).orElse(null);
					log.info("contactList {}", contactListValidate);
					String email = projectContactRepository.findEmailByProjectContactId(
							projectContact.getProjectContactId());
					log.info("email {}", email);

					if (contactListValidate == null) {

						emailList.add(projectContact.getContactEmail());
						emailList.remove(email);
					}
				}
			});

			log.info("Project contact email list {}", emailList);
			// perform group-by-count using take only the element whose count is
			// greater than 1, using a map take only value, convert group-by-result to list
			duplicateEmails.addAll(
					emailList.stream().collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
							.entrySet().stream().filter(e -> e.getValue() > 1L).map(Map.Entry::getKey).toList());
		}

		log.info("duplicateEmails {}", duplicateEmails);

		return duplicateEmails;
	}

	private TenantBaseResponse checkDuplicateProjectCreation(ProjectRequest projectRequest) {

		TenantBaseResponse tenantBaseResponse = new TenantBaseResponse();

		if (projectRequest.getProgramName() != null && projectRequest.getProjectName() != null
				&& projectRequest.getState() != null) {

			List<ProjectEntity> existingProjectList = projectRepository.findByProjectNameAndProgramNameAndState(
					projectRequest.getProjectName(), projectRequest.getProgramName(), projectRequest.getState());

			if (existingProjectList != null && !existingProjectList.isEmpty()) {

				if (projectRequest.getProjectId() != null) {

					existingProjectList.forEach(existingProject -> {

						if (!existingProject.getProjectId().equals(projectRequest.getProjectId())) {

							recordExists(tenantBaseResponse);
						}
					});

				} else if (projectRequest.getProjectId() == null) {

					recordExists(tenantBaseResponse);
				}
			}
		}

		return tenantBaseResponse;
	}

	private void recordExists(TenantBaseResponse tenantBaseResponse) {

		ErrorResponse errorResponse = new ErrorResponse();
		errorResponse.setErrorMessage(TenantManagerConstants.RECORD_EXISTED);
		tenantBaseResponse.setErrorResponse(errorResponse);
		tenantBaseResponse.setStatus(TenantManagerConstants.FAIL);
		tenantBaseResponse.setErrorResponse(errorResponse);
	}

	public TenantBaseResponse createProjectRes(ProjectStandaloneResponse projectCreated) {

		TenantBaseResponse saveUpdatetenantBaseResponse = new TenantBaseResponse();

		if (projectCreated != null && projectCreated.getProjectId() != null) {

			ProjectStandaloneResponse projectStandaloneResponse = new ProjectStandaloneResponse();
			dozerMapperJava8.map(projectCreated, projectStandaloneResponse);
			List<ProjectStatusEntity> projectStatusListSet = projectCreated.getProvisioningStatus();

			if (projectStatusListSet != null && !projectStatusListSet.isEmpty()) {

				Iterator<ProjectStatusEntity> projectStatusEntityItr = projectStatusListSet.iterator();
				projectStatusNew(projectStatusEntityItr, projectStandaloneResponse, projectCreated);
			}

			List<ProjectContactEntity> projectContactSet = projectCreated.getProjectContacts();

			if (projectContactSet != null && !projectContactSet.isEmpty()) {

				List<ProjectContact> projectContactList = new ArrayList<>();
				Iterator<ProjectContactEntity> projectContactEntityItr = projectContactSet.iterator();
				addToProjectContactList(projectContactEntityItr, projectContactList, projectCreated);
				projectStandaloneResponse.setProjectContact(projectContactList);
			}

			ProjectResponse projectResponse = new ProjectResponse();
			projectResponse.setProjectRequest(projectStandaloneResponse);
			saveUpdatetenantBaseResponse.setStatus(TenantManagerConstants.SUCCESS);
			saveUpdatetenantBaseResponse.setValidationList(null);
			saveUpdatetenantBaseResponse.setProjectResponse(projectResponse);
		}

		return saveUpdatetenantBaseResponse;
	}

	private void addToProjectContactList(Iterator<ProjectContactEntity> projectContactEntityItr,
			List<ProjectContact> projectContactList, ProjectStandaloneResponse projectCreated) {

		while (projectContactEntityItr.hasNext()) {

			ProjectContactEntity projectContactEntityOld = projectContactEntityItr.next();

			if (projectContactEntityOld != null) {

				ProjectContact projectContact = new ProjectContact();
				dozerMapperJava8.map(projectContactEntityOld, projectContact, true);

				if (projectContact.getProjectId() == null) {

					projectContact.setProjectId(projectCreated.getProjectId());
					projectContact.setProjectContactId(projectContactEntityOld.getProjectContactId());
				}

				projectContactList.add(projectContact);
			}
		}
	}

	private void projectStatusNew(Iterator<ProjectStatusEntity> projectStatusEntityItr,
			ProjectStandaloneResponse projectStandaloneResponse, ProjectStandaloneResponse projectCreated) {

		while (projectStatusEntityItr.hasNext()) {

			ProjectStatusEntity projectStatusEntityOld = projectStatusEntityItr.next();

			if (projectStatusEntityOld != null && (projectStatusEntityOld.getEffectiveEndDate() == null
					|| projectStatusEntityOld.getEffectiveEndDate().isAfter(DateTimeProvider.get().timeNow()))) {

				ProjectStatus projectStatusNew = new ProjectStatus();
				dozerMapperJava8.map(projectStatusEntityOld, projectStatusNew, true);

				if (projectStatusNew.getProjectId() == null) {

					projectStatusNew.setProjectId(projectCreated.getProjectId());
				}

				projectStandaloneResponse.setProjectStatus(projectStatusNew);
			}
		}
	}

	public TenantBaseResponse getTenant(Long projectId) {

		TenantBaseResponse gettenantBaseResponse = null;
		ProjectStandaloneResponse res = new ProjectStandaloneResponse();

		if (projectId != null) {

			ProjectEntity projectCreated;
			projectCreated = projectRepository.findById(projectId).orElse(null);

			if (projectCreated != null && projectCreated.getProjectId() != null) {

				dozerMapperJava8.map(projectCreated, res);
				gettenantBaseResponse = createProjectRes(res);
			}
		}

		return gettenantBaseResponse;
	}

	public PaginatedResponse getTenants(Pageable pageable) {

		PaginatedResponse getAllTenantBaseResponse = new PaginatedResponse();
		List<ProjectResponse> projectResponselist = new ArrayList<>();

		ProjectStandaloneResponse res = new ProjectStandaloneResponse();
		UserEntity user = null;

		if (StringUtils.isNotBlank(MarsContext.getUserId())) {

			Long userId = Long.valueOf(MarsContext.getUserId());
			user = userRepository.findById(userId).orElse(null);
		}

		if (Objects.nonNull(user) && user.getProjectId() != null) {

			//tenant manager black listed user
			ProjectEntity projectEntity = projectRepository.findByProjectId(user.getProjectId()).orElse(null);
			addProjectToResponseList(projectEntity, res, projectResponselist);

		} else {

			Page<ProjectEntity> paginatedProjects = projectRepository.findAll(pageable);
			List<ProjectEntity> projectList = paginatedProjects.getContent();
			if (!projectList.isEmpty()) {

				for (ProjectEntity project : projectList) {

					dozerMapperJava8.map(project, res, true);
					ProjectStandaloneResponse projectRequest = createProjectRes(res).getProjectResponse()
							.getProjectRequest();

					if (projectRequest != null) {

						ProjectResponse projectResponse = new ProjectResponse();
						projectResponse.setProjectRequest(projectRequest);
						projectResponselist.add(projectResponse);
					}
				}

				getAllTenantBaseResponse.setPageSize(paginatedProjects.getNumberOfElements());
				getAllTenantBaseResponse.setTotalPages(paginatedProjects.getTotalPages());
				getAllTenantBaseResponse.setTotalElements(paginatedProjects.getTotalElements());
				getAllTenantBaseResponse.setPageNumber(paginatedProjects.getNumber());
			}
		}

		getAllTenantBaseResponse.setList(projectResponselist);
		getAllTenantBaseResponse.setValidationList(null);
		getAllTenantBaseResponse.setStatus(TenantManagerConstants.SUCCESS);

		return getAllTenantBaseResponse;
	}

	public TenantBaseResponse searchTenant(ProjectRequest searchRequest) {

		TenantBaseResponse getAllTenantBaseResponse = new TenantBaseResponse();
		List<ProjectResponse> projectResponselist = new ArrayList<>();
		ProjectStandaloneResponse res = new ProjectStandaloneResponse();
		UserEntity user = null;

		if (StringUtils.isNotBlank(MarsContext.getUserId())) {

			Long userId = Long.valueOf(MarsContext.getUserId());
			user = userRepository.findById(userId).orElse(null);
		}

		if (Objects.nonNull(user) && user.getProjectId() != null) {

			//tenant manager black listed user
			ProjectEntity projectEntity = projectRepository.findByProjectId(user.getProjectId()).orElse(null);
			addProjectToResponseList(projectEntity, res, projectResponselist);

		} else {

			if (searchRequest != null) {

				ProjectEntity projectEntity = new ProjectEntity();
				dozerMapperJava8.map(searchRequest, projectEntity);
				ProjectSpecification projectSpecification = new ProjectSpecification(projectEntity);
				List<ProjectEntity> projectList = projectRepository.findAll(projectSpecification);

				if (!projectList.isEmpty()) {

					for (ProjectEntity project : projectList) {

						addProjectToResponseList(project, res, projectResponselist);
					}
				}
			}
		}

		getAllTenantBaseResponse.setList(projectResponselist);
		getAllTenantBaseResponse.setValidationList(null);
		getAllTenantBaseResponse.setStatus(TenantManagerConstants.SUCCESS);

		return getAllTenantBaseResponse;
	}

	private void addProjectToResponseList(ProjectEntity projectEntity, ProjectStandaloneResponse res,
			List<ProjectResponse> projectResponselist) {

		dozerMapperJava8.map(projectEntity, res, true);
		ProjectStandaloneResponse projectRequest = createProjectRes(res).getProjectResponse().getProjectRequest();
		ProjectResponse projectResponse1 = new ProjectResponse();
		projectResponse1.setProjectRequest(projectRequest);
		projectResponselist.add(projectResponse1);
	}

	public TenantBaseResponse wildcardSearch(ProjectRequest request) {

		TenantBaseResponse tenantBaseResponse = new TenantBaseResponse();
		List<String> autocompleteList = new ArrayList<>();

		if (request != null) {

			if (request.getState() != null && !StringUtils.isBlank(request.getState())) {

				autocompleteList = projectRepository.findByState(request.getState());

			} else if (request.getProgramName() != null && !StringUtils.isBlank(request.getProgramName())) {

				autocompleteList = projectRepository.findByProgramName(request.getProgramName());

			} else if (request.getProjectName() != null && !StringUtils.isBlank(request.getProjectName())) {

				autocompleteList = projectRepository.findProjectNamesLikeName(request.getProjectName());

			} else if (request.getStateAgencyName() != null && !StringUtils.isBlank(request.getStateAgencyName())) {

				autocompleteList = projectRepository.findByStateAgencyName(request.getStateAgencyName());
			}
		}

		tenantBaseResponse.setAutocompleteList(autocompleteList);
		tenantBaseResponse.setValidationList(null);
		tenantBaseResponse.setStatus(TenantManagerConstants.SUCCESS);

		return tenantBaseResponse;
	}

	public TenantBaseResponse getProjectApprovers(Long projectId) {

		TenantBaseResponse gettenantBaseResponse = null;

		if (projectId != null) {

			ProjectEntity projectCreated;
			projectCreated = projectRepository.findById(projectId).orElse(null);

			if (projectCreated != null && projectCreated.getProjectId() != null) {

				gettenantBaseResponse = getApproverFromProjectResponse(projectCreated);
			}
		}

		return gettenantBaseResponse;
	}

	private TenantBaseResponse getApproverFromProjectResponse(ProjectEntity projectCreated) {

		TenantBaseResponse tenantBaseResponse = new TenantBaseResponse();

		if (projectCreated != null && projectCreated.getProjectId() != null) {

			List<ProjectContactEntity> projectContactSet = projectCreated.getProjectContacts();

			List<String> roleList = new ArrayList<>();

			if (projectContactSet != null && !projectContactSet.isEmpty()) {

				for (ProjectContactEntity p : projectContactSet) {

					if (p != null && p.getProjectRole().equalsIgnoreCase("Account Approver")) {

						String approvers = p.getContactFirstName() + " " + p.getContactLastName();
						roleList.add(approvers);
					}
				}
			}

			tenantBaseResponse.setStatus(TenantManagerConstants.SUCCESS);
			tenantBaseResponse.setValidationList(null);
			tenantBaseResponse.setApproverList(roleList);
		}

		return tenantBaseResponse;
	}

	public StaffSearchResponse viewAll(StaffVO staffRequest, Pageable pageable) {

		StaffEntity staffentity = new StaffEntity();
		dozerMapperJava8.map(staffRequest, staffentity);
		UserEntity userEntity = new UserEntity();
		dozerMapperJava8.map(staffRequest.getUser(), userEntity);
		staffentity.setUsersList(new ArrayList<>());
		staffentity.getUsersList().add(userEntity);
		staffentity = UpdateUtility.getUser(staffentity, staffRequest);
		staffentity.getUsersList().getFirst().setApplicationType(APPLICATION_TYPE_CP);

		StaffSpecification staffSpecification = new StaffSpecification(staffentity);
		Page<StaffEntity> paginatedResponse = staffRepository.findAll(staffSpecification, pageable);
		Long projectId = staffRequest.getUser() != null ? staffRequest.getUser().getProjectId() : null;
		Page<UserVO> paginatedStaffVO = cUtility.pagedStaffEntityToViewPage(paginatedResponse, projectId);
		StaffSearchResponse response = new StaffSearchResponse();
		response.setStatus(TenantManagerConstants.SUCCESS);
		response.setStaffList(paginatedStaffVO);

		return response;
	}

	public StaffVO viewStaff(Long staffId, Long projectId) {

		StaffEntity staffEntity = staffRepository.findById(staffId).orElse(null);
		List<UserEntity> userEntityList;
		List<UserProjectRole> userProjectRoleList = new ArrayList<>();
		StaffVO staff = new StaffVO();

		if (staffEntity != null) {

			dozerMapperJava8.map(staffEntity, staff, true);

			userEntityList = staffEntity.getUsersList();
			User user;

			for (UserEntity u : userEntityList) {

				if (projectId.equals(u.getProjectId())) {

					user = new User();
					dozerMapperJava8.map(u, user, true);
					log.info("user -->> {} ", user);
					staff.setUser(user);

					break;
				}
			}
		}

		Long userID = userRepository.getUserId(staffId, projectId, APPLICATION_TYPE_CP);
		List<UserProjectRoleEntity> userProjectRoleEntityList = userProjectRoleRepository.findByUserId(userID);
		log.info("userID--->>> {} userProjectRole--->>> {} ", userID, userProjectRoleEntityList);

		if (userProjectRoleEntityList != null) {

			for (UserProjectRoleEntity userProjectRoleEntity : userProjectRoleEntityList) {

				LocalDate endDate = userProjectRoleEntity.getEndDate();
				LocalDate today = DateTimeProvider.get().timeNow().toLocalDate();

				if (endDate != null && !endDate.isBefore(today)) {

					log.info("Deleted user role {}", userProjectRoleEntity.getProjectRoleId());
				}

				UserProjectRole userProjectRole = new UserProjectRole();
				userProjectRole.setCorrelationId(userProjectRoleEntity.getCorrelationId());
				userProjectRole.setCreatedOn(dateToZonedDateTime(userProjectRoleEntity.getCreatedOn()));
				userProjectRole.setCreatedBy(userProjectRoleEntity.getCreatedBy());
				userProjectRole.setEndDate(userProjectRoleEntity.getEndDate());
				userProjectRole.setGenericFieldDate1(userProjectRoleEntity.getGenericFieldDate1());
				userProjectRole.setGenericFieldDate2(userProjectRoleEntity.getGenericFieldDate2());
				userProjectRole.setGenericFieldDate3(userProjectRoleEntity.getGenericFieldDate3());
				userProjectRole.setGenericFieldDate4(userProjectRoleEntity.getGenericFieldDate4());
				userProjectRole.setGenericFieldNumber1(userProjectRoleEntity.getGenericFieldNumber1());
				userProjectRole.setGenericFieldNumber2(userProjectRoleEntity.getGenericFieldNumber2());
				userProjectRole.setGenericFieldNumber3(userProjectRoleEntity.getGenericFieldNumber3());
				userProjectRole.setGenericFieldNumber4(userProjectRoleEntity.getGenericFieldNumber4());
				userProjectRole.setGenericFieldText1(userProjectRoleEntity.getGenericFieldText1());
				userProjectRole.setGenericFieldText2(userProjectRoleEntity.getGenericFieldText1());
				userProjectRole.setGenericFieldText3(userProjectRoleEntity.getGenericFieldText3());
				userProjectRole.setGenericFieldText4(userProjectRoleEntity.getGenericFieldText4());
				userProjectRole.setIsDefault(userProjectRoleEntity.getIsDefault());
				userProjectRole.setProjectRoleId(userProjectRoleEntity.getProjectRoleId());
				userProjectRole.setStartDate(userProjectRoleEntity.getStartDate());
				userProjectRole.setUiid(userProjectRoleEntity.getUiid());
				userProjectRole.setUpdatedBy(userProjectRoleEntity.getUpdatedBy());
				userProjectRole.setUpdatedOn(dateToZonedDateTime(userProjectRoleEntity.getUpdatedOn()));
				userProjectRole.setUserId(userProjectRoleEntity.getUserId());
				userProjectRole.setUserProjectRoleId(userProjectRoleEntity.getUserProjectRoleId());
				userProjectRoleList.add(userProjectRole);
			}

			log.info("userProjectRoleList {}", userProjectRoleList);
			staff.setUserProjectRole(userProjectRoleList);
		}

		return staff;
	}

	@CacheEvict(cacheNames = { "usersByProject" }, allEntries = true, cacheManager = "tenantUnawareCacheManager")
	public StaffSaveResponse deleteUser(UserIdList userList) {

		StaffSaveResponse deleteResponse = new StaffSaveResponse();
		List<Long> list = userList.getUserList();

		for (Long userId : list) {

			if (userId != null) {

				if (handleBusinessUnitManager(userId, deleteResponse)) {

					return deleteResponse;
				}

				deleteUserAndTeams(userId);
			}
		}

		deleteResponse.setStatus(TenantManagerConstants.SUCCESS);

		return deleteResponse;
	}

	private boolean handleBusinessUnitManager(Long userId, StaffSaveResponse deleteResponse) {

		List<BusinessUnitEntity> businessUnitEntities = businessUnitRepository.findByManagerId(userId);

		if (CollectionUtils.isNotEmpty(businessUnitEntities)) {

			String activeBusinessUnits = getActiveBusinessUnits(businessUnitEntities);

			if (StringUtils.isNotBlank(activeBusinessUnits)) {

				deleteResponse.setErrorResponse(new ErrorResponse());
				String errorMessage = String.format("%s is a business unit manager of %s and cannot be inactivated.",
						userId, activeBusinessUnits.substring(0, activeBusinessUnits.length() - 2));
				deleteResponse.getErrorResponse().setErrorMessage(errorMessage);
				deleteResponse.setStatus(TenantManagerConstants.FAIL);

				return true;
			}
		}

		return false;
	}

	private String getActiveBusinessUnits(List<BusinessUnitEntity> businessUnitEntities) {

		StringBuilder activeBusinessUnits = new StringBuilder();

		for (BusinessUnitEntity businessUnitEntity : businessUnitEntities) {

			if (businessUnitEntity.getEffectiveEndDate() != null && businessUnitEntity.getEffectiveEndDate()
					.isBefore(DateTimeProvider.get().timeNow().toLocalDate())) {

				businessUnitEntity.setManagerId(null);
				businessUnitRepository.save(businessUnitEntity);

			} else {

				activeBusinessUnits.append(businessUnitEntity.getBusinessUnitName()).append(", ");
			}
		}

		return activeBusinessUnits.toString();
	}

	private void deleteUserAndTeams(Long userId) {

		UserEntity user = userRepository.findById(userId).orElse(null);

		if (validateUser(user)) {

			List<TeamUserEntity> teamUserEntity = teamUserRepository.findByUserId(userId);

			if (!teamUserEntity.isEmpty()) {

				teamUserRepository.deleteAll(teamUserEntity);
			}

			userRepository.delete(user);
		}
	}

	private boolean validateUser(UserEntity user) {

		return (user != null && user.getUserStatus() != null && (
				TenantManagerConstants.STAFF_INACTIVE_STATUS.equals(user.getUserStatus())
						|| TenantManagerConstants.STAFF_INACTIVE_STATUS.equals(
						calculateStatus(user.getStartDate(), user.getEndDate()))));
	}

	public boolean isUserExists(List<StaffEntity> staffs, Long projectId) {

		for (StaffEntity s : staffs) {

			List<UserEntity> usersList = s.getUsersList();

			for (UserEntity u : usersList) {

				if (u.getProjectId().equals(projectId)) {

					return true;
				}
			}
		}

		return false;
	}

	public StaffEntity getStaff(String maxId) {

		return staffRepository.findByMaxId(maxId).orElse(null);
	}

	public List<StaffEntity> getStaffList(String maxId) {

		return staffRepository.findListByMaxId(maxId);
	}

	public boolean matches(StaffEntity staff, Long projectId) {

		List<UserEntity> userEntityList = staff.getUsersList();

		for (UserEntity u : userEntityList) {

			if (u.getProjectId().equals(projectId)) {

				return true;
			}
		}

		return false;
	}

	public void executeJob() {

		userRepository.inactivate();
	}

	public void moveUserToHistoryTable(UserEntity user, String maxId) {

		UserHistory userHistory = new UserHistory();
		StaffEntity staff = staffRepository.findByMaxId(maxId).orElse(null);

		if (staff != null) {

			userHistory.setFirstName(staff.getFirstName());
			userHistory.setLastName(staff.getLastName());
			userHistory.setEmail(staff.getEmail());
			userHistory.setIsMaximusInternalEmployee(staff.getIsMaximusInternalEmployee());
			userHistory.setMaxId(maxId);
		}

		userHistory.setAccountAuthorization(user.getAccountAuthorization());
		userHistory.setAccountType(user.getAccountType());
		userHistory.setUserStatus(user.getUserStatus());
		userHistory.setReactivateReason(user.getReactivateReason());
		userHistory.setInactivateReason(user.getInactivateReason());
		userHistory.setProjectId(user.getProjectId());
		userHistory.setReasonPHIAccess(user.getReasonPHIAccess());
		userHistory.setReasonPIIAccess(user.getReasonPIIAccess());
		userHistory.setOverrideAuthorizationReason(user.getOverrideAuthorizationReason());
		userHistory.setRequirePHIAccess(user.getRequirePHIAccess());
		userHistory.setRequirePIIAccess(user.getRequirePIIAccess());
		userHistory.setStartDate(user.getStartDate());
		userHistory.setEndDate(user.getEndDate());

		userHistoryRepository.save(userHistory);
	}

	public void deleteStaff(StaffEntity s) {

		staffRepository.delete(s);
	}

	public ProjectBaseResponse getAllProjects() {

		ProjectBaseResponse projectBaseResponse = new ProjectBaseResponse();
		List<ProjectList> projectLists = new ArrayList<>();

		try {

			projectLists = projectRepository.fetchProjects();
			projectBaseResponse.setStatus(TenantManagerConstants.SUCCESS);

		} catch (Exception ex) {

			log.error("Exception in getAllProjects() -> ", ex);
			projectBaseResponse.setStatus(TenantManagerConstants.FAIL);
		}

		projectBaseResponse.setListProjects(projectLists);

		return projectBaseResponse;
	}

	public StaffResponse getStaffDetails(Long userId) {

		StaffResponse staffResponse = new StaffResponse();

		try {

			StaffEntity staffEntity = staffRepository.findStaffByUserId(userId).orElse(null);
			UserEntity userEntity = userRepository.findById(userId).orElse(new UserEntity());

			if (staffEntity != null) {

				StaffVO staffVO = new StaffVO();
				dozerMapperJava8.map(staffEntity, staffVO, true);
				User userVo = cUtility.mapUserEntityToUser(userEntity);
				staffResponse.setStaff(staffVO);
				staffResponse.setUser(userVo);
				staffResponse.setStatus(TenantManagerConstants.SUCCESS);

			} else {

				staffResponse.setStatus(TenantManagerConstants.FAIL);
			}

		} catch (Exception e) {

			log.error("Exception in getStaffDetails() -> ", e);
			staffResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return staffResponse;
	}

	public BaseResponse storeUserActivity(UserActivityDetailsVO userActivityVO) {

		BaseResponse response = new BaseResponse();
		UserActivityDetailsEntity userActivity;
		log.info("logging user activity of {}", userActivityVO);

		try {

			log.info("UserActivityVO------->>> {}", userActivityVO.toString());

			Optional<UserEntity> userEntity = userRepository.findById(userActivityVO.getUserId());

			Long projectId = null;
			Long staffId = null;

			if (userEntity.isPresent()) {

				UserEntity user = userEntity.get();
				projectId = user.getProjectId();
				staffId = user.getStaffId();
			}

			userActivity = ConversionUtility.mapUserActivityDetailsVOToUserActivityDetailsEntity(userActivityVO,
					projectId, staffId);

			userActivityDetailsRepository.save(userActivity);
			response.setStatus(TenantManagerConstants.SUCCESS);

		} catch (Exception e) {

			log.error("Exception in storeUserActivity() ->", e);
			response.setStatus(TenantManagerConstants.FAIL);
		}

		return response;
	}

	private List<UserResponseAutoComplete> setUserResponseAutoComplete(List<StaffEntity> staffEntity, Long projectId) {

		List<UserResponseAutoComplete> userAutocompleteList = new ArrayList<>();
		log.info("staffEntity size--->>> {}", staffEntity.size());
		Map<String, List<Pair<UserEntity, UserResponseAutoComplete>>> usersMap = new HashMap<>();

		for (StaffEntity staffRes : staffEntity) {

			UserResponseAutoComplete userResponseAutoComplete = new UserResponseAutoComplete();
			String displayName = getDisplayName(staffRes);
			userResponseAutoComplete.setCreatedBy(displayName);
			userResponseAutoComplete.setMaximusId(staffRes.getMaxId());
			Optional<UserEntity> userOptional = userRepository.findByStaffIdAndProjectIdAndApplicationType(staffRes.getStaffId(),
					projectId, APPLICATION_TYPE_CP);
			UserEntity user = userOptional.orElse(null);

			if (userOptional.isPresent()) {

				log.info("name and userId---->>>  {} {}", displayName, user.getUserId());
				userResponseAutoComplete.setUserId(user.getUserId());
				List<Pair<UserEntity, UserResponseAutoComplete>> userList = usersMap.getOrDefault(displayName,
						new ArrayList<>());
				userList.add(Pair.of(user, userResponseAutoComplete));
				usersMap.put(displayName, userList);
			}
		}

		for (Map.Entry<String, List<Pair<UserEntity, UserResponseAutoComplete>>> user : usersMap.entrySet()) {

			List<Pair<UserEntity, UserResponseAutoComplete>> activeList = user.getValue().stream()
					.filter(entity -> "ACTIVE".equalsIgnoreCase(entity.getLeft().getUserStatus())).toList();

			if (activeList.isEmpty()) {

				userAutocompleteList.add(user.getValue().getFirst().getRight());

			} else {

				userAutocompleteList.add(activeList.getFirst().getRight());
			}
		}

		return userAutocompleteList;
	}

	private String getDisplayName(StaffEntity staffRes) {

		String displayName = staffRes.getFirstName();

		if (StringUtils.isNotBlank(staffRes.getLastName())) {

			displayName += " " + staffRes.getLastName();
		}

		return displayName;
	}

	public TenantBaseResponse userWildcardSearch(UserAutoCompleteRequest staff) {

		TenantBaseResponse tenantBaseResponse = new TenantBaseResponse();
		List<UserResponseAutoComplete> userAutocompleteList = new ArrayList<>();
		List<StaffEntity> staffEntity;

		if (staff != null) {

			if (staff.getCreatedBy() != null && !StringUtils.isBlank(staff.getCreatedBy())) {

				staffEntity = staffRepository.findByFirstName(staff.getCreatedBy(), staff.getProjectId());

				userAutocompleteList = setUserResponseAutoComplete(staffEntity, staff.getProjectId());

			} else if (staff.getMaximusId() != null && !StringUtils.isBlank(staff.getMaximusId())) {

				staffEntity = staffRepository.findListByMaxIdAndProject(staff.getMaximusId(), staff.getProjectId());

				userAutocompleteList = setUserResponseAutoComplete(staffEntity, staff.getProjectId());
			}
		}

		log.info("autocompleteList--->>> {}", userAutocompleteList.size());
		tenantBaseResponse.setUserAutocomplete(userAutocompleteList);
		tenantBaseResponse.setStatus(TenantManagerConstants.SUCCESS);

		return tenantBaseResponse;
	}

	public Long getStaffId(String maxId) {

		return staffRepository.getStaffIdByMaxId(maxId);
	}

	public Long getUserId(Long staffId, Long projectId) {

		return userRepository.getUserId(staffId, projectId, APPLICATION_TYPE_CP);
	}

	public TeamUserSaveResponse saveTeamUser(TeamUserSaveRequest teamUserSaveRequest, String traceId) {

		log.info("traceId in serviceImpl----->>> {}", traceId);
		List<TeamUserVO> teamUsers = new ArrayList<>();
		TeamUserSaveResponse teamUserSaveResponse = new TeamUserSaveResponse();

		try {

			for (TeamUserVO teamUserVO : teamUserSaveRequest.getTeamUserVO()) {

				TeamUserEntity teamUserEntity = getTeamUserEntity(teamUserVO);
				String eventName = null != teamUserVO.getTeamUserId()
						? TenantManagerConstants.TEAM_USER_UPDATE_EVENT
						: TenantManagerConstants.TEAM_USER_SAVE_EVENT;
				teamUserRepository.save(teamUserEntity);
				dozerMapperJava8.map(teamUserEntity, teamUserVO);
				teamUsers.add(teamUserVO);
				eventPublisher.teamUserSaveUpdateEvent(teamUserVO, eventName, traceId);
			}

			teamUserSaveResponse.setTeamUsers(teamUsers);
			teamUserSaveResponse.setStatus(TenantManagerConstants.SUCCESS);

		} catch (Exception e) {

			log.error("Exception in saveTeamUser() -> ", e);
			ErrorResponse errResponse = new ErrorResponse();
			errResponse.setErrorCode("Failed to save the user " + e.getLocalizedMessage());
			teamUserSaveResponse.setErrorResponse(errResponse);
			teamUserSaveResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return teamUserSaveResponse;
	}

	private TeamUserEntity getTeamUserEntity(TeamUserVO teamUserVO) {

		TeamUserEntity teamUserEntity;

		if (teamUserVO.getTeamUserId() == null) {

			teamUserEntity = new TeamUserEntity();
			teamUserEntity.setCreatedBy(MarsContext.getUserId());
			teamUserEntity.setCreatedOn(Date.from(java.time.ZonedDateTime.now().toInstant()));
		} else {

			teamUserEntity = teamUserRepository.getReferenceById(teamUserVO.getTeamUserId());
		}

		teamUserEntity.setTeamId(teamUserVO.getTeamId());
		teamUserEntity.setUserId(teamUserVO.getUserId());
		teamUserEntity.setSupervisorFlag(teamUserVO.getSupervisorFlag());
		teamUserEntity.setEffectiveEndDate(teamUserVO.getEffectiveEndDate());
		teamUserEntity.setEffectiveStartDate(teamUserVO.getEffectiveStartDate());
		teamUserEntity.setUpdatedBy(MarsContext.getUserId());
		teamUserEntity.setUpdatedOn(Date.from(java.time.ZonedDateTime.now().toInstant()));

		return teamUserEntity;
	}

	private TeamUserAutoCompleteResponse getAutoCompleteResponse(StaffEntity staffEntity, long projectID) {

		Long userId = userRepository.getUserId(staffEntity.getStaffId(), projectID, APPLICATION_TYPE_CP);

		TeamUserAutoCompleteResponse teamUserAutoCompleteResponse = new TeamUserAutoCompleteResponse();
		teamUserAutoCompleteResponse.setFirstName(staffEntity.getFirstName());
		teamUserAutoCompleteResponse.setMiddleName(staffEntity.getMiddleName());
		teamUserAutoCompleteResponse.setLastName(staffEntity.getLastName());
		teamUserAutoCompleteResponse.setEmail(staffEntity.getEmail());
		teamUserAutoCompleteResponse.setMaxId(staffEntity.getMaxId());

		if (userId != null) {

			teamUserAutoCompleteResponse.setUserId(userId);
		}

		return teamUserAutoCompleteResponse;
	}

	public AutoCompleteResponse autoSearchForTeamUser(TeamUserAutoCompleteRequest teamUserAutoCompleteRequest) {

		AutoCompleteResponse autoCompleteResponse = new AutoCompleteResponse();
		StaffEntity staffEntity;

		List<TeamUserAutoCompleteResponse> teamUserAutoCompleteResponseList = new ArrayList<>();
		List<StaffEntity> staffEntities = new ArrayList<>();

		try {

			if (teamUserAutoCompleteRequest != null) {

				if ((teamUserAutoCompleteRequest.getFirstName() != null && !StringUtils.isBlank(
						teamUserAutoCompleteRequest.getFirstName()))) {

					staffEntities = staffRepository.findByFirstName(teamUserAutoCompleteRequest.getFirstName());
					autocompleteResponseStaff(staffEntities, teamUserAutoCompleteResponseList,
							teamUserAutoCompleteRequest);

				} else if ((teamUserAutoCompleteRequest.getFirstName() != null && !StringUtils.isBlank(
						teamUserAutoCompleteRequest.getFirstName())) && (
						teamUserAutoCompleteRequest.getMiddleName() != null && !StringUtils.isBlank(
								teamUserAutoCompleteRequest.getMiddleName())) && (
						teamUserAutoCompleteRequest.getLastName() != null && !StringUtils.isBlank(
								teamUserAutoCompleteRequest.getLastName()))) {

					staffEntity = staffRepository.findByFullName(teamUserAutoCompleteRequest.getFirstName(),
							teamUserAutoCompleteRequest.getMiddleName(), teamUserAutoCompleteRequest.getLastName()).orElse(null);
					autocompleteByFullName(staffEntities, staffEntity, teamUserAutoCompleteResponseList,
							teamUserAutoCompleteRequest);

				} else if ((teamUserAutoCompleteRequest.getFirstName() != null && !StringUtils.isBlank(
						teamUserAutoCompleteRequest.getFirstName())) && (
						teamUserAutoCompleteRequest.getLastName() != null && !StringUtils.isBlank(
								teamUserAutoCompleteRequest.getLastName()))) {

					staffEntity = staffRepository.findByFirstAndLastName(teamUserAutoCompleteRequest.getFirstName(),
							teamUserAutoCompleteRequest.getLastName()).orElse(null);
					autocompleteByFirstName(staffEntity, teamUserAutoCompleteResponseList, teamUserAutoCompleteRequest);

				} else if (teamUserAutoCompleteRequest.getEmail() != null && !StringUtils.isBlank(
						teamUserAutoCompleteRequest.getEmail())) {

					Optional<StaffEntity> staff = staffRepository.findByEmail(teamUserAutoCompleteRequest.getEmail());
					autocompleteByEmail(staff.get(), teamUserAutoCompleteResponseList, teamUserAutoCompleteRequest);

				} else if (teamUserAutoCompleteRequest.getMaxId() != null && !StringUtils.isBlank(
						teamUserAutoCompleteRequest.getMaxId())) {

					staffEntity = staffRepository.findByMaxId(teamUserAutoCompleteRequest.getMaxId()).orElse(null);
					autocompleteByMaxId(staffEntity, teamUserAutoCompleteResponseList, teamUserAutoCompleteRequest);
				}
			}

			autoCompleteResponse.setTeamUserAutoCompleteResponse(teamUserAutoCompleteResponseList);
			autoCompleteResponse.setStatus(TenantManagerConstants.SUCCESS);

		} catch (Exception e) {

			log.error("Exception in autoSearchForTeamUser() -> ", e);
			ErrorResponse errResponse = new ErrorResponse();
			errResponse.setErrorCode("ERROR_CODE_DATABASE_EXCEPTION");
			autoCompleteResponse.setErrorResponse(errResponse);
			autoCompleteResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return autoCompleteResponse;
	}

	private void autocompleteByEmail(StaffEntity staffEntity,
			List<TeamUserAutoCompleteResponse> teamUserAutoCompleteResponseList,
			TeamUserAutoCompleteRequest teamUserAutoCompleteRequest) {

		if (staffEntity != null) {

			teamUserAutoCompleteResponseList.add(
					getAutoCompleteResponse(staffEntity, teamUserAutoCompleteRequest.getProjectId()));
		}
	}

	private void autocompleteByFirstName(StaffEntity staffEntity,
			List<TeamUserAutoCompleteResponse> teamUserAutoCompleteResponseList,
			TeamUserAutoCompleteRequest teamUserAutoCompleteRequest) {

		if (staffEntity != null) {

			teamUserAutoCompleteResponseList.add(
					getAutoCompleteResponse(staffEntity, teamUserAutoCompleteRequest.getProjectId()));
		}
	}

	private void autocompleteByMaxId(StaffEntity staffEntity,
			List<TeamUserAutoCompleteResponse> teamUserAutoCompleteResponseList,
			TeamUserAutoCompleteRequest teamUserAutoCompleteRequest) {

		if (staffEntity != null) {

			teamUserAutoCompleteResponseList.add(
					getAutoCompleteResponse(staffEntity, teamUserAutoCompleteRequest.getProjectId()));

		}
	}

	private void autocompleteByFullName(List<StaffEntity> staffEntities, StaffEntity staffEntity,
			List<TeamUserAutoCompleteResponse> teamUserAutoCompleteResponseList,
			TeamUserAutoCompleteRequest teamUserAutoCompleteRequest) {

		if (staffEntities != null) {

			teamUserAutoCompleteResponseList.add(
					getAutoCompleteResponse(staffEntity, teamUserAutoCompleteRequest.getProjectId()));
		}
	}

	private void autocompleteResponseStaff(List<StaffEntity> staffEntities,
			List<TeamUserAutoCompleteResponse> teamUserAutoCompleteResponseList,
			TeamUserAutoCompleteRequest teamUserAutoCompleteRequest) {

		log.error("size of staffEntities List: {}", staffEntities.size());

		if (!staffEntities.isEmpty()) {

			for (StaffEntity staff : staffEntities) {

				teamUserAutoCompleteResponseList.add(
						getAutoCompleteResponse(staff, teamUserAutoCompleteRequest.getProjectId()));
			}
		}
	}

	public UserListResponse getUsersByActiveRoles(UserPermissionGroupRequest request) {

		UserListResponse userListResponse = new UserListResponse();
		List<User> userArrayList = new ArrayList<>();

		try {

			List<ProjectRoleEntity> activeRoles = getProjectRolesByPermissionGroup(request);
			log.info("Active roles = {}", activeRoles.size());

			if (!activeRoles.isEmpty()) {

				for (ProjectRoleEntity projectRoleEntity : activeRoles) {

					List<UserEntity> users = userRepository.getUsersByActiveProjectRoles(
							projectRoleEntity.getProjectRoleId(), request.getProjectId());
					List<User> userList = new ArrayList<>();
					dozerMapperJava8.map(users, userList, true);
					userArrayList.addAll(userList);
				}

				userArrayList = userArrayList.stream().distinct().collect(Collectors.toList());
				userListResponse.setUsers(userArrayList);
				log.info("Active user final count {}", userArrayList.size());
			}

			userListResponse.setStatus(TenantManagerConstants.SUCCESS);

		} catch (Exception ex) {

			log.error("Exception in getUsersByActiveRoles() -> ", ex);
			userListResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return userListResponse;
	}

	private List<ProjectRoleEntity> getProjectRolesByPermissionGroup(UserPermissionGroupRequest request) {

		List<ProjectRoleEntity> projectRoleEntities = new ArrayList<>();

		try {

			for (Long permissionGroupId : request.getPermissionGroupId()) {

				ProjectRoleEntity projectRole = projectRoleRepository.getProjectRoles(permissionGroupId).orElse(null);

				if (projectRole != null) {

					projectRoleEntities.add(projectRole);
				}
			}

		} catch (Exception ex) {

			log.error("Exception in getProjectRolesByPermissionGroup() -> ", ex);
		}

		return projectRoleEntities;
	}

	public UserDetailsResponse getUsersDetailsByListOfUserIds(List<Long> userIds, Long projectId) {

		UserDetailsResponse userDetailsResponse = new UserDetailsResponse();
		List<UserDetails> userDetailsList = new ArrayList<>();
		UserDetails userDetails;

		try {

			List<StaffEntity> staffEntity = staffRepository.findByUserIdIn(userIds, projectId);

			if (staffEntity != null) {

				for (StaffEntity staff : staffEntity) {

					userDetails = new UserDetails();
					Long userId = userRepository.getUserId(staff.getStaffId(), projectId, APPLICATION_TYPE_CP);
					userDetails.setUserId(userId);
					userDetails.setFirstName(staff.getFirstName());
					userDetails.setLastName(staff.getLastName());
					userDetails.setProjectId(projectId);
					userDetailsList.add(userDetails);
					userDetailsResponse.setUserDetails(userDetailsList);
					userDetailsResponse.setStatus(TenantManagerConstants.SUCCESS);
				}

			} else {

				userDetailsResponse.setStatus(TenantManagerConstants.FAIL);
			}

		} catch (Exception e) {

			log.error("Exception in getUsersDetailsByListOfUserIds() -> ", e);
			userDetailsResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return userDetailsResponse;
	}

	public UserDetailsResponse getTMUsersDetails() {

		UserDetailsResponse userDetailsResponse = new UserDetailsResponse();

		try {

			List<UserDetails> userDetailsList = userRepository.getAllTMUsers();
			userDetailsList.sort(comparing(UserDetails::getFirstName));
			userDetailsResponse.setUserDetails(userDetailsList);
			userDetailsResponse.setStatus(TenantManagerConstants.SUCCESS);

		} catch (Exception ex) {

			log.error("Exception in getTMUsersDetails() -> ", ex);
			userDetailsResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return userDetailsResponse;
	}

	public UserDetailsResponse getUsersDetailsByProjectId(Long projectId, String status) {

		UserDetailsResponse userDetailsResponse = new UserDetailsResponse();

		try {

			List<UserDetails> userDetailsList;

			if (status == null) {

				userDetailsList = userRepository.getAllUsersByProjectId(projectId);

			} else {

				userDetailsList = userRepository.getUsersByProjectId(projectId, status);
			}

			userDetailsList.sort(comparing(UserDetails::getFirstName));
			userDetailsResponse.setUserDetails(userDetailsList);
			userDetailsResponse.setStatus(TenantManagerConstants.SUCCESS);

		} catch (Exception ex) {

			log.error("Exception in getUsersDetailsByProjectId() -> ", ex);
			userDetailsResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return userDetailsResponse;
	}

	public UserListResponse getActiveTeams(UserPermissionGroupRequest request) {

		UserListResponse userListResponse = new UserListResponse();

		try {

			List<String> teamNames = teamRepository.getActiveTeamNames(request.getProjectId());

			if (!teamNames.isEmpty()) {

				userListResponse.setTeamNames(teamNames);
			}

			userListResponse.setStatus(TenantManagerConstants.SUCCESS);

		} catch (Exception e) {

			log.error("Exception in getActiveTeams() -> ", e);
			userListResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return userListResponse;
	}

	public TMUserResponse getTenantManagerUserByUserId(UserIdList userIdList) {

		TMUserResponse tmUserResponse = new TMUserResponse();

		try {

			Map<Long, StaffVO> users = new HashMap<>();

			for (Long userId : userIdList.getUserList()) {

				UserStaffCombinedVO userStaff = userRepository.fetchUserAndStaffByApplicationType(userId,
						TenantManagerConstants.APPLICATION_TYPE_TM).orElse(null);
				StaffEntity staffEntity = (userStaff != null && userStaff.getMaxId() != null)
						? staffRepository.findByMaxId(userStaff.getMaxId()).orElse(null)
						: null;

				if (staffEntity != null) {

					StaffVO staffVO = new StaffVO();
					dozerMapperJava8.map(staffEntity, staffVO, true);
					users.put(userId, staffVO);
				}
			}

			tmUserResponse.setUsers(users);
			tmUserResponse.setStatus(TenantManagerConstants.SUCCESS);

		} catch (Exception ex) {

			log.error("Exception in getTenantManagerUserByUserId() ->", ex);
			tmUserResponse.setStatus(TenantManagerConstants.FAIL);
			ErrorResponse errorResponse = new ErrorResponse();
			errorResponse.setErrorCode(ex.getLocalizedMessage());
			tmUserResponse.setErrorResponse(errorResponse);
		}

		return tmUserResponse;
	}

	public UserInfoResponse getUserByInfo(UserInfoRequest userInfoRequest) {

		UserInfoResponse userInfoResponse = new UserInfoResponse();

		if (userInfoRequest.getProjectName() != null && userInfoRequest.getFirstName() != null) {

			List<UserInfo> userInfo = projectRepository.getProjectUserInfo(userInfoRequest.getProjectName(),
					userInfoRequest.getFirstName());
			userInfoResponse.setData(userInfo);
			userInfoResponse.setStatus(TenantManagerConstants.SUCCESS);

		} else {

			userInfoResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return userInfoResponse;
	}

	public ActiveUserResponse getActiveUsers(List<Long> permissionGroupIds) {

		ActiveUserResponse response = new ActiveUserResponse();
		List<CommonResponse> activeUsers = staffRepository.fetchActiveUsers(permissionGroupIds);
		response.setCommonResponse(activeUsers);
		response.setStatus(TenantManagerConstants.SUCCESS);

		return response;
	}

	public User getTenantManagerUser(String maxId) {

		User user = new User();
		StaffEntity staffEntity = staffRepository.findByMaxId(maxId).orElse(null);

		if (staffEntity != null) {

			UserEntity userEntity = userRepository.getTenantManagerUser(staffEntity.getStaffId(),
					TenantManagerConstants.APPLICATION_TYPE_TM).orElse(null);

			if (userEntity != null) {

				user = cUtility.mapUserEntityToUser(userEntity);
			}
		}

		return user;
	}

	public Map<String, String> getProjectIdByProjectName(String projectName) {

		HashMap<String, String> projectIdNameData = new HashMap<>();
		ProjectEntity projectEntity = projectRepository.findByProjectName(projectName).orElse(null);

		if (Objects.nonNull(projectEntity)) {

			projectIdNameData.put(TenantManagerConstants.PROJECT_ID_HEADER, projectEntity.getProjectId().toString());
			projectIdNameData.put(TenantManagerConstants.TIMEZONE, projectEntity.getTimeZone());

		} else {

			log.error("Project entity could not be found for project with name {}", projectName);
		}

		return projectIdNameData;
	}

	public UserDisplayNameResponse getUserDisplayNames(UserInfoRequest userInfoRequest) {

		UserDisplayNameResponse userDisplayNameResponse = new UserDisplayNameResponse();
		UserInfo userInfo = null;

		try {

			if (userInfoRequest.getUserId() != null) {

				userInfo = userRepository.getUserInfoByUserId(userInfoRequest.getUserId()).orElse(null);

			} else if (userInfoRequest.getProjectName() != null && userInfoRequest.getFirstName() != null) {

				userInfo = userRepository.getUserInfo("System", userInfoRequest.getProjectName(),
						userInfoRequest.getFirstName()).orElse(null);
			}

			if (userInfo != null) {

				userDisplayNameResponse.setUserInfo(userInfo);
				userDisplayNameResponse.setStatus(TenantManagerConstants.SUCCESS);

			} else {

				userDisplayNameResponse.setStatus(TenantManagerConstants.FAIL);
			}

		} catch (Exception e) {

			log.error("", e);
			userDisplayNameResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return userDisplayNameResponse;
	}

	private String calculateStatus(LocalDate startDate, LocalDate endDate) {

		String userStatus = TenantManagerConstants.STAFF_INACTIVE_STATUS;
		LocalDate currentDate = DateTimeProvider.get().timeNow().toLocalDate();

		if ((startDate.isBefore(currentDate) || startDate.equals(currentDate) || startDate.isAfter(currentDate)) && (
				endDate == null || endDate.isAfter(currentDate) || endDate.equals(currentDate))) {

			log.info("----- ACTIVE -----{} ------ {} ----- {}", currentDate, startDate, endDate);
			userStatus = TenantManagerConstants.STAFF_ACTIVE_STATUS;
		}

		return userStatus;
	}

}
