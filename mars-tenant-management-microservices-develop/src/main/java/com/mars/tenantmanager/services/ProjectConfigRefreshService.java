package com.mars.tenantmanager.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mars.tenantmanager.contract.CRMConfiguration;
import com.mars.tenantmanager.contract.DateFieldVO;
import com.mars.tenantmanager.contract.DisplayLabelVO;
import com.mars.tenantmanager.contract.FieldNewVO;
import com.mars.tenantmanager.contract.GridColumnPropertiesVO;
import com.mars.tenantmanager.contract.GridColumnVO;
import com.mars.tenantmanager.contract.GridVO;
import com.mars.tenantmanager.contract.PageNewVO;
import com.mars.tenantmanager.contract.RefreshResponse;
import com.mars.tenantmanager.contract.SectionNewVO;
import com.mars.tenantmanager.contract.UiPermissionsVO;
import com.mars.tenantmanager.exception.OperationErrorException;
import com.mars.tenantmanager.model.v2.DateFieldEntityV2;
import com.mars.tenantmanager.model.v2.DisplayLabelEntityV2;
import com.mars.tenantmanager.model.v2.FieldEntityV2;
import com.mars.tenantmanager.model.v2.GridColumnEntityV2;
import com.mars.tenantmanager.model.v2.GridColumnPropertiesEntityV2;
import com.mars.tenantmanager.model.v2.GridEntityV2;
import com.mars.tenantmanager.model.v2.PageEntityV2;
import com.mars.tenantmanager.model.v2.ProjectConfigEntity;
import com.mars.tenantmanager.model.v2.ProjectRoleEntityV2;
import com.mars.tenantmanager.model.v2.SectionEntityV2;
import com.mars.tenantmanager.model.v2.UiPermissionsEntityV2;
import com.mars.tenantmanager.repository.v2.DateFieldRepositoryV2;
import com.mars.tenantmanager.repository.v2.DisplayLabelRepositoryV2;
import com.mars.tenantmanager.repository.v2.FieldRepositoryV2;
import com.mars.tenantmanager.repository.v2.GridColumnPropertiesRepositoryV2;
import com.mars.tenantmanager.repository.v2.GridColumnRepositoryV2;
import com.mars.tenantmanager.repository.v2.GridRepositoryV2;
import com.mars.tenantmanager.repository.v2.PageRepositoryV2;
import com.mars.tenantmanager.repository.v2.ProjectConfigRepository;
import com.mars.tenantmanager.repository.v2.ProjectRoleRepositoryV2;
import com.mars.tenantmanager.repository.v2.SectionRepositoryV2;
import com.mars.tenantmanager.repository.v2.UiPermissionRepositoryV2;
import com.mars.tenantmanager.util.TMDozerMapper;
import com.maximus.mars.contract.ErrorResponse;
import jakarta.persistence.NonUniqueResultException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.SerializationUtils;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.mars.tenantmanager.util.TenantManagerConstants.FAIL;
import static com.mars.tenantmanager.util.TenantManagerConstants.SUCCESS;

@Transactional(propagation = Propagation.REQUIRED, noRollbackFor = { Exception.class, OperationErrorException.class,
		IncorrectResultSizeDataAccessException.class, NonUniqueResultException.class })
@Service
@Slf4j
@RequiredArgsConstructor
public class ProjectConfigRefreshService {

	private final PageRepositoryV2 pageRepoV2;

	private final SectionRepositoryV2 sectionRepoV2;

	private final DisplayLabelRepositoryV2 displayLabelRepoV2;

	private final FieldRepositoryV2 fieldRepoV2;

	private final DateFieldRepositoryV2 dateFieldRepoV2;

	private final GridRepositoryV2 gridRepoV2;

	private final GridColumnRepositoryV2 gridColumnRepoV2;

	private final GridColumnPropertiesRepositoryV2 gridColumnPropertiesRepositoryV2;

	private final UiPermissionRepositoryV2 uiPermissionRepositoryV2;

	private final ProjectRoleRepositoryV2 projectRoleRepositoryV2;

	private final ProjectConfigRepository projectConfigRepository;

	private final TMDozerMapper mapper;

