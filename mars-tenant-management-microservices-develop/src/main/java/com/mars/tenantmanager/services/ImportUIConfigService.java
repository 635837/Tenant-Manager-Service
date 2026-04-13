package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.DateFieldVO;
import com.mars.tenantmanager.contract.DisplayLabelVO;
import com.mars.tenantmanager.contract.ExportConfigVO;
import com.mars.tenantmanager.contract.FieldNewVO;
import com.mars.tenantmanager.contract.GridColumnPropertiesVO;
import com.mars.tenantmanager.contract.GridColumnVO;
import com.mars.tenantmanager.contract.GridVO;
import com.mars.tenantmanager.contract.PageNewVO;
import com.mars.tenantmanager.contract.SectionNewVO;
import com.mars.tenantmanager.contract.UiPermissionsVO;
import com.mars.tenantmanager.contract.v2.UIFieldV2VO;
import com.mars.tenantmanager.contract.v2.UIGridColumnV2VO;
import com.mars.tenantmanager.contract.v2.UIGridV2VO;
import com.mars.tenantmanager.contract.v2.UIPageVO;
import com.mars.tenantmanager.contract.v2.UITemplatesVO;
import com.mars.tenantmanager.exception.OperationErrorException;
import com.mars.tenantmanager.exception.TMException;
import com.mars.tenantmanager.model.DateFieldEntity;
import com.mars.tenantmanager.model.DisplayLabelEntity;
import com.mars.tenantmanager.model.FieldEntity;
import com.mars.tenantmanager.model.GridColumnEntity;
import com.mars.tenantmanager.model.GridColumnPropertiesEntity;
import com.mars.tenantmanager.model.GridEntity;
import com.mars.tenantmanager.model.PageEntity;
import com.mars.tenantmanager.model.PermissionGroupEntity;
import com.mars.tenantmanager.model.ProjectRoleEntity;
import com.mars.tenantmanager.model.SectionEntity;
import com.mars.tenantmanager.model.UiPermissionsEntity;
import com.mars.tenantmanager.model.v2.PageEntityV2;
import com.mars.tenantmanager.model.v2.UIFieldEntityV2;
import com.mars.tenantmanager.model.v2.UIGridColumnEntityV2;
import com.mars.tenantmanager.model.v2.UIGridEntityV2;
import com.mars.tenantmanager.model.v2.UITemplatesEntityV2;
import com.mars.tenantmanager.repository.DateFieldRepository;
import com.mars.tenantmanager.repository.DisplayLabelRepository;
import com.mars.tenantmanager.repository.FieldRepository;
import com.mars.tenantmanager.repository.GridColumnPropertiesRepository;
import com.mars.tenantmanager.repository.GridColumnRepository;
import com.mars.tenantmanager.repository.GridRepository;
import com.mars.tenantmanager.repository.PageRepository;
import com.mars.tenantmanager.repository.PermissionRepository;
import com.mars.tenantmanager.repository.ProjectRoleRepository;
import com.mars.tenantmanager.repository.SectionRepository;
import com.mars.tenantmanager.repository.UiPermissionRepository;
import com.mars.tenantmanager.repository.v2.PageRepositoryV2;
import com.mars.tenantmanager.repository.v2.UIFieldsRepositoryV2;
import com.mars.tenantmanager.repository.v2.UIGridColumnRepositoryV2;
import com.mars.tenantmanager.repository.v2.UIGridsRepositoryV2;
import com.mars.tenantmanager.repository.v2.UITemplatesRepositoryV2;
import com.maximus.mars.crm.multitenant.service.DateTimeProvider;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

