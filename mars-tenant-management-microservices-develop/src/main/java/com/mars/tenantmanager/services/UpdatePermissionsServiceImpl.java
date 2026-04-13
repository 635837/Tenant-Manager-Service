package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.ClonePermissionsRequest;
import com.mars.tenantmanager.contract.ConfigResponse;
import com.mars.tenantmanager.contract.FieldNewVO;
import com.mars.tenantmanager.contract.GridColumnVO;
import com.mars.tenantmanager.contract.GridVO;
import com.mars.tenantmanager.contract.PageNewVO;
import com.mars.tenantmanager.contract.PermissionConfigurationRequest;
import com.mars.tenantmanager.contract.ProjectSaveResponse;
import com.mars.tenantmanager.contract.SectionNewVO;
import com.mars.tenantmanager.contract.UiPermissionsVO;
import com.mars.tenantmanager.model.v2.FieldEntityV2;
import com.mars.tenantmanager.model.v2.GridColumnEntityV2;
import com.mars.tenantmanager.model.v2.GridEntityV2;
import com.mars.tenantmanager.model.v2.SectionEntityV2;
import com.mars.tenantmanager.model.v2.UiPermissionsEntityV2;
import com.mars.tenantmanager.repository.v2.FieldRepositoryV2;
import com.mars.tenantmanager.repository.v2.GridColumnRepositoryV2;
import com.mars.tenantmanager.repository.v2.GridRepositoryV2;
import com.mars.tenantmanager.repository.v2.ProjectRolePermissionRepositoryV2;
import com.mars.tenantmanager.repository.v2.ProjectRoleRepositoryV2;
import com.mars.tenantmanager.repository.v2.SectionRepositoryV2;
import com.mars.tenantmanager.repository.v2.UiPermissionRepositoryV2;
import com.maximus.mars.contract.ErrorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.SerializationUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.mars.tenantmanager.util.TenantManagerConstants.FAIL;
import static com.mars.tenantmanager.util.TenantManagerConstants.SUCCESS;
import static com.mars.tenantmanager.util.TenantManagerConstants.TRANSACTION_TYPE_FIELD;
import static com.mars.tenantmanager.util.TenantManagerConstants.TRANSACTION_TYPE_GRID;
import static com.mars.tenantmanager.util.TenantManagerConstants.TRANSACTION_TYPE_GRID_COLUMN;
import static com.mars.tenantmanager.util.TenantManagerConstants.TRANSACTION_TYPE_PAGE;
import static com.mars.tenantmanager.util.TenantManagerConstants.TRANSACTION_TYPE_SECTION;

@Slf4j
@Service
@RequiredArgsConstructor
public class UpdatePermissionsServiceImpl {

	private final ProjectRolePermissionRepositoryV2 projectRolePermissionRepositoryV2;

	private final ProjectRoleRepositoryV2 projectRoleRepositoryV2;

	private final UiPermissionRepositoryV2 uiPermissionRepositoryV2;

	private final SectionRepositoryV2 sectionRepositoryV2;

	private final FieldRepositoryV2 fieldRepositoryV2;

	private final GridRepositoryV2 gridRepositoryV2;

	private final GridColumnRepositoryV2 gridColumnRepository;

	private final ProjectConfigPermissionService permissionService;

