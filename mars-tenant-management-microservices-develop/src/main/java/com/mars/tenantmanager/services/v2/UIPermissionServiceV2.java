package com.mars.tenantmanager.services.v2;

import com.mars.tenantmanager.contract.ClonePermissionsRequest;
import com.mars.tenantmanager.contract.ProjectSaveResponse;
import com.mars.tenantmanager.contract.UiPermissionsVO;
import com.mars.tenantmanager.contract.v2.UIConfigV2Response;
import com.mars.tenantmanager.contract.v2.UIFieldV2VO;
import com.mars.tenantmanager.contract.v2.UIGridColumnV2VO;
import com.mars.tenantmanager.contract.v2.UIGridV2VO;
import com.mars.tenantmanager.contract.v2.UIPageVO;
import com.mars.tenantmanager.contract.v2.UIPermissionConfigurationRequestV2;
import com.mars.tenantmanager.contract.v2.UITemplatesVO;
import com.mars.tenantmanager.model.v2.PageEntityV2;
import com.mars.tenantmanager.model.v2.UIFieldEntityV2;
import com.mars.tenantmanager.model.v2.UIGridColumnEntityV2;
import com.mars.tenantmanager.model.v2.UIGridEntityV2;
import com.mars.tenantmanager.model.v2.UITemplatesEntityV2;
import com.mars.tenantmanager.model.v2.UiPermissionsEntityV2;
import com.mars.tenantmanager.repository.v2.PageRepositoryV2;
import com.mars.tenantmanager.repository.v2.ProjectRolePermissionRepositoryV2;
import com.mars.tenantmanager.repository.v2.ProjectRoleRepositoryV2;
import com.mars.tenantmanager.repository.v2.UIFieldsRepositoryV2;
import com.mars.tenantmanager.repository.v2.UIGridColumnRepositoryV2;
import com.mars.tenantmanager.repository.v2.UIGridsRepositoryV2;
import com.mars.tenantmanager.repository.v2.UITemplatesRepositoryV2;
import com.mars.tenantmanager.repository.v2.UiPermissionRepositoryV2;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.mars.tenantmanager.util.TemplatesV2ConfigUtility;
import com.maximus.mars.contract.ErrorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.SerializationUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.mars.tenantmanager.util.TenantManagerConstants.FAIL;
import static com.mars.tenantmanager.util.TenantManagerConstants.SUCCESS;
import static com.mars.tenantmanager.util.TenantManagerConstants.TRANSACTION_TYPE_FIELDV2;
import static com.mars.tenantmanager.util.TenantManagerConstants.TRANSACTION_TYPE_GRIDV2;
import static com.mars.tenantmanager.util.TenantManagerConstants.TRANSACTION_TYPE_GRID_COLUMNV2;
import static com.mars.tenantmanager.util.TenantManagerConstants.TRANSACTION_TYPE_PAGEV2;
import static com.mars.tenantmanager.util.TenantManagerConstants.TRANSACTION_TYPE_TEMPLATE;

@Slf4j
@Service
@RequiredArgsConstructor
public class UIPermissionServiceV2 {

	private final TMDozerMapper mapper;

	private final ProjectRoleRepositoryV2 projectRoleRepositoryV2;

	private final ProjectRolePermissionRepositoryV2 projectRolePermissionRepositoryV2;

	private final UiPermissionRepositoryV2 uiPermissionRepositoryV2;

	private final UITemplatesRepositoryV2 templatesRepository;

	private final UIFieldsRepositoryV2 fieldsRepository;

	private final UIGridsRepositoryV2 gridsRepository;

	private final UIGridColumnRepositoryV2 gridsColumnRepository;

	private final PageRepositoryV2 pageRepositoryV2;

	private final TemplatesV2ConfigUtility templatesV2ConfigUtility;

