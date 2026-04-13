package com.mars.tenantmanager.services.v2;

import com.mars.tenantmanager.contract.v2.UIFieldV2VO;
import com.mars.tenantmanager.contract.v2.UIGridColumnV2VO;
import com.mars.tenantmanager.contract.v2.UIGridV2Response;
import com.mars.tenantmanager.contract.v2.UIGridV2VO;
import com.mars.tenantmanager.contract.v2.UITemplateListResponse;
import com.mars.tenantmanager.contract.v2.UITemplateReqVO;
import com.mars.tenantmanager.contract.v2.UITemplateResponse;
import com.mars.tenantmanager.contract.v2.UITemplatesVO;
import com.mars.tenantmanager.model.v2.UIFieldEntityV2;
import com.mars.tenantmanager.model.v2.UIGridColumnEntityV2;
import com.mars.tenantmanager.model.v2.UIGridEntityV2;
import com.mars.tenantmanager.model.v2.UITemplatesEntityV2;
import com.mars.tenantmanager.model.v2.UiPermissionsEntityV2;
import com.mars.tenantmanager.repository.ProjectRepository;
import com.mars.tenantmanager.repository.v2.UIFieldsRepositoryV2;
import com.mars.tenantmanager.repository.v2.UIGridColumnRepositoryV2;
import com.mars.tenantmanager.repository.v2.UIGridsRepositoryV2;
import com.mars.tenantmanager.repository.v2.UITemplatesRepositoryV2;
import com.mars.tenantmanager.repository.v2.UiPermissionRepositoryV2;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.maximus.mars.contract.ErrorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class UITemplateServiceV2 {

	private final TMDozerMapper mapper;

	private final Helper helper;

	private final UITemplatesRepositoryV2 templatesRepository;

	private final UiPermissionRepositoryV2 uiPermissionRepositoryV2;

	private final UIPermissionServiceV2 uiPermissionServiceV2;

	private final UIFieldsRepositoryV2 uiFieldsRepositoryV2;

	private final UIGridsRepositoryV2 uiGridsRepositoryV2;

	private final UIGridServiceV2 uiGridServiceV2;

	private final ProjectRepository projectRepository;

	private final UIGridColumnRepositoryV2 uiGridColumnRepositoryV2;

	public UITemplateResponse saveTemplate(UITemplatesVO payload) {

		UITemplateResponse templateResponse = new UITemplateResponse();

		try {

			UITemplatesEntityV2 templateEntity = new UITemplatesEntityV2();
			mapper.map(payload, templateEntity);
			templateEntity = templatesRepository.save(templateEntity);
			payload.setTemplateId(templateEntity.getTemplateId());
			templateResponse.setData(payload);
			templateResponse.setStatus(TenantManagerConstants.SUCCESS);

		} catch (Exception ex) {

			helper.logError(ex, templateResponse);
		}

		return templateResponse;
	}

	public UITemplateListResponse getTemplatesByPageId(Long pageId) {

		UITemplateListResponse templateListResponse = new UITemplateListResponse();

		try {

			List<UITemplatesEntityV2> templatesEntityV2s = templatesRepository.findByPageId(pageId);
			ArrayList<UITemplatesVO> templates = new ArrayList<>();

			templatesEntityV2s.forEach(templatesEntityV2 -> {

				UITemplatesVO templatesVO = getTemplate(templatesEntityV2.getTemplateId(), templatesEntityV2);
				templates.add(templatesVO);
			});

			templates.sort(Comparator.comparing(UITemplatesVO::getKey));
			templateListResponse.setData(templates);
			templateListResponse.setStatus(TenantManagerConstants.SUCCESS);

		} catch (Exception ex) {

			log.error("Template Service error {}, {}", ex.getMessage(), ex.getLocalizedMessage());
			templateListResponse.setStatus(TenantManagerConstants.FAIL);
		}

		return templateListResponse;
	}

	public UITemplateResponse getTemplateById(Long templateId) {

		UITemplateResponse templateResponse = new UITemplateResponse();

		try {

			UITemplatesEntityV2 templatesV2 = templatesRepository.findById(templateId).orElse(null);

			if (templatesV2 != null) {

				UITemplatesVO templatesVO = getTemplate(templateId, templatesV2);
				templateResponse.setData(templatesVO);
				templateResponse.setStatus(TenantManagerConstants.SUCCESS);

			} else {

				templateResponse.setStatus(TenantManagerConstants.FAIL);
			}

		} catch (Exception ex) {

			helper.logError(ex, templateResponse);
		}

		return templateResponse;
	}

	public UITemplateResponse getTemplateByKeys(UITemplateReqVO templateRequest) {

		UITemplateResponse templateResponse = new UITemplateResponse();
		ErrorResponse errorResponse = new ErrorResponse();

		try {

			List<Long> projectIdList = projectRepository.fetchProjectIdByProjectName(templateRequest.getProjectName());

			if (projectIdList.size() == 1) {

				UITemplatesEntityV2 templatesV2 = templatesRepository.fetchByKeys(projectIdList.getFirst(),
						templateRequest.getPageKey(), templateRequest.getTemplateKey()).orElse(null);

				if (templatesV2 != null) {

					Long templateId = templatesV2.getTemplateId();
					UITemplatesVO templatesVO = getTemplateDetails(templateId, templatesV2,
							templateRequest.getRoleId());
					templateResponse.setData(templatesVO);
					templateResponse.setStatus(TenantManagerConstants.SUCCESS);

				} else {

					templateResponse.setStatus(TenantManagerConstants.FAIL);
					errorResponse.setErrorMessage(
							"Templates not found for template key = " + templateRequest.getTemplateKey());
					templateResponse.setErrorResponse(errorResponse);
					log.error("Templates not found for template key {}", templateRequest.getTemplateKey());
				}

			} else {

				templateResponse.setStatus(TenantManagerConstants.FAIL);
				errorResponse.setErrorMessage(
						"Project ID not found/invalid for project name = " + templateRequest.getProjectName());
				templateResponse.setErrorResponse(errorResponse);
				log.error("Project ID not found/invalid for project name {}", templateRequest.getProjectName());
			}

		} catch (Exception ex) {

			helper.logError(ex, templateResponse);
		}

		return templateResponse;
	}

	protected void getFields(Long templateId, UITemplatesVO templatesVO) {

		List<UIFieldEntityV2> uiFieldEntityV2s = uiFieldsRepositoryV2.findByTemplateId(templateId);

		if (!uiFieldEntityV2s.isEmpty()) {

			uiFieldEntityV2s.forEach(fieldEntityV2 -> {

				UIFieldV2VO uifieldVO = new UIFieldV2VO();
				mapper.map(fieldEntityV2, uifieldVO, true);
				List<UiPermissionsEntityV2> uiPermissionsEntityV2Fields = uiPermissionRepositoryV2.findPermissionsByObjectTypeAndId(
						uifieldVO.getFieldId(), "fieldv2");
				uifieldVO.setPermissions(uiPermissionServiceV2.getUIPermissions(uiPermissionsEntityV2Fields));
				templatesVO.getFields().add(uifieldVO);
			});

			templatesVO.getFields().sort(Comparator.comparing(UIFieldV2VO::getKey));
		}
	}

	protected void getGridsAndGridColumns(Long templateId, UITemplatesVO templatesVO) {

		Long gridId = uiGridsRepositoryV2.getGridId(templateId);

		if (Objects.nonNull(gridId)) {

			UIGridV2Response gridV2Response = uiGridServiceV2.getGridById(gridId);

			templatesVO.setGrid(gridV2Response.getData());
		}
	}

	protected UITemplatesVO getTemplate(Long templateId, UITemplatesEntityV2 templatesEntityV2) {

		UITemplatesVO templatesVO = new UITemplatesVO();
		mapper.map(templatesEntityV2, templatesVO, true);
		String templateType = templatesVO.getTemplateType();

		if (("FORM").equalsIgnoreCase(templateType)) {

			templatesVO.setFields(new ArrayList<>());
			getFields(templateId, templatesVO);

		} else if (("GRID").equalsIgnoreCase(templateType)) {

			getGridsAndGridColumns(templateId, templatesVO);
		}

		List<UiPermissionsEntityV2> uiPermissionsEntityV2Templates = uiPermissionRepositoryV2.findPermissionsByObjectTypeAndId(
				templateId, "template");
		templatesVO.setPermissions(uiPermissionServiceV2.getUIPermissions(uiPermissionsEntityV2Templates));

		return templatesVO;
	}

	protected UITemplatesVO getTemplateDetails(Long templateId, UITemplatesEntityV2 templatesEntityV2, Long roleId) {

		UITemplatesVO templatesVO = new UITemplatesVO();
		mapper.map(templatesEntityV2, templatesVO, true);
		String templateType = templatesVO.getTemplateType();

		if (("FORM").equalsIgnoreCase(templateType)) {

			templatesVO.setFields(new ArrayList<>());
			getFieldsDetails(templateId, templatesVO, roleId);

		} else if (("GRID").equalsIgnoreCase(templateType)) {

			getGridsAndGridColumnsDetails(templateId, templatesVO, roleId);
		}

		if (Objects.nonNull(roleId)) {

			List<UiPermissionsEntityV2> uiPermissionsEntityV2Templates = uiPermissionRepositoryV2.listPermissionsByProjectRoleIdAndObjectIdAndObjectType(
					roleId, templateId, "template");
			templatesVO.setPermissions(uiPermissionServiceV2.getUIPermissions(uiPermissionsEntityV2Templates));
		}

		return templatesVO;
	}

	protected void getFieldsDetails(Long templateId, UITemplatesVO templatesVO, Long roleId) {

		List<UIFieldEntityV2> uiFieldEntityV2s = uiFieldsRepositoryV2.findByTemplateId(templateId);

		if (!uiFieldEntityV2s.isEmpty()) {

			uiFieldEntityV2s.forEach(fieldEntityV2 -> {

				UIFieldV2VO uifieldVO = new UIFieldV2VO();
				mapper.map(fieldEntityV2, uifieldVO, true);

				if (Objects.nonNull(roleId)) {

					List<UiPermissionsEntityV2> uiPermissionsEntityV2Fields = uiPermissionRepositoryV2.listPermissionsByProjectRoleIdAndObjectIdAndObjectType(
							roleId, uifieldVO.getFieldId(), "fieldv2");
					uifieldVO.setPermissions(uiPermissionServiceV2.getUIPermissions(uiPermissionsEntityV2Fields));
				}

				templatesVO.getFields().add(uifieldVO);
			});

			templatesVO.getFields().sort(Comparator.comparing(UIFieldV2VO::getKey));
		}
	}

	protected void getGridsAndGridColumnsDetails(Long templateId, UITemplatesVO templatesVO, Long roleId) {

		UIGridEntityV2 gridV2 = uiGridsRepositoryV2.findByTemplateId(templateId).orElse(null);

		if (gridV2 != null) {

			UIGridV2VO gridVO = new UIGridV2VO();
			mapper.map(gridV2, gridVO, true);

			if (Objects.nonNull(roleId)) {

				List<UiPermissionsEntityV2> uiPermissionsEntityV2Grids = uiPermissionRepositoryV2.listPermissionsByProjectRoleIdAndObjectIdAndObjectType(
						roleId, gridVO.getGridId(), "gridv2");
				gridVO.setPermissions(uiPermissionServiceV2.getUIPermissions(uiPermissionsEntityV2Grids));
			}

			List<UIGridColumnEntityV2> gridColumnEntity = uiGridColumnRepositoryV2.findByGridId(gridVO.getGridId());

			if (!gridColumnEntity.isEmpty()) {

				ArrayList<UIGridColumnV2VO> gridColumns = new ArrayList<>();

				gridColumnEntity.forEach(columnEntity -> {

					UIGridColumnV2VO gridColumn = new UIGridColumnV2VO();
					mapper.map(columnEntity, gridColumn, true);

					if (Objects.nonNull(roleId)) {

						List<UiPermissionsEntityV2> uiPermissionsEntityV2Columns = uiPermissionRepositoryV2.listPermissionsByProjectRoleIdAndObjectIdAndObjectType(
								roleId, columnEntity.getGridColumnId(), "columnv2");
						gridColumn.setPermissions(uiPermissionServiceV2.getUIPermissions(uiPermissionsEntityV2Columns));
					}

					gridColumns.add(gridColumn);
				});

				gridColumns.sort(Comparator.comparing(UIGridColumnV2VO::getKey));
				gridVO.setGridColumns(gridColumns);
			}

			templatesVO.setGrid(gridVO);
		}
	}

}
