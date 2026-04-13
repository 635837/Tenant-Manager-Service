package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.ActiveUserResponse;
import com.mars.tenantmanager.contract.BusinessDaysResponse;
import com.mars.tenantmanager.contract.BusinessDaysVO;
import com.mars.tenantmanager.contract.BusinessUnitBaseResponse;
import com.mars.tenantmanager.contract.BusinessUnitListVO;
import com.mars.tenantmanager.contract.BusinessUnitUserResponse;
import com.mars.tenantmanager.contract.BusinessUnitVO;
import com.mars.tenantmanager.contract.CommonResponse;
import com.mars.tenantmanager.contract.UserListResponse;
import com.mars.tenantmanager.contract.UserPermissionGroupRequest;
import com.mars.tenantmanager.events.EventPublisher;
import com.mars.tenantmanager.events.PublishEvents;
import com.mars.tenantmanager.model.BusinessDaysEntity;
import com.mars.tenantmanager.model.BusinessDaysHistoryEntity;
import com.mars.tenantmanager.model.BusinessUnitEntity;
import com.mars.tenantmanager.model.TeamEntity;
import com.mars.tenantmanager.model.UserEntity;
import com.mars.tenantmanager.repository.BusinessDaysHistoryRepository;
import com.mars.tenantmanager.repository.BusinessDaysRepository;
import com.mars.tenantmanager.repository.BusinessUnitRepository;
import com.mars.tenantmanager.repository.TeamRepository;
import com.mars.tenantmanager.repository.UserRepository;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.mars.tenantmanager.util.UpdateUtility;
import com.maximus.mars.api.contract.link.LinkPayload;
import com.maximus.mars.api.contract.link.LinkRequest;
import com.maximus.mars.contract.ErrorResponse;
import com.maximus.mars.contract.MarsContext;
import com.maximus.mars.crm.multitenant.config.CurrentTenantIdentifierResolverImpl;
import com.maximus.mars.crm.multitenant.service.DateTimeProvider;
import jakarta.annotation.PreDestroy;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.StringJoiner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.apache.commons.lang3.StringUtils.deleteWhitespace;

@Service
@Transactional
@Configuration
@Slf4j
@RequiredArgsConstructor
public class BusinessUnitServiceImpl implements BusinessUnitService {

	private final BusinessUnitRepository businessUnitRepository;

	private final TeamRepository teamRepository;

	private final TMDozerMapper mapper;

	private final UpdateUtility utility;

	private final RestTemplate restTemplate;

	private final BusinessDaysRepository businessDaysRepository;

	private final BusinessDaysHistoryRepository businessDaysHistoryRepository;

	private final EventPublisher eventPublisher;

	private final PublishEvents publishEvents;

	private final UserRepository userRepository;

	@Value("${link.service.url}")
	private String linkServiceUrl;

	protected final ExecutorService executor = Executors.newSingleThreadExecutor();

