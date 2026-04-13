package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.FieldNewVO;
import com.mars.tenantmanager.contract.GridVO;
import com.mars.tenantmanager.contract.PageNewVO;
import com.mars.tenantmanager.contract.PermissionConfigurationRequest;
import com.mars.tenantmanager.contract.PermissionDescriptionResponse;
import com.mars.tenantmanager.contract.PermissionGroupVO;
import com.mars.tenantmanager.contract.PermissionResponse;
import com.mars.tenantmanager.contract.PermissionRoleResponse;
import com.mars.tenantmanager.contract.ProjectSaveResponse;
import com.mars.tenantmanager.contract.SectionNewVO;
import com.mars.tenantmanager.contract.UiPermissionsVO;
import com.mars.tenantmanager.model.FieldEntity;
import com.mars.tenantmanager.model.GridEntity;
import com.mars.tenantmanager.model.PermissionGroupEntity;
import com.mars.tenantmanager.model.ProjectRoleEntity;
import com.mars.tenantmanager.model.ProjectRolePermissionEntity;
import com.mars.tenantmanager.model.SectionEntity;
import com.mars.tenantmanager.model.UiPermissionsEntity;
import com.mars.tenantmanager.repository.PermissionRepository;
import com.mars.tenantmanager.repository.ProjectRolePermissionRepository;
import com.mars.tenantmanager.repository.ProjectRoleRepository;
import com.mars.tenantmanager.repository.SectionRepository;
import com.mars.tenantmanager.repository.UiPermissionRepository;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.mars.tenantmanager.util.UpdateUtility;
import com.maximus.mars.contract.ErrorResponse;
import com.maximus.mars.crm.multitenant.service.DateTimeProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.mars.tenantmanager.util.ConversionUtility.dateToZonedDateTime;