import static com.mars.tenantmanager.util.UIConfigTemplatesUtility.getFieldV2Entity;
import static com.mars.tenantmanager.util.UIConfigTemplatesUtility.getGridColumnEntityV2;
import static com.mars.tenantmanager.util.UIConfigTemplatesUtility.getPageEntityV2;
import static com.mars.tenantmanager.util.UIConfigTemplatesUtility.getTemplateEntity;
import static com.mars.tenantmanager.util.UIConfigUtility.getDisplayLabelEntity;
import static com.mars.tenantmanager.util.UIConfigUtility.getFieldEntity;
import static com.mars.tenantmanager.util.UIConfigUtility.getGridColumnEntity;
import static com.mars.tenantmanager.util.UIConfigUtility.getGridEntity;
import static com.mars.tenantmanager.util.UIConfigUtility.getPageEntity;
import static com.mars.tenantmanager.util.UIConfigUtility.getPropertiesEntity;
import static com.mars.tenantmanager.util.UIConfigUtility.getSectionEntity;
import static com.mars.tenantmanager.util.UIConfigUtility.getUiPermissionEntity;

@Service
@Slf4j
@RequiredArgsConstructor
public class ImportUIConfigService {

	private final PageRepository pageRepository;

	private final SectionRepository sectionRepository;

	private final FieldRepository fieldRepository;

	private final GridRepository gridRepository;

	private final DisplayLabelRepository displayLabelRepository;

	private final DateFieldRepository dateFieldRepository;

	private final GridColumnRepository gridColumnRepository;

	private final GridColumnPropertiesRepository gridColumnPropertiesRepository;

	private final PermissionRepository permissionRepository;

	private final UiPermissionRepository uiPermissionRepository;

	private final ProjectRoleRepository projectRoleRepository;

	private final ProjectConfigRefreshService projectConfigRefreshService;

	private final PageRepositoryV2 pageRepositoryV2;

	private final UITemplatesRepositoryV2 uiTemplatesRepositoryV2;

	private final UIFieldsRepositoryV2 uiFieldsRepositoryV2;

	private final UIGridsRepositoryV2 uiGridsRepositoryV2;

	private final UIGridColumnRepositoryV2 uiGridColumnRepositoryV2;

	@Transactional
	public void importUIConfig(List<PageNewVO> pageList, ExportConfigVO config) {

		try {

			if (CollectionUtils.isNotEmpty(pageList)) {

				validateProjectRoleSetup(pageList, config.getProjectId());
				List<PageEntity> pageEntityList = pageRepository.getPageByProjectId(config.getProjectId());

				for (int i = 0; i < pageList.size(); i++) {

					PageNewVO pageNewVO = pageList.get(i);
					log.info("In importUIConfig, Importing page key={}, page {} of {}", pageNewVO.getKey(), i, pageList.size());
					importPageDetails(pageNewVO, config, pageEntityList);
				}

				log.info("importUIConfig is complete for {}", config);
				List<ProjectRoleEntity> projectRoleEntities = projectRoleRepository.findByProjectId(
						config.getProjectId(), DateTimeProvider.get().timeNow().toLocalDate());

				if (CollectionUtils.isNotEmpty(projectRoleEntities)) {

					log.info("Number of project roles to refresh is {}", projectRoleEntities.size());

					projectRoleEntities.forEach(pr -> {

						log.info("Performing project role refresh for {}", pr.getProjectRoleId());
						projectConfigRefreshService.getConfigDetails(config.getProjectId());
					});
				}
			}

		} catch (OperationErrorException e) {

			log.error("OperationErrorException occurred during importUIConfig {}", e.getErrorMsg(), e);

			throw e;

		} catch (Exception e) {

			log.error("Exception occurred during importUIConfig {}", e.getLocalizedMessage(), e);

			throw new TMException(e.getMessage());
		}
	}

	private void validateProjectRoleSetup(List<PageNewVO> pageList, Long projectId) {

		List<String> permissionGroups = new ArrayList<>();
		pageList.forEach(page -> page.getPermissions().forEach(permission -> {

			if (!permissionGroups.contains(permission.getPermissionGroupName())) {

				permissionGroups.add(permission.getPermissionGroupName());
			}
		}));

		List<String> roleNames = projectRoleRepository.getRoleNamesByProjectId(projectId);
		List<String> invalidPermissionGroups = permissionGroups.stream()
				.filter(permissionGroup -> !roleNames.contains(permissionGroup)).toList();

		if (CollectionUtils.isNotEmpty(invalidPermissionGroups)) {

			throw new OperationErrorException("Project roles [" + invalidPermissionGroups
					+ "] are not setup for this project. Import Project first and then try importing UI config.");
		}
	}