	@Override
	@CacheEvict(cacheNames = { "businessUnits" }, allEntries = true, cacheManager = "tenantUnawareCacheManager")
	public BusinessUnitBaseResponse createOrUpdateBusinessUnit(BusinessUnitVO businessUnitVO, Long projectId,
			String traceId) {

		BusinessUnitBaseResponse response = new BusinessUnitBaseResponse();
		String eventName;

		try {

			if (Objects.nonNull(businessUnitVO.getManagerId())) {

				Optional<UserEntity> manager = userRepository.findById(businessUnitVO.getManagerId());

				if (manager.isEmpty()) {

					ErrorResponse errResponse = new ErrorResponse();
					errResponse.setErrorCode("No user found for given manager id");
					response.setErrorResponse(errResponse);
					response.setData(businessUnitVO);
				}
			}

			BusinessUnitEntity businessUnitEntity = mapToBusinessUnitEntity(businessUnitVO);
			log.debug("businessUnitVO [{} , projectId = {}] mapped to businessUnitEntity [{} , projectId = {}]",
					businessUnitVO.getBusinessUnitName(), projectId, businessUnitEntity.getBusinessUnitName(),
					businessUnitEntity.getProjectId());

			String projectName = utility.getProjectName(projectId);

			//If UPDATE action
			if (businessUnitEntity.getBusinessUnitId() != null) {

				eventName = TenantManagerConstants.BUSINESS_UNIT_UPDATE_EVENT;
				BusinessUnitEntity existingBU = businessUnitRepository.findById(businessUnitEntity.getBusinessUnitId())
						.orElse(null);

				if (existingBU != null) {

					businessUnitEntity.setTeams(existingBU.getTeams());
					businessUnitRepository.save(businessUnitEntity);
					response.setStatus(TenantManagerConstants.SUCCESS);
					response.setData(businessUnitVO);
					log.info("Business unit updated, name: {}, id: {}, project: {}",
							businessUnitEntity.getBusinessUnitName(), businessUnitEntity.getBusinessUnitId(),
							projectName);
					saveTaskTypeAssociations(businessUnitVO, projectName, traceId);

				} else {

					log.error("Business unit update failed because id: {} could not be found for project: {}",
							businessUnitEntity.getBusinessUnitId(), projectName);
					response.setStatus(TenantManagerConstants.FAIL);
					ErrorResponse errResponse = new ErrorResponse();
					errResponse.setErrorCode(TenantManagerConstants.BUSINESS_UNIT_NOT_FOUND);
					response.setErrorResponse(errResponse);
					response.setData(businessUnitVO);
				}

			} else { //is CREATE action

				eventName = TenantManagerConstants.BUSINESS_UNIT_SAVE_EVENT;

				if (!isDuplicateBusinessUnit(response, businessUnitEntity, projectId)) {

					businessUnitEntity = businessUnitRepository.save(businessUnitEntity);
					businessUnitVO.setBusinessUnitId(businessUnitEntity.getBusinessUnitId());
					response.setStatus(TenantManagerConstants.SUCCESS);
					response.setData(businessUnitVO);
					log.info("Business unit saved, name: {}, id: {}, project: {}",
							businessUnitEntity.getBusinessUnitName(), businessUnitEntity.getBusinessUnitId(),
							projectName);
					saveTaskTypeAssociations(businessUnitVO, projectName, traceId);
				}
			}

			eventPublisher.businessUnitSaveUpdateEvent(eventName, response, businessUnitVO, traceId, projectName);

		} catch (Exception e) {

			log.error("Exception in createOrUpdateBusinessUnit() -> ", e);
			ErrorResponse errResponse = new ErrorResponse();
			errResponse.setErrorCode(TenantManagerConstants.ERROR_CODE_DATABASE);
			response.setErrorResponse(errResponse);
			response.setStatus(TenantManagerConstants.FAIL);
		}

		return response;
	}

	private BusinessUnitEntity mapToBusinessUnitEntity(BusinessUnitVO businessUnitVO) {

		BusinessUnitEntity businessUnitEntity = new BusinessUnitEntity();
		businessUnitEntity.setBusinessUnitId(businessUnitVO.getBusinessUnitId());
		businessUnitEntity.setBusinessUnitName(businessUnitVO.getBusinessUnitName());
		businessUnitEntity.setDescription(businessUnitVO.getDescription());
		businessUnitEntity.setManagerId(businessUnitVO.getManagerId());
		businessUnitEntity.setProjectId(businessUnitVO.getProjectId());
		businessUnitEntity.setEffectiveEndDate(businessUnitVO.getEffectiveEndDate());
		businessUnitEntity.setEffectiveStartDate(businessUnitVO.getEffectiveStartDate());

		return businessUnitEntity;
	}

	private boolean isDuplicateBusinessUnit(BusinessUnitBaseResponse response, BusinessUnitEntity requestedBU,
			Long projectId) {

		List<BusinessUnitEntity> businessUnitEntities = businessUnitRepository.fetchByProject(projectId);

		for (BusinessUnitEntity existingBU : businessUnitEntities) {

			if (deleteWhitespace(existingBU.getBusinessUnitName()).equalsIgnoreCase(
					deleteWhitespace(requestedBU.getBusinessUnitName()))) {

				log.warn("Cannot create business unit because requested name already exists");
				response.setStatus(TenantManagerConstants.FAIL);
				ErrorResponse errResponse = new ErrorResponse();
				errResponse.setErrorCode(TenantManagerConstants.BUSINESS_RECORD_EXISTED);
				response.setErrorResponse(errResponse);

				return true;
			}
		}

		return false;
	}

