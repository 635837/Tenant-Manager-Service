package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.ConfigDataVO;
import com.mars.tenantmanager.contract.ConfigDeleteVO;
import com.mars.tenantmanager.contract.DisplayLabelVO;
import com.mars.tenantmanager.contract.FieldNewVO;
import com.mars.tenantmanager.contract.GridColumnPropertiesVO;
import com.mars.tenantmanager.contract.GridColumnVO;
import com.mars.tenantmanager.contract.GridVO;
import com.mars.tenantmanager.contract.PageNewVO;
import com.mars.tenantmanager.contract.ProjectNewConfigurationRequest;
import com.mars.tenantmanager.contract.ProjectSaveResponse;
import com.mars.tenantmanager.contract.SectionNewVO;
import com.mars.tenantmanager.exception.OperationErrorException;
import com.mars.tenantmanager.model.TransactionsEntity;
import com.mars.tenantmanager.model.v2.DateFieldEntityV2;
import com.mars.tenantmanager.model.v2.DisplayLabelEntityV2;
import com.mars.tenantmanager.model.v2.FieldEntityV2;
import com.mars.tenantmanager.model.v2.GridColumnEntityV2;
import com.mars.tenantmanager.model.v2.GridColumnPropertiesEntityV2;
import com.mars.tenantmanager.model.v2.GridEntityV2;
import com.mars.tenantmanager.model.v2.PageEntityV2;
import com.mars.tenantmanager.model.v2.SectionEntityV2;
import com.mars.tenantmanager.repository.TransactionsRepository;
import com.mars.tenantmanager.repository.v2.DateFieldRepositoryV2;
import com.mars.tenantmanager.repository.v2.DisplayLabelRepositoryV2;
import com.mars.tenantmanager.repository.v2.FieldRepositoryV2;
import com.mars.tenantmanager.repository.v2.GridColumnPropertiesRepositoryV2;
import com.mars.tenantmanager.repository.v2.GridColumnRepositoryV2;
import com.mars.tenantmanager.repository.v2.GridRepositoryV2;
import com.mars.tenantmanager.repository.v2.PageRepositoryV2;
import com.mars.tenantmanager.repository.v2.SectionRepositoryV2;
import com.mars.tenantmanager.repository.v2.UiPermissionRepositoryV2;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.maximus.mars.contract.BaseResponse;
import com.maximus.mars.contract.ErrorResponse;
import jakarta.persistence.NonUniqueResultException;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

@Transactional(propagation = Propagation.REQUIRED, noRollbackFor = { Exception.class, OperationErrorException.class,
		IncorrectResultSizeDataAccessException.class, NonUniqueResultException.class })
@Service
@Slf4j
@RequiredArgsConstructor
public class ProjectConfigUploadService {

	private final PageRepositoryV2 pageRepositoryV2;

	private final SectionRepositoryV2 sectionRepositoryV2;

	private final DisplayLabelRepositoryV2 displayLabelRepositoryV2;

	private final UiPermissionRepositoryV2 uiPermissionRepositoryV2;

	private final FieldRepositoryV2 fieldRepositoryV2;

	private final DateFieldRepositoryV2 dateFieldRepositoryV2;

	private final GridRepositoryV2 gridRepositoryV2;

	private final GridColumnRepositoryV2 gridColumnRepositoryV2;

	private final TransactionsRepository transactionsRepository;

	private final GridColumnPropertiesRepositoryV2 gridColumnPropertiesRepositoryV2;

	static final String PAGE = " page ";

	static final String SECTION = " section ";

	static final String FIELD = " field ";

	static final String GRID = " grid ";

	static final String COLUMN = " column ";

	static final String LABEL = " label ";