@Transactional(propagation = Propagation.REQUIRED, noRollbackFor = Exception.class)
@Service
@Slf4j
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionServices {

	private final ProjectRoleRepository projectRoleRepository;

	private final UiPermissionRepository uiPermissionRepository;

	private final PermissionRepository permissionRepository;

	private final SectionRepository sectionRepository;

	private final ProjectRolePermissionRepository projectRolePermissionRepository;

	private final TMDozerMapper mapper;

	@Override
	public PermissionResponse getPermissions(Long projectId, Pageable pageable) {

		PermissionResponse permissionResponse = new PermissionResponse();
		List<Long> permIdList = new ArrayList<>();
		Page<PermissionGroupEntity> permissionEntity = null;

		List<ProjectRoleEntity> projectRoleEntityList = projectRoleRepository.findByProjectId(projectId,
				DateTimeProvider.get().timeNow().toLocalDate());

		for (ProjectRoleEntity projectRoleEntity : projectRoleEntityList) {
			List<ProjectRolePermissionEntity> projectRolePermissionEntityList = projectRolePermissionRepository.findByProjectRoleId(
					projectRoleEntity.getProjectRoleId());
			if (!projectRolePermissionEntityList.isEmpty()) {
				for (ProjectRolePermissionEntity projectRolePermissionEntity : projectRolePermissionEntityList) {
					Long permId = projectRolePermissionEntity.getPermissionGroupId();
					permIdList.add(permId);
				}
				permissionEntity = permissionRepository.findByPermissionId(permIdList, pageable);
			}
		}

		if (permissionEntity != null) {
			permissionResponse.setPermissionRoleResponse(addRoleName(permissionEntity));
			permissionResponse.setPageNumber(permissionEntity.getNumber());
			permissionResponse.setPageSize(permissionEntity.getNumberOfElements());
			permissionResponse.setTotalElements(permissionEntity.getTotalElements());
			permissionResponse.setTotalPages(permissionEntity.getTotalPages());
		}
		permissionResponse.setStatus(TenantManagerConstants.SUCCESS);
		return permissionResponse;
	}

	private Page<PermissionGroupVO> addRoleName(Page<PermissionGroupEntity> permissionGroup) {

		List<PermissionGroupVO> permVO = new ArrayList<>();

		if (permissionGroup != null) {
			for (PermissionGroupEntity p : permissionGroup) {

				String roleName = null;

				List<ProjectRolePermissionEntity> projectRolePermissionEntityList = p.getProjectRolePermissions();
				if (!projectRolePermissionEntityList.isEmpty()) {
					for (ProjectRolePermissionEntity projectRolePermissionEntity : projectRolePermissionEntityList) {
						Long projectRoleId = projectRolePermissionEntity.getProjectRoleId();
						roleName = projectRoleRepository.getRoleName(projectRoleId);

					}
				}

				PermissionGroupVO permResponse = new PermissionGroupVO();

				mapper.map(p, permResponse, true);
				permResponse.setRoleName(roleName);
				permVO.add(permResponse);
			}
		}
		return new PageImpl<>(permVO);

	}

	@Override
	public PermissionRoleResponse viewPermissions(PermissionRoleResponse permissionRole, Long permissionGroupId) {

		PermissionRoleResponse permissionRoleResponse = new PermissionRoleResponse();
		String permissionName = permissionRole.getPermissionGroupName();
		String permissionDesc = permissionRepository.getPermissionDesc(permissionName, permissionGroupId);
		Long projectRoleId = projectRolePermissionRepository.getProjectRoleId(permissionGroupId);
		String roleName = projectRoleRepository.getRoleName(projectRoleId);
		permissionRoleResponse.setPermissionGroupDescription(permissionDesc);
		permissionRoleResponse.setPermissionGroupName(permissionName);
		permissionRoleResponse.setRoleName(roleName);
		permissionRoleResponse.setStatus(TenantManagerConstants.SUCCESS);
		return permissionRoleResponse;
	}

	@Override
	public PermissionRoleResponse savePermissions(PermissionGroupVO permissionGroupVO) {

		PermissionRoleResponse permissionRoleResponse = new PermissionRoleResponse();
		PermissionGroupEntity permEntity = new PermissionGroupEntity();
		ProjectRolePermissionEntity projectRolePermissionEntity = new ProjectRolePermissionEntity();
		boolean check;
		List<PermissionGroupEntity> permissionGroup = permissionRepository.getPermissionGroup(
				permissionGroupVO.getProjectRoleId());

		if (permissionGroupVO.getPermissionGroupId() == null) {
			check = permissionGroupNameCheck(permissionGroup, permissionGroupVO);
			setDuplicatePermissionErrorMsg(check, permissionRoleResponse);
		} else {
			String permissionGroupName = permissionRepository.getPermissionGroupName(
					permissionGroupVO.getProjectRoleId(), permissionGroupVO.getPermissionGroupId());
			if (permissionGroupVO.getPermissionGroupName().equals(permissionGroupName)) {
				check = false;
			} else {
				check = permissionGroupNameCheck(permissionGroup, permissionGroupVO);
				setDuplicatePermissionErrorMsg(check, permissionRoleResponse);
			}
		}

		if (!check) {
			updatePermissionResponse(permEntity, permissionRoleResponse, permissionGroupVO,
					projectRolePermissionEntity);
		}

		return permissionRoleResponse;
	}

	private void updatePermissionResponse(PermissionGroupEntity permissionGroupEntity,
			PermissionRoleResponse permissionRoleResponse, PermissionGroupVO permissionGroupVO,
			ProjectRolePermissionEntity projectRolePermissionEntity) {

		ProjectRolePermissionEntity projectRolePermission = projectRolePermissionRepository.getPermGroupByRoleId(
				permissionGroupVO.getProjectRoleId()).orElse(null);
		log.info("projectRolePerm-->>{}", projectRolePermission);
		if (projectRolePermission != null) {
			if (projectRolePermission.getPermissionGroupId() != null) {
				log.debug("entered into update permission group->");
				permissionGroupEntity = permissionRepository.findById(projectRolePermission.getPermissionGroupId())
						.orElse(null);
				if (permissionGroupEntity != null) {
					UpdateUtility.copyNonNullProperties(permissionGroupVO, permissionGroupEntity);
					permissionRepository.save(permissionGroupEntity);
					mapper.map(permissionGroupEntity, permissionRoleResponse, true);
					ProjectRoleEntity projectRole = projectRoleRepository.findByProjectRoleId(
							permissionGroupVO.getProjectRoleId()).orElse(null);
					permissionRoleResponse.setRoleName(projectRole.getRoleName());
					permissionRoleResponse.setStatus(TenantManagerConstants.SUCCESS);
				}
			}
		} else {
			createPermissionResponse(permissionGroupEntity, permissionRoleResponse, permissionGroupVO,
					projectRolePermissionEntity);
		}
	}

	private void createPermissionResponse(PermissionGroupEntity permissionGroupEntity,
			PermissionRoleResponse permissionRoleResponse, PermissionGroupVO permissionGroupVO,
			ProjectRolePermissionEntity projectRolePermissionEntity) {

		log.info("-----create permission group----");
		mapper.map(permissionGroupVO, permissionGroupEntity);
		projectRolePermissionEntity.setProjectRoleId(permissionGroupVO.getProjectRoleId());
		List<ProjectRolePermissionEntity> projectRolePermissionEntities = new ArrayList<>();
		projectRolePermissionEntities.add(projectRolePermissionEntity);
		permissionGroupEntity.setProjectRolePermissions(projectRolePermissionEntities);
		permissionGroupEntity = permissionRepository.save(permissionGroupEntity);
		mapper.map(permissionGroupEntity, permissionRoleResponse);
		ProjectRoleEntity projectRole = projectRoleRepository.findByProjectRoleId(permissionGroupVO.getProjectRoleId()).orElse(null);
		permissionRoleResponse.setRoleName(projectRole.getRoleName());
		permissionRoleResponse.setStatus(TenantManagerConstants.SUCCESS);
	}

	private void setDuplicatePermissionErrorMsg(Boolean check, PermissionRoleResponse permissionRoleResponse) {

		log.debug("check in setDuplicatePermissionErrorMsg---->>{}", check);

		if (Boolean.TRUE.equals(check)) {

			permissionRoleResponse.setStatus(TenantManagerConstants.FAIL);
			ErrorResponse error = new ErrorResponse();
			error.setErrorCode("Permission Group already exists");
			permissionRoleResponse.setErrorResponse(error);
		}
	}

	private Boolean permissionGroupNameCheck(List<PermissionGroupEntity> permissionGroup,
			PermissionGroupVO permissionGroupVO) {

		if (!permissionGroup.isEmpty()) {
			for (PermissionGroupEntity permissionGroupEntity : permissionGroup) {
				if (permissionGroupEntity.getPermissionGroupName().equals(permissionGroupVO.getPermissionGroupName())) {
					log.info("permission group already exists");
					return true;
				}
			}
		}
		return false;
	}

	@Override
	public PermissionRoleResponse getPermissionName(Long projectId, String permissionName) {

		PermissionRoleResponse permissionRoleResponse = new PermissionRoleResponse();
		List<PermissionGroupEntity> permissionGroup = permissionRepository.getPermissionGroup(projectId,
				permissionName);
		List<PermissionGroupVO> permissions = new ArrayList<>();
		permissionGroup.forEach(permissionGroupEntity -> { // Added to avoid the EAGER loading performance
			// issues
			PermissionGroupVO permissionGroupVO = new PermissionGroupVO();
			permissionGroupVO.setPermissionGroupId(permissionGroupEntity.getPermissionGroupId());
			permissionGroupVO.setPermissionGroupName(permissionGroupEntity.getPermissionGroupName());
			permissionGroupVO.setPermissionGroupDescription(permissionGroupEntity.getPermissionGroupDescription());
			permissionGroupVO.setCreatedBy(permissionGroupEntity.getCreatedBy());
			permissionGroupVO.setCreatedOn(dateToZonedDateTime(permissionGroupEntity.getCreatedOn()));
			permissionGroupVO.setUpdatedOn(dateToZonedDateTime(permissionGroupEntity.getUpdatedOn()));
			permissionGroupVO.setUpdatedBy(permissionGroupEntity.getUpdatedBy());
			permissions.add(permissionGroupVO);
		});
		permissionRoleResponse.setPermissionGroupList(permissions);
		permissionRoleResponse.setStatus(TenantManagerConstants.SUCCESS);
		return permissionRoleResponse;
	}

	@Override
	public PermissionDescriptionResponse getPermissionDescription(Long projectId, PermissionGroupVO permissionGroupVO) {

		PermissionDescriptionResponse permissionRoleResponse = new PermissionDescriptionResponse();
		List<String> permDescription = permissionRepository.getPermissionDescByPermName(projectId,
				permissionGroupVO.getPermissionGroupName());
		permissionRoleResponse.setPermDescriptionList(permDescription);
		permissionRoleResponse.setStatus(TenantManagerConstants.SUCCESS);
		return permissionRoleResponse;
	}

	@Override
	public ProjectSaveResponse updatePermission(PermissionConfigurationRequest permissionConfigurationRequest) {

		log.debug("Inside updatePermission ");
		ProjectSaveResponse projectSaveResponse = new ProjectSaveResponse();
		if (permissionConfigurationRequest != null) {
			Long permissionGroupId = projectRolePermissionRepository.getPermissionIdByProjectRoleId(
					permissionConfigurationRequest.getRoleId());
			Map<String, UiPermissionsEntity> permissionsEntityMap = getPermissionsEntityMap(permissionGroupId);
			switch (permissionConfigurationRequest.getTransactionType()) {
				case TenantManagerConstants.TRANSACTION_TYPE_PAGE ->
						updatePageUiPermission(permissionConfigurationRequest, permissionGroupId, permissionsEntityMap);
				case TenantManagerConstants.TRANSACTION_TYPE_SECTION ->
						updateSectionUiPermission(permissionConfigurationRequest, permissionGroupId,
								permissionsEntityMap);
				case TenantManagerConstants.TRANSACTION_TYPE_FIELD ->
						updateFieldUiPermission(permissionConfigurationRequest, permissionGroupId,
								permissionsEntityMap);
				case TenantManagerConstants.TRANSACTION_TYPE_GRID ->
						updateGridUiPermission(permissionConfigurationRequest, permissionGroupId, permissionsEntityMap);
				default -> {
					projectSaveResponse.setStatus(TenantManagerConstants.FAIL);
					return projectSaveResponse;
				}
			}
		}
		projectSaveResponse.setStatus(TenantManagerConstants.SUCCESS);
		log.debug("Finished updatePermission ");
		return projectSaveResponse;
	}

	private void updatePageUiPermission(PermissionConfigurationRequest permissionConfigurationRequest,
			Long permissionGroupId, Map<String, UiPermissionsEntity> permissionsEntityMap) {

		ProjectSaveResponse projectSaveResponse = new ProjectSaveResponse();
		try {
			if (permissionConfigurationRequest != null) {
				List<PageNewVO> pages = permissionConfigurationRequest.getPagePayload();
				List<UiPermissionsEntity> permissionsEntities = new ArrayList<>();
				for (PageNewVO pageVO : pages) {
					for (UiPermissionsVO uiPermissionsVO : pageVO.getPermissions()) {
						UiPermissionsEntity uiPermissionsEntity = getUiPermissionsEntity(uiPermissionsVO,
								pageVO.getPageId(), TenantManagerConstants.TRANSACTION_TYPE_PAGE, permissionGroupId,
								permissionsEntityMap);
						permissionsEntities.add(uiPermissionsEntity);

						if (Boolean.TRUE.equals(uiPermissionsEntity.getApplyMask())) {
							List<SectionEntity> sectionList = sectionRepository.getSectionsByPage(pageVO.getPageId());
							log.info("lazy load sections{}", sectionList.size());
							permissionsEntities.addAll(getSectionPermissionsNew(projectSaveResponse, permissionGroupId,
									uiPermissionsEntity, sectionList, permissionsEntityMap));
						}
					}
				}
				uiPermissionRepository.saveAll(permissionsEntities);
			}
			projectSaveResponse.setStatus(TenantManagerConstants.SUCCESS);
		} catch (Exception ex) {
			log.error("'Exception in updatePageUiPermission() -> ", ex);
			projectSaveResponse.setStatus(TenantManagerConstants.FAIL);
		}

	}

	private Map<String, UiPermissionsEntity> getPermissionsEntityMap(Long permissionGroupId) {

		Map<String, UiPermissionsEntity> permissionsEntityMap = new HashMap<>();
		List<UiPermissionsEntity> permissionsEntities = uiPermissionRepository.findByPermissionGroupId(
				permissionGroupId);
		if (CollectionUtils.isNotEmpty(permissionsEntities)) {
			permissionsEntities.forEach(pe -> permissionsEntityMap.put(getUiPermissionsKey(pe), pe));
		}
		return permissionsEntityMap;
	}

	private String getUiPermissionsKey(UiPermissionsEntity permissionsEntity) {

		return permissionsEntity.getObjectType() + ":" + permissionsEntity.getObjectId() + ":"
				+ permissionsEntity.getPermissionGroupId();
	}

	private String getUiPermissionsKey(UiPermissionsVO uiPermissionsVO) {

		return uiPermissionsVO.getObjectType() + ":" + uiPermissionsVO.getObjectId() + ":"
				+ uiPermissionsVO.getPermissionGroupId();
	}

	private String getUiPermissionsKey(String objectType, Long objectId, Long permissionsGroupId) {

		return objectType + ":" + objectId + ":" + permissionsGroupId;
	}

	private void updateSectionUiPermission(PermissionConfigurationRequest permissionConfigurationRequest,
			Long permissionGroupId, Map<String, UiPermissionsEntity> permissionsEntityMap) {

		ProjectSaveResponse projectSaveResponse = new ProjectSaveResponse();
		try {
			if (permissionConfigurationRequest != null) {
				List<UiPermissionsEntity> permissionsEntities = new ArrayList<>();
				for (SectionNewVO sectionVo : permissionConfigurationRequest.getSectionPayload()) {
					for (UiPermissionsVO uiPermissionsVO : sectionVo.getPermissions()) {
						permissionsEntities.addAll(
								parseSections(uiPermissionsVO, sectionVo, projectSaveResponse, permissionGroupId,
										permissionsEntityMap));
					}
				}
				uiPermissionRepository.saveAll(permissionsEntities);
			}
		} catch (Exception ex) {
			log.error("Exception in updateSectionUiPermission() -> ", ex);
			projectSaveResponse.setStatus(TenantManagerConstants.FAIL);
		}
	}

	private List<UiPermissionsEntity> parseSections(UiPermissionsVO uiPermissionsVO, SectionNewVO sectionVo,
			ProjectSaveResponse projectSaveResponse, Long permissionGroupId,
			Map<String, UiPermissionsEntity> permissionsEntityMap) {

		List<UiPermissionsEntity> permissionsEntities = new ArrayList<>();
		UiPermissionsEntity uiPermissionsEntity = getPermissionForSection(uiPermissionsVO, sectionVo,
				permissionsEntityMap);
		permissionsEntities.add(uiPermissionsEntity);
		if (Boolean.TRUE.equals(uiPermissionsEntity.getApplyMask())) {
			SectionEntity sectionEntity = sectionRepository.findById(sectionVo.getSectionId()).orElse(null);
			if (sectionEntity != null) {
				log.info("lazy load fields {} grids size {}", sectionEntity.getFields().size(),
						sectionEntity.getGrids().size());
				if (sectionEntity.getFields() != null) {
					permissionsEntities.addAll(
							getFieldPermissionsNew(projectSaveResponse, permissionGroupId, sectionEntity.getFields(),
									uiPermissionsEntity, permissionsEntityMap));
				}
				if (sectionEntity.getGrids() != null) {
					permissionsEntities.addAll(
							getGridPermissionsNew(projectSaveResponse, permissionGroupId, sectionEntity.getGrids(),
									uiPermissionsEntity, permissionsEntityMap));
				}
			}
		}
		return permissionsEntities;
	}

	private UiPermissionsEntity getPermissionForSection(UiPermissionsVO uiPermissionsVO, SectionNewVO sectionVo,
			Map<String, UiPermissionsEntity> permissionsEntityMap) {

		return getUiPermissionsEntity(uiPermissionsVO, sectionVo.getSectionId(),
				TenantManagerConstants.TRANSACTION_TYPE_SECTION, uiPermissionsVO.getPermissionGroupId(),
				permissionsEntityMap);
	}

	private void updateFieldUiPermission(PermissionConfigurationRequest permissionConfigurationRequest,
			Long permissionGroupId, Map<String, UiPermissionsEntity> permissionsEntityMap) {

		ProjectSaveResponse projectSaveResponse = new ProjectSaveResponse();
		try {
			if (permissionConfigurationRequest != null) {
				List<FieldNewVO> fields = permissionConfigurationRequest.getFieldPayload();
				List<UiPermissionsEntity> permissionsEntities = new ArrayList<>();
				for (FieldNewVO fieldNewVO : fields) {
					for (UiPermissionsVO uiPermissionsVO : fieldNewVO.getPermissions()) {
						UiPermissionsEntity uiPermissionsEntity = getUiPermissionsEntity(uiPermissionsVO,
								fieldNewVO.getFieldId(), TenantManagerConstants.TRANSACTION_TYPE_FIELD,
								permissionGroupId, permissionsEntityMap);
						permissionsEntities.add(uiPermissionsEntity);
					}
				}
				uiPermissionRepository.saveAll(permissionsEntities);
			}
			projectSaveResponse.setStatus(TenantManagerConstants.SUCCESS);
		} catch (Exception ex) {
			log.error("Exception in updateFieldUiPermission() -> ", ex);
			projectSaveResponse.setStatus(TenantManagerConstants.FAIL);
		}
	}

	private void updateGridUiPermission(PermissionConfigurationRequest permissionConfigurationRequest,
			Long permissionGroupId, Map<String, UiPermissionsEntity> permissionsEntityMap) {

		ProjectSaveResponse projectSaveResponse = new ProjectSaveResponse();
		try {
			if (permissionConfigurationRequest != null) {
				List<GridVO> grids = permissionConfigurationRequest.getGridPayload();
				List<UiPermissionsEntity> permissionsEntities = new ArrayList<>();
				for (GridVO gridVO : grids) {
					for (UiPermissionsVO uiPermissionsVO : gridVO.getPermissions()) {
						UiPermissionsEntity uiPermissionsEntity = getUiPermissionsEntity(uiPermissionsVO,
								gridVO.getGridId(), TenantManagerConstants.TRANSACTION_TYPE_GRID, permissionGroupId,
								permissionsEntityMap);
						permissionsEntities.add(uiPermissionsEntity);
					}
				}
				uiPermissionRepository.saveAll(permissionsEntities);
			}
			projectSaveResponse.setStatus(TenantManagerConstants.SUCCESS);
		} catch (Exception ex) {
			log.error("Exception in updateGridUiPermission() -> ", ex);
			projectSaveResponse.setStatus(TenantManagerConstants.FAIL);
		}
	}

	private UiPermissionsEntity getUiPermissionsEntity(UiPermissionsVO uiPermissionsVO, Long objectId,
			String objectType, Long permissionGroupId, Map<String, UiPermissionsEntity> permissionsEntityMap) {

		UiPermissionsEntity uiPermissionsEntity = permissionsEntityMap.get(getUiPermissionsKey(uiPermissionsVO));
		if (Objects.isNull(uiPermissionsEntity)) {
			uiPermissionsEntity = new UiPermissionsEntity();
			uiPermissionsEntity.setObjectType(objectType);
			uiPermissionsEntity.setObjectId(objectId);
			uiPermissionsEntity.setPermissionGroupId(permissionGroupId);
		}
		uiPermissionsEntity.setApplyMask(uiPermissionsVO.getApplyMask());
		uiPermissionsEntity.setEffectiveEndDate(uiPermissionsVO.getEffectiveEndDate());
		uiPermissionsEntity.setEffectiveStartDate(uiPermissionsVO.getEffectiveStartDate());
		uiPermissionsEntity.setNoPermission(uiPermissionsVO.getNoPermission());
		uiPermissionsEntity.setRead(uiPermissionsVO.getRead());
		uiPermissionsEntity.setWrite(uiPermissionsVO.getWrite());
		return uiPermissionsEntity;
	}

	private List<UiPermissionsEntity> getSectionPermissionsNew(ProjectSaveResponse projectSaveResponse,
			Long permissionGroupId, UiPermissionsEntity permission, List<SectionEntity> sections,
			Map<String, UiPermissionsEntity> permissionsEntityMap) {

		List<UiPermissionsEntity> permissionsEntities = new ArrayList<>();
		try {
			for (SectionEntity sectionEntity : sections) {
				UiPermissionsEntity uiPermissionsEntity = permissionsEntityMap.get(
						getUiPermissionsKey(TenantManagerConstants.TRANSACTION_TYPE_SECTION,
								sectionEntity.getSectionId(), permissionGroupId));
				if (Objects.isNull(uiPermissionsEntity)) {
					uiPermissionsEntity = new UiPermissionsEntity();
				}
				populateUiPermissions(uiPermissionsEntity, sectionEntity.getSectionId(),
						TenantManagerConstants.TRANSACTION_TYPE_SECTION, permissionGroupId, permission);
				permissionsEntities.add(uiPermissionsEntity);
				saveChildPermissionsByStatus(projectSaveResponse, sectionEntity, permissionGroupId, permission,
						permissionsEntityMap, permissionsEntities);
			}
			projectSaveResponse.setStatus(TenantManagerConstants.SUCCESS);
		} catch (Exception ex) {
			log.error("Exception in updateSectionPermissionsNew() -> ", ex);
			projectSaveResponse.setStatus(TenantManagerConstants.FAIL);
		}
		return permissionsEntities;
	}

	private void saveChildPermissionsByStatus(ProjectSaveResponse projectSaveResponse, SectionEntity sectionEntity,
			Long permissionGroupId, UiPermissionsEntity permission,
			Map<String, UiPermissionsEntity> permissionsEntityMap, List<UiPermissionsEntity> permissionsEntities) {

		if (Boolean.TRUE.equals(permission.getApplyMask())) {
			log.info("Inside section apply mask field size{} grids size {}", sectionEntity.getFields().size(),
					sectionEntity.getGrids().size());
			if (sectionEntity.getFields() != null) {
				permissionsEntities.addAll(
						getFieldPermissionsNew(projectSaveResponse, permissionGroupId, sectionEntity.getFields(),
								permission, permissionsEntityMap));
			}
			if (sectionEntity.getGrids() != null) {
				permissionsEntities.addAll(
						getGridPermissionsNew(projectSaveResponse, permissionGroupId, sectionEntity.getGrids(),
								permission, permissionsEntityMap));
			}
		}
	}

	private void populateUiPermissions(UiPermissionsEntity uiPermissionsEntity, Long objectId, String objectType,
			Long permissionGroupId, UiPermissionsEntity permission) {

		uiPermissionsEntity.setObjectType(objectType);
		uiPermissionsEntity.setObjectId(objectId);
		uiPermissionsEntity.setRead(permission.getRead());
		uiPermissionsEntity.setWrite(permission.getWrite());
		uiPermissionsEntity.setApplyMask(permission.getApplyMask());
		uiPermissionsEntity.setNoPermission(permission.getNoPermission());
		uiPermissionsEntity.setPermissionGroupId(permissionGroupId);
	}

	private List<UiPermissionsEntity> getFieldPermissionsNew(ProjectSaveResponse projectSaveResponse,
			Long permissionGroupId, List<FieldEntity> fields, UiPermissionsEntity permission,
			Map<String, UiPermissionsEntity> permissionsEntityMap) {

		List<UiPermissionsEntity> permissionsEntities = new ArrayList<>();
		try {
			for (FieldEntity fieldEntity : fields) {
				UiPermissionsEntity uiPermissionsEntity = permissionsEntityMap.get(
						getUiPermissionsKey(TenantManagerConstants.TRANSACTION_TYPE_FIELD, fieldEntity.getFieldId(),
								permissionGroupId));
				if (Objects.isNull(uiPermissionsEntity)) {
					uiPermissionsEntity = new UiPermissionsEntity();
				}
				populateUiPermissions(uiPermissionsEntity, fieldEntity.getFieldId(),
						TenantManagerConstants.TRANSACTION_TYPE_FIELD, permissionGroupId, permission);
				permissionsEntities.add(uiPermissionsEntity);
			}
			projectSaveResponse.setStatus(TenantManagerConstants.SUCCESS);
		} catch (Exception ex) {
			log.error("Exception in updateFieldPermissionsNew() -> ", ex);
			projectSaveResponse.setStatus(TenantManagerConstants.FAIL);
		}
		return permissionsEntities;
	}

	private List<UiPermissionsEntity> getGridPermissionsNew(ProjectSaveResponse projectSaveResponse,
			Long permissionGroupId, List<GridEntity> grids, UiPermissionsEntity permission,
			Map<String, UiPermissionsEntity> permissionsEntityMap) {

		List<UiPermissionsEntity> permissionsEntities = new ArrayList<>();
		try {
			for (GridEntity gridEntity : grids) {
				UiPermissionsEntity uiPermissionsEntity = permissionsEntityMap.get(
						getUiPermissionsKey(TenantManagerConstants.TRANSACTION_TYPE_GRID, gridEntity.getGridId(),
								permissionGroupId));
				if (Objects.isNull(uiPermissionsEntity)) {
					uiPermissionsEntity = new UiPermissionsEntity();
				}
				populateUiPermissions(uiPermissionsEntity, gridEntity.getGridId(),
						TenantManagerConstants.TRANSACTION_TYPE_GRID, permissionGroupId, permission);
				permissionsEntities.add(uiPermissionsEntity);
			}
			projectSaveResponse.setStatus(TenantManagerConstants.SUCCESS);
		} catch (Exception ex) {
			log.error("Exception in updateGridPermissionsNew() -> ", ex);
			projectSaveResponse.setStatus(TenantManagerConstants.FAIL);
		}
		return permissionsEntities;
	}

}