	public ProjectSaveResponse updatePermissions(PermissionConfigurationRequest permissionConfigurationRequest,
			ProjectSaveResponse projectSaveResponse) {

		long start = System.currentTimeMillis();

		ErrorResponse errorResponse = new ErrorResponse();

		try {

			if (permissionConfigurationRequest != null) {

				log.info("inside updatePermission method for roleId {} ", permissionConfigurationRequest.getRoleId());
				List<PermissionConfigurationRequest> requestList = buildPermissionConfigRequestsByRole(
						permissionConfigurationRequest);

				requestList.parallelStream().forEach(request -> {

					Long permissionGroupId = projectRolePermissionRepositoryV2.getPermissionIdByProjectRoleId(
							request.getRoleId());

					if (Objects.nonNull(permissionGroupId)) {

						List<UiPermissionsEntityV2> permissionsEntityV2List = uiPermissionRepositoryV2.findByPermissionGroupId(
								permissionGroupId);
						Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map = permissionsEntityV2List.stream()
								.collect(Collectors.toMap(this::getKey, t -> t));

						switch (request.getTransactionType()) {
							case TRANSACTION_TYPE_PAGE:
								updateUIPagePermission(request.getPagePayload(), permissionGroupId,
										uiPermissionsEntityV2Map);
								break;
							case TRANSACTION_TYPE_SECTION:
								updateUISectionPermission(request.getSectionPayload(), permissionGroupId,
										uiPermissionsEntityV2Map);
								break;
							case TRANSACTION_TYPE_FIELD:
								updateFieldUiPermission(request.getFieldPayload(), permissionGroupId,
										uiPermissionsEntityV2Map);
								break;
							case TRANSACTION_TYPE_GRID:
								updateGridUiPermission(request.getGridPayload(), permissionGroupId,
										uiPermissionsEntityV2Map);
								break;
							case TRANSACTION_TYPE_GRID_COLUMN:
								updateGridColumnPermissions(request.getGridColumnPayload(), permissionGroupId,
										uiPermissionsEntityV2Map);
								break;
							default:
								errorResponse.setErrorMessage("Invalid Transaction type");
								projectSaveResponse.setStatus(FAIL);
								projectSaveResponse.setErrorResponse(errorResponse);
								break;
						}

					} else {

						errorResponse.setErrorMessage(
								"Cannot find permission group id for role id " + request.getRoleId());
						projectSaveResponse.setStatus(FAIL);
						projectSaveResponse.setErrorResponse(errorResponse);
					}
				});
			}

			if (FAIL.equals(projectSaveResponse.getStatus())) {

				return projectSaveResponse;
			}

			projectSaveResponse.setStatus(SUCCESS);

		} catch (Exception e) {

			log.error("Exception occurred during updatePermissions {}", e.getMessage(), e);
			errorResponse.setErrorMessage("Exception occurred during updatePermissions " + e.getMessage());
			projectSaveResponse.setStatus(FAIL);
			projectSaveResponse.setErrorResponse(errorResponse);
		}

		log.info("Time taken for updatePermissions {} ", System.currentTimeMillis() - start);

		return projectSaveResponse;
	}

	public ConfigResponse clonePermissions(ClonePermissionsRequest request) {

		ConfigResponse response = new ConfigResponse();
		response.setStatus(SUCCESS);
		log.info("Setting up permissions for {}. Clone from {}.", request.getSourceRoleName(),
				request.getTargetRoleName());
		List<UiPermissionsEntityV2> sourcePermissions = uiPermissionRepositoryV2.listPermissionsByProjectRoleId(
				request.getSourceRoleId());
		List<UiPermissionsEntityV2> targetPermissions = Collections.synchronizedList(new ArrayList<>());

		if (CollectionUtils.isNotEmpty(sourcePermissions)) {

			Long permissionGroupId = projectRolePermissionRepositoryV2.getPermissionIdByProjectRoleId(
					request.getTargetRoleId());

			if (Objects.nonNull(permissionGroupId)) {

				List<UiPermissionsEntityV2> permissionsEntityV2List = uiPermissionRepositoryV2.findByPermissionGroupId(
						permissionGroupId);
				Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map = permissionsEntityV2List.stream()
						.collect(Collectors.toMap(this::getKey, t -> t));
				sourcePermissions.parallelStream().forEach(
						sourcePermission -> createOrUpdateUIPermissionEntity(sourcePermission, permissionGroupId,
								targetPermissions, uiPermissionsEntityV2Map));
				log.info("Size of sourcePermissions is {} and targetPermissions is {}", sourcePermissions.size(),
						targetPermissions.size());
				uiPermissionRepositoryV2.saveAll(targetPermissions);
				response = permissionService.fetchConfiguration(request.getProjectId(), permissionGroupId);
			}

		} else {

			response.setStatus(FAIL);
			response.setErrorResponse(new ErrorResponse());
			response.getErrorResponse()
					.setErrorMessage("Project Role " + request.getSourceRoleName() + " has no permissions configured!");
		}

		return response;
	}

