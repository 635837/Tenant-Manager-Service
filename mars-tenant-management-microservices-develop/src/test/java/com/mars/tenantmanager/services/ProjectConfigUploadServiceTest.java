package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.ConfigDataVO;
import com.mars.tenantmanager.contract.ConfigDeleteVO;
import com.mars.tenantmanager.contract.DateFieldVO;
import com.mars.tenantmanager.contract.DisplayLabelVO;
import com.mars.tenantmanager.contract.FieldNewVO;
import com.mars.tenantmanager.contract.GridColumnPropertiesVO;
import com.mars.tenantmanager.contract.GridColumnVO;
import com.mars.tenantmanager.contract.GridVO;
import com.mars.tenantmanager.contract.PageNewVO;
import com.mars.tenantmanager.contract.ProjectNewConfigurationRequest;
import com.mars.tenantmanager.contract.ProjectSaveResponse;
import com.mars.tenantmanager.contract.SectionNewVO;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
@ActiveProfiles("test")
class ProjectConfigUploadServiceTest {

	@InjectMocks
	ProjectConfigUploadService projectConfigUploadService;

	@Mock
	private PageRepositoryV2 pageRepositoryV2;

	@Mock
	private SectionRepositoryV2 sectionRepositoryV2;

	@Mock
	private DisplayLabelRepositoryV2 displayLabelRepositoryV2;

	@Mock
	private UiPermissionRepositoryV2 uiPermissionRepositoryV2;

	@Mock
	private FieldRepositoryV2 fieldRepositoryV2;

	@Mock
	private DateFieldRepositoryV2 dateFieldRepositoryV2;

	@Mock
	private GridRepositoryV2 gridRepositoryV2;

	@Mock
	private GridColumnRepositoryV2 gridColumnRepositoryV2;

	@Mock
	private TransactionsRepository transactionsRepository;

	@Mock
	private GridColumnPropertiesRepositoryV2 gridColumnPropertiesRepositoryV2;