	private void importPageDetails(PageNewVO pageNewVO, ExportConfigVO config, List<PageEntity> pageEntityList) {

		log.info("In importPageDetails, importing page {}", pageNewVO.getKey());
		HashMap<String, Long> permissionsNameToIdMap = new HashMap<>();
		PageEntity pageEntity = getPageEntity(pageEntityList, pageNewVO.getKey());

		if (Objects.isNull(pageEntity)) {

			pageEntity = new PageEntity();
			pageEntity.setProjectId(config.getProjectId());
		}

		pageEntity.setKey(pageNewVO.getKey());
		pageEntity.setName(pageNewVO.getName());
		pageEntity = pageRepository.save(pageEntity);
		importPermissions(pageNewVO.getPermissions(), pageEntity.getPageId(), permissionsNameToIdMap,
				pageEntity.getPermissions(), config);
		importSections(pageNewVO, pageEntity, config, permissionsNameToIdMap);
	}

	private void importPermissions(List<UiPermissionsVO> permissions, Long objectId,
			HashMap<String, Long> permissionsNameToIdMap, List<UiPermissionsEntity> uiPermissionsEntities,
			ExportConfigVO config) {

		if (CollectionUtils.isNotEmpty(permissions)) {

			permissions.forEach(
					p -> importUiPermission(p, objectId, permissionsNameToIdMap, uiPermissionsEntities, config));
		}
	}

	private void importUiPermission(UiPermissionsVO p, Long objectId, HashMap<String, Long> permissionsNameToIdMap,
			List<UiPermissionsEntity> uiPermissionsEntities, ExportConfigVO config) {

		log.info("importing permission for {}", p.getPermissionGroupName());
		Long permissionGroupId = permissionsNameToIdMap.get(p.getPermissionGroupName());

		if (Objects.isNull(permissionGroupId)) {

			List<PermissionGroupEntity> permissionGroupList = permissionRepository.findByPermissionNameAndProjectId(
					config.getProjectId(), p.getPermissionGroupName());

			if (CollectionUtils.isNotEmpty(permissionGroupList)) {

				if (permissionGroupList.size() > 1) {
					throw new OperationErrorException(
							"Duplicate permission group name found for " + p.getPermissionGroupName());
				}

				permissionGroupId = permissionGroupList.getFirst().getPermissionGroupId();
				permissionsNameToIdMap.put(p.getPermissionGroupName(), permissionGroupId);

			} else {

				throw new OperationErrorException(
						"Permission group not found for permissionGroupName[" + p.getPermissionGroupName()
								+ "] where projectId = " + config.getProjectId());
			}
		}

		UiPermissionsEntity uiPermissionsEntity = getUiPermissionEntity(uiPermissionsEntities, permissionGroupId,
				p.getObjectType());

		if (Objects.isNull(uiPermissionsEntity)) {

			uiPermissionsEntity = new UiPermissionsEntity();
			uiPermissionsEntity.setPermissionGroupId(permissionGroupId);
			uiPermissionsEntity.setObjectId(objectId);
		}

		uiPermissionsEntity.setApplyMask(p.getApplyMask());
		uiPermissionsEntity.setEffectiveEndDate(p.getEffectiveEndDate());
		uiPermissionsEntity.setEffectiveStartDate(p.getEffectiveStartDate());
		uiPermissionsEntity.setNoPermission(p.getNoPermission());
		uiPermissionsEntity.setObjectType(p.getObjectType());
		uiPermissionsEntity.setRead(p.getRead());
		uiPermissionsEntity.setWrite(p.getWrite());

		uiPermissionRepository.save(uiPermissionsEntity);
	}

	private void importSections(PageNewVO pageNewVO, PageEntity pageEntity, ExportConfigVO config,
			HashMap<String, Long> permissionsNameToIdMap) {

		if (CollectionUtils.isNotEmpty(pageNewVO.getSections())) {

			pageNewVO.getSections()
					.forEach(sectionNewVO -> importSection(sectionNewVO, config, pageEntity, permissionsNameToIdMap));
		}
	}