	private void createOrUpdateUIPermissionEntity(UiPermissionsEntityV2 sourcePermissionEntity, Long permissionGroupId,
			List<UiPermissionsEntityV2> permissionsEntityV2s,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		UiPermissionsEntityV2 uiPermissionsEntity = getUiPermissionEntityV2(permissionGroupId, sourcePermissionEntity,
				uiPermissionsEntityV2Map);

		if (uiPermissionsEntity == null) {

			uiPermissionsEntity = new UiPermissionsEntityV2();
			uiPermissionsEntity.setObjectType(sourcePermissionEntity.getObjectType()); // template, fieldV2, gridV2
			uiPermissionsEntity.setObjectId(sourcePermissionEntity.getObjectId());
			uiPermissionsEntity.setPermissionGroupId(permissionGroupId);
		}

		uiPermissionsEntity.setNoPermission(sourcePermissionEntity.getNoPermission());
		uiPermissionsEntity.setRead(sourcePermissionEntity.getRead());
		uiPermissionsEntity.setWrite(sourcePermissionEntity.getWrite());
		uiPermissionsEntity.setApplyMask(sourcePermissionEntity.getApplyMask());
		permissionsEntityV2s.add(uiPermissionsEntity);
	}

	private UiPermissionsEntityV2 getUiPermissionEntityV2(Long permissionGroupId,
			UiPermissionsEntityV2 sourcePermissionEntity, Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		String key = permissionGroupId + "-" + sourcePermissionEntity.getObjectType() + "-"
				+ sourcePermissionEntity.getObjectId();

		return uiPermissionsEntityV2Map.get(key);
	}

	private List<PermissionConfigurationRequest> buildPermissionConfigRequestsByRole(
			PermissionConfigurationRequest permissionConfigurationRequest) {

		List<PermissionConfigurationRequest> requestList = Collections.synchronizedList(new ArrayList<>());

		switch (permissionConfigurationRequest.getTransactionType()) {
			case TRANSACTION_TYPE_PAGE:
				buildPageRequests(permissionConfigurationRequest, requestList);
				break;
			case TRANSACTION_TYPE_SECTION:
				buildSectionRequests(permissionConfigurationRequest, requestList);
				break;
			case TRANSACTION_TYPE_FIELD:
				buildFieldRequests(permissionConfigurationRequest, requestList);
				break;
			case TRANSACTION_TYPE_GRID:
				buildGridRequests(permissionConfigurationRequest, requestList);
				break;
			case TRANSACTION_TYPE_GRID_COLUMN:
				buildGridColumnRequests(permissionConfigurationRequest, requestList);
				break;
			default:
				requestList.add(permissionConfigurationRequest);
				break;
		}

		return requestList;
	}

	private void buildPageRequests(PermissionConfigurationRequest permissionConfigurationRequest,
			List<PermissionConfigurationRequest> requestList) {

		List<PageNewVO> allRolePages = permissionConfigurationRequest.getPagePayload().stream()
				.filter(t -> Boolean.TRUE.equals(t.getPermissions().getFirst().getApplyToAllRoles())).toList();
		List<PageNewVO> currentRolePages = permissionConfigurationRequest.getPagePayload().stream()
				.filter(t -> !Boolean.TRUE.equals(t.getPermissions().getFirst().getApplyToAllRoles())).toList();

		if (!allRolePages.isEmpty()) {

			List<Long> roleIds = getRoleIds(permissionConfigurationRequest.getProjectId());

			roleIds.parallelStream().forEach(roleId -> {

				PermissionConfigurationRequest request = SerializationUtils.clone(permissionConfigurationRequest);
				request.setRoleId(roleId);
				request.setPagePayload(allRolePages);
				requestList.add(request);
			});
		}

		if (!currentRolePages.isEmpty()) {

			PermissionConfigurationRequest request = SerializationUtils.clone(permissionConfigurationRequest);
			request.setPagePayload(currentRolePages);
			requestList.add(request);
		}
	}

	private void buildSectionRequests(PermissionConfigurationRequest permissionConfigurationRequest,
			List<PermissionConfigurationRequest> requestList) {

		List<SectionNewVO> allRoleSections = permissionConfigurationRequest.getSectionPayload().stream()
				.filter(t -> Boolean.TRUE.equals(t.getPermissions().getFirst().getApplyToAllRoles())).toList();
		List<SectionNewVO> currentRoleSections = permissionConfigurationRequest.getSectionPayload().stream()
				.filter(t -> !Boolean.TRUE.equals(t.getPermissions().getFirst().getApplyToAllRoles())).toList();

		if (!allRoleSections.isEmpty()) {

			List<Long> roleIds = getRoleIds(permissionConfigurationRequest.getProjectId());

			roleIds.parallelStream().forEach(roleId -> {

				PermissionConfigurationRequest request = SerializationUtils.clone(permissionConfigurationRequest);
				request.setRoleId(roleId);
				request.setSectionPayload(allRoleSections);
				requestList.add(request);
			});
		}

		if (!currentRoleSections.isEmpty()) {

			PermissionConfigurationRequest request = SerializationUtils.clone(permissionConfigurationRequest);
			request.setSectionPayload(currentRoleSections);
			requestList.add(request);
		}
	}