	public ProjectSaveResponse uploadProjectConfig(ProjectNewConfigurationRequest projectRequest,
			ProjectSaveResponse projectSaveResponse, String correlationId) {

		try {

			if (projectRequest.getPages() != null && !projectRequest.getPages().isEmpty()) {

				Set<String> duplicatePages = getDuplicates(projectRequest.getPages(), PageNewVO::getKey);

				if (duplicatePages.isEmpty()) {

					projectRequest.getPages().parallelStream().forEach(pageNewVO -> {

						Set<String> duplicateSections = findDuplicateSections(pageNewVO.getSections());

						if (duplicateSections.isEmpty()) {

							log.info("page key {} ", pageNewVO.getKey());
							configurePageObjects(pageNewVO, projectRequest.getProjectId(), correlationId,
									projectSaveResponse);

						} else {

							String msg = "Upload failed. Duplicate section key found in the file " + pageNewVO.getKey()
									+ " page" + duplicateSections + " section";
							log.info(msg);
							setStatusToFail(msg, projectSaveResponse);

							throw new OperationErrorException(msg);
						}
					});

				} else {

					String msg = "Upload Failed. Duplicate Page Key found in the file " + duplicatePages + " page";
					log.info(msg);
					setStatusToFail(msg, projectSaveResponse);

					throw new OperationErrorException(msg);
				}

				updateTransactionStatus(correlationId, TenantManagerConstants.SUCCESS,
						TenantManagerConstants.FILE_UPLOAD_SUCCESS);
			}

		} catch (Exception ex) {

			log.error("Exception occurred during uploadConfig ", ex);
			updateTransactionStatus(correlationId, TenantManagerConstants.FAIL, ex.getMessage());
		}

		return projectSaveResponse;
	}

	private void setStatusToFail(String msg, ProjectSaveResponse projectSaveResponse) {

		ErrorResponse errorResponse = new ErrorResponse();
		errorResponse.setErrorMessage(msg);
		projectSaveResponse.setErrorResponse(errorResponse);
		projectSaveResponse.setStatus(TenantManagerConstants.FAIL);

	}

	@SneakyThrows
	private void configurePageObjects(PageNewVO pageVo, Long projectId, String correlationId,
			ProjectSaveResponse projectSaveResponse) {

		try {

			Optional<PageEntityV2> pageEntity = pageRepositoryV2.findByProjectIdAndKey(projectId, pageVo.getKey());
			PageEntityV2 pageEntityV2;

			if (pageEntity.isPresent()) {

				pageEntityV2 = pageEntity.get();

			} else {

				pageEntityV2 = new PageEntityV2();
				pageEntityV2.setProjectId(projectId);
			}

			pageEntityV2.setCorrelationId(pageVo.getCorrelationId());
			pageEntityV2.setKey(pageVo.getKey());
			pageEntityV2.setName(pageVo.getName());

			pageRepositoryV2.save(pageEntityV2);

			final PageEntityV2 pageEntityV2C = pageEntityV2;
			log.info(" Sections {} ", (pageVo.getSections() != null ? pageVo.getSections().size() : 0));

			if (pageVo.getSections() != null && !pageVo.getSections().isEmpty()) {

				pageVo.getSections().parallelStream().forEach(sectionNewVO -> {

					log.info("Processing section {}", sectionNewVO.getKey());
					configureSectionObjects(sectionNewVO, pageEntityV2C, pageVo, correlationId, projectSaveResponse);
				});
			}

			log.info("Completed page save {}", pageEntityV2.getKey());

		} catch (Exception e) {

			updateTransactionStatus(correlationId, TenantManagerConstants.FAIL, e.getMessage());
		}

	}