	private void importSection(SectionNewVO sectionNewVO, ExportConfigVO config, PageEntity pageEntity,
			HashMap<String, Long> permissionsNameToIdMap) {

		log.info("importing section {}", sectionNewVO.getKey());
		SectionEntity sectionEntity = getSectionEntity(pageEntity.getSections(), sectionNewVO.getKey());

		if (Objects.isNull(sectionEntity)) {

			sectionEntity = new SectionEntity();
			sectionEntity.setPageId(pageEntity.getPageId());
		}

		sectionEntity.setName(sectionNewVO.getName());
		sectionEntity.setIcon(sectionNewVO.getIcon());
		sectionEntity.setKey(sectionNewVO.getKey());
		sectionEntity = sectionRepository.save(sectionEntity);

		importPermissions(sectionNewVO.getPermissions(), sectionEntity.getSectionId(), permissionsNameToIdMap,
				sectionEntity.getPermissions(), config);
		importFields(sectionEntity, sectionNewVO, config, permissionsNameToIdMap);
		importGrids(sectionEntity, sectionNewVO, config, permissionsNameToIdMap);
		importLabels(sectionNewVO.getLabels(), sectionEntity, null, true);
	}

	private void importLabels(List<DisplayLabelVO> labelVOS, SectionEntity sectionEntity, FieldEntity fieldEntity,
			boolean isSection) {

		if (CollectionUtils.isNotEmpty(labelVOS)) {

			labelVOS.forEach(labelVO -> importLabel(labelVO, sectionEntity, fieldEntity, isSection));
		}
	}

	private void importLabel(DisplayLabelVO labelVO, SectionEntity sectionEntity, FieldEntity fieldEntity,
			boolean isSection) {

		DisplayLabelEntity displayLabelEntity;

		if (isSection) {

			log.info("importing section label {}, for language {}", labelVO.getValue(), labelVO.getLanguageCode());
			displayLabelEntity = getDisplayLabelEntity(sectionEntity.getLabels(), labelVO.getLanguageCode());

		} else {

			log.info("importing field label {}, for language {}", labelVO.getValue(), labelVO.getLanguageCode());
			displayLabelEntity = getDisplayLabelEntity(fieldEntity.getLabels(), labelVO.getLanguageCode());
		}

		if (Objects.isNull(displayLabelEntity)) {

			displayLabelEntity = new DisplayLabelEntity();

			if (isSection) {

				displayLabelEntity.setSectionId(sectionEntity.getSectionId());

			} else {

				displayLabelEntity.setFieldId(fieldEntity.getFieldId());
			}
		}

		displayLabelEntity.setAdditionalLabel(labelVO.getAdditionalLabel());
		displayLabelEntity.setLanguageCode(labelVO.getLanguageCode());
		displayLabelEntity.setValue(labelVO.getValue());
		displayLabelRepository.save(displayLabelEntity);
	}

	private void importGrids(SectionEntity sectionEntity, SectionNewVO sectionNewVO, ExportConfigVO config,
			HashMap<String, Long> permissionsNameToIdMap) {

		if (CollectionUtils.isNotEmpty(sectionNewVO.getGrids())) {

			sectionNewVO.getGrids()
					.forEach(gridVO -> importGrid(gridVO, config, sectionEntity, permissionsNameToIdMap));
		}
	}

	private void importGrid(GridVO gridVO, ExportConfigVO config, SectionEntity sectionEntity,
			HashMap<String, Long> permissionsNameToIdMap) {

		log.info("In importGrid, importing grid {}", gridVO.getKey());
		GridEntity gridEntity = getGridEntity(sectionEntity.getGrids(), gridVO.getKey());

		if (Objects.isNull(gridEntity)) {

			gridEntity = new GridEntity();
			gridEntity.setSectionId(sectionEntity.getSectionId());
		}

		gridEntity.setName(gridVO.getName());
		gridEntity.setKey(gridVO.getKey());
		gridEntity = gridRepository.save(gridEntity);

		importGridColumns(gridEntity, gridVO, config, permissionsNameToIdMap);
		importPermissions(gridVO.getPermissions(), gridEntity.getGridId(), permissionsNameToIdMap,
				gridEntity.getPermissions(), config);
	}