	@Test
	void uploadProjectConfigTest() {

		ProjectNewConfigurationRequest projectRequest = new ProjectNewConfigurationRequest();
		projectRequest.setProjectId(1L);

		List<PageNewVO> pages = new ArrayList<>();
		PageNewVO pageNewVO = new PageNewVO();
		pageNewVO.setCorrelationId("correlationID");
		pageNewVO.setKey("key");
		pageNewVO.setName("prem");

		// sections
		List<SectionNewVO> sections = new ArrayList<>();
		SectionNewVO sectionNewVO = new SectionNewVO();
		sectionNewVO.setSectionId(1L);
		sectionNewVO.setKey("sectionKey");
		sectionNewVO.setName("prem");

		// setting labels
		List<DisplayLabelVO> displayLabelList = new ArrayList<>();
		DisplayLabelVO displayLabelVO = new DisplayLabelVO();
		displayLabelVO.setDisplayLabelId(1L);
		displayLabelVO.setSectionId(1L);
		displayLabelVO.setFieldId(1L);
		displayLabelVO.setCreatedBy("createdBy");
		displayLabelVO.setCreatedOn(ZonedDateTime.now(ZoneOffset.UTC));
		displayLabelVO.setValue("values");
		displayLabelVO.setLanguageCode("ENGLISH");
		displayLabelVO.setAdditionalLabel("E");
		displayLabelList.add(displayLabelVO);

		sectionNewVO.setLabels(displayLabelList);

		// setting fields
		List<FieldNewVO> fields = new ArrayList<>();
		FieldNewVO fieldNewVO = new FieldNewVO();
		fieldNewVO.setMaskField(1L);
		fieldNewVO.setFieldDataType("dataType");
		fieldNewVO.setType("type");
		fieldNewVO.setDataFormat("dataFormat");
		fieldNewVO.setKey("fieldKey");
		fieldNewVO.setCorrelationId("fieldCorrelationId");
		fieldNewVO.setFormatErrorMsg("errorMessage");
		fieldNewVO.setHelperText("helperText");
		fieldNewVO.setIcon("Icon");
		fieldNewVO.setMinLengthErrorMsg("minLengthErrorMessage");
		fieldNewVO.setMinLength(1L);
		fieldNewVO.setMaxLength(1L);
		fieldNewVO.setName("name");
		fieldNewVO.setRequiredErrorMsg("requiredErrorMessage");
		fieldNewVO.setRequired(true);
		fieldNewVO.setDependentFields("dependentFields");
		fieldNewVO.setRequiredIfValueEntered(true);
		fields.add(fieldNewVO);

		// setting labels for Fields
		List<DisplayLabelVO> labels = new ArrayList<>();
		DisplayLabelVO displayLabelVO1 = new DisplayLabelVO();
		displayLabelVO1.setDisplayLabelId(1L);
		displayLabelVO1.setLanguageCode("LANG");
		displayLabelVO1.setAdditionalLabel("L");
		displayLabelVO1.setValue("Value");
		labels.add(displayLabelVO1);

		fieldNewVO.setLabels(labels);

		// setting date config for fields
		List<DateFieldVO> dateConfig = getDateFieldVOS();

		fieldNewVO.setDateConfig(dateConfig);

		sectionNewVO.setFields(fields);

		// setting grid for Sections
		List<GridVO> grids = new ArrayList<>();
		GridVO gridVO = new GridVO();
		gridVO.setGridId(1L);
		gridVO.setName("name");
		gridVO.setKey("Key");
		// setting columns for grids
		List<GridColumnVO> columns = new ArrayList<>();
		GridColumnVO gridColumnVO = getGridColumnVO();

		columns.add(getGridColumnVO());

		// setting properties for columns
		List<GridColumnPropertiesVO> properties = new ArrayList<>();
		properties.add(getGridColumnPropertiesVO("test"));

		gridColumnVO.setProperties(properties);
		gridVO.setColumns(columns);
		grids.add(gridVO);
		sectionNewVO.setGrids(grids);

		sections.add(sectionNewVO);
		pageNewVO.setSections(sections);
		pages.add(pageNewVO);
		projectRequest.setPages(pages);

		PageEntityV2 pageEntityV2 = new PageEntityV2();
		pageEntityV2.setPageId(1L);
		pageEntityV2.setKey("Key");
		Optional<PageEntityV2> pageEntity = Optional.of(pageEntityV2);
		when(pageRepositoryV2.findByProjectIdAndKey(Mockito.anyLong(), Mockito.anyString())).thenReturn(pageEntity);

		SectionEntityV2 sectionEntityV2 = new SectionEntityV2();
		sectionEntityV2.setSectionId(1L);
		sectionEntityV2.setPageId(1L);
		sectionEntityV2.setKey("key");
		Optional<SectionEntityV2> sectionEntity = Optional.of(sectionEntityV2);
		when(sectionRepositoryV2.findByPageIdAndKey(Mockito.anyLong(), Mockito.anyString())).thenReturn(sectionEntity);

		DisplayLabelEntityV2 displayLabelEntityV2 = new DisplayLabelEntityV2();
		displayLabelEntityV2.setFieldId(1L);
		displayLabelEntityV2.setDisplayLabelId(1L);
		Optional<DisplayLabelEntityV2> displayLabelSection = Optional.of(displayLabelEntityV2);
		when(displayLabelRepositoryV2.findBySectionIdAndLanguageCode(Mockito.anyLong(),
				Mockito.anyString())).thenReturn(displayLabelSection);

		FieldEntityV2 fieldEntityV2 = new FieldEntityV2();
		fieldEntityV2.setFieldId(1L);
		Optional<FieldEntityV2> fieldEntityDb = Optional.of(fieldEntityV2);
		when(fieldRepositoryV2.findBySectionIdAndKey(Mockito.anyLong(), Mockito.anyString())).thenReturn(fieldEntityDb);

		DisplayLabelEntityV2 displayLabelEntityV22 = new DisplayLabelEntityV2();
		displayLabelEntityV22.setFieldId(1L);
		displayLabelEntityV22.setDisplayLabelId(1L);
		Optional<DisplayLabelEntityV2> displayLabelSection2 = Optional.of(displayLabelEntityV2);
		when(displayLabelRepositoryV2.findBySectionIdAndLanguageCode(Mockito.anyLong(),
				Mockito.anyString())).thenReturn(displayLabelSection2);

		DateFieldEntityV2 dateFieldEntityV2 = new DateFieldEntityV2();
		dateFieldEntityV2.setFieldId(1L);
		Optional<DateFieldEntityV2> dateFieldEntity = Optional.of(dateFieldEntityV2);
		when(dateFieldRepositoryV2.findByFieldId(Mockito.anyLong())).thenReturn(dateFieldEntity);

		GridEntityV2 gridEntityV2 = new GridEntityV2();
		gridEntityV2.setGridId(1L);
		Optional<GridEntityV2> gridEntityV2db = Optional.of(gridEntityV2);
		when(gridRepositoryV2.findBySectionIdAndKey(Mockito.anyLong(), Mockito.anyString())).thenReturn(gridEntityV2db);

		GridColumnEntityV2 gridColumnEntityV2 = new GridColumnEntityV2();
		gridColumnEntityV2.setGridId(1L);
		gridColumnEntityV2.setGridColumnId(1L);
		Optional<GridColumnEntityV2> gridColumnEntityV2Db = Optional.of(gridColumnEntityV2);
		when(gridColumnRepositoryV2.findByGridIdAndUniqueKey(Mockito.anyLong(), Mockito.anyString())).thenReturn(
				gridColumnEntityV2Db);

		GridColumnPropertiesEntityV2 gridColumnPropertiesEntityV2 = new GridColumnPropertiesEntityV2();
		gridColumnPropertiesEntityV2.setGridColumnPropertyId(1L);
		gridColumnPropertiesEntityV2.setGridColumnId(1L);

		TransactionsEntity transactionsEntity = new TransactionsEntity();
		transactionsEntity.setTransactionId(1L);
		transactionsEntity.setStatus("SUCCESS");
		transactionsEntity.setMessage("Completed");
		when(transactionsRepository.getTransactionDetails(Mockito.anyString(), Mockito.anyString()))
				.thenReturn(Optional.of(transactionsEntity));

		ProjectSaveResponse projectSaveResponse = new ProjectSaveResponse();
		projectSaveResponse.setStatus("success");

		ProjectSaveResponse response = projectConfigUploadService.uploadProjectConfig(projectRequest,
				projectSaveResponse, "correlationId");

		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
	}