	@SneakyThrows
	private void configureSectionObjects(SectionNewVO sectionVo, PageEntityV2 pageEntity, PageNewVO pageVo,
			String correlationId, ProjectSaveResponse projectSaveResponse) {

		try {

			Optional<SectionEntityV2> sectionEntityDb = sectionRepositoryV2.findByPageIdAndKey(pageEntity.getPageId(),
					sectionVo.getKey());
			SectionEntityV2 sectionEntityV2;

			if (sectionEntityDb.isPresent()) {

				sectionEntityV2 = sectionEntityDb.get();

			} else {

				sectionEntityV2 = new SectionEntityV2();
				sectionEntityV2.setKey(sectionVo.getKey());
				sectionEntityV2.setName(sectionVo.getName());
				sectionEntityV2.setIcon(sectionVo.getIcon());
			}

			sectionEntityV2.setPageId(pageEntity.getPageId());
			sectionEntityV2.setIcon(sectionVo.getIcon());

			sectionRepositoryV2.save(sectionEntityV2);

			final SectionEntityV2 sectionEntityV2C = sectionEntityV2;

			if (sectionVo.getLabels() != null && !sectionVo.getLabels().isEmpty()) {

				Set<String> duplicateLabels = findDuplicateLabels(sectionVo.getLabels());

				if (duplicateLabels.isEmpty()) {

					sectionVo.getLabels().parallelStream().forEach(label -> {

						Optional<DisplayLabelEntityV2> bySectionIdAndLanguageCode = displayLabelRepositoryV2.findBySectionIdAndLanguageCode(
								sectionEntityV2C.getSectionId(), label.getLanguageCode());
						DisplayLabelEntityV2 displayLabelEntityV2;

						if (bySectionIdAndLanguageCode.isPresent()) {

							displayLabelEntityV2 = bySectionIdAndLanguageCode.get();

						} else {

							displayLabelEntityV2 = new DisplayLabelEntityV2();
							displayLabelEntityV2.setSectionId(sectionEntityV2C.getSectionId());
						}

						displayLabelEntityV2.setValue(label.getValue());
						displayLabelEntityV2.setLanguageCode(label.getLanguageCode());

						displayLabelRepositoryV2.save(displayLabelEntityV2);
					});

				} else {

					String msg = "Upload failed. Duplicate Labels found in the file " + pageVo.getKey() + PAGE
							+ sectionVo.getKey() + SECTION + duplicateLabels + LABEL;
					log.info(msg);
					setStatusToFail(msg, projectSaveResponse);

					throw new OperationErrorException(msg);
				}
			}

			configureFieldsAndGrids(sectionVo, sectionEntityV2C, correlationId, pageVo, projectSaveResponse);

		} catch (Exception e) {

			updateTransactionStatus(correlationId, TenantManagerConstants.FAIL, e.getMessage());
		}

	}

	private void configureFieldsAndGrids(SectionNewVO sectionVo, SectionEntityV2 sectionEntityV2C, String correlationId,
			PageNewVO pageVo, ProjectSaveResponse projectSaveResponse) {

		if (sectionVo.getFields() != null && !sectionVo.getFields().isEmpty()) {

			Set<String> duplicateFields = getDuplicates(sectionVo.getFields(), FieldNewVO::getKey);

			if (duplicateFields.isEmpty()) {

				sectionVo.getFields().parallelStream().forEach(
						fieldVo -> configureFieldObjects(fieldVo, sectionEntityV2C, correlationId, pageVo,
								projectSaveResponse, sectionVo));

			} else {

				String msg = "Upload failed. Duplicate fields found in the file " + pageVo.getKey() + PAGE
						+ sectionVo.getKey() + SECTION + duplicateFields + FIELD;
				log.info(msg);
				setStatusToFail(msg, projectSaveResponse);

				throw new OperationErrorException(msg);
			}
		}

		if (sectionVo.getGrids() != null && !sectionVo.getGrids().isEmpty()) {

			Set<String> duplicateGrids = getDuplicates(sectionVo.getGrids(), GridVO::getKey);

			if (duplicateGrids.isEmpty()) {

				sectionVo.getGrids().parallelStream().forEach(
						gridVo -> configureGridObjects(gridVo, sectionEntityV2C, correlationId, pageVo, sectionVo,
								projectSaveResponse));

			} else {

				String msg =
						"Upload failed. Duplicate grid found in the file " + pageVo.getKey() + PAGE + sectionVo.getKey()
								+ SECTION + duplicateGrids + GRID;
				log.info(msg);
				setStatusToFail(msg, projectSaveResponse);

				throw new OperationErrorException(msg);
			}
		}
	}