	public RefreshResponse getConfigDetails(Long projectId) {

		RefreshResponse baseResponse = new RefreshResponse();
		baseResponse.setStatus(SUCCESS);
		List<String> response = new ArrayList<>();
		log.info("Retrieving info for project id {}", projectId);
		CRMConfiguration crmConfiguration = fetchProjectConfigurationDetails(projectId);
		String summary1 = getSummary(crmConfiguration);

		List<ProjectRoleEntityV2> projectRoleEntityV2s = projectRoleRepositoryV2.findByProjectId(projectId);

		projectRoleEntityV2s.forEach(projectRoleEntityV2 -> {

			try {

				Long startTime = System.currentTimeMillis();
				log.info("Generating config for role {} {} ", projectRoleEntityV2.getRoleName(),
						projectRoleEntityV2.getProjectRoleId());

				log.info("Retrieving UI permissions  for role {} {} ", projectRoleEntityV2.getRoleName(),
						projectRoleEntityV2.getProjectRoleId());
				List<UiPermissionsEntityV2> uiPermissionsEntityV2s = uiPermissionRepositoryV2.listPermissionsByProjectRoleId(
						projectRoleEntityV2.getProjectRoleId());
				log.info("Retrieved UI permissions  for role {} {} , permissions size {}",
						projectRoleEntityV2.getRoleName(), projectRoleEntityV2.getProjectRoleId(),
						uiPermissionsEntityV2s.size());

				Map<String, List<UiPermissionsVO>> uiPermissions = getUIPermissions(uiPermissionsEntityV2s);

				log.info("Converted to map ");

				CRMConfiguration roleConfiguration = SerializationUtils.clone(crmConfiguration);

				roleConfiguration.getPages().parallelStream().flatMap(page -> {

					page.setPermissions(getUIPermissions(uiPermissions, page.getPageId(), "page"));
					log.trace("Page {} , project role id {}, permissions count {}", page.getKey(),
							projectRoleEntityV2.getProjectRoleId(), page.getPermissions().size());

					return page.getSections().parallelStream();

				}).flatMap(sectionNewVO -> {

					sectionNewVO.setPermissions(
							getUIPermissions(uiPermissions, sectionNewVO.getSectionId(), "section"));
					log.trace("Section {} ,project role id {}, permissions count {}", sectionNewVO.getKey(),
							projectRoleEntityV2.getProjectRoleId(), sectionNewVO.getPermissions().size());

					return sectionNewVO.getFields().parallelStream();

				}).forEach(fieldNewVO -> {

					fieldNewVO.setPermissions(getUIPermissions(uiPermissions, fieldNewVO.getFieldId(), "field"));
					log.trace("Field {} , project role id {}, permissions count {}", fieldNewVO.getKey(),
							projectRoleEntityV2.getProjectRoleId(), fieldNewVO.getPermissions().size());
				});

				roleConfiguration.getPages().parallelStream().flatMap(page -> page.getSections().parallelStream())
						.flatMap(sectionNewVO -> sectionNewVO.getGrids().parallelStream()).forEach(gridVO -> {

							gridVO.setPermissions(getUIPermissions(uiPermissions, gridVO.getGridId(), "grid"));
							log.trace("Grid {} , project role id {}, permissions count {}", gridVO.getKey(),
									projectRoleEntityV2.getProjectRoleId(), gridVO.getPermissions().size());
						});

				roleConfiguration.getPages().parallelStream().flatMap(page -> page.getSections().parallelStream())
						.flatMap(sectionNewVO -> sectionNewVO.getGrids().parallelStream())
						.flatMap(gridVo -> gridVo.getColumns().parallelStream()).forEach(gridColumnVo -> {

							gridColumnVo.setPermissions(
									getUIPermissions(uiPermissions, gridColumnVo.getGridColumnId(), "column"));
							log.trace("gridColumnVo {} , project role id {}, permissions count {}",
									gridColumnVo.getColumnLabel(), projectRoleEntityV2.getProjectRoleId(),
									gridColumnVo.getPermissions().size());
						});

				String summary2 = getSummary(roleConfiguration);

				ObjectMapper objectMapper = new ObjectMapper();
				objectMapper.registerModule(new JavaTimeModule());
				objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

				Map<String, Object> configRefApi = new HashMap<>();
				configRefApi.put("pages", roleConfiguration.getPages());
				String crmConfigJson = objectMapper.writeValueAsString(configRefApi);

				log.trace("Final Config :  role : {} config {} ", projectRoleEntityV2.getProjectRoleId(),
						crmConfigJson.length());
				updateProject(projectId, projectRoleEntityV2.getProjectRoleId(), crmConfigJson);

				Long endTime = System.currentTimeMillis();
				response.add("Project Role :" + projectRoleEntityV2.getRoleName() + "("
						+ projectRoleEntityV2.getProjectRoleId() + ") refreshed in " + (endTime - startTime)
						+ " milli seconds. Size of json is " + crmConfigJson.length());
				response.add("summary1 = " + summary1);
				response.add("summary2 = " + summary2);

			} catch (Exception e) {

				log.error("Unable to transform into String for project role {}", projectRoleEntityV2.getProjectRoleId(),
						e);
				response.add("Project Role :" + projectRoleEntityV2.getRoleName() + "("
						+ projectRoleEntityV2.getProjectRoleId() + ") refresh failed :" + e.getMessage());
			}
		});

		baseResponse.setData(response);

		return baseResponse;
	}