	private void importGridColumns(GridEntity gridEntity, GridVO gridVO, ExportConfigVO config,
			HashMap<String, Long> permissionsNameToIdMap) {

		if (CollectionUtils.isNotEmpty(gridVO.getColumns())) {

			gridVO.getColumns().forEach(
					gridColumnVO -> importGridColumn(gridColumnVO, gridEntity, config, permissionsNameToIdMap));
		}
	}

	private void importGridColumn(GridColumnVO gridColumnVO, GridEntity gridEntity, ExportConfigVO config,
			HashMap<String, Long> permissionsNameToIdMap) {

		log.info("In importGridColumn, importing grid column {}", gridColumnVO.getUniqueKey());
		GridColumnEntity gridColumnEntity = getGridColumnEntity(gridEntity.getColumns(), gridColumnVO.getUniqueKey());

		if (Objects.isNull(gridColumnEntity)) {

			gridColumnEntity = new GridColumnEntity();
			gridColumnEntity.setGridId(gridEntity.getGridId());
		}

		gridColumnEntity.setClickable(gridColumnVO.getClickable());
		gridColumnEntity.setColumnLabel(gridColumnVO.getColumnLabel());
		gridColumnEntity.setColumnPosition(gridColumnVO.getColumnPosition());
		gridColumnEntity.setSeparator(gridColumnVO.getSeparator());
		gridColumnEntity.setSortOrder(gridColumnVO.getSortOrder());
		gridColumnEntity.setType(gridColumnVO.getType());
		gridColumnEntity.setUniqueKey(gridColumnVO.getUniqueKey());
		gridColumnEntity = gridColumnRepository.save(gridColumnEntity);

		importPermissions(gridColumnVO.getPermissions(), gridColumnEntity.getGridColumnId(), permissionsNameToIdMap,
				gridColumnEntity.getPermissions(), config);
		importGridColumnProperties(gridColumnEntity, gridColumnVO);
	}

	private void importGridColumnProperties(GridColumnEntity gridColumnEntity, GridColumnVO gridColumnVO) {

		if (CollectionUtils.isNotEmpty(gridColumnVO.getProperties())) {

			gridColumnVO.getProperties().forEach(
					gridColumnPropertiesVO -> importColumnProperties(gridColumnPropertiesVO, gridColumnEntity));
		}
	}

	protected void importColumnProperties(GridColumnPropertiesVO gridColumnPropertiesVO,
			GridColumnEntity gridColumnEntity) {

		if (StringUtils.isNotBlank(gridColumnPropertiesVO.getValue())) {

			log.info("In importColumnProperties, importing grid column properties {}", gridColumnPropertiesVO.getValue());
			GridColumnPropertiesEntity columnPropertiesEntity = getPropertiesEntity(gridColumnEntity.getProperties(),
					gridColumnPropertiesVO.getValue());

			if (Objects.isNull(columnPropertiesEntity)) {

				columnPropertiesEntity = new GridColumnPropertiesEntity();
				columnPropertiesEntity.setGridColumnId(gridColumnEntity.getGridColumnId());
			}

			columnPropertiesEntity.setPropertyPosition(gridColumnPropertiesVO.getPropertyPosition());
			columnPropertiesEntity.setValue(gridColumnPropertiesVO.getValue());

			gridColumnPropertiesRepository.save(columnPropertiesEntity);
		}
	}

	private void importFields(SectionEntity sectionEntity, SectionNewVO sectionNewVO, ExportConfigVO config,
			HashMap<String, Long> permissionsNameToIdMap) {

		if (CollectionUtils.isNotEmpty(sectionNewVO.getFields())) {

			sectionNewVO.getFields()
					.forEach(fieldNewVO -> importField(fieldNewVO, config, sectionEntity, permissionsNameToIdMap));
		}
	}