	private void configureFieldObjects(FieldNewVO fieldVo, SectionEntityV2 sectionEntity, String correlationId,
			PageNewVO pageNewVO, ProjectSaveResponse projectSaveResponse, SectionNewVO sectionVo) {

		log.info("Processing field {} ", fieldVo);

		try {

			if (sectionEntity != null && sectionEntity.getSectionId() != null) {

				Optional<FieldEntityV2> fieldEntityDb = fieldRepositoryV2.findBySectionIdAndKey(
						sectionEntity.getSectionId(), fieldVo.getKey());
				FieldEntityV2 fieldEntityV2;

				fieldEntityV2 = fieldEntityDb.orElseGet(FieldEntityV2::new);

				fieldEntityV2.setMaskField(fieldVo.getMaskField());
				fieldEntityV2.setFieldDataType(fieldVo.getFieldDataType());
				fieldEntityV2.setType(fieldVo.getType());
				fieldEntityV2.setDataFormat(fieldVo.getDataFormat());
				fieldEntityV2.setKey(fieldVo.getKey());
				fieldEntityV2.setCorrelationId(fieldVo.getCorrelationId());
				fieldEntityV2.setFormatErrorMsg(fieldVo.getFormatErrorMsg());
				fieldEntityV2.setHelperText(fieldVo.getHelperText());
				fieldEntityV2.setIcon(fieldVo.getIcon());
				fieldEntityV2.setMinLengthErrorMsg(fieldVo.getMinLengthErrorMsg());
				fieldEntityV2.setMinLength(fieldVo.getMinLength());
				fieldEntityV2.setMaxLength(fieldVo.getMaxLength());
				fieldEntityV2.setName(fieldVo.getName());
				fieldEntityV2.setRequiredErrorMsg(fieldVo.getRequiredErrorMsg());
				fieldEntityV2.setRequired(fieldVo.getRequired());
				fieldEntityV2.setDependentFields(fieldVo.getDependentFields());
				fieldEntityV2.setRequiredIfValueEntered(fieldVo.getRequiredIfValueEntered());
				fieldEntityV2.setSectionId(sectionEntity.getSectionId());

				fieldRepositoryV2.save(fieldEntityV2);

				final FieldEntityV2 fieldEntityV2C = fieldEntityV2;

				if (fieldVo.getLabels() != null && !fieldVo.getLabels().isEmpty()) {

					Set<String> duplicateLabels = findDuplicateLabels(fieldVo.getLabels());

					if (duplicateLabels.isEmpty()) {

						configureDisplayLabel(fieldVo, fieldEntityV2C);

					} else {

						String msg = "Upload failed. Duplicate Labels found in the file " + pageNewVO.getKey() + PAGE
								+ sectionVo.getKey() + SECTION + fieldVo.getKey() + FIELD + duplicateLabels + LABEL;
						log.info(msg);
						setStatusToFail(msg, projectSaveResponse);

						throw new OperationErrorException(msg);
					}
				}

				configureDateConfig(fieldVo, fieldEntityV2C);
			}

		} catch (Exception ex) {

			updateTransactionStatus(correlationId, TenantManagerConstants.FAIL, ex.getMessage());
		}

	}

	private void configureDisplayLabel(FieldNewVO fieldVo, FieldEntityV2 fieldEntityV2C) {

		fieldVo.getLabels().forEach(label -> {

			Optional<DisplayLabelEntityV2> byFieldIdAndLanguageCode = displayLabelRepositoryV2.findByFieldIdAndLanguageCode(
					fieldEntityV2C.getFieldId(), label.getLanguageCode());
			DisplayLabelEntityV2 displayLabelEntityV2;

			if (byFieldIdAndLanguageCode.isPresent()) {

				displayLabelEntityV2 = byFieldIdAndLanguageCode.get();

			} else {

				displayLabelEntityV2 = new DisplayLabelEntityV2();
				displayLabelEntityV2.setFieldId(fieldEntityV2C.getFieldId());
			}

			displayLabelEntityV2.setValue(label.getValue());
			displayLabelEntityV2.setLanguageCode(label.getLanguageCode());
			displayLabelEntityV2.setAdditionalLabel(label.getAdditionalLabel());

			displayLabelRepositoryV2.save(displayLabelEntityV2);
		});
	}