	protected String getErrorString(List<String> errorList) {

		return "Failed roles - " + String.join(",", errorList);
	}

	protected String getSummary(CRMConfiguration crmConfiguration) {

		int pageCount = crmConfiguration.getPages().size();
		int sectionCount = 0;
		int gridCount = 0;
		int fieldCount = 0;
		int labelCount = 0;
		int gridColumnCount = 0;
		int propCount = 0;
		int permissionsCount = 0;
		int dateConfigCount = 0;

		for (PageNewVO page : crmConfiguration.getPages()) {

			sectionCount += page.getSections().size();
			permissionsCount += page.getPermissions().size();

			for (SectionNewVO sectionNewVO : page.getSections()) {

				gridCount += sectionNewVO.getGrids().size();
				fieldCount += sectionNewVO.getFields().size();
				labelCount += sectionNewVO.getLabels().size();
				permissionsCount += sectionNewVO.getPermissions().size();

				for (GridVO grid : sectionNewVO.getGrids()) {

					gridColumnCount += grid.getColumns().size();
					permissionsCount += grid.getPermissions().size();

					for (GridColumnVO gridColumnVO : grid.getColumns()) {

						propCount += gridColumnVO.getProperties().size();
					}
				}

				for (FieldNewVO field : sectionNewVO.getFields()) {

					labelCount += field.getLabels().size();
					dateConfigCount += field.getDateConfig().size();
					permissionsCount += field.getPermissions().size();
				}

			}
		}

		return "pageCount = " + pageCount + "sectionCount = " + sectionCount + "gridCount = " + gridCount
				+ "fieldCount = " + fieldCount + "labelCount = " + labelCount + "gridColumnCount = " + gridColumnCount
				+ "permissionsCount = " + permissionsCount + "propertyCount = " + propCount + "dateConfigCount = "
				+ dateConfigCount + "\n";
	}