	private void importField(FieldNewVO fieldNewVO, ExportConfigVO config, SectionEntity sectionEntity,
			HashMap<String, Long> permissionsNameToIdMap) {

		log.info("In importField, importing field {}", fieldNewVO.getKey());
		FieldEntity fieldEntity = getFieldEntity(sectionEntity.getFields(), fieldNewVO.getKey());

		if (Objects.isNull(fieldEntity)) {

			fieldEntity = new FieldEntity();
			fieldEntity.setSectionId(sectionEntity.getSectionId());
		}

		fieldEntity.setName(fieldNewVO.getName());
		fieldEntity.setIcon(fieldNewVO.getIcon());
		fieldEntity.setKey(fieldNewVO.getKey());
		fieldEntity.setDataFormat(fieldNewVO.getDataFormat());
		fieldEntity.setFieldDataType(fieldNewVO.getFieldDataType());
		fieldEntity.setFormatErrorMsg(fieldNewVO.getFormatErrorMsg());
		fieldEntity.setHelperText(fieldNewVO.getHelperText());
		fieldEntity.setMaskField(fieldNewVO.getMaskField());
		fieldEntity.setMaxLength(fieldNewVO.getMaxLength());
		fieldEntity.setMinLength(fieldNewVO.getMinLength());
		fieldEntity.setMinLengthErrorMsg(fieldNewVO.getMinLengthErrorMsg());
		fieldEntity.setRequired(fieldNewVO.getRequired());
		fieldEntity.setRequiredErrorMsg(fieldNewVO.getRequiredErrorMsg());
		fieldEntity.setType(fieldNewVO.getType());

		fieldEntity = fieldRepository.save(fieldEntity);

		importPermissions(fieldNewVO.getPermissions(), fieldEntity.getFieldId(), permissionsNameToIdMap,
				fieldEntity.getPermissions(), config);
		importLabels(fieldNewVO.getLabels(), null, fieldEntity, false);
		importDateConfig(fieldEntity, fieldNewVO);
	}

	private void importDateConfig(FieldEntity fieldEntity, FieldNewVO fieldNewVO) {

		if (CollectionUtils.isNotEmpty(fieldNewVO.getDateConfig())) {

			if (fieldNewVO.getDateConfig().size() == 1) {

				importDateField(fieldNewVO.getDateConfig().getFirst(), fieldEntity);

			} else {

				log.error("Found {} date field definitions for {}", fieldNewVO.getDateConfig().size(),
						fieldNewVO.getKey());
			}
		}
	}

	private void importDateField(DateFieldVO dateFieldVO, FieldEntity fieldEntity) {

		log.info("importing date field {}, for field {}", dateFieldVO.getDateDisplayFormat(), fieldEntity.getName());
		DateFieldEntity dateFieldEntity = null;

		if (CollectionUtils.isNotEmpty(fieldEntity.getDateConfig())) {

			dateFieldEntity = fieldEntity.getDateConfig().getFirst();
		}

		if (Objects.isNull(dateFieldEntity)) {

			dateFieldEntity = new DateFieldEntity();
			dateFieldEntity.setDateDisplayFormat(dateFieldVO.getDateDisplayFormat());
			dateFieldEntity.setFieldId(fieldEntity.getFieldId());
		}

		dateFieldEntity.setDisableFuture(dateFieldVO.getDisableFuture());
		dateFieldEntity.setDisablePast(dateFieldVO.getDisablePast());
		dateFieldEntity.setFutureDateMessage(dateFieldVO.getFutureDateMessage());
		dateFieldEntity.setInvalidDateMessage(dateFieldVO.getInvalidDateMessage());
		dateFieldEntity.setKeyboardInput(dateFieldVO.getKeyboardInput());
		dateFieldEntity.setMaskable(dateFieldVO.getMaskable());
		dateFieldEntity.setMaskValue(dateFieldVO.getMaskValue());
		dateFieldEntity.setMaxDateErrorMessage(dateFieldVO.getMaxDateErrorMessage());
		dateFieldEntity.setMaximumDate(dateFieldVO.getMaximumDate());
		dateFieldEntity.setMinDateErrorMessage(dateFieldVO.getMinDateErrorMessage());
		dateFieldEntity.setMinimumDate(dateFieldVO.getMinimumDate());
		dateFieldEntity.setPastDateMessage(dateFieldVO.getPastDateMessage());

		dateFieldRepository.save(dateFieldEntity);
	}