	private void configureDateConfig(FieldNewVO fieldVo, FieldEntityV2 fieldEntityV2C) {

		if (fieldVo.getDateConfig() != null && !fieldVo.getDateConfig().isEmpty()) {

			fieldVo.getDateConfig().forEach(dateFieldVO -> {

				Optional<DateFieldEntityV2> dateFieldEntityO = dateFieldRepositoryV2.findByFieldId(
						fieldEntityV2C.getFieldId());
				DateFieldEntityV2 dateFieldEntityV2;

				dateFieldEntityV2 = dateFieldEntityO.orElseGet(DateFieldEntityV2::new);

				dateFieldEntityV2.setFieldId(fieldEntityV2C.getFieldId());
				dateFieldEntityV2.setCorrelationId(dateFieldVO.getCorrelationId());
				dateFieldEntityV2.setDateDisplayFormat(dateFieldVO.getDateDisplayFormat());
				dateFieldEntityV2.setDisableFuture(dateFieldVO.getDisableFuture());
				dateFieldEntityV2.setFutureDateMessage(dateFieldVO.getFutureDateMessage());
				dateFieldEntityV2.setInvalidDateMessage(dateFieldVO.getInvalidDateMessage());
				dateFieldEntityV2.setKeyboardInput(dateFieldVO.getKeyboardInput());
				dateFieldEntityV2.setMaskable(dateFieldVO.getMaskable());
				dateFieldEntityV2.setMaskValue(dateFieldVO.getMaskValue());
				dateFieldEntityV2.setMaxDateErrorMessage(dateFieldVO.getMaxDateErrorMessage());
				dateFieldEntityV2.setMinDateErrorMessage(dateFieldVO.getMinDateErrorMessage());
				dateFieldEntityV2.setMinimumDate(dateFieldVO.getMinimumDate());
				dateFieldEntityV2.setMaximumDate(dateFieldVO.getMaximumDate());
				dateFieldEntityV2.setPastDateMessage(dateFieldVO.getPastDateMessage());
				dateFieldEntityV2.setDisablePast(dateFieldVO.getDisablePast());

				dateFieldRepositoryV2.save(dateFieldEntityV2);
			});
		}
	}

	private void configureGridObjects(GridVO gridVo, SectionEntityV2 sectionEntity, String correlationId,
			PageNewVO pageNewVO, SectionNewVO sectionVo, ProjectSaveResponse projectSaveResponse) {

		log.info("Processing grid {}", gridVo);

		try {

			if (sectionEntity != null && sectionEntity.getSectionId() != null) {

				Optional<GridEntityV2> gridEntityV2db = gridRepositoryV2.findBySectionIdAndKey(
						sectionEntity.getSectionId(), gridVo.getKey());
				GridEntityV2 gridEntityV2 = gridEntityV2db.orElseGet(GridEntityV2::new);

				gridEntityV2.setName(gridVo.getName());
				gridEntityV2.setKey(gridVo.getKey());
				gridEntityV2.setSectionId(sectionEntity.getSectionId());

				gridRepositoryV2.save(gridEntityV2);

				if (gridVo.getColumns() != null && !gridVo.getColumns().isEmpty()) {

					Set<String> duplicateColumns = findDuplicateColumns(gridVo.getColumns());

					if (duplicateColumns.isEmpty()) {

						configureGridColumns(gridVo, gridEntityV2);

					} else {

						String msg = "Upload failed. Duplicate columns found in the file " + pageNewVO.getKey() + PAGE
								+ sectionVo.getKey() + SECTION + gridVo.getKey() + GRID + duplicateColumns + COLUMN;
						log.info(msg);
						setStatusToFail(msg, projectSaveResponse);

						throw new OperationErrorException(msg);
					}
				}
			}

		} catch (Exception ex) {

			updateTransactionStatus(correlationId, TenantManagerConstants.FAIL, ex.getMessage());
		}

	}

	private void configureGridColumns(GridVO gridVo, GridEntityV2 gridEntityV2C) {

		gridVo.getColumns().forEach(column -> {

			Optional<GridColumnEntityV2> gridColumnEntityV2Db = gridColumnRepositoryV2.findByGridIdAndUniqueKey(
					gridEntityV2C.getGridId(), column.getUniqueKey());
			GridColumnEntityV2 gridColumnEntityV2 = gridColumnEntityV2Db.orElseGet(GridColumnEntityV2::new);

			gridColumnEntityV2.setGridId(gridEntityV2C.getGridId());
			gridColumnEntityV2.setColumnPosition(column.getColumnPosition());
			gridColumnEntityV2.setColumnLabel(column.getColumnLabel());
			gridColumnEntityV2.setClickable(column.getClickable());
			gridColumnEntityV2.setSeparator(column.getSeparator());
			gridColumnEntityV2.setSortOrder(column.getSortOrder());
			gridColumnEntityV2.setType(column.getType());
			gridColumnEntityV2.setUniqueKey(column.getUniqueKey());

			gridColumnRepositoryV2.save(gridColumnEntityV2);

			List<GridColumnPropertiesVO> gridColumnProperties = column.getProperties();

			if (gridColumnProperties != null && !gridColumnProperties.isEmpty()) {

				gridColumnProperties.forEach(
						columnProperty -> saveGridColumnProperty(gridColumnEntityV2, columnProperty));
			}
		});
	}

