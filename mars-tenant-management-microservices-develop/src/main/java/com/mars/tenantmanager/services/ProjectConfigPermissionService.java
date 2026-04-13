package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.ConfigResponse;
import com.mars.tenantmanager.contract.FieldNewVO;
import com.mars.tenantmanager.contract.GridColumnVO;
import com.mars.tenantmanager.contract.GridVO;
import com.mars.tenantmanager.contract.PageNewVO;
import com.mars.tenantmanager.contract.SectionConfigVO;
import com.mars.tenantmanager.contract.SectionNewVO;
import com.mars.tenantmanager.contract.UiPermissionsVO;
import com.mars.tenantmanager.model.v2.FieldEntityV2;
import com.mars.tenantmanager.model.v2.GridColumnEntityV2;
import com.mars.tenantmanager.model.v2.GridEntityV2;
import com.mars.tenantmanager.model.v2.PageEntityV2;
import com.mars.tenantmanager.model.v2.SectionEntityV2;
import com.mars.tenantmanager.model.v2.UiPermissionsEntityV2;
import com.mars.tenantmanager.repository.v2.FieldRepositoryV2;
import com.mars.tenantmanager.repository.v2.GridColumnRepositoryV2;
import com.mars.tenantmanager.repository.v2.GridRepositoryV2;
import com.mars.tenantmanager.repository.v2.PageRepositoryV2;
import com.mars.tenantmanager.repository.v2.SectionRepositoryV2;
import com.mars.tenantmanager.repository.v2.UiPermissionRepositoryV2;
import com.mars.tenantmanager.util.TMDozerMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static com.mars.tenantmanager.util.TenantManagerConstants.FAIL;
import static com.mars.tenantmanager.util.TenantManagerConstants.SUCCESS;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProjectConfigPermissionService {

	private final PageRepositoryV2 pageRepositoryV2;

	private final SectionRepositoryV2 sectionRepositoryV2;

	private final FieldRepositoryV2 fieldRepositoryV2;

	private final GridRepositoryV2 gridRepositoryV2;

	private final UiPermissionRepositoryV2 uiPermissionRepositoryV2;

	private final GridColumnRepositoryV2 gridColumnRepository;

	private final TMDozerMapper mapper;

	public ConfigResponse fetchConfiguration(Long projectId, Long permissionGroupId) {

		ConfigResponse configResponse = new ConfigResponse();
		try {
			List<PageEntityV2> pages = pageRepositoryV2.findByProjectId(projectId);
			log.info("total pages {}", pages.size());
			List<PageNewVO> pageVolist = new ArrayList<>();
			pages.forEach(pageEntityV2 -> {
				PageNewVO pageNewVO = new PageNewVO();
				mapper.map(pageEntityV2, pageNewVO, true);
				List<UiPermissionsEntityV2> uiPermissionsEntityV2s = uiPermissionRepositoryV2.listPermissionsByObjectTypeAndId(
						permissionGroupId, pageEntityV2.getPageId(), "page");
				pageNewVO.setPermissions(getUIPermissions(uiPermissionsEntityV2s));
				log.info("pages {}", pageNewVO);
				pageVolist.add(pageNewVO);
			});
			pageVolist.sort(Comparator.comparing(PageNewVO::getKey));
			log.info("pageVo list {}", pageVolist.size());
			configResponse.setPages(pageVolist);
			configResponse.setStatus(SUCCESS);
		} catch (Exception ex) {
			log.error("fetchConfiguration {}", ex.getMessage());
			configResponse.setStatus(FAIL);
		}

		return configResponse;
	}

	public ConfigResponse fetchPageConfiguration(Long pageId, Long permissionGroupId) {

		ConfigResponse configResponse = new ConfigResponse();

		try {
			List<SectionEntityV2> sectionEntityV2s = sectionRepositoryV2.findByPageId(pageId);
			List<SectionConfigVO> sectionVoList = new ArrayList<>();
			sectionEntityV2s.forEach(sectionEntityV2 -> {
				SectionConfigVO sectionConfigVO = new SectionConfigVO();
				mapper.map(sectionEntityV2, sectionConfigVO, true);
				List<UiPermissionsEntityV2> uiPermissionsEntityV2s = uiPermissionRepositoryV2.listPermissionsByObjectTypeAndId(
						permissionGroupId, sectionEntityV2.getSectionId(), "section");
				sectionConfigVO.setPermissions(getUIPermissions(uiPermissionsEntityV2s));
				sectionVoList.add(sectionConfigVO);
			});
			sectionVoList.sort(Comparator.comparing(SectionConfigVO::getKey));
			configResponse.setSections(sectionVoList);
			log.info("finished fetchPageConfiguration by page id {}", pageId);
			configResponse.setStatus(SUCCESS);
		} catch (Exception ex) {
			log.error("fetchPageConfiguration {}", ex.getMessage());
			configResponse.setStatus(FAIL);
		}

		return configResponse;

	}

	public ConfigResponse fetchSectionConfiguration(Long sectionId, Long permissionGroupId) {

		ConfigResponse configResponse = new ConfigResponse();

		try {
			Optional<SectionEntityV2> optionalSectionEntityV2 = sectionRepositoryV2.findById(sectionId);
			SectionEntityV2 sectionEntityV2 = optionalSectionEntityV2.orElse(null);
			if (sectionEntityV2 != null) {
				SectionNewVO sectionNewVO = new SectionNewVO();
				sectionNewVO.setSectionId(sectionEntityV2.getSectionId());
				sectionNewVO.setPageId(sectionEntityV2.getPageId());
				sectionNewVO.setKey(sectionEntityV2.getKey());
				sectionNewVO.setFields(new ArrayList<>());
				sectionNewVO.setGrids(new ArrayList<>());
				List<FieldEntityV2> fieldEntityV2s = fieldRepositoryV2.findBySectionId(sectionId);
				fieldEntityV2s.forEach(fieldEntityV2 -> {
					FieldNewVO fieldNewVO = new FieldNewVO();
					mapper.map(fieldEntityV2, fieldNewVO, true);
					List<UiPermissionsEntityV2> uiPermissionsEntityV2Fields = uiPermissionRepositoryV2.listPermissionsByObjectTypeAndId(
							permissionGroupId, fieldNewVO.getFieldId(), "field");
					fieldNewVO.setPermissions(getUIPermissions(uiPermissionsEntityV2Fields));
					sectionNewVO.getFields().add(fieldNewVO);
				});
				sectionNewVO.getFields().sort(Comparator.comparing(FieldNewVO::getKey));

				List<GridEntityV2> gridEntityV2s = gridRepositoryV2.findBySectionId(sectionEntityV2.getSectionId());
				gridEntityV2s.forEach(gridEntityV2 -> {
					GridVO gridVO = new GridVO();
					mapper.map(gridEntityV2, gridVO, true);
					List<UiPermissionsEntityV2> uiPermissionsEntityV2Grids = uiPermissionRepositoryV2.listPermissionsByObjectTypeAndId(
							permissionGroupId, gridEntityV2.getGridId(), "grid");
					gridVO.setPermissions(getUIPermissions(uiPermissionsEntityV2Grids));
					List<GridColumnEntityV2> columns = gridColumnRepository.findByGridId(gridEntityV2.getGridId());
					columns.forEach(gridColumnEntityV2 -> {
						GridColumnVO gridColumnVO = new GridColumnVO();
						mapper.map(gridColumnEntityV2, gridColumnVO, true);
						List<UiPermissionsEntityV2> uiPermissionsEntityV2Columns = uiPermissionRepositoryV2.listPermissionsByObjectTypeAndId(
								permissionGroupId, gridColumnEntityV2.getGridColumnId(), "column");
						gridColumnVO.setPermissions(getUIPermissions(uiPermissionsEntityV2Columns));
						gridVO.getColumns().add(gridColumnVO);
					});
					sectionNewVO.getGrids().add(gridVO);
				});
				configResponse.setFieldsAndGrid(sectionNewVO);
				configResponse.setStatus(SUCCESS);
			} else {
				configResponse.setStatus(FAIL);
			}

		} catch (Exception ex) {
			log.error("fetchSectionConfiguration {}", ex.getMessage());
			configResponse.setStatus(FAIL);
		}

		return configResponse;
	}

	List<UiPermissionsVO> getUIPermissions(List<UiPermissionsEntityV2> permissionsEntityV2List) {

		List<UiPermissionsVO> uiPermissionsVOList = new ArrayList<>();
		permissionsEntityV2List.parallelStream().forEach(uiPermissionsEntityV2 -> {
			UiPermissionsVO uiPermissionsVO = new UiPermissionsVO();
			mapper.map(uiPermissionsEntityV2, uiPermissionsVO, true);
			uiPermissionsVOList.add(uiPermissionsVO);

		});
		return uiPermissionsVOList;
	}

}