	@Transactional
	public void importUIConfigTemplates(List<UIPageVO> pageList, ExportConfigVO config) {

		try {

			if (CollectionUtils.isNotEmpty(pageList)) {

				List<PageEntityV2> pages = pageRepositoryV2.findByProjectId(config.getProjectId());

				for (int i = 0; i < pageList.size(); i++) {

					UIPageVO uiPageVO = pageList.get(i);
					log.info("Importing page key={}, page {} of {}", uiPageVO.getKey(), i, pageList.size());
					importPageV2Details(uiPageVO, config, pages);
				}

				log.info("importUIConfigTemplates is complete for {}", config);
			}

		} catch (OperationErrorException e) {

			log.error("OperationErrorException occurred during importUIConfigTemplates {}", e.getErrorMsg(), e);

			throw e;

		} catch (Exception e) {

			log.error("Exception occurred during importUIConfigTemplates {}", e.getLocalizedMessage(), e);

			throw new TMException(e.getMessage());
		}
	}

	private void importPageV2Details(UIPageVO uiPageVO, ExportConfigVO config, List<PageEntityV2> pageEntityList) {

		log.info("importing page {}", uiPageVO.getKey());
		PageEntityV2 pageEntityV2 = getPageEntityV2(pageEntityList, uiPageVO.getKey());

		if (Objects.isNull(pageEntityV2)) {

			pageEntityV2 = new PageEntityV2();
			pageEntityV2.setProjectId(config.getProjectId());
		}

		pageEntityV2.setKey(uiPageVO.getKey());
		pageEntityV2.setName(uiPageVO.getName());

		pageEntityV2 = pageRepositoryV2.save(pageEntityV2);

		importTemplates(uiPageVO, pageEntityV2);
	}

	private void importTemplates(UIPageVO uiPageVO, PageEntityV2 pageEntityV2) {

		List<UITemplatesEntityV2> templatesEntityV2 = uiTemplatesRepositoryV2.findByPageId(pageEntityV2.getPageId());

		if (CollectionUtils.isNotEmpty(uiPageVO.getTemplates())) {

			uiPageVO.getTemplates()
					.forEach(templatesVO -> importTemplate(templatesVO, templatesEntityV2, pageEntityV2));
		}
	}

	private void importTemplate(UITemplatesVO templatesVO, List<UITemplatesEntityV2> templatesEntityV2List,
			PageEntityV2 pageEntityV2) {

		log.info("importing template {}", templatesVO.getKey());
		UITemplatesEntityV2 templatesEntity = getTemplateEntity(templatesEntityV2List, templatesVO.getKey());

		if (Objects.isNull(templatesEntity)) {

			templatesEntity = new UITemplatesEntityV2();
			templatesEntity.setPageId(pageEntityV2.getPageId());
		}

		templatesEntity.setName(templatesVO.getName());
		templatesEntity.setKey(templatesVO.getKey());
		templatesEntity.setTemplateType(templatesVO.getTemplateType());
		templatesEntity.setConfig(templatesVO.getConfig());

		templatesEntity = uiTemplatesRepositoryV2.save(templatesEntity);

		if ("FORM".equalsIgnoreCase(templatesEntity.getTemplateType())) {

			importFieldV2s(templatesEntity, templatesVO);

		} else if ("GRID".equalsIgnoreCase(templatesEntity.getTemplateType()) && Objects.nonNull(
				templatesVO.getGrid())) {

			importGridV2(templatesEntity, templatesVO);
		}
	}