	protected void saveGridColumnProperty(GridColumnEntityV2 gridColumnEntityV2C,
			GridColumnPropertiesVO columnProperty) {

		if (StringUtils.isNotBlank(columnProperty.getValue())) {

			Optional<GridColumnPropertiesEntityV2> gridColumnPropertiesEntityV2db = gridColumnPropertiesRepositoryV2.findByGridColumnIdAndValue(
					gridColumnEntityV2C.getGridColumnId(), columnProperty.getValue());
			GridColumnPropertiesEntityV2 gridColumnPropertiesEntityV2 = gridColumnPropertiesEntityV2db.orElseGet(
					GridColumnPropertiesEntityV2::new);

			gridColumnPropertiesEntityV2.setGridColumnId(gridColumnEntityV2C.getGridColumnId());
			gridColumnPropertiesEntityV2.setPropertyPosition(columnProperty.getPropertyPosition());
			gridColumnPropertiesEntityV2.setValue(columnProperty.getValue());

			gridColumnPropertiesRepositoryV2.save(gridColumnPropertiesEntityV2);
		}
	}

	private Set<String> findDuplicateColumns(List<GridColumnVO> columns) {

		Set<String> removedColumns = new HashSet<>();
		Set<String> duplicates = new HashSet<>();

		columns.forEach(column -> {

			if (!removedColumns.add(column.getUniqueKey())) {

				duplicates.add(column.getUniqueKey());
			}
		});

		return duplicates;
	}

	private Set<String> findDuplicateSections(List<SectionNewVO> sections) {

		Set<String> removedSections = new HashSet<>();

		final Set<String> duplicateSections = new HashSet<>();

		sections.forEach(section -> {

			if (!removedSections.add(section.getKey())) {

				duplicateSections.add(section.getKey());
			}
		});

		return duplicateSections;
	}

	private <T> Set<String> getDuplicates(List<T> fields, Function<T, String> keyExtractor) {

		Set<String> items = new HashSet<>();
		Set<String> duplicates = new HashSet<>();

		fields.forEach(field -> {

			String item = keyExtractor.apply(field);
			if (!items.add(item)) {

				duplicates.add(item);
			}
		});

		return duplicates;
	}

	private Set<String> findDuplicateLabels(List<DisplayLabelVO> labels) {

		Set<String> removedLabels = new HashSet<>();
		Set<String> duplicateLabels = new HashSet<>();

		labels.forEach(label -> {

			if (!removedLabels.add(label.getLanguageCode())) {

				duplicateLabels.add(label.getLanguageCode());
			}
		});

		return duplicateLabels;
	}

	private void updateTransactionStatus(String correlationId, String status, String message) {

		TransactionsEntity transactionsEntity = transactionsRepository.getTransactionDetails(correlationId,
				TenantManagerConstants.TRANSACTION_TYPE_UPLOAD).orElse(null);
		log.info("message {} ", message);

		if (transactionsEntity != null) {

			transactionsEntity.setStatus(status);
			transactionsEntity.setMessage(message);

			transactionsRepository.save(transactionsEntity);
		}
	}

	public BaseResponse deleteConfig(ConfigDeleteVO configDeleteVO) {

		BaseResponse baseResponse = new BaseResponse();

		if (configDeleteVO != null) {

			if (configDeleteVO.getTransactionType().equals(TenantManagerConstants.TRANSACTION_TYPE_FIELD)) {

				deleteField(configDeleteVO, baseResponse);
			}

			if (configDeleteVO.getTransactionType().equals(TenantManagerConstants.TRANSACTION_TYPE_COLUMN)) {

				deleteGridColumn(configDeleteVO, baseResponse);
			}

			if (configDeleteVO.getTransactionType().equals(TenantManagerConstants.TRANSACTION_TYPE_GRID)) {

				deleteGrid(configDeleteVO, baseResponse);
			}

			if (configDeleteVO.getTransactionType().equals(TenantManagerConstants.TRANSACTION_TYPE_SECTION)) {

				deleteSection(configDeleteVO, baseResponse);
			}

			if (configDeleteVO.getTransactionType().equals(TenantManagerConstants.TRANSACTION_TYPE_PAGE)) {

				deletePage(configDeleteVO, baseResponse);
			}
		}

		return baseResponse;
	}