	private static List<DateFieldVO> getDateFieldVOS() {

		List<DateFieldVO> dateConfig = new ArrayList<>();
		DateFieldVO dateFieldVO = new DateFieldVO();
		dateFieldVO.setFieldId(1L);
		dateFieldVO.setCorrelationId("correlationId");
		dateFieldVO.setDateDisplayFormat("displayFormat");
		dateFieldVO.setDisableFuture(true);
		dateFieldVO.setFutureDateMessage("futureDateMessage");
		dateFieldVO.setInvalidDateMessage("InvalidDateMessage");
		dateFieldVO.setKeyboardInput(true);
		dateFieldVO.setMaskable(true);
		dateFieldVO.setMaskValue(true);
		dateFieldVO.setMaxDateErrorMessage("MaxDateErrorMessage");
		dateFieldVO.setMinDateErrorMessage("MinDateErrorMessage");
		dateFieldVO.setMinimumDate("MinimumDate");
		dateFieldVO.setMaximumDate("MaximumDate");
		dateFieldVO.setPastDateMessage("pastDateMessage");
		dateFieldVO.setDisablePast(true);

		dateConfig.add(dateFieldVO);
		return dateConfig;
	}

	@Test
	void uploadProjectConfigTestWithNegativeScenario() {

		ProjectNewConfigurationRequest projectRequest = new ProjectNewConfigurationRequest();
		projectRequest.setProjectId(1L);

		List<PageNewVO> pages = new ArrayList<>();
		PageNewVO pageNewVO = new PageNewVO();
		pageNewVO.setCorrelationId("correlationID");
		pageNewVO.setKey("key");
		pageNewVO.setName("prem");

		// sections
		List<SectionNewVO> sections = new ArrayList<>();
		SectionNewVO sectionNewVO = new SectionNewVO();
		sectionNewVO.setSectionId(1L);
		sectionNewVO.setKey("sectionKey");
		sectionNewVO.setName("prem");

		// setting labels
		List<DisplayLabelVO> displayLabelList = new ArrayList<>();
		DisplayLabelVO displayLabelVO = new DisplayLabelVO();
		displayLabelVO.setDisplayLabelId(1L);
		displayLabelVO.setSectionId(1L);
		displayLabelVO.setFieldId(1L);
		displayLabelVO.setCreatedBy("createdBy");
		displayLabelVO.setCreatedOn(ZonedDateTime.now(ZoneOffset.UTC));
		displayLabelVO.setValue("values");
		displayLabelVO.setLanguageCode("ENGLISH");
		displayLabelVO.setAdditionalLabel("E");
		displayLabelList.add(displayLabelVO);

		sectionNewVO.setLabels(displayLabelList);

		// setting fields
		List<FieldNewVO> fields = new ArrayList<>();
		FieldNewVO fieldNewVO = new FieldNewVO();
		fieldNewVO.setMaskField(1L);
		fieldNewVO.setFieldDataType("dataType");
		fieldNewVO.setType("type");
		fieldNewVO.setDataFormat("dataFormat");
		fieldNewVO.setKey("fieldKey");
		fieldNewVO.setCorrelationId("fieldCorrelationId");
		fieldNewVO.setFormatErrorMsg("errorMessage");
		fieldNewVO.setHelperText("helperText");
		fieldNewVO.setIcon("Icon");
		fieldNewVO.setMinLengthErrorMsg("minLengthErrorMessage");
		fieldNewVO.setMinLength(1L);
		fieldNewVO.setMaxLength(1L);
		fieldNewVO.setName("name");
		fieldNewVO.setRequiredErrorMsg("requiredErrorMessage");
		fieldNewVO.setRequired(true);
		fieldNewVO.setDependentFields("dependentFields");
		fieldNewVO.setRequiredIfValueEntered(true);
		fields.add(fieldNewVO);

		// setting labels for Fields
		List<DisplayLabelVO> labels = new ArrayList<>();
		DisplayLabelVO displayLabelVO1 = new DisplayLabelVO();
		displayLabelVO1.setDisplayLabelId(1L);
		displayLabelVO1.setLanguageCode("LANG");
		displayLabelVO1.setAdditionalLabel("L");
		displayLabelVO1.setValue("Value");
		labels.add(displayLabelVO1);

		fieldNewVO.setLabels(labels);

		// setting date config for fields
		List<DateFieldVO> dateConfig = getDateFieldVOS();

		fieldNewVO.setDateConfig(dateConfig);

		sectionNewVO.setFields(fields);

		// setting grid for Sections
		List<GridVO> grids = new ArrayList<>();
		GridVO gridVO = new GridVO();
		gridVO.setGridId(1L);
		gridVO.setName("name");
		gridVO.setKey("Key");
		// setting columns for grids
		List<GridColumnVO> columns = new ArrayList<>();
		GridColumnVO gridColumnVO = getGridColumnVO();

		columns.add(gridColumnVO);

		// setting properties for columns
		List<GridColumnPropertiesVO> properties = new ArrayList<>();
		properties.add(getGridColumnPropertiesVO("test"));

		gridColumnVO.setProperties(properties);
		gridVO.setColumns(columns);
		grids.add(gridVO);
		sectionNewVO.setGrids(grids);

		sections.add(sectionNewVO);
		pageNewVO.setSections(sections);
		pages.add(pageNewVO);
		projectRequest.setPages(pages);

		PageEntityV2 pageEntityV2 = new PageEntityV2();
		pageEntityV2.setPageId(1L);
		pageEntityV2.setKey("Key");
		when(pageRepositoryV2.findByProjectIdAndKey(Mockito.anyLong(), Mockito.anyString())).thenReturn(null);

		SectionEntityV2 sectionEntityV2 = new SectionEntityV2();
		sectionEntityV2.setSectionId(1L);
		sectionEntityV2.setPageId(1L);
		sectionEntityV2.setKey("key");

		DisplayLabelEntityV2 displayLabelEntityV2 = new DisplayLabelEntityV2();
		displayLabelEntityV2.setFieldId(1L);
		displayLabelEntityV2.setDisplayLabelId(1L);

		FieldEntityV2 fieldEntityV2 = new FieldEntityV2();
		fieldEntityV2.setFieldId(1L);

		DisplayLabelEntityV2 displayLabelEntityV22 = new DisplayLabelEntityV2();
		displayLabelEntityV22.setFieldId(1L);
		displayLabelEntityV22.setDisplayLabelId(1L);

		DateFieldEntityV2 dateFieldEntityV2 = new DateFieldEntityV2();
		dateFieldEntityV2.setFieldId(1L);

		GridEntityV2 gridEntityV2 = new GridEntityV2();
		gridEntityV2.setGridId(1L);

		GridColumnEntityV2 gridColumnEntityV2 = new GridColumnEntityV2();
		gridColumnEntityV2.setGridId(1L);
		gridColumnEntityV2.setGridColumnId(1L);

		GridColumnPropertiesEntityV2 gridColumnPropertiesEntityV2 = new GridColumnPropertiesEntityV2();
		gridColumnPropertiesEntityV2.setGridColumnPropertyId(1L);
		gridColumnPropertiesEntityV2.setGridColumnId(1L);

		TransactionsEntity transactionsEntity = new TransactionsEntity();
		transactionsEntity.setTransactionId(1L);
		transactionsEntity.setStatus("SUCCESS");
		transactionsEntity.setMessage("Completed");
		when(transactionsRepository.getTransactionDetails(Mockito.anyString(), Mockito.anyString())).thenReturn(
				Optional.of(transactionsEntity));

		ProjectSaveResponse projectSaveResponse = new ProjectSaveResponse();
		projectSaveResponse.setStatus("success");

		ProjectSaveResponse response = projectConfigUploadService.uploadProjectConfig(projectRequest,
				projectSaveResponse, "correlationId");

		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
	}