	private void buildFieldRequests(PermissionConfigurationRequest permissionConfigurationRequest,
			List<PermissionConfigurationRequest> requestList) {

		List<FieldNewVO> allRoleFields = permissionConfigurationRequest.getFieldPayload().stream()
				.filter(t -> Boolean.TRUE.equals(t.getPermissions().getFirst().getApplyToAllRoles())).toList();
		List<FieldNewVO> currentRoleFields = permissionConfigurationRequest.getFieldPayload().stream()
				.filter(t -> !Boolean.TRUE.equals(t.getPermissions().getFirst().getApplyToAllRoles())).toList();

		if (!allRoleFields.isEmpty()) {

			List<Long> roleIds = getRoleIds(permissionConfigurationRequest.getProjectId());

			roleIds.parallelStream().forEach(roleId -> {

				PermissionConfigurationRequest request = SerializationUtils.clone(permissionConfigurationRequest);
				request.setRoleId(roleId);
				request.setFieldPayload(allRoleFields);
				requestList.add(request);
			});
		}

		if (!currentRoleFields.isEmpty()) {

			PermissionConfigurationRequest request = SerializationUtils.clone(permissionConfigurationRequest);
			request.setFieldPayload(currentRoleFields);
			requestList.add(request);
		}
	}

	private void buildGridRequests(PermissionConfigurationRequest permissionConfigurationRequest,
			List<PermissionConfigurationRequest> requestList) {

		List<GridVO> allRoleGrids = permissionConfigurationRequest.getGridPayload().stream()
				.filter(t -> Boolean.TRUE.equals(t.getPermissions().getFirst().getApplyToAllRoles())).toList();
		List<GridVO> currentRoleGrids = permissionConfigurationRequest.getGridPayload().stream()
				.filter(t -> !Boolean.TRUE.equals(t.getPermissions().getFirst().getApplyToAllRoles())).toList();

		if (!allRoleGrids.isEmpty()) {

			List<Long> roleIds = getRoleIds(permissionConfigurationRequest.getProjectId());

			roleIds.parallelStream().forEach(roleId -> {

				PermissionConfigurationRequest request = SerializationUtils.clone(permissionConfigurationRequest);
				request.setRoleId(roleId);
				request.setGridPayload(allRoleGrids);
				requestList.add(request);
			});
		}

		if (!currentRoleGrids.isEmpty()) {

			PermissionConfigurationRequest request = SerializationUtils.clone(permissionConfigurationRequest);
			request.setGridPayload(currentRoleGrids);
			requestList.add(request);
		}
	}

	private void buildGridColumnRequests(PermissionConfigurationRequest permissionConfigurationRequest,
			List<PermissionConfigurationRequest> requestList) {

		List<GridColumnVO> allRoleGridColumns = permissionConfigurationRequest.getGridColumnPayload().stream()
				.filter(t -> Boolean.TRUE.equals(t.getPermissions().getFirst().getApplyToAllRoles())).toList();
		List<GridColumnVO> currentRoleGridColumns = permissionConfigurationRequest.getGridColumnPayload().stream()
				.filter(t -> !Boolean.TRUE.equals(t.getPermissions().getFirst().getApplyToAllRoles())).toList();

		if (!allRoleGridColumns.isEmpty()) {

			List<Long> roleIds = getRoleIds(permissionConfigurationRequest.getProjectId());

			roleIds.parallelStream().forEach(roleId -> {

				PermissionConfigurationRequest request = SerializationUtils.clone(permissionConfigurationRequest);
				request.setRoleId(roleId);
				request.setGridColumnPayload(allRoleGridColumns);
				requestList.add(request);
			});
		}

		if (!currentRoleGridColumns.isEmpty()) {

			PermissionConfigurationRequest request = SerializationUtils.clone(permissionConfigurationRequest);
			request.setGridColumnPayload(currentRoleGridColumns);
			requestList.add(request);
		}
	}

	private List<Long> getRoleIds(Long projectId) {

		return projectRoleRepositoryV2.getProjectRoleIds(projectId);
	}