	private void deletePage(ConfigDeleteVO configDeleteVO, BaseResponse baseResponse) {

		boolean status = false;
		int count = 0;
		Set<String> errorList = new HashSet<>();

		for (ConfigDataVO configData : configDeleteVO.getConfigData()) {

			PageEntityV2 pageEntityV2 = pageRepositoryV2.findByKeysAndProjectId(configData.getPageKey(),
					configDeleteVO.getProjectId()).orElse(null);

			if (pageEntityV2 != null) {

				deleteSectionFromPage(pageEntityV2);
				uiPermissionRepositoryV2.deleteByObjectIdAndType(pageEntityV2.getPageId(),
						TenantManagerConstants.TRANSACTION_TYPE_PAGE);
				pageRepositoryV2.deleteByPageId(pageEntityV2.getPageId());
				baseResponse.setStatus(TenantManagerConstants.SUCCESS);
				status = true;
			}

			if (!status) {

				count++;
				errorList.add(configData.getPageKey());
			}
		}

		if (count > 0) {

			errorResponse(baseResponse, errorList);
		}

	}

	private void deleteSectionFromPage(PageEntityV2 pageEntityV2) {

		for (SectionEntityV2 sectionEntityV2 : sectionRepositoryV2.findByPageId(pageEntityV2.getPageId())) {

			deleteGridsAndFields(sectionEntityV2);
			deleteSectionUIPermissions(sectionEntityV2);
		}
	}

	private void deleteSection(ConfigDeleteVO configDeleteVO, BaseResponse baseResponse) {

		boolean status = false;
		int count = 0;
		Set<String> errorList = new HashSet<>();

		for (ConfigDataVO configData : configDeleteVO.getConfigData()) {

			SectionEntityV2 sectionEntity = sectionRepositoryV2.findByKeysAndProjectId(configData.getPageKey(),
					configData.getSectionKey(), configDeleteVO.getProjectId()).orElse(null);

			if (sectionEntity != null) {

				deleteGridsAndFields(sectionEntity);
				deleteSectionUIPermissions(sectionEntity);
				baseResponse.setStatus(TenantManagerConstants.SUCCESS);
				status = true;
			}

			if (!status) {

				count++;
				errorList.add(configData.getSectionKey());
			}
		}

		if (count > 0) {

			errorResponse(baseResponse, errorList);
		}

	}

	private void deleteGridsAndFields(SectionEntityV2 sectionEntity) {

		for (GridEntityV2 gridEntity : gridRepositoryV2.findBySectionId(sectionEntity.getSectionId())) {

			deleteGridColumnsFromGrid(gridEntity);
			deleteGridEntityAndUIPermission(gridEntity);
		}

		for (FieldEntityV2 fieldEntity : fieldRepositoryV2.findBySectionId(sectionEntity.getSectionId())) {

			deleteFieldFromDB(fieldEntity);
		}
	}

	private void deleteGridEntityAndUIPermission(GridEntityV2 gridEntity) {

		uiPermissionRepositoryV2.deleteByObjectIdAndType(gridEntity.getGridId(),
				TenantManagerConstants.TRANSACTION_TYPE_GRID);

		gridRepositoryV2.deleteByGridId(gridEntity.getGridId());
	}

	private void deleteSectionUIPermissions(SectionEntityV2 sectionEntity) {

		uiPermissionRepositoryV2.deleteByObjectIdAndType(sectionEntity.getSectionId(),
				TenantManagerConstants.TRANSACTION_TYPE_SECTION);
		displayLabelRepositoryV2.deleteDisplayLabelForSection(sectionEntity.getSectionId());
		sectionRepositoryV2.deleteBySectionId(sectionEntity.getSectionId());
	}