	@Test
	void uploadProjectConfig() {

		ProjectNewConfigurationRequest projectRequest = new ProjectNewConfigurationRequest();
		projectRequest.setProjectId(1L);

		List<PageNewVO> pages = new ArrayList<>();
		PageNewVO pageNewVO = new PageNewVO();
		pageNewVO.setCorrelationId("correlationID");
		pageNewVO.setKey("key");
		pageNewVO.setName("prem");

		PageNewVO pageNewVO1 = new PageNewVO();
		pageNewVO1.setCorrelationId("correlationID");
		pageNewVO1.setKey("key");
		pageNewVO1.setName("prem");

		// sections
		List<SectionNewVO> sections = new ArrayList<>();
		SectionNewVO sectionNewVO = new SectionNewVO();
		sectionNewVO.setSectionId(1L);
		sectionNewVO.setKey("sectionKey");
		sectionNewVO.setName("prem");

		// setting labels
		List<DisplayLabelVO> displayLabelList = new ArrayList<>();
		DisplayLabelVO displayLabelVO = new DisplayLabelVO();
		displayLabelVO.setDisplayLabelId(1L);
		displayLabelVO.setSectionId(1L);
		displayLabelVO.setFieldId(1L);
		displayLabelVO.setCreatedBy("createdBy");
		displayLabelVO.setCreatedOn(ZonedDateTime.now(ZoneOffset.UTC));
		displayLabelVO.setValue("values");
		displayLabelVO.setLanguageCode("ENGLISH");
		displayLabelVO.setAdditionalLabel("E");
		displayLabelList.add(displayLabelVO);

		sectionNewVO.setLabels(displayLabelList);

		// setting fields
		List<FieldNewVO> fields = new ArrayList<>();
		FieldNewVO fieldNewVO = new FieldNewVO();
		fieldNewVO.setMaskField(1L);
		fieldNewVO.setFieldDataType("dataType");
		fieldNewVO.setType("type");
		fieldNewVO.setDataFormat("dataFormat");
		fieldNewVO.setKey("fieldKey");
		fieldNewVO.setCorrelationId("fieldCorrelationId");
		fieldNewVO.setFormatErrorMsg("errorMessage");
		fieldNewVO.setHelperText("helperText");
		fieldNewVO.setIcon("Icon");
		fieldNewVO.setMinLengthErrorMsg("minLengthErrorMessage");
		fieldNewVO.setMinLength(1L);
		fieldNewVO.setMaxLength(1L);
		fieldNewVO.setName("name");
		fieldNewVO.setRequiredErrorMsg("requiredErrorMessage");
		fieldNewVO.setRequired(true);
		fieldNewVO.setDependentFields("dependentFields");
		fieldNewVO.setRequiredIfValueEntered(true);
		fields.add(fieldNewVO);

		// setting labels for Fields
		List<DisplayLabelVO> labels = new ArrayList<>();
		DisplayLabelVO displayLabelVO1 = new DisplayLabelVO();
		displayLabelVO1.setDisplayLabelId(1L);
		displayLabelVO1.setLanguageCode("LANG");
		displayLabelVO1.setAdditionalLabel("L");
		displayLabelVO1.setValue("Value");
		labels.add(displayLabelVO1);

		fieldNewVO.setLabels(labels);

		// setting date config for fields
		List<DateFieldVO> dateConfig = getDateFieldVOS();

		fieldNewVO.setDateConfig(dateConfig);

		sectionNewVO.setFields(fields);

		// setting grid for Sections
		List<GridVO> grids = new ArrayList<>();
		GridVO gridVO = new GridVO();
		gridVO.setGridId(1L);
		gridVO.setName("name");
		gridVO.setKey("Key");
		// setting columns for grids
		List<GridColumnVO> columns = new ArrayList<>();
		GridColumnVO gridColumnVO = getGridColumnVO();

		columns.add(gridColumnVO);

		// setting properties for columns
		List<GridColumnPropertiesVO> properties = new ArrayList<>();
		properties.add(getGridColumnPropertiesVO("test"));

		gridColumnVO.setProperties(properties);
		gridVO.setColumns(columns);
		grids.add(gridVO);
		sectionNewVO.setGrids(grids);

		sections.add(sectionNewVO);
		pageNewVO.setSections(sections);
		pages.add(pageNewVO);
		pages.add(pageNewVO1);
		projectRequest.setPages(pages);

		PageEntityV2 pageEntityV2 = new PageEntityV2();
		pageEntityV2.setPageId(1L);
		pageEntityV2.setKey("Key");

		SectionEntityV2 sectionEntityV2 = new SectionEntityV2();
		sectionEntityV2.setSectionId(1L);
		sectionEntityV2.setPageId(1L);
		sectionEntityV2.setKey("key");

		DisplayLabelEntityV2 displayLabelEntityV2 = new DisplayLabelEntityV2();
		displayLabelEntityV2.setFieldId(1L);
		displayLabelEntityV2.setDisplayLabelId(1L);

		FieldEntityV2 fieldEntityV2 = new FieldEntityV2();
		fieldEntityV2.setFieldId(1L);

		DisplayLabelEntityV2 displayLabelEntityV22 = new DisplayLabelEntityV2();
		displayLabelEntityV22.setFieldId(1L);
		displayLabelEntityV22.setDisplayLabelId(1L);

		DateFieldEntityV2 dateFieldEntityV2 = new DateFieldEntityV2();
		dateFieldEntityV2.setFieldId(1L);

		GridEntityV2 gridEntityV2 = new GridEntityV2();
		gridEntityV2.setGridId(1L);

		GridColumnEntityV2 gridColumnEntityV2 = new GridColumnEntityV2();
		gridColumnEntityV2.setGridId(1L);
		gridColumnEntityV2.setGridColumnId(1L);

		GridColumnPropertiesEntityV2 gridColumnPropertiesEntityV2 = new GridColumnPropertiesEntityV2();
		gridColumnPropertiesEntityV2.setGridColumnPropertyId(1L);
		gridColumnPropertiesEntityV2.setGridColumnId(1L);

		TransactionsEntity transactionsEntity = new TransactionsEntity();
		transactionsEntity.setTransactionId(1L);
		transactionsEntity.setStatus("SUCCESS");
		transactionsEntity.setMessage("Completed");
		when(transactionsRepository.getTransactionDetails(Mockito.anyString(), Mockito.anyString()))
				.thenReturn(Optional.of(transactionsEntity));

		ProjectSaveResponse projectSaveResponse = new ProjectSaveResponse();
		projectSaveResponse.setStatus("fail");
		ProjectSaveResponse response = projectConfigUploadService.uploadProjectConfig(projectRequest,
				projectSaveResponse, "correlationId");

		assertEquals(TenantManagerConstants.FAIL, response.getStatus());
	}