	public ProjectSaveResponse updatePermissionsV2(UIPermissionConfigurationRequestV2 uIPermissionConfigurationRequest,
			ProjectSaveResponse projectV2SaveResponse) {

		long start = System.currentTimeMillis();
		ErrorResponse errorResponse = new ErrorResponse();

		try {

			if (uIPermissionConfigurationRequest != null) {

				log.info("inside updatePermission method of V2 for roleId {} ",
						uIPermissionConfigurationRequest.getRoleId());
				List<UIPermissionConfigurationRequestV2> requestList = buildUIPermissionV2ConfigRequestsByRole(
						uIPermissionConfigurationRequest);

				requestList.parallelStream().forEach(request -> {

					Long permissionGroupId = projectRolePermissionRepositoryV2.getPermissionIdByProjectRoleId(
							request.getRoleId());

					if (Objects.nonNull(permissionGroupId)) {

						List<UiPermissionsEntityV2> permissionsEntityV2List = uiPermissionRepositoryV2.findByPermissionGroupId(
								permissionGroupId);
						Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map = permissionsEntityV2List.stream()
								.collect(Collectors.toMap(this::getKey, t -> t));

						switch (request.getTransactionType()) {
							case TRANSACTION_TYPE_PAGEV2:
								updateUIPageV2Permission(request.getPageV2Payload(), permissionGroupId,
										uiPermissionsEntityV2Map);
								break;
							case TRANSACTION_TYPE_TEMPLATE:
								updateUITemplateV2Permission(request.getTemplateV2Payload(), permissionGroupId,
										uiPermissionsEntityV2Map);
								break;
							case TRANSACTION_TYPE_FIELDV2:
								updateUIFieldV2Permission(request.getFieldV2Payload(), permissionGroupId,
										uiPermissionsEntityV2Map);
								break;
							case TRANSACTION_TYPE_GRIDV2:
								updateUIGridV2Permission(request.getGridV2Payload(), permissionGroupId,
										uiPermissionsEntityV2Map);
								break;
							case TRANSACTION_TYPE_GRID_COLUMNV2:
								updateUIGridColumnV2Permissions(request.getGridColumnV2Payload(), permissionGroupId,
										uiPermissionsEntityV2Map);
								break;
							default:
								errorResponse.setErrorMessage("Transaction type is invalid");
								projectV2SaveResponse.setStatus(FAIL);
								projectV2SaveResponse.setErrorResponse(errorResponse);
								break;
						}

					} else {

						log.error("Cannot find permissions group id for role id {}", request.getRoleId());
						errorResponse.setErrorMessage("Cannot find permissions group id for role id");
						projectV2SaveResponse.setStatus(FAIL);
						projectV2SaveResponse.setErrorResponse(errorResponse);
					}
				});
			}

			if (FAIL.equals(projectV2SaveResponse.getStatus())) {

				return projectV2SaveResponse;
			}

			projectV2SaveResponse.setStatus(SUCCESS);

		} catch (Exception e) {

			log.error("Exception occurred during updatePermissions of V2 {}", e.getMessage(), e);
			errorResponse.setErrorMessage("Exception occurred during updatePermissions of V2");
			projectV2SaveResponse.setStatus(FAIL);
			projectV2SaveResponse.setErrorResponse(errorResponse);
		}

		log.info("Time taken for updatePermissions of V2 {} ", System.currentTimeMillis() - start);

		return projectV2SaveResponse;
	}

	private List<UIPermissionConfigurationRequestV2> buildUIPermissionV2ConfigRequestsByRole(
			UIPermissionConfigurationRequestV2 uIPermissionConfigurationV2Request) {

		List<UIPermissionConfigurationRequestV2> requestList = Collections.synchronizedList(new ArrayList<>());

		switch (uIPermissionConfigurationV2Request.getTransactionType()) {
			case TRANSACTION_TYPE_PAGEV2:
				buildUIPageV2Requests(uIPermissionConfigurationV2Request, requestList);
				break;
			case TRANSACTION_TYPE_TEMPLATE:
				buildUITemplateV2Requests(uIPermissionConfigurationV2Request, requestList);
				break;
			case TRANSACTION_TYPE_FIELDV2:
				buildUIFieldV2Requests(uIPermissionConfigurationV2Request, requestList);
				break;
			case TRANSACTION_TYPE_GRIDV2:
				buildUIGridV2Requests(uIPermissionConfigurationV2Request, requestList);
				break;
			case TRANSACTION_TYPE_GRID_COLUMNV2:
				buildUIGridColumnV2Requests(uIPermissionConfigurationV2Request, requestList);
				break;
			default:
				requestList.add(uIPermissionConfigurationV2Request);
				break;
		}

		return requestList;
	}