	private void deleteGrid(ConfigDeleteVO configDeleteVO, BaseResponse baseResponse) {

		boolean status = false;
		int count = 0;
		Set<String> errorList = new HashSet<>();

		for (ConfigDataVO configData : configDeleteVO.getConfigData()) {

			GridEntityV2 gridEntity = gridRepositoryV2.findByKeysAndProjectId(configData.getPageKey(),
					configData.getSectionKey(), configData.getGridKey(), configDeleteVO.getProjectId()).orElse(null);

			if (gridEntity != null) {

				deleteGridColumnsFromGrid(gridEntity);
				deleteGridEntityAndUIPermission(gridEntity);
				baseResponse.setStatus(TenantManagerConstants.SUCCESS);
				status = true;
			}

			if (!status) {

				count++;
				errorList.add(configData.getGridKey());
			}
		}

		if (count > 0) {

			errorResponse(baseResponse, errorList);
		}

	}

	private void deleteGridColumnsFromGrid(GridEntityV2 gridEntity) {

		for (GridColumnEntityV2 gridColumnEntity : gridColumnRepositoryV2.findByGridId(gridEntity.getGridId())) {

			deleteGridColumnAndProperties(gridColumnEntity);
		}
	}

	private void deleteGridColumnAndProperties(GridColumnEntityV2 gridColumnEntity) {

		uiPermissionRepositoryV2.deleteByObjectIdAndType(gridColumnEntity.getGridColumnId(),
				TenantManagerConstants.TRANSACTION_TYPE_COLUMN);
		gridColumnPropertiesRepositoryV2.deleteByGridColumnId(gridColumnEntity.getGridColumnId());
		gridColumnRepositoryV2.deleteByColumnId(gridColumnEntity.getGridColumnId());
	}

	private void deleteField(ConfigDeleteVO configDeleteVO, BaseResponse baseResponse) {

		boolean status = false;
		int count = 0;
		Set<String> errorList = new HashSet<>();

		for (ConfigDataVO configData : configDeleteVO.getConfigData()) {

			FieldEntityV2 fieldEntityV2 = fieldRepositoryV2.findByKeysAndProjectId(configData.getPageKey(),
					configData.getSectionKey(), configData.getFieldKey(), configDeleteVO.getProjectId()).orElse(null);

			if (fieldEntityV2 != null) {

				deleteFieldFromDB(fieldEntityV2);
				baseResponse.setStatus(TenantManagerConstants.SUCCESS);
				status = true;
			}

			if (!status) {

				count++;
				errorList.add(configData.getFieldKey());
			}
		}

		if (count > 0) {

			errorResponse(baseResponse, errorList);
		}

	}

	private void deleteFieldFromDB(FieldEntityV2 fieldEntityV2) {

		uiPermissionRepositoryV2.deleteByObjectIdAndType(fieldEntityV2.getFieldId(),
				TenantManagerConstants.TRANSACTION_TYPE_FIELD);
		displayLabelRepositoryV2.deleteDisplayLabelForField(fieldEntityV2.getFieldId());
		dateFieldRepositoryV2.deleteByFieldId(fieldEntityV2.getFieldId());
		fieldRepositoryV2.deleteByFieldId(fieldEntityV2.getFieldId());
	}

	private void errorResponse(BaseResponse baseResponse, Set<String> errorList) {

		ErrorResponse errorResponse = new ErrorResponse();
		errorResponse.setErrorMessage(TenantManagerConstants.CONFIG_DELETE_ERROR + errorList);
		baseResponse.setErrorResponse(errorResponse);
		baseResponse.setStatus(TenantManagerConstants.FAIL);

	}

	private void deleteGridColumn(ConfigDeleteVO configDeleteVO, BaseResponse baseResponse) {

		boolean status = false;
		int count = 0;
		Set<String> errorList = new HashSet<>();

		for (ConfigDataVO configData : configDeleteVO.getConfigData()) {

			GridColumnEntityV2 gridColumnEntity = gridColumnRepositoryV2.findColumnByKeysAndProjectId(
					configData.getPageKey(), configData.getSectionKey(), configData.getGridKey(),
					configData.getColumnKey(), configDeleteVO.getProjectId()).orElse(null);

			if (gridColumnEntity != null) {

				deleteGridColumnAndProperties(gridColumnEntity);
				baseResponse.setStatus(TenantManagerConstants.SUCCESS);
				status = true;
			}

			if (!status) {

				count++;
				errorList.add(configData.getColumnKey());
			}
		}

		if (count > 0) {

			errorResponse(baseResponse, errorList);
		}

	}

}