	@Test
	void deleteConfigTest() {

		ConfigDeleteVO configDeleteVO = new ConfigDeleteVO();
		configDeleteVO.setTransactionType("field");
		ConfigDataVO configDataVO = new ConfigDataVO();
		List<ConfigDataVO> configDataVOList = new ArrayList<>();
		configDeleteVO.setProjectId(1L);
		configDataVO.setFieldKey("fieldKey");
		configDataVO.setSectionKey("sectionKey");
		configDataVO.setPageKey("pageKey");
		configDataVOList.add(configDataVO);
		configDeleteVO.setConfigData(configDataVOList);
		FieldEntityV2 fieldEntityV2 = new FieldEntityV2();
		fieldEntityV2.setFieldId(1L);
		fieldEntityV2.setType("field");
		fieldEntityV2.setKey("fieldKey");
		when(fieldRepositoryV2.findByKeysAndProjectId(Mockito.anyString(), Mockito.anyString(), Mockito.anyString(),
				Mockito.any())).thenReturn(Optional.of(fieldEntityV2));
		uiPermissionRepositoryV2.deleteByObjectIdAndType(1L, "field");
		displayLabelRepositoryV2.deleteDisplayLabelForField(1L);
		dateFieldRepositoryV2.deleteByFieldId(1L);
		fieldRepositoryV2.deleteByFieldId(1L);
		BaseResponse baseResponse = projectConfigUploadService.deleteConfig(configDeleteVO);
		assertEquals(TenantManagerConstants.SUCCESS, baseResponse.getStatus());

		ConfigDeleteVO configDeleteVO1 = new ConfigDeleteVO();
		configDeleteVO1.setTransactionType("column");

		ConfigDataVO configDataVO1 = new ConfigDataVO();
		List<ConfigDataVO> configDataVOList1 = new ArrayList<>();
		configDeleteVO1.setProjectId(1L);
		configDataVO1.setSectionKey("sectionKey1");
		configDataVO1.setPageKey("pageKey1");
		configDataVO1.setGridKey("gridKey1");
		configDataVO1.setColumnKey("columnKey1");
		configDataVOList1.add(configDataVO1);
		configDeleteVO1.setConfigData(configDataVOList1);

		GridColumnEntityV2 gridColumnEntityV2 = new GridColumnEntityV2();
		gridColumnEntityV2.setGridColumnId(1L);
		gridColumnEntityV2.setType("column");
		gridColumnEntityV2.setUniqueKey("columnKey");
		when(gridColumnRepositoryV2.findColumnByKeysAndProjectId(Mockito.anyString(), Mockito.anyString(),
				Mockito.anyString(), Mockito.anyString(), Mockito.any())).thenReturn(Optional.of(gridColumnEntityV2));
		uiPermissionRepositoryV2.deleteByObjectIdAndType(1L, "column");
		gridColumnPropertiesRepositoryV2.deleteByGridColumnId(1L);
		gridColumnRepositoryV2.deleteByColumnId(1L);

		BaseResponse baseResponse1 = projectConfigUploadService.deleteConfig(configDeleteVO1);
		assertEquals(TenantManagerConstants.SUCCESS, baseResponse1.getStatus());

		ConfigDeleteVO configDeleteGrid = new ConfigDeleteVO();
		configDeleteGrid.setTransactionType("grid");

		ConfigDataVO configDataGrid = new ConfigDataVO();
		List<ConfigDataVO> configDataVOListGrid = new ArrayList<>();
		configDeleteVO1.setProjectId(1L);
		configDataGrid.setSectionKey("sectionKey1");
		configDataGrid.setPageKey("pageKey1");
		configDataGrid.setGridKey("gridKey1");
		configDataVOListGrid.add(configDataGrid);
		configDeleteGrid.setConfigData(configDataVOListGrid);

		GridEntityV2 gridEntityV2 = new GridEntityV2();
		gridEntityV2.setGridId(1L);
		gridEntityV2.setKey("gridKey1");
		List<GridColumnEntityV2> gridColumnEntities = new ArrayList<>();
		GridColumnEntityV2 gridColumnEntityV21 = new GridColumnEntityV2();
		gridColumnEntityV21.setGridId(1L);
		gridColumnEntityV21.setUniqueKey("gridColumnKey1");
		gridColumnEntities.add(gridColumnEntityV21);
		when(gridColumnRepositoryV2.findByGridId(Mockito.anyLong())).thenReturn(gridColumnEntities);
		when(gridRepositoryV2.findByKeysAndProjectId(Mockito.anyString(), Mockito.anyString(), Mockito.anyString(),
				Mockito.any())).thenReturn(Optional.of(gridEntityV2));
		uiPermissionRepositoryV2.deleteByObjectIdAndType(1L, "grid");
		gridRepositoryV2.deleteByGridId(1L);

		BaseResponse baseResponse2 = projectConfigUploadService.deleteConfig(configDeleteGrid);
		assertEquals(TenantManagerConstants.SUCCESS, baseResponse2.getStatus());

		ConfigDeleteVO configDeleteSection = new ConfigDeleteVO();
		configDeleteSection.setTransactionType("section");

		ConfigDataVO configDataSection = new ConfigDataVO();
		List<ConfigDataVO> configDataVOListSection = new ArrayList<>();
		configDeleteSection.setProjectId(1L);
		configDataSection.setSectionKey("sectionKey3");
		configDataSection.setPageKey("pageKey3");
		configDataVOListSection.add(configDataSection);
		configDeleteSection.setConfigData(configDataVOListSection);

		SectionEntityV2 sectionEntity = new SectionEntityV2();
		sectionEntity.setSectionId(1L);
		sectionEntity.setKey("sectionKey");
		List<GridEntityV2> gridEntities = new ArrayList<>();
		GridEntityV2 gridEntityV21 = new GridEntityV2();
		gridEntityV21.setGridId(1L);
		gridEntityV21.setKey("gridKey1");
		gridEntities.add(gridEntityV21);

		List<FieldEntityV2> fieldEntities = new ArrayList<>();
		FieldEntityV2 fieldEntityV21 = new FieldEntityV2();
		fieldEntityV21.setFieldId(1L);
		fieldEntityV21.setKey("fieldKey");
		fieldEntities.add(fieldEntityV21);
		when(sectionRepositoryV2.findByKeysAndProjectId(Mockito.anyString(), Mockito.anyString(),
				Mockito.any())).thenReturn(Optional.of(sectionEntity));
		uiPermissionRepositoryV2.deleteByObjectIdAndType(1L, "section");
		sectionRepositoryV2.deleteBySectionId(1L);

		when(gridRepositoryV2.findBySectionId(Mockito.any())).thenReturn(gridEntities);
		when(fieldRepositoryV2.findBySectionId(Mockito.any())).thenReturn(fieldEntities);

		projectConfigUploadService.deleteConfig(configDeleteSection);
		assertEquals(TenantManagerConstants.SUCCESS, baseResponse1.getStatus());

		ConfigDeleteVO configDeletePage = new ConfigDeleteVO();
		configDeletePage.setTransactionType("page");

		ConfigDataVO configDataPage = new ConfigDataVO();
		List<ConfigDataVO> configDataVOListPage = new ArrayList<>();
		configDeletePage.setProjectId(1L);
		configDataPage.setPageKey("pageKey3");
		configDataVOListPage.add(configDataPage);
		configDeletePage.setConfigData(configDataVOListPage);

		PageEntityV2 pageEntityV2 = new PageEntityV2();
		pageEntityV2.setPageId(1L);
		pageEntityV2.setKey("pageKey");
		List<SectionEntityV2> sectionEntityV2s = new ArrayList<>();
		SectionEntityV2 sectionEntityV2 = new SectionEntityV2();
		sectionEntityV2.setSectionId(1L);
		sectionEntityV2.setKey("sectionKey");
		sectionEntityV2s.add(sectionEntityV2);

		when(pageRepositoryV2.findByKeysAndProjectId(Mockito.anyString(), Mockito.any())).thenReturn(Optional.of(pageEntityV2));
		uiPermissionRepositoryV2.deleteByObjectIdAndType(1L, "page");
		pageRepositoryV2.deleteByPageId(1L);

		when(sectionRepositoryV2.findByPageId(Mockito.any())).thenReturn(sectionEntityV2s);

		projectConfigUploadService.deleteConfig(configDeletePage);
	}