	private String getKey(UiPermissionsEntityV2 permissionsEntityV2) {

		return permissionsEntityV2.getPermissionGroupId() + "-" + permissionsEntityV2.getObjectType() + "-"
				+ permissionsEntityV2.getObjectId();
	}

	private void updateUIPagePermission(List<PageNewVO> pages, Long permissionGroupId,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		List<UiPermissionsEntityV2> permissionsEntityV2s = Collections.synchronizedList(new ArrayList<>());

		if (pages != null) {

			pages.parallelStream().forEach(pageNewVO -> {

				log.info("page = {}", pageNewVO.getKey());

				pageNewVO.getPermissions().forEach(uiPermissionsVO -> {

					createOrUpdateUIPermissionEntity(uiPermissionsVO, permissionGroupId, permissionsEntityV2s,
							uiPermissionsEntityV2Map);

					if (Boolean.TRUE.equals(uiPermissionsVO.getApplyMask())) {

						List<SectionEntityV2> sections = sectionRepositoryV2.findSectionsByPageId(
								pageNewVO.getPageId());
						updateUISectionPermissionApplyMask(permissionGroupId, uiPermissionsVO, sections,
								permissionsEntityV2s, uiPermissionsEntityV2Map);
					}
				});
			});

			uiPermissionRepositoryV2.saveAll(permissionsEntityV2s);
		}
	}

	private void updateUISectionPermissionApplyMask(Long permissionGroupId, UiPermissionsVO uiPermissionsvo,
			List<SectionEntityV2> sections, List<UiPermissionsEntityV2> permissionsEntityV2s,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		sections.parallelStream().forEach(sectionEntityV2 -> {

			UiPermissionsEntityV2 uiPermissionsEntity = getUiPermissionEntityV2(permissionGroupId,
					sectionEntityV2.getSectionId(), TRANSACTION_TYPE_SECTION, uiPermissionsEntityV2Map);
			createOrUpdateApplyMaskUIPermissionEntity(uiPermissionsEntity, sectionEntityV2.getSectionId(),
					uiPermissionsvo, TRANSACTION_TYPE_SECTION, permissionsEntityV2s, permissionGroupId);
			updateSectionsChildPermissions(sectionEntityV2, uiPermissionsvo, permissionGroupId, permissionsEntityV2s,
					uiPermissionsEntityV2Map);
		});
	}

	private UiPermissionsEntityV2 getUiPermissionEntityV2(Long permissionGroupId, Long objectId, String objectType,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		String key = permissionGroupId + "-" + objectType + "-" + objectId;

		return uiPermissionsEntityV2Map.get(key);
	}

	private void createOrUpdateApplyMaskUIPermissionEntity(UiPermissionsEntityV2 uiPermissionsEntity, Long sectionId,
			UiPermissionsVO uiPermissionsvo, String transactionType, List<UiPermissionsEntityV2> permissionsEntityV2s,
			Long permissionGroupId) {

		if (uiPermissionsEntity == null) {

			uiPermissionsEntity = new UiPermissionsEntityV2();
		}

		uiPermissionsEntity.setObjectType(transactionType);
		uiPermissionsEntity.setObjectId(sectionId);
		uiPermissionsEntity.setPermissionGroupId(permissionGroupId);
		uiPermissionsEntity.setNoPermission(uiPermissionsvo.getNoPermission());
		uiPermissionsEntity.setRead(uiPermissionsvo.getRead());
		uiPermissionsEntity.setWrite(uiPermissionsvo.getWrite());
		uiPermissionsEntity.setApplyMask(uiPermissionsvo.getApplyMask());
		permissionsEntityV2s.add(uiPermissionsEntity);
	}

	private void updateSectionsChildPermissions(SectionEntityV2 sectionEntityV2, UiPermissionsVO uiPermissionsvo,
			Long permissionGroupId, List<UiPermissionsEntityV2> permissionsEntityV2s,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		List<FieldEntityV2> fields = fieldRepositoryV2.findBySectionId(sectionEntityV2.getSectionId());
		List<GridEntityV2> grids = gridRepositoryV2.findBySectionId(sectionEntityV2.getSectionId());

		if (!fields.isEmpty()) {

			updateSectionFieldsPermissions(fields, uiPermissionsvo, permissionGroupId, permissionsEntityV2s,
					uiPermissionsEntityV2Map);
		}

		if (!grids.isEmpty()) {

			updateSectionsGridPermissions(grids, uiPermissionsvo, permissionGroupId, permissionsEntityV2s,
					uiPermissionsEntityV2Map);
		}
	}