	private void buildUIPageV2Requests(UIPermissionConfigurationRequestV2 uIPermissionConfigurationRequestV2,
			List<UIPermissionConfigurationRequestV2> requestList) {

		List<UIPageVO> allRolePages = uIPermissionConfigurationRequestV2.getPageV2Payload().stream()
				.filter(t -> Boolean.TRUE.equals(t.getPermissions().getFirst().getApplyToAllRoles())).toList();
		List<UIPageVO> currentRolePages = uIPermissionConfigurationRequestV2.getPageV2Payload().stream()
				.filter(t -> !Boolean.TRUE.equals(t.getPermissions().getFirst().getApplyToAllRoles())).toList();

		if (!allRolePages.isEmpty()) {

			List<Long> roleIds = getRoleIds(uIPermissionConfigurationRequestV2.getProjectId());

			roleIds.parallelStream().forEach(roleId -> {

				UIPermissionConfigurationRequestV2 request = SerializationUtils.clone(
						uIPermissionConfigurationRequestV2);
				request.setRoleId(roleId);
				request.setPageV2Payload(allRolePages);
				requestList.add(request);
			});
		}

		if (!currentRolePages.isEmpty()) {

			UIPermissionConfigurationRequestV2 request = SerializationUtils.clone(uIPermissionConfigurationRequestV2);
			request.setPageV2Payload(currentRolePages);
			requestList.add(request);
		}
	}

	private void buildUITemplateV2Requests(UIPermissionConfigurationRequestV2 uIPermissionConfigurationRequestV2,
			List<UIPermissionConfigurationRequestV2> requestList) {

		List<UITemplatesVO> allRoleTemplates = uIPermissionConfigurationRequestV2.getTemplateV2Payload().stream()
				.filter(t -> Boolean.TRUE.equals(t.getPermissions().getFirst().getApplyToAllRoles())).toList();
		List<UITemplatesVO> currentRoleTemplates = uIPermissionConfigurationRequestV2.getTemplateV2Payload().stream()
				.filter(t -> !Boolean.TRUE.equals(t.getPermissions().getFirst().getApplyToAllRoles())).toList();

		if (!allRoleTemplates.isEmpty()) {

			List<Long> roleIds = getRoleIds(uIPermissionConfigurationRequestV2.getProjectId());

			roleIds.parallelStream().forEach(roleId -> {

				UIPermissionConfigurationRequestV2 request = SerializationUtils.clone(
						uIPermissionConfigurationRequestV2);
				request.setRoleId(roleId);
				request.setTemplateV2Payload(allRoleTemplates);
				requestList.add(request);
			});
		}

		if (!currentRoleTemplates.isEmpty()) {

			UIPermissionConfigurationRequestV2 request = SerializationUtils.clone(uIPermissionConfigurationRequestV2);
			request.setTemplateV2Payload(currentRoleTemplates);
			requestList.add(request);
		}
	}

	private void buildUIFieldV2Requests(UIPermissionConfigurationRequestV2 uIPermissionConfigurationRequestV2,
			List<UIPermissionConfigurationRequestV2> requestList) {

		List<UIFieldV2VO> allRoleFields = uIPermissionConfigurationRequestV2.getFieldV2Payload().stream()
				.filter(t -> Boolean.TRUE.equals(t.getPermissions().getFirst().getApplyToAllRoles())).toList();
		List<UIFieldV2VO> currentRoleFields = uIPermissionConfigurationRequestV2.getFieldV2Payload().stream()
				.filter(t -> !Boolean.TRUE.equals(t.getPermissions().getFirst().getApplyToAllRoles())).toList();

		if (!allRoleFields.isEmpty()) {

			List<Long> roleIds = getRoleIds(uIPermissionConfigurationRequestV2.getProjectId());

			roleIds.parallelStream().forEach(roleId -> {

				UIPermissionConfigurationRequestV2 request = SerializationUtils.clone(
						uIPermissionConfigurationRequestV2);
				request.setRoleId(roleId);
				request.setFieldV2Payload(allRoleFields);
				requestList.add(request);
			});
		}

		if (!currentRoleFields.isEmpty()) {

			UIPermissionConfigurationRequestV2 request = SerializationUtils.clone(uIPermissionConfigurationRequestV2);
			request.setFieldV2Payload(currentRoleFields);
			requestList.add(request);
		}
	}