	@Test
	void saveGridColumnPropertyTest() {

		GridColumnEntityV2 gridColumnEntityV2 = new GridColumnEntityV2();
		gridColumnEntityV2.setGridId(1L);
		gridColumnEntityV2.setGridColumnId(1L);

		projectConfigUploadService.saveGridColumnProperty(gridColumnEntityV2, getGridColumnPropertiesVO("test"));

		verify(gridColumnPropertiesRepositoryV2, times(1)).save(Mockito.any());
	}

	@Test
	void saveGridColumnPropertyIgnoreTest() {

		GridColumnEntityV2 gridColumnEntityV2 = new GridColumnEntityV2();
		gridColumnEntityV2.setGridId(1L);
		gridColumnEntityV2.setGridColumnId(1L);

		projectConfigUploadService.saveGridColumnProperty(gridColumnEntityV2, getGridColumnPropertiesVO(""));

		verify(gridColumnPropertiesRepositoryV2, never()).save(Mockito.any());
	}

	private GridColumnPropertiesVO getGridColumnPropertiesVO(String value) {

		GridColumnPropertiesVO gridColumnPropertiesVO = new GridColumnPropertiesVO();
		gridColumnPropertiesVO.setGridColumnPropertyId(1L);
		gridColumnPropertiesVO.setPropertyPosition(5);
		gridColumnPropertiesVO.setValue(value);
		return gridColumnPropertiesVO;
	}

	private GridColumnVO getGridColumnVO() {

		GridColumnVO gridColumnVO = new GridColumnVO();
		gridColumnVO.setGridId(1L);
		gridColumnVO.setGridColumnId(1L);
		Integer l = 1;
		gridColumnVO.setColumnPosition(l);
		gridColumnVO.setColumnLabel("label");
		gridColumnVO.setClickable(true);
		gridColumnVO.setSeparator("separator");
		gridColumnVO.setType("Type");
		gridColumnVO.setUniqueKey("uniqueKey");
		return gridColumnVO;
	}

}