	private CRMConfiguration fetchProjectConfigurationDetails(Long projectId) {

		CRMConfiguration crmConfiguration = new CRMConfiguration();

		try {

			List<PageEntityV2> pages = pageRepoV2.findByProjectId(projectId);

			pages.forEach(pageEntityV2 -> {

				PageNewVO pageVo = new PageNewVO();

				List<SectionEntityV2> sectionEntityV2s = sectionRepoV2.findByPageId(pageEntityV2.getPageId());

				sectionEntityV2s.parallelStream().forEach(sectionEntityV2 -> {

					SectionNewVO sectionNewVO = new SectionNewVO();
					mapper.map(sectionEntityV2, sectionNewVO, true);
					List<FieldEntityV2> fieldEntityV2s = fieldRepoV2.findBySectionId(sectionEntityV2.getSectionId());

					fieldEntityV2s.parallelStream().forEach(fieldEntityV2 -> {

						FieldNewVO fieldNewVO = new FieldNewVO();
						mapper.map(fieldEntityV2, fieldNewVO, true);
						List<DisplayLabelEntityV2> displayLabelEntityV2s = displayLabelRepoV2.findByFieldId(
								fieldEntityV2.getFieldId());

						displayLabelEntityV2s.forEach(displayLabelEntityV2 -> {

							DisplayLabelVO displayLabelVO = new DisplayLabelVO();
							mapper.map(displayLabelEntityV2, displayLabelVO, true);
							fieldNewVO.getLabels().add(displayLabelVO);
						});

						Optional<DateFieldEntityV2> dateFieldEntityV2 = dateFieldRepoV2.findByFieldId(
								fieldEntityV2.getFieldId());

						if (dateFieldEntityV2.isPresent()) {

							DateFieldVO dateFieldVO = new DateFieldVO();
							mapper.map(dateFieldEntityV2.get(), dateFieldVO, true);
							fieldNewVO.getDateConfig().add(dateFieldVO);
						}

						sectionNewVO.getFields().add(fieldNewVO);
					});

					List<GridEntityV2> gridEntityV2s = gridRepoV2.findBySectionId(sectionEntityV2.getSectionId());

					gridEntityV2s.parallelStream().forEach(gridEntityV2 -> {

						GridVO gridVO = new GridVO();
						mapper.map(gridEntityV2, gridVO, true);
						sectionNewVO.getGrids().add(gridVO);
					});

					sectionNewVO.getGrids().parallelStream().forEach(gridVO -> {

						List<GridColumnEntityV2> gridColumnEntityV2s = gridColumnRepoV2.findByGridId(
								gridVO.getGridId());

						gridColumnEntityV2s.forEach(gridColumnEntityV2 -> {

							GridColumnVO gridColumnVO = new GridColumnVO();
							mapper.map(gridColumnEntityV2, gridColumnVO, true);
							List<GridColumnPropertiesEntityV2> gridColumnPropertiesEntityV2s = gridColumnPropertiesRepositoryV2.findByGridColumnId(
									gridColumnVO.getGridColumnId());

							gridColumnPropertiesEntityV2s.forEach(gridColumnPropertiesEntityV2 -> {

								GridColumnPropertiesVO gridColumnPropertiesVO = new GridColumnPropertiesVO();
								mapper.map(gridColumnPropertiesEntityV2, gridColumnPropertiesVO, true);
								gridColumnVO.getProperties().add(gridColumnPropertiesVO);
							});

							gridVO.getColumns().add(gridColumnVO);
						});
					});

					List<DisplayLabelEntityV2> displayLabelEntityV2s = displayLabelRepoV2.findBySectionId(
							sectionEntityV2.getSectionId());

					displayLabelEntityV2s.parallelStream().forEach(displayLabelEntityV2 -> {

						DisplayLabelVO displayLabelVO = new DisplayLabelVO();
						mapper.map(displayLabelEntityV2, displayLabelVO, true);
						sectionNewVO.getLabels().add(displayLabelVO);
					});

					pageVo.getSections().add(sectionNewVO);
				});

				mapper.map(pageEntityV2, pageVo, true);
				crmConfiguration.getPages().add(pageVo);
			});

		} catch (Exception ex) {

			log.error("Exception in fetchProjectConfigurationDetails() -> ", ex);
			crmConfiguration.setStatus(FAIL);
			ErrorResponse errorResponse = new ErrorResponse();
			errorResponse.setErrorCode("Permissions are not set for the role.");
			log.info("error response-->> {}", errorResponse);
			crmConfiguration.setErrorResponse(errorResponse);
		}

		return crmConfiguration;
	}

	private List<UiPermissionsVO> getUIPermissions(Map<String, List<UiPermissionsVO>> map, Long objectId,
			String objectType) {

		List<UiPermissionsVO> list = map.get(objectType + "-" + objectId);

		if (list == null) {

			list = new ArrayList<>();
		}

		return list;
	}

	private Map<String, List<UiPermissionsVO>> getUIPermissions(List<UiPermissionsEntityV2> uiPermissionsEntityV2s) {

		return uiPermissionsEntityV2s.parallelStream().map(uiPermissionsEntityV2 -> {

			UiPermissionsVO uiPermissionsVO = new UiPermissionsVO();
			mapper.map(uiPermissionsEntityV2, uiPermissionsVO, true);

			return uiPermissionsVO;

		}).collect(Collectors.groupingBy(
				uiPermissionsVO -> uiPermissionsVO.getObjectType() + "-" + uiPermissionsVO.getObjectId()));
	}

	private void updateProject(Long projectId, Long roleId, String json) {

		log.info("Saving config message for project {} role id {}", projectId, roleId);

		ProjectConfigEntity projectConfigEntity = projectConfigRepository.findByProjectIdAndRoleId(projectId, roleId).orElse(null);

		if (projectConfigEntity == null) {

			projectConfigEntity = new ProjectConfigEntity();
		}

		projectConfigEntity.setProjectId(projectId);
		projectConfigEntity.setRoleId(roleId);
		projectConfigEntity.setConfiguration(json);

		projectConfigRepository.save(projectConfigEntity);
	}

}