	private void buildUIGridV2Requests(UIPermissionConfigurationRequestV2 uIPermissionConfigurationRequestV2,
			List<UIPermissionConfigurationRequestV2> requestList) {

		Boolean applyToAllRoles = uIPermissionConfigurationRequestV2.getGridV2Payload().getPermissions().getFirst()
				.getApplyToAllRoles();

		if (Boolean.TRUE.equals(applyToAllRoles)) {

			List<Long> roleIds = getRoleIds(uIPermissionConfigurationRequestV2.getProjectId());

			roleIds.parallelStream().forEach(roleId -> {

				UIPermissionConfigurationRequestV2 request = SerializationUtils.clone(
						uIPermissionConfigurationRequestV2);
				request.setRoleId(roleId);
				request.setGridV2Payload(uIPermissionConfigurationRequestV2.getGridV2Payload());
				requestList.add(request);
			});

		} else {

			UIPermissionConfigurationRequestV2 request = SerializationUtils.clone(uIPermissionConfigurationRequestV2);
			request.setGridV2Payload(uIPermissionConfigurationRequestV2.getGridV2Payload());
			requestList.add(request);
		}
	}

	private void buildUIGridColumnV2Requests(UIPermissionConfigurationRequestV2 uIPermissionConfigurationRequestV2,
			List<UIPermissionConfigurationRequestV2> requestList) {

		List<UIGridColumnV2VO> allRoleGridColumns = uIPermissionConfigurationRequestV2.getGridColumnV2Payload().stream()
				.filter(t -> Boolean.TRUE.equals(t.getPermissions().getFirst().getApplyToAllRoles())).toList();
		List<UIGridColumnV2VO> currentRoleGridColumns = uIPermissionConfigurationRequestV2.getGridColumnV2Payload()
				.stream().filter(t -> !Boolean.TRUE.equals(t.getPermissions().getFirst().getApplyToAllRoles()))
				.toList();

		if (!allRoleGridColumns.isEmpty()) {

			List<Long> roleIds = getRoleIds(uIPermissionConfigurationRequestV2.getProjectId());

			roleIds.parallelStream().forEach(roleId -> {

				UIPermissionConfigurationRequestV2 request = SerializationUtils.clone(
						uIPermissionConfigurationRequestV2);
				request.setRoleId(roleId);
				request.setGridColumnV2Payload(allRoleGridColumns);
				requestList.add(request);
			});
		}

		if (!currentRoleGridColumns.isEmpty()) {

			UIPermissionConfigurationRequestV2 request = SerializationUtils.clone(uIPermissionConfigurationRequestV2);
			request.setGridColumnV2Payload(currentRoleGridColumns);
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

	private void updateUIPageV2Permission(List<UIPageVO> pages, Long permissionGroupId,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		List<UiPermissionsEntityV2> permissionsEntityV2s = Collections.synchronizedList(new ArrayList<>());

		if (pages != null) {

			pages.parallelStream().forEach(uIPageVO -> {

				log.info("page = {}", uIPageVO.getKey());

				uIPageVO.getPermissions().forEach(uiPermissionsVO -> {

					createOrUpdateUIPermissionEntityV2(uiPermissionsVO, permissionGroupId, permissionsEntityV2s,
							uiPermissionsEntityV2Map);

					if (Boolean.TRUE.equals(uiPermissionsVO.getApplyMask())) {

						List<UITemplatesEntityV2> templates = templatesRepository.findByPageId(uIPageVO.getPageId());
						updateUITemplatesPermissionApplyMask(permissionGroupId, uiPermissionsVO, templates,
								permissionsEntityV2s, uiPermissionsEntityV2Map);
					}
				});
			});

			uiPermissionRepositoryV2.saveAll(permissionsEntityV2s);
		}
	}

	private void updateUITemplatesPermissionApplyMask(Long permissionGroupId, UiPermissionsVO uiPermissionsvo,
			List<UITemplatesEntityV2> templates, List<UiPermissionsEntityV2> permissionsEntityV2s,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		templates.parallelStream().forEach(templateEntityV2 -> {

			UiPermissionsEntityV2 uiPermissionsEntity = getUiPermissionEntityV2(permissionGroupId,
					templateEntityV2.getTemplateId(), TRANSACTION_TYPE_TEMPLATE, uiPermissionsEntityV2Map);
			createOrUpdateApplyMaskUIPermissionEntity(uiPermissionsEntity, templateEntityV2.getTemplateId(),
					uiPermissionsvo, TRANSACTION_TYPE_TEMPLATE, permissionsEntityV2s, permissionGroupId);
			updateTemplatesChildPermissions(templateEntityV2, uiPermissionsvo, permissionGroupId, permissionsEntityV2s,
					uiPermissionsEntityV2Map);
		});
	}

	private UiPermissionsEntityV2 getUiPermissionEntityV2(Long permissionGroupId, Long objectId, String objectType,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		String key = permissionGroupId + "-" + objectType + "-" + objectId;

		return uiPermissionsEntityV2Map.get(key);
	}

	private void createOrUpdateApplyMaskUIPermissionEntity(UiPermissionsEntityV2 uiPermissionsEntity, Long templateId,
			UiPermissionsVO uiPermissionsvo, String transactionType, List<UiPermissionsEntityV2> permissionsEntityV2s,
			Long permissionGroupId) {

		if (uiPermissionsEntity == null) {

			uiPermissionsEntity = new UiPermissionsEntityV2();
		}

		uiPermissionsEntity.setObjectType(transactionType);
		uiPermissionsEntity.setObjectId(templateId);
		uiPermissionsEntity.setPermissionGroupId(permissionGroupId);

		updateUiPermissionsEntityV2(uiPermissionsEntity, uiPermissionsvo.getNoPermission(), uiPermissionsvo.getRead(),
				uiPermissionsvo.getWrite(), uiPermissionsvo.getApplyMask());

		permissionsEntityV2s.add(uiPermissionsEntity);
	}

	private void updateTemplatesChildPermissions(UITemplatesEntityV2 templateEntityV2, UiPermissionsVO uiPermissionsvo,
			Long permissionGroupId, List<UiPermissionsEntityV2> permissionsEntityV2s,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		List<UIFieldEntityV2> fields = fieldsRepository.findByTemplateId(templateEntityV2.getTemplateId());
		UIGridEntityV2 grids = gridsRepository.findByTemplateId(templateEntityV2.getTemplateId()).orElse(null);

		if (CollectionUtils.isNotEmpty(fields)) {

			updateTemplateFieldsPermissions(fields, uiPermissionsvo, permissionGroupId, permissionsEntityV2s,
					uiPermissionsEntityV2Map);
		}

		if (grids != null) {

			updateTemplateGridPermissions(grids, uiPermissionsvo, permissionGroupId, permissionsEntityV2s,
					uiPermissionsEntityV2Map);
		}
	}

	private void updateTemplateFieldsPermissions(List<UIFieldEntityV2> fields, UiPermissionsVO uiPermissionsvo,
			Long permissionGroupId, List<UiPermissionsEntityV2> permissionsEntityV2s,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		if (fields != null) {

			fields.parallelStream().forEach(fieldEntityV2 -> {

				UiPermissionsEntityV2 uiPermissionsEntity = getUiPermissionEntityV2(permissionGroupId,
						fieldEntityV2.getFieldId(), TRANSACTION_TYPE_FIELDV2, uiPermissionsEntityV2Map);
				createOrUpdateApplyMaskUIPermissionEntity(uiPermissionsEntity, fieldEntityV2.getFieldId(),
						uiPermissionsvo, TRANSACTION_TYPE_FIELDV2, permissionsEntityV2s, permissionGroupId);
			});
		}
	}

	private void updateTemplateGridPermissions(UIGridEntityV2 gridEntityV2, UiPermissionsVO uiPermissionsvo,
			Long permissionGroupId, List<UiPermissionsEntityV2> permissionsEntityV2s,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		if (gridEntityV2 != null) {

			UiPermissionsEntityV2 uiPermissionsEntity = getUiPermissionEntityV2(permissionGroupId,
					gridEntityV2.getGridId(), TRANSACTION_TYPE_GRIDV2, uiPermissionsEntityV2Map);
			createOrUpdateApplyMaskUIPermissionEntity(uiPermissionsEntity, gridEntityV2.getGridId(), uiPermissionsvo,
					TRANSACTION_TYPE_GRIDV2, permissionsEntityV2s, permissionGroupId);

			List<UIGridColumnEntityV2> columnEntityV2s = gridsColumnRepository.findByGridId(gridEntityV2.getGridId());

			List<UiPermissionsEntityV2> permissionsEntitiesColumn = Collections.synchronizedList(new ArrayList<>());
			updateGridColumnEntityPermissions(columnEntityV2s, uiPermissionsvo, permissionGroupId,
					permissionsEntitiesColumn, uiPermissionsEntityV2Map);
			permissionsEntityV2s.addAll(permissionsEntitiesColumn);
		}
	}

	private void updateGridColumnEntityPermissions(List<UIGridColumnEntityV2> columns, UiPermissionsVO uiPermissionsvo,
			Long permissionGroupId, List<UiPermissionsEntityV2> permissionsEntityV2s,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		if (columns != null) {

			columns.parallelStream().forEach(columnEntity -> {

				UiPermissionsEntityV2 uiPermissionsEntity = getUiPermissionEntityV2(permissionGroupId,
						columnEntity.getGridColumnId(), TRANSACTION_TYPE_GRID_COLUMNV2, uiPermissionsEntityV2Map);
				createOrUpdateApplyMaskUIPermissionEntity(uiPermissionsEntity, columnEntity.getGridColumnId(),
						uiPermissionsvo, TRANSACTION_TYPE_GRID_COLUMNV2, permissionsEntityV2s, permissionGroupId);
			});
		}
	}

	private void updateUITemplateV2Permission(List<UITemplatesVO> templates, Long permissionGroupId,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		List<UiPermissionsEntityV2> permissionsEntities = Collections.synchronizedList(new ArrayList<>());

		if (templates != null) {

			templates.parallelStream().forEach(uITemplateVO -> {

				log.info("template = {}", uITemplateVO.getKey());

				uITemplateVO.getPermissions().forEach(uiPermissionsVO -> {

					createOrUpdateUIPermissionEntityV2(uiPermissionsVO, permissionGroupId, permissionsEntities,
							uiPermissionsEntityV2Map);

					if (Boolean.TRUE.equals(uiPermissionsVO.getApplyMask())) {

						UIGridEntityV2 gridEntityV2s = gridsRepository.findByTemplateId(uITemplateVO.getTemplateId()).orElse(null);
						List<UIFieldEntityV2> fieldEntityV2s = fieldsRepository.findByTemplateId(
								uITemplateVO.getTemplateId());
						updateTemplateFieldsPermissions(fieldEntityV2s, uiPermissionsVO, permissionGroupId,
								permissionsEntities, uiPermissionsEntityV2Map);
						updateTemplateGridPermissions(gridEntityV2s, uiPermissionsVO, permissionGroupId,
								permissionsEntities, uiPermissionsEntityV2Map);
					}
				});
			});

			uiPermissionRepositoryV2.saveAll(permissionsEntities);
		}
	}

	private void updateUIFieldV2Permission(List<UIFieldV2VO> uiFieldV2VOs, Long permissionGroupId,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		log.info("inside updateUIFieldV2Permission method");

		List<UiPermissionsEntityV2> permissionsEntities = Collections.synchronizedList(new ArrayList<>());

		if (uiFieldV2VOs != null) {

			uiFieldV2VOs.parallelStream().forEach(uiFieldV2VO -> {

				log.info("field = {}", uiFieldV2VO.getKey());
				uiFieldV2VO.getPermissions().forEach(
						uiPermissionsVO -> createOrUpdateUIPermissionEntityV2(uiPermissionsVO, permissionGroupId,
								permissionsEntities, uiPermissionsEntityV2Map));
			});
		}

		uiPermissionRepositoryV2.saveAll(permissionsEntities);
	}

	private void updateUIGridV2Permission(UIGridV2VO gridVO, Long permissionGroupId,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		log.info("inside updateUIGridV2Permission method");

		List<UiPermissionsEntityV2> permissionsEntities = Collections.synchronizedList(new ArrayList<>());

		if (gridVO != null) {

			log.info("grid = {}", gridVO.getKey());

			gridVO.getPermissions().forEach(uiPermissionsVO -> {

				createOrUpdateUIPermissionEntityV2(uiPermissionsVO, permissionGroupId, permissionsEntities,
						uiPermissionsEntityV2Map);
				List<UiPermissionsEntityV2> gridColumnPermissionEntities = Collections.synchronizedList(
						new ArrayList<>());

				if (Boolean.TRUE.equals(uiPermissionsVO.getApplyMask())) {

					List<UIGridColumnEntityV2> columns = gridsColumnRepository.findByGridId(gridVO.getGridId());
					updateGridColumnEntityPermissions(columns, uiPermissionsVO, permissionGroupId,
							gridColumnPermissionEntities, uiPermissionsEntityV2Map);
				}

				permissionsEntities.addAll(gridColumnPermissionEntities);
			});
		}

		uiPermissionRepositoryV2.saveAll(permissionsEntities);
	}

	private void updateUIGridColumnV2Permissions(List<UIGridColumnV2VO> columns, Long permissionGroupId,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		if (columns != null) {

			List<UiPermissionsEntityV2> permissionsEntities = Collections.synchronizedList(new ArrayList<>());
			log.info("inside updateUIGridColumnV2Permissions method");

			columns.parallelStream().forEach(gridColumnVO -> gridColumnVO.getPermissions().forEach(
					uiPermissionsVO -> createOrUpdateUIPermissionEntityV2(uiPermissionsVO, permissionGroupId,
							permissionsEntities, uiPermissionsEntityV2Map)));

			uiPermissionRepositoryV2.saveAll(permissionsEntities);
		}
	}

	private void createOrUpdateUIPermissionEntityV2(UiPermissionsVO uiPermissionsV2vo, Long permissionGroupId,
			List<UiPermissionsEntityV2> permissionsEntityV2s,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		UiPermissionsEntityV2 uiPermissionsEntityV2 = getUiPermissionEntityV2(permissionGroupId, uiPermissionsV2vo,
				uiPermissionsEntityV2Map);

		if (uiPermissionsEntityV2 == null) {

			uiPermissionsEntityV2 = new UiPermissionsEntityV2();
			uiPermissionsEntityV2.setObjectType(uiPermissionsV2vo.getObjectType());
			uiPermissionsEntityV2.setObjectId(uiPermissionsV2vo.getObjectId());
			uiPermissionsEntityV2.setPermissionGroupId(permissionGroupId);
		}

		updateUiPermissionsEntityV2(uiPermissionsEntityV2, uiPermissionsV2vo.getNoPermission(),
				uiPermissionsV2vo.getRead(), uiPermissionsV2vo.getWrite(), uiPermissionsV2vo.getApplyMask());

		permissionsEntityV2s.add(uiPermissionsEntityV2);
	}

	private UiPermissionsEntityV2 getUiPermissionEntityV2(Long permissionGroupId, UiPermissionsVO uiPermissionsvo,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		String key = permissionGroupId + "-" + uiPermissionsvo.getObjectType() + "-" + uiPermissionsvo.getObjectId();

		return uiPermissionsEntityV2Map.get(key);
	}

	List<UiPermissionsVO> getUIPermissions(List<UiPermissionsEntityV2> permissionsEntityV2List) {

		List<UiPermissionsVO> uiPermissionsVOList = Collections.synchronizedList(new ArrayList<>());

		permissionsEntityV2List.parallelStream().forEach(uiPermissionsEntityV2 -> {

			UiPermissionsVO uiPermissionsVO = new UiPermissionsVO();
			mapper.map(uiPermissionsEntityV2, uiPermissionsVO, true);
			uiPermissionsVOList.add(uiPermissionsVO);
		});

		return uiPermissionsVOList;
	}

	public UIConfigV2Response clonePermissions(ClonePermissionsRequest clonePermissionRequest) {

		UIConfigV2Response response = new UIConfigV2Response();
		log.info("Setting up permissions for {}. Clone from {}.", clonePermissionRequest.getSourceRoleName(),
				clonePermissionRequest.getTargetRoleName());
		List<UiPermissionsEntityV2> sourcePermissionsList = uiPermissionRepositoryV2.listPermissionsByProjectRoleId(
				clonePermissionRequest.getSourceRoleId());
		List<UiPermissionsEntityV2> targetPermissionsList = Collections.synchronizedList(new ArrayList<>());

		if (CollectionUtils.isNotEmpty(sourcePermissionsList)) {

			Long permissionGrpId = projectRolePermissionRepositoryV2.getPermissionIdByProjectRoleId(
					clonePermissionRequest.getTargetRoleId());

			if (Objects.nonNull(permissionGrpId)) {

				List<UiPermissionsEntityV2> permissionsEntityList = uiPermissionRepositoryV2.findByPermissionGroupId(
						permissionGrpId);
				Map<String, UiPermissionsEntityV2> uiPermissionsEntityMap = permissionsEntityList.stream()
						.collect(Collectors.toMap(this::getKey, t -> t));
				sourcePermissionsList.parallelStream().forEach(
						sourcePermission -> createOrUpdateUIPermissionEntity(sourcePermission, permissionGrpId,
								targetPermissionsList, uiPermissionsEntityMap));
				log.info("Size of sourcePermissions is {} and targetPermissions is {}", sourcePermissionsList.size(),
						targetPermissionsList.size());
				uiPermissionRepositoryV2.saveAll(targetPermissionsList);
				response = fetchConfiguration(clonePermissionRequest.getProjectId(), permissionGrpId);
				response.setStatus(SUCCESS);
			}

		} else {

			response.setStatus(FAIL);
			response.setErrorResponse(new ErrorResponse());
			response.getErrorResponse().setErrorMessage(
					"Project Role " + clonePermissionRequest.getSourceRoleName() + " has no permissions configured!");
		}

		return response;
	}

	private void createOrUpdateUIPermissionEntity(UiPermissionsEntityV2 sourcePermission, Long permissionGroupId,
			List<UiPermissionsEntityV2> permissionsEntityV2List,
			Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		UiPermissionsEntityV2 uiPermissionsEntityV2 = getUIPermissionV2(permissionGroupId, sourcePermission,
				uiPermissionsEntityV2Map);

		if (uiPermissionsEntityV2 == null) {

			uiPermissionsEntityV2 = new UiPermissionsEntityV2();
			uiPermissionsEntityV2.setObjectType(sourcePermission.getObjectType()); // template, fieldV2, gridV2
			uiPermissionsEntityV2.setObjectId(sourcePermission.getObjectId());
			uiPermissionsEntityV2.setPermissionGroupId(permissionGroupId);
		}

		updateUiPermissionsEntityV2(uiPermissionsEntityV2, sourcePermission.getNoPermission(),
				sourcePermission.getRead(), sourcePermission.getWrite(), sourcePermission.getApplyMask());

		permissionsEntityV2List.add(uiPermissionsEntityV2);
	}

	protected void updateUiPermissionsEntityV2(UiPermissionsEntityV2 uiPermissionsEntityV2, Boolean noPermission,
			Boolean read, Boolean write, Boolean applyMask) {

		uiPermissionsEntityV2.setNoPermission(noPermission);
		uiPermissionsEntityV2.setRead(read);
		uiPermissionsEntityV2.setWrite(write);
		uiPermissionsEntityV2.setApplyMask(applyMask);
	}

	private UiPermissionsEntityV2 getUIPermissionV2(Long permissionGroupId,
			UiPermissionsEntityV2 sourcePermissionEntity, Map<String, UiPermissionsEntityV2> uiPermissionsEntityV2Map) {

		String key = permissionGroupId + "-" + sourcePermissionEntity.getObjectType() + "-"
				+ sourcePermissionEntity.getObjectId();

		return uiPermissionsEntityV2Map.get(key);
	}

	public UIConfigV2Response fetchConfiguration(Long projectId, Long permissionGroupId) {

		UIConfigV2Response configResponse = new UIConfigV2Response();

		try {

			List<PageEntityV2> pages = pageRepositoryV2.findByProjectId(projectId);
			log.info("total pages {}", pages.size());
			List<UIPageVO> pageVolist = new ArrayList<>();

			pages.forEach(pageEntityV2 -> {

				UIPageVO uIPageVO = new UIPageVO();
				mapper.map(pageEntityV2, uIPageVO, true);
				uIPageVO.setTemplates(templatesV2ConfigUtility.getTemplatesForPage(pageEntityV2.getPageId()));
				List<UiPermissionsEntityV2> uiPermissionsEntityV2s = uiPermissionRepositoryV2.listPermissionsByObjectTypeAndId(
						permissionGroupId, pageEntityV2.getPageId(), "pagev2");
				uIPageVO.setPermissions(getUIPermissions(uiPermissionsEntityV2s));
				log.info("pages {}", uIPageVO);
				pageVolist.add(uIPageVO);
			});

			pageVolist.sort(Comparator.comparing(UIPageVO::getKey));
			log.info("pageVolist {}", pageVolist.size());
			configResponse.setPages(pageVolist);
			configResponse.setStatus(SUCCESS);

		} catch (Exception ex) {

			log.error("fetchConfiguration {}", ex.getMessage());
			configResponse.setStatus(FAIL);
		}

		return configResponse;
	}

}