	@Override
	public BusinessUnitBaseResponse getBusinessUnitByProject(Long projectId) {

		BusinessUnitBaseResponse businessUnitResponse = new BusinessUnitBaseResponse();

		try {

			List<BusinessUnitEntity> activeBusinessUnits = new LinkedList<>();
			List<BusinessUnitEntity> inactiveBusinessUnits = new LinkedList<>();
			List<BusinessUnitEntity> futureBusinessUnits = new LinkedList<>();
			List<BusinessUnitEntity> businessUnit = new LinkedList<>();
			List<BusinessUnitListVO> businessVOList = new ArrayList<>();
			List<BusinessUnitEntity> businessEntity1List = businessUnitRepository.fetchByProject(projectId);

			for (BusinessUnitEntity b : businessEntity1List) {

				BusinessUnitEntity businessEnt = new BusinessUnitEntity();
				mapper.map(b, businessEnt);

				if (b.getEffectiveStartDate() != null) {

					if (TenantManagerConstants.BUSINESS_UNIT_STATUS_ACTIVE.equals(
							getBusinessUnitStatus(b.getEffectiveStartDate(), b.getEffectiveEndDate()))) {

						businessEnt.setBusinessUnitStatus(TenantManagerConstants.BUSINESS_UNIT_STATUS_ACTIVE);
						activeBusinessUnits.add(businessEnt);

					} else if (TenantManagerConstants.BUSINESS_UNIT_STATUS_FUTURE.equals(
							getBusinessUnitStatus(b.getEffectiveStartDate(), b.getEffectiveEndDate()))) {

						businessEnt.setBusinessUnitStatus(TenantManagerConstants.BUSINESS_UNIT_STATUS_FUTURE);
						futureBusinessUnits.add(businessEnt);

					} else if (TenantManagerConstants.BUSINESS_UNIT_STATUS_INACTIVE.equals(
							getBusinessUnitStatus(b.getEffectiveStartDate(), b.getEffectiveEndDate()))) {

						businessEnt.setBusinessUnitStatus(TenantManagerConstants.BUSINESS_UNIT_STATUS_INACTIVE);
						inactiveBusinessUnits.add(businessEnt);
					}

					businessEnt.getTeams().parallelStream().forEach(this::setTeamStatus);
				}
			}

			Comparator<BusinessUnitEntity> comparator = Comparator.comparing(BusinessUnitEntity::getBusinessUnitName, String.CASE_INSENSITIVE_ORDER);
			activeBusinessUnits.sort(comparator);
			futureBusinessUnits.sort(comparator);
			inactiveBusinessUnits.sort(comparator);

			businessUnit.addAll(activeBusinessUnits);
			businessUnit.addAll(futureBusinessUnits);
			businessUnit.addAll(inactiveBusinessUnits);

			List<BusinessUnitEntity> businessUnitEntityList = new ArrayList<>(businessUnit);

			mapper.map(businessUnitEntityList, businessVOList, true);
			businessUnitResponse.setBusinessUnits(businessVOList);
			businessUnitResponse.setStatus(TenantManagerConstants.SUCCESS);

		} catch (Exception e) {

			log.error("Exception in getBusinessUnitByProject() -> ", e);
			ErrorResponse errResponse = new ErrorResponse();
			errResponse.setErrorCode(TenantManagerConstants.ERROR_CODE_DATABASE);
			businessUnitResponse.setErrorResponse(errResponse);
			businessUnitResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return businessUnitResponse;
	}

	private void setTeamStatus(TeamEntity teamEntity) {

		try {

			String status = getBusinessUnitStatus(teamEntity.getEffectiveStartDate(), teamEntity.getEffectiveEndDate());
			teamEntity.setTeamStatus(status);

		} catch (Exception ex) {

			log.error("Exception in setTeamStatus() -> ", ex);
		}
	}

	@Override
	public BusinessUnitBaseResponse getBusinessUnitForTeamByProject(Long projectId) {

		BusinessUnitBaseResponse businessUnitResponse = new BusinessUnitBaseResponse();
		List<BusinessUnitListVO> businessVOList = new ArrayList<>();

		try {

			List<BusinessUnitEntity> businessEntityList = businessUnitRepository.getBusinessUnitByProjectId(projectId,
					DateTimeProvider.get().timeNow().toLocalDate());
			businessEntityList.sort(
					Comparator.comparing(BusinessUnitEntity::getBusinessUnitName, String.CASE_INSENSITIVE_ORDER));
			mapper.map(businessEntityList, businessVOList, true);
			businessUnitResponse.setBusinessUnits(businessVOList);
			businessUnitResponse.setStatus(TenantManagerConstants.SUCCESS);

		} catch (Exception e) {

			log.error("Exception in getBusinessUnitForTeamByProject() -> ", e);
			ErrorResponse errResponse = new ErrorResponse();
			errResponse.setErrorCode(TenantManagerConstants.ERROR_CODE_DATABASE);
			businessUnitResponse.setErrorResponse(errResponse);
			businessUnitResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return businessUnitResponse;
	}

	public String getBusinessUnitStatus(LocalDate effectiveStartDate, LocalDate effectiveEndDate) {

		String businessUnitStatus;
		LocalDate currentDate = DateTimeProvider.get().timeNow().toLocalDate();

		if ((effectiveStartDate.isBefore(currentDate) || effectiveStartDate.equals(currentDate)) && (
				effectiveEndDate == null || effectiveEndDate.isAfter(currentDate) || effectiveEndDate.equals(
						currentDate))) {

			log.info("----- ACTIVE ----- {} --- {} --- {}", currentDate, effectiveStartDate, effectiveEndDate);
			businessUnitStatus = TenantManagerConstants.BUSINESS_UNIT_STATUS_ACTIVE;

		} else if (effectiveStartDate.isAfter(currentDate) && (effectiveEndDate == null || (
				effectiveEndDate.isEqual(effectiveStartDate) || effectiveEndDate.isAfter(effectiveStartDate)))) {

			log.info("----- FUTURE ----- {} --- {} --- {}", currentDate, effectiveStartDate, effectiveEndDate);
			businessUnitStatus = TenantManagerConstants.BUSINESS_UNIT_STATUS_FUTURE;

		} else {

			log.info("----- INACTIVE ----- {} --- {} --- {}", currentDate, effectiveStartDate, effectiveEndDate);
			businessUnitStatus = TenantManagerConstants.BUSINESS_UNIT_STATUS_INACTIVE;
		}

		return businessUnitStatus;
	}

	protected void saveTaskTypeAssociations(BusinessUnitVO businessUnitVO, String projectName, String traceId) {

		if (MapUtils.isNotEmpty(businessUnitVO.getTasks())) {

			log.info("Business unit task type association block... ");
			try (ExecutorService myExecutor = Executors.newCachedThreadPool()) {

				Runnable runnable = () -> {

					utility.resetMultiTenantRequestContext();
					saveTaskTypeAssociationUsingLinkService(businessUnitVO, projectName, traceId);
				};

				myExecutor.execute(runnable);
			}
		}
	}

	protected void saveTaskTypeAssociationUsingLinkService(BusinessUnitVO request, String projectName, String traceId) {

		try {

			CurrentTenantIdentifierResolverImpl.setProjectName(projectName);

			for (Map.Entry<String, List<Long>> task : request.getTasks().entrySet()) {

				String linkAction = task.getKey();
				Set<Long> taskTypeIds = new LinkedHashSet<>(task.getValue());

				for (Long taskId : taskTypeIds) {

					LinkRequest linkRequest = createLinkRequest(request, taskId, linkAction, traceId);
					postLinkEvent(linkRequest, projectName);
				}
			}

		} catch (Exception ex) {

			log.error("Exception in saveTaskTypeAssociationUsingLinkLibrary() -> ", ex);
		}
	}

	private void postLinkEvent(LinkRequest linkRequest, String projectName) {

		HttpHeaders requestHeaders = new HttpHeaders();
		requestHeaders.set("Content-Type", "application/json");
		requestHeaders.set("Project-Name", projectName);
		HttpEntity<Object> requestEntity = new HttpEntity<>(linkRequest, requestHeaders);
		@SuppressWarnings("rawtypes")
		ResponseEntity<Map> responseEntity = restTemplate.exchange(linkServiceUrl, HttpMethod.PUT, requestEntity,
				Map.class);

		if (responseEntity.getStatusCode().equals(HttpStatus.OK)) {

			log.info("Associate task type to business unit saved {}", projectName);

		} else {

			log.info("Associate task type to business unit not saved");
		}
	}

	protected LinkRequest createLinkRequest(BusinessUnitVO buRequest, Long taskId, String linkAction, String traceId) {

		LinkRequest linkRequest = new LinkRequest();
		linkRequest.setCorrelationId(traceId);

		LinkPayload linkPayload = new LinkPayload();
		linkPayload.setInternalRefId(buRequest.getBusinessUnitId());
		linkPayload.setInternalRefType(TenantManagerConstants.INTERNAL_REF_TYPE_BU);
		linkPayload.setExternalRefId(taskId);
		linkPayload.setExternalRefType(TenantManagerConstants.EXTERNAL_REF_TYPE_TASK_TYPE);
		linkPayload.setCreatedBy(MarsContext.getUserId());
		linkPayload.setCreatedOn(buRequest.getUpdatedOn());
		linkPayload.setUpdatedBy(MarsContext.getUserId());
		linkPayload.setUpdatedOn(buRequest.getUpdatedOn());
		linkPayload.setEffectiveStartDate(DateTimeProvider.get().timeNow().withZoneSameInstant(ZoneOffset.UTC));

		if (linkAction.equalsIgnoreCase("delete")) {

			linkPayload.setEffectiveEndDate(DateTimeProvider.get().timeNow().withZoneSameInstant(ZoneOffset.UTC));
		}

		linkRequest.setLinkPayload(linkPayload);

		log.debug("linkRequest created: {}", linkRequest);

		return linkRequest;
	}

	@Override
	public UserListResponse getActiveBusinessNames(UserPermissionGroupRequest request) {

		UserListResponse userListResponse = new UserListResponse();

		try {

			List<String> businessNames = businessUnitRepository.getActiveBusinessNames(request.getProjectId());

			if (!businessNames.isEmpty()) {

				userListResponse.setBusinessNames(businessNames);
			}

			userListResponse.setStatus(TenantManagerConstants.SUCCESS);

		} catch (Exception e) {

			userListResponse.setStatus(TenantManagerConstants.FAIL);
			log.error("Exception in getActiveBusinessNames() -> ", e);
		}

		return userListResponse;
	}

	public ActiveUserResponse getActiveBusinessUnitsAndTeams(List<Long> taskTypeIds) {

		ActiveUserResponse response = new ActiveUserResponse();

		List<CommonResponse> businessUnitResponseList = new ArrayList<>();
		List<CommonResponse> teamResponseList = new ArrayList<>();

		try {

			List<BusinessUnitEntity> businessUnitList = businessUnitRepository.fetchActiveBusinessNames(taskTypeIds,
					DateTimeProvider.get().timeNow());
			List<Long> businessUnitIds = new ArrayList<>();

			if (!businessUnitList.isEmpty()) {

				log.info("businessUnitList size---- {}", businessUnitList.size());

				businessUnitList.forEach(business -> {

					CommonResponse businessUnitResponse = new CommonResponse();
					businessUnitResponse.setId(business.getBusinessUnitId());
					businessUnitResponse.setValue(business.getBusinessUnitName());
					businessUnitResponseList.add(businessUnitResponse);
					businessUnitIds.add(business.getBusinessUnitId());
				});
			}

			List<TeamEntity> activeTeams = new ArrayList<>();

			if (!businessUnitIds.isEmpty()) {

				activeTeams = teamRepository.fetchActiveTeamNames(businessUnitIds,
						DateTimeProvider.get().timeNow().toLocalDate());
			}

			if (!activeTeams.isEmpty()) {

				log.info("activeTeams size---- {}", activeTeams.size());

				activeTeams.forEach(teams -> {

					CommonResponse teamResponse = new CommonResponse();
					teamResponse.setId(teams.getTeamId());
					teamResponse.setValue(teams.getTeamName());
					teamResponseList.add(teamResponse);
				});
			}

			response.setCommonResponse(businessUnitResponseList);
			response.setCommonTeamResponse(teamResponseList);
			response.setStatus(TenantManagerConstants.SUCCESS);

		} catch (Exception e) {

			response.setStatus(TenantManagerConstants.FAIL);
			log.error("Exception in getActiveBusinessUnitsAndTeams() -> ", e);
		}

		return response;
	}

	@Override
	@CacheEvict(cacheNames = { "businessDays" }, allEntries = true, cacheManager = "tenantUnawareCacheManager")
	public BusinessDaysResponse saveBusinessDays(List<BusinessDaysVO> businessDaysVO, String traceId) {

		BusinessDaysResponse response = new BusinessDaysResponse();
		ErrorResponse errResponse = new ErrorResponse();
		StringJoiner errorMessage = new StringJoiner(", ");
		String eventName = null;

		try {

			for (BusinessDaysVO businessVO : businessDaysVO) {

				if (!validateDuplicateEntry(businessVO)) {

					BusinessDaysEntity businessEnt = new BusinessDaysEntity();
					BusinessDaysHistoryEntity businessDaysHistory = new BusinessDaysHistoryEntity();
					mapper.map(businessVO, businessEnt);

					log.info("mapped entity ---> {} ", businessEnt);
					businessEnt = businessDaysRepository.save(businessEnt);
					eventName = null != businessVO.getBusinessDaysId()
							? TenantManagerConstants.BUSINESS_DAY_UPDATE_EVENT
							: TenantManagerConstants.BUSINESS_DAY_SAVE_EVENT;
					businessVO.setBusinessDaysId(businessEnt.getBusinessDaysId());
					response.setData(businessVO);
					mapper.map(businessEnt, businessDaysHistory);
					businessDaysHistoryRepository.save(businessDaysHistory);

				} else {

					log.info("BusinessName {} already exists. ", businessVO.getBusinessDayName());
					errorMessage.add(businessVO.getBusinessDayName());
				}
			}

			if (errorMessage.length() > 0) {

				errResponse.setErrorMessage("BusinessName " + errorMessage + " already exists");
				response.setErrorResponse(errResponse);
				response.setStatus(TenantManagerConstants.FAIL);

			} else {

				String finalEventName = eventName;
				executor.submit(() -> {

					utility.resetMultiTenantRequestContext();
					String threadName = Thread.currentThread().getName();
					Thread.currentThread()
							.setName(response.getData().getBusinessDayName() + response.getData().getProjectId());
					publishEvents.publishEventsToTopic(response.getData(), response.getData().getProjectId(),
							finalEventName, utility.getProjectName(response.getData().getProjectId()), traceId);
					Thread.currentThread().setName(threadName);
				});

				response.setStatus(TenantManagerConstants.SUCCESS);
			}

		} catch (Exception e) {

			log.error("Exception in saveBusinessDays() -> ", e);
			errResponse.setErrorCode(e.getMessage());
			response.setErrorResponse(errResponse);
			response.setStatus(TenantManagerConstants.FAIL);
		}

		return response;
	}

	@Override
	public BusinessDaysResponse getBusinessDays(Long projectId) {

		BusinessDaysResponse response = new BusinessDaysResponse();

		try {

			List<BusinessDaysEntity> businessDays = businessDaysRepository.findByProjectId(projectId);
			List<BusinessDaysVO> businessDaysVO = new ArrayList<>();

			if (businessDays != null && !businessDays.isEmpty()) {

				log.info("Business Days --- {} ", businessDays);
				mapper.map(businessDays, businessDaysVO);
				response.setBusinessDays(businessDaysVO);
				response.setStatus(TenantManagerConstants.SUCCESS);
			}

		} catch (Exception e) {

			log.error("Exception in getBusinessDays() -> ", e);
			ErrorResponse errResponse = new ErrorResponse();
			errResponse.setErrorCode(e.getMessage());
			response.setErrorResponse(errResponse);
			response.setStatus(TenantManagerConstants.FAIL);
		}

		return response;
	}

	private boolean validateDuplicateEntry(BusinessDaysVO businessVO) {

		List<BusinessDaysEntity> existingBusinessDayList = businessDaysRepository.findByProjectId(
				businessVO.getProjectId());

		if (StringUtils.isNotBlank(businessVO.getBusinessDayName()) && existingBusinessDayList != null) {

			for (BusinessDaysEntity existingBusinessDay : existingBusinessDayList) {

				if ((businessVO.getBusinessDaysId() == null || !businessVO.getBusinessDaysId()
						.equals(existingBusinessDay.getBusinessDaysId())) && StringUtils.isNotBlank(
						existingBusinessDay.getBusinessDayName()) && businessVO.getBusinessDayName()
						.equalsIgnoreCase(existingBusinessDay.getBusinessDayName())
						&& businessVO.getStartDate().getYear() == existingBusinessDay.getStartDate().getYear()) {

					return true;
				}
			}
		}

		return false;
	}

	@Override
	public BusinessUnitUserResponse getBusinessUnitByUserId(Long userId) {

		BusinessUnitUserResponse businessUnitUserResponse = new BusinessUnitUserResponse();

		if (userId != null) {

			List<BusinessUnitVO> businessUnitVOList = new ArrayList<>();
			List<BusinessUnitEntity> businessUnitEntityList = businessUnitRepository.getUnitsByUserId(userId);

			businessUnitEntityList.forEach(businessUnitEntity -> {

				BusinessUnitVO businessUnitVO = new BusinessUnitVO();
				mapper.map(businessUnitEntity, businessUnitVO, true);
				businessUnitVOList.add(businessUnitVO);
			});

			businessUnitUserResponse.setData(businessUnitVOList);
			businessUnitUserResponse.setStatus(TenantManagerConstants.SUCCESS);

		} else {

			businessUnitUserResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return businessUnitUserResponse;
	}

	@PreDestroy
	public void shutdown() {

		// needed to avoid resource leak
		executor.shutdown();
	}

}