	private void updateSectionsGridPermissions(List<GridEntityV2> grids, UiPermissionsVO uiPermissionsvo,
			Long permissionGroupId, List<UiPermissionsEntityV2> permissionsEntityV2s,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		if (grids != null) {

			grids.parallelStream().forEach(gridEntityV2 -> {

				UiPermissionsEntityV2 uiPermissionsEntity = getUiPermissionEntityV2(permissionGroupId,
						gridEntityV2.getGridId(), TRANSACTION_TYPE_GRID, uiPermissionsEntityV2Map);
				createOrUpdateApplyMaskUIPermissionEntity(uiPermissionsEntity, gridEntityV2.getGridId(),
						uiPermissionsvo, TRANSACTION_TYPE_GRID, permissionsEntityV2s, permissionGroupId);

				List<GridColumnEntityV2> columnEntityV2s = gridColumnRepository.findByGridId(gridEntityV2.getGridId());

				List<UiPermissionsEntityV2> permissionsEntitiesColumn = Collections.synchronizedList(new ArrayList<>());
				updateGridColumnEntityPermissions(columnEntityV2s, uiPermissionsvo, permissionGroupId,
						permissionsEntitiesColumn, uiPermissionsEntityV2Map);
				permissionsEntityV2s.addAll(permissionsEntitiesColumn);
			});
		}
	}

	private void updateSectionFieldsPermissions(List<FieldEntityV2> fields, UiPermissionsVO uiPermissionsvo,
			Long permissionGroupId, List<UiPermissionsEntityV2> permissionsEntityV2s,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		if (fields != null) {

			fields.parallelStream().forEach(fieldEntityV2 -> {

				UiPermissionsEntityV2 uiPermissionsEntity = getUiPermissionEntityV2(permissionGroupId,
						fieldEntityV2.getFieldId(), TRANSACTION_TYPE_FIELD, uiPermissionsEntityV2Map);
				createOrUpdateApplyMaskUIPermissionEntity(uiPermissionsEntity, fieldEntityV2.getFieldId(),
						uiPermissionsvo, TRANSACTION_TYPE_FIELD, permissionsEntityV2s, permissionGroupId);
			});
		}
	}

	private void updateUISectionPermission(List<SectionNewVO> sections, Long permissionGroupId,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		List<UiPermissionsEntityV2> permissionsEntities = Collections.synchronizedList(new ArrayList<>());

		if (sections != null) {

			sections.parallelStream().forEach(sectionNewVO -> {

				log.info("section = {}", sectionNewVO.getKey());

				sectionNewVO.getPermissions().forEach(uiPermissionsVO -> {

					createOrUpdateUIPermissionEntity(uiPermissionsVO, permissionGroupId, permissionsEntities,
							uiPermissionsEntityV2Map);

					if (Boolean.TRUE.equals(uiPermissionsVO.getApplyMask())) {

						List<GridEntityV2> gridEntityV2s = gridRepositoryV2.findBySectionId(
								sectionNewVO.getSectionId());
						List<FieldEntityV2> fieldEntityV2s = fieldRepositoryV2.findBySectionId(
								sectionNewVO.getSectionId());
						updateSectionFieldsPermissions(fieldEntityV2s, uiPermissionsVO, permissionGroupId,
								permissionsEntities, uiPermissionsEntityV2Map);
						updateSectionsGridPermissions(gridEntityV2s, uiPermissionsVO, permissionGroupId,
								permissionsEntities, uiPermissionsEntityV2Map);
					}
				});
			});

			uiPermissionRepositoryV2.saveAll(permissionsEntities);
		}
	}

	private void updateFieldUiPermission(List<FieldNewVO> fieldNewVOS, Long permissionGroupId,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		log.info("inside updateFieldUIPermission method");
		List<UiPermissionsEntityV2> permissionsEntities = Collections.synchronizedList(new ArrayList<>());

		if (fieldNewVOS != null) {

			fieldNewVOS.parallelStream().forEach(fieldNewVO -> {

				log.info("field = {}", fieldNewVO.getKey());
				fieldNewVO.getPermissions().forEach(
						uiPermissionsVO -> createOrUpdateUIPermissionEntity(uiPermissionsVO, permissionGroupId,
								permissionsEntities, uiPermissionsEntityV2Map));
			});
		}

		uiPermissionRepositoryV2.saveAll(permissionsEntities);
	}