	private void importFieldV2s(UITemplatesEntityV2 templatesEntityV2, UITemplatesVO templatesVO) {

		List<UIFieldEntityV2> fieldEntityV2s = uiFieldsRepositoryV2.findByTemplateId(templatesEntityV2.getTemplateId());

		if (CollectionUtils.isNotEmpty(templatesVO.getFields())) {

			templatesVO.getFields().forEach(fieldV2VO -> importFieldV2(fieldV2VO, fieldEntityV2s, templatesEntityV2));
		}
	}

	private void importFieldV2(UIFieldV2VO fieldV2VO, List<UIFieldEntityV2> fieldEntityV2s,
			UITemplatesEntityV2 templatesEntityV2) {

		log.info("importing field {}", fieldV2VO.getKey());
		UIFieldEntityV2 uiFieldEntityV2 = getFieldV2Entity(fieldEntityV2s, fieldV2VO.getKey());

		if (Objects.isNull(uiFieldEntityV2)) {

			uiFieldEntityV2 = new UIFieldEntityV2();
			uiFieldEntityV2.setTemplateId(templatesEntityV2.getTemplateId());
		}

		uiFieldEntityV2.setName(fieldV2VO.getName());
		uiFieldEntityV2.setKey(fieldV2VO.getKey());
		uiFieldEntityV2.setFieldType(fieldV2VO.getFieldType());
		uiFieldEntityV2.setConfig(fieldV2VO.getConfig());

		uiFieldsRepositoryV2.save(uiFieldEntityV2);
	}

	private void importGridV2(UITemplatesEntityV2 templatesEntityV2, UITemplatesVO templatesVO) {

		UIGridEntityV2 gridEntity = uiGridsRepositoryV2.findByTemplateId(templatesEntityV2.getTemplateId()).orElse(null);
		UIGridV2VO gridV2VO = templatesVO.getGrid();
		log.info("In importGridV2, importing grid {}", gridV2VO.getKey());
		UIGridEntityV2 gridV2Entity = null;

		if (Objects.nonNull(gridEntity) && gridEntity.getKey().equalsIgnoreCase(gridV2VO.getKey())) {

			gridV2Entity = gridEntity;
		}

		if (Objects.isNull(gridV2Entity)) {

			gridV2Entity = new UIGridEntityV2();
			gridV2Entity.setTemplateId(templatesEntityV2.getTemplateId());
		}

		gridV2Entity.setName(gridV2VO.getName());
		gridV2Entity.setKey(gridV2VO.getKey());
		gridV2Entity.setConfig(gridV2VO.getConfig());

		gridV2Entity = uiGridsRepositoryV2.save(gridV2Entity);

		importGridColumnV2s(gridV2Entity, gridV2VO);
	}

	private void importGridColumnV2s(UIGridEntityV2 gridV2Entity, UIGridV2VO gridV2VO) {

		List<UIGridColumnEntityV2> gridColumnEntityV2s = uiGridColumnRepositoryV2.findByGridId(
				gridV2Entity.getGridId());

		if (CollectionUtils.isNotEmpty(gridV2VO.getGridColumns())) {

			gridV2VO.getGridColumns()
					.forEach(gridColumnV2VO -> importGridColumnV2(gridColumnV2VO, gridColumnEntityV2s, gridV2Entity));
		}
	}

	private void importGridColumnV2(UIGridColumnV2VO gridColumnV2VO, List<UIGridColumnEntityV2> gridColumnEntityV2s,
			UIGridEntityV2 gridV2Entity) {

		log.info("importing grid column {}", gridColumnV2VO.getKey());
		UIGridColumnEntityV2 uiGridColumnEntityV2 = getGridColumnEntityV2(gridColumnEntityV2s, gridColumnV2VO.getKey());

		if (Objects.isNull(uiGridColumnEntityV2)) {

			uiGridColumnEntityV2 = new UIGridColumnEntityV2();
			uiGridColumnEntityV2.setGridId(gridV2Entity.getGridId());
		}

		uiGridColumnEntityV2.setName(gridColumnV2VO.getName());
		uiGridColumnEntityV2.setKey(gridColumnV2VO.getKey());
		uiGridColumnEntityV2.setConfig(gridColumnV2VO.getConfig());

		uiGridColumnRepositoryV2.save(uiGridColumnEntityV2);
	}

}