	private void updateGridUiPermission(List<GridVO> gridVOS, Long permissionGroupId,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		log.info("inside updateGridUIPermission method");

		List<UiPermissionsEntityV2> permissionsEntities = Collections.synchronizedList(new ArrayList<>());

		if (gridVOS != null) {

			gridVOS.parallelStream().forEach(gridVO -> {

				log.info("grid = {}", gridVO.getKey());

				gridVO.getPermissions().forEach(uiPermissionsVO -> {

					createOrUpdateUIPermissionEntity(uiPermissionsVO, permissionGroupId, permissionsEntities,
							uiPermissionsEntityV2Map);
					List<UiPermissionsEntityV2> gridColumnPermissionEntities = Collections.synchronizedList(
							new ArrayList<>());

					if (Boolean.TRUE.equals(uiPermissionsVO.getApplyMask())) {

						List<GridColumnEntityV2> columns = gridColumnRepository.findByGridId(gridVO.getGridId());
						updateGridColumnEntityPermissions(columns, uiPermissionsVO, permissionGroupId,
								gridColumnPermissionEntities, uiPermissionsEntityV2Map);
					}

					permissionsEntities.addAll(gridColumnPermissionEntities);
				});
			});
		}

		uiPermissionRepositoryV2.saveAll(permissionsEntities);
	}

	private void updateGridColumnPermissions(List<GridColumnVO> columns, Long permissionGroupId,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		if (columns != null) {

			List<UiPermissionsEntityV2> permissionsEntities = Collections.synchronizedList(new ArrayList<>());
			log.info("inside updateGridColumnPermissions method");

			columns.parallelStream().forEach(gridColumnVO -> gridColumnVO.getPermissions().forEach(
					uiPermissionsVO -> createOrUpdateUIPermissionEntity(uiPermissionsVO, permissionGroupId,
							permissionsEntities, uiPermissionsEntityV2Map)));

			uiPermissionRepositoryV2.saveAll(permissionsEntities);
		}
	}

	private void updateGridColumnEntityPermissions(List<GridColumnEntityV2> columns, UiPermissionsVO uiPermissionsvo,
			Long permissionGroupId, List<UiPermissionsEntityV2> permissionsEntityV2s,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		if (columns != null) {

			columns.parallelStream().forEach(columnEntity -> {

				UiPermissionsEntityV2 uiPermissionsEntity = getUiPermissionEntityV2(permissionGroupId,
						columnEntity.getGridColumnId(), TRANSACTION_TYPE_GRID_COLUMN, uiPermissionsEntityV2Map);
				createOrUpdateApplyMaskUIPermissionEntity(uiPermissionsEntity, columnEntity.getGridColumnId(),
						uiPermissionsvo, TRANSACTION_TYPE_GRID_COLUMN, permissionsEntityV2s, permissionGroupId);
			});
		}
	}

	private void createOrUpdateUIPermissionEntity(UiPermissionsVO uiPermissionsvo, Long permissionGroupId,
			List<UiPermissionsEntityV2> permissionsEntityV2s,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		UiPermissionsEntityV2 uiPermissionsEntity = getUiPermissionEntityV2(permissionGroupId, uiPermissionsvo,
				uiPermissionsEntityV2Map);

		if (uiPermissionsEntity == null) {

			uiPermissionsEntity = new UiPermissionsEntityV2();
			uiPermissionsEntity.setObjectType(uiPermissionsvo.getObjectType());
			uiPermissionsEntity.setObjectId(uiPermissionsvo.getObjectId());
			uiPermissionsEntity.setPermissionGroupId(permissionGroupId);
		}

		uiPermissionsEntity.setNoPermission(uiPermissionsvo.getNoPermission());
		uiPermissionsEntity.setRead(uiPermissionsvo.getRead());
		uiPermissionsEntity.setWrite(uiPermissionsvo.getWrite());
		uiPermissionsEntity.setApplyMask(uiPermissionsvo.getApplyMask());

		permissionsEntityV2s.add(uiPermissionsEntity);
	}

	private UiPermissionsEntityV2 getUiPermissionEntityV2(Long permissionGroupId, UiPermissionsVO uiPermissionsvo,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		String key = permissionGroupId + "-" + uiPermissionsvo.getObjectType() + "-" + uiPermissionsvo.getObjectId();

		return uiPermissionsEntityV2Map.get(key);
	}

}
