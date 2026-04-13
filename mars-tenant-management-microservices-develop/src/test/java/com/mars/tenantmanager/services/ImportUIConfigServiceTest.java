package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.*;
import com.mars.tenantmanager.contract.v2.*;
import com.mars.tenantmanager.model.*;
import com.mars.tenantmanager.model.v2.*;
import com.mars.tenantmanager.repository.*;
import com.mars.tenantmanager.repository.v2.*;
import com.mars.tenantmanager.util.TenantManagerConstants;
import com.maximus.mars.crm.multitenant.service.DateTimeProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;

@ExtendWith({ MockitoExtension.class })
@EnableAutoConfiguration(exclude = { FlywayAutoConfiguration.class, DataSourceAutoConfiguration.class })
@ActiveProfiles("test")
@TestPropertySource(properties = { "spring.jpa.database=mysql",
        "spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver", "spring.jpa.hibernate.ddl-auto=none" })
class ImportUIConfigServiceTest {

	@InjectMocks
	private ImportUIConfigService importUIConfigService;

	@Mock
	private PageRepository pageRepository;

	@Mock
	private SectionRepository sectionRepository;

	@Mock
	private FieldRepository fieldRepository;

	@Mock
	private GridRepository gridRepository;

	@Mock
	@SuppressWarnings("unused")
	private DisplayLabelRepository displayLabelRepository;

	@Mock
	@SuppressWarnings("unused")
	private DateFieldRepository dateFieldRepository;

	@Mock
	private GridColumnRepository gridColumnRepository;

	@Mock
	private GridColumnPropertiesRepository gridColumnPropertiesRepository;

	@Mock
	private PermissionRepository permissionRepository;

	@Mock
	@SuppressWarnings("unused")
	private UiPermissionRepository uiPermissionRepository;

	@Mock
	private ProjectRoleRepository projectRoleRepository;

	@Mock
	@SuppressWarnings("unused")
	private ProjectConfigRefreshService projectConfigRefreshService;

	@Mock
	private PageRepositoryV2 pageRepositoryV2;

	@Mock
	@SuppressWarnings("unused")
	private UITemplatesRepositoryV2 uiTemplatesRepositoryV2;

	@Mock
	private UIFieldsRepositoryV2 uiFieldsRepositoryV2;

	@Mock
	private UIGridsRepositoryV2 uiGridsRepositoryV2;

	@Mock
	private UIGridColumnRepositoryV2 uiGridColumnRepositoryV2;

	static final String PROJECT = "PROJECT";

	static final String IMPORT = "IMPORT";

	static final String TRANSACTION_ID = "TRANSACTION_ID";

	static final String CONFIG_FILE = "DEV/project178-1-project-dev-11252020-v1.json";

	MockedStatic<DateTimeProvider> mockedApp;

	@BeforeEach
	@SuppressWarnings("ResultOfMethodCallIgnored")
	void setUp() {

		mockedApp = Mockito.mockStatic(DateTimeProvider.class);
		DateTimeProvider mm = mock(DateTimeProvider.class);
		mockedApp.when(DateTimeProvider::get).thenReturn(mm);
		Mockito.lenient().when(mm.timeNow()).thenReturn(ZonedDateTime.parse("2025-03-03T10:15:30+01:00[Europe/Paris]"));
	}

	@AfterEach
	void cleanup(){
		mockedApp.close();
	}

	@Test
	void testImportUIConfig() {

		ExportConfigVO config = getExportConfigVO(PROJECT);
		List<String> roles = new ArrayList<>();
		roles.add("testPermission");

		List<PageNewVO> pageNewVOList = getPageVOList();
		Mockito.when(pageRepository.getPageByProjectId(1L)).thenReturn(getPageEntities());
		Mockito.when(permissionRepository.findByPermissionNameAndProjectId(1L, "testPermission"))
				.thenReturn(getPermissionGroupEntities());
		Mockito.when(pageRepository.save(Mockito.any(PageEntity.class))).thenReturn(getPageEntity());
		Mockito.when(sectionRepository.save(Mockito.any(SectionEntity.class))).thenReturn(getSectionEntity());
		Mockito.when(fieldRepository.save(Mockito.any(FieldEntity.class))).thenReturn(getFieldEntity());
		Mockito.when(gridRepository.save(Mockito.any(GridEntity.class))).thenReturn(getGridEntity());
		Mockito.when(gridColumnRepository.save(Mockito.any(GridColumnEntity.class))).thenReturn(getGridColumnEntity());
		Mockito.when(projectRoleRepository.getRoleNamesByProjectId(1L)).thenReturn(roles);

		importUIConfigService.importUIConfig(pageNewVOList, config);

		verify(pageRepository, atLeastOnce()).save(Mockito.any(PageEntity.class));
	}

	@Test
	void testImportColumnProperties() {

		importUIConfigService.importColumnProperties(getPropertyVO("test"), getGridColumnEntity());

		verify(gridColumnPropertiesRepository, times(1)).save(Mockito.any());
	}


	@Test
	void testImportColumnProperties_Ignore() {

		importUIConfigService.importColumnProperties(getPropertyVO(""), getGridColumnEntity());

		verify(gridColumnPropertiesRepository, never()).save(Mockito.any());
	}

	private List<PageEntity> getPageEntities() {

		List<PageEntity> pageEntities = new ArrayList<>();
		pageEntities.add(getPageEntity());

		return pageEntities;
	}


	private ExportConfigVO getExportConfigVO(String project) {

		ExportConfigVO config = new ExportConfigVO();
		config.setProjectId(1L);
		config.setFileName(CONFIG_FILE);
		config.setTransactionType(IMPORT);
		config.setModuleName(project);
		config.setTransactionId(TRANSACTION_ID);
		return config;
	}

	private PageEntity getPageEntity() {

		PageEntity pageEntity = new PageEntity();

		pageEntity.setKey("testKey");
		pageEntity.setName("testPage");
		pageEntity.setPageId(1L);
		pageEntity.setProjectId(1L);
		pageEntity.setPermissions(getPermissionEntities());

		return pageEntity;
	}

	private SectionEntity getSectionEntity() {

		SectionEntity sectionEntity = new SectionEntity();

		sectionEntity.setKey("testKey");
		sectionEntity.setName("testSection");
		sectionEntity.setPageId(1L);
		sectionEntity.setSectionId(1L);
		sectionEntity.setPermissions(getPermissionEntities());

		return sectionEntity;
	}

	private GridEntity getGridEntity() {

		GridEntity gridEntity = new GridEntity();
		gridEntity.setGridId(1L);
		gridEntity.setKey("testKey");
		gridEntity.setSectionId(1L);

		return gridEntity;
	}

	private FieldEntity getFieldEntity() {

		FieldEntity fieldEntity = new FieldEntity();
		fieldEntity.setType("test");
		fieldEntity.setFieldId(1L);
		fieldEntity.setKey("testKey");

		return fieldEntity;
	}

	private GridColumnEntity getGridColumnEntity() {

		GridColumnEntity gridColumnEntity = new GridColumnEntity();
		gridColumnEntity.setType("test");
		gridColumnEntity.setUniqueKey("uniqueKey");
		gridColumnEntity.setGridId(1L);
		gridColumnEntity.setGridColumnId(1L);

		return gridColumnEntity;
	}

	private List<UiPermissionsEntity> getPermissionEntities() {

		List<UiPermissionsEntity> permissionsEntities = new ArrayList<>();
		UiPermissionsEntity permissionsEntity = new UiPermissionsEntity();
		permissionsEntity.setWrite(true);
		permissionsEntity.setRead(true);
		permissionsEntity.setObjectType("test");
		permissionsEntity.setNoPermission(false);
		permissionsEntity.setEffectiveStartDate(ZonedDateTime.now(ZoneOffset.UTC));
		permissionsEntity.setEffectiveEndDate(ZonedDateTime.now(ZoneOffset.UTC));
		permissionsEntity.setApplyMask(true);
		permissionsEntity.setObjectId(1L);
		permissionsEntity.setPermissionGroupId(1L);
		permissionsEntity.setUiPermissionId(1L);
		permissionsEntities.add(permissionsEntity);

		return permissionsEntities;
	}

	List<PermissionGroupEntity> getPermissionGroupEntities() {

		List<PermissionGroupEntity> permissionGroupEntities = new ArrayList<>();
		PermissionGroupEntity permissionGroupEntity = new PermissionGroupEntity();
		permissionGroupEntity.setComponent("test");
		permissionGroupEntity.setEffectiveEndDate(ZonedDateTime.now(ZoneOffset.UTC));
		permissionGroupEntity.setEffectiveStartDate(ZonedDateTime.now(ZoneOffset.UTC));
		permissionGroupEntity.setPermissionGroupId(1L);
		permissionGroupEntity.setPermissionGroupName("testPermission");
		permissionGroupEntities.add(permissionGroupEntity);

		return permissionGroupEntities;
	}

	private List<PageNewVO> getPageVOList() {

		List<PageNewVO> pageNewVOS = new ArrayList<>();
		pageNewVOS.add(getPageVO());

		return pageNewVOS;
	}

	private PageNewVO getPageVO() {

		PageNewVO pageNewVO = new PageNewVO();
		pageNewVO.setKey("testKey");
		pageNewVO.setName("testPage");
		pageNewVO.setTransactionType("test");
		pageNewVO.setSections(getSectionVOs());
		pageNewVO.setPermissions(getPermissionVOs());

		return pageNewVO;
	}

	private List<UiPermissionsVO> getPermissionVOs() {

		List<UiPermissionsVO> permissionsVOS = new ArrayList<>();
		permissionsVOS.add(getPermissionVO());

		return permissionsVOS;
	}

	private UiPermissionsVO getPermissionVO() {

		UiPermissionsVO permissionsVO = new UiPermissionsVO();
		permissionsVO.setPermissionGroupName("testPermission");
		permissionsVO.setApplyMask(true);
		permissionsVO.setEffectiveEndDate(ZonedDateTime.now(ZoneOffset.UTC));
		permissionsVO.setEffectiveStartDate(ZonedDateTime.now(ZoneOffset.UTC));
		permissionsVO.setNoPermission(false);
		permissionsVO.setRead(true);
		permissionsVO.setWrite(true);

		return permissionsVO;
	}

	private List<SectionNewVO> getSectionVOs() {

		List<SectionNewVO> sectionNewVOS = new ArrayList<>();
		sectionNewVOS.add(getSectionVO());

		return sectionNewVOS;
	}

	private SectionNewVO getSectionVO() {

		SectionNewVO sectionNewVO = new SectionNewVO();
		sectionNewVO.setIcon("testIcon");
		sectionNewVO.setKey("testKey");
		sectionNewVO.setName("testSection");
		sectionNewVO.setFields(getFieldVOs());
		sectionNewVO.setGrids(getGridVOs());
		sectionNewVO.setLabels(getLabelVOs());
		sectionNewVO.setPermissions(getPermissionVOs());

		return sectionNewVO;
	}

	private List<GridVO> getGridVOs() {

		List<GridVO> gridVOS = new ArrayList<>();
		gridVOS.add(getGridVO());

		return gridVOS;
	}

	private GridVO getGridVO() {

		GridVO gridVO = new GridVO();
		gridVO.setKey("testKey");
		gridVO.setName("testGrid");
		gridVO.setColumns(getGridColumnVOs());
		gridVO.setPermissions(getPermissionVOs());

		return gridVO;
	}

	private List<GridColumnVO> getGridColumnVOs() {

		List<GridColumnVO> gridColumnVOS = new ArrayList<>();
		gridColumnVOS.add(getGridColumnVO());

		return gridColumnVOS;
	}

	private GridColumnVO getGridColumnVO() {

		GridColumnVO gridColumnVO = new GridColumnVO();
		gridColumnVO.setClickable(true);
		gridColumnVO.setColumnLabel("testLabel");
		gridColumnVO.setColumnPosition(1);
		gridColumnVO.setSeparator(",");
		gridColumnVO.setSortOrder("default");
		gridColumnVO.setType("test");
		gridColumnVO.setUniqueKey("unique");
		gridColumnVO.setProperties(getProperties());

		return gridColumnVO;
	}

	private List<GridColumnPropertiesVO> getProperties() {

		List<GridColumnPropertiesVO> propertiesVOS = new ArrayList<>();
		propertiesVOS.add(getPropertyVO("test"));

		return propertiesVOS;
	}

	private GridColumnPropertiesVO getPropertyVO(String value) {

		GridColumnPropertiesVO propertiesVO = new GridColumnPropertiesVO();
		propertiesVO.setPropertyPosition(1);
		propertiesVO.setValue(value);

		return propertiesVO;
	}

	private List<DisplayLabelVO> getLabelVOs() {

		List<DisplayLabelVO> displayLabelVOS = new ArrayList<>();
		displayLabelVOS.add(getDisplayLabelVO());

		return displayLabelVOS;
	}

	private DisplayLabelVO getDisplayLabelVO() {

		DisplayLabelVO labelVO = new DisplayLabelVO();
		labelVO.setAdditionalLabel("test");
		labelVO.setLanguageCode("eng");
		labelVO.setValue("test");

		return labelVO;
	}

	private List<FieldNewVO> getFieldVOs() {

		List<FieldNewVO> fieldVOs = new ArrayList<>();
		fieldVOs.add(getFieldVO());

		return fieldVOs;
	}

	private FieldNewVO getFieldVO() {

		FieldNewVO fieldVO = new FieldNewVO();
		fieldVO.setDataFormat("text");
		fieldVO.setFieldDataType("text");
		fieldVO.setFormatErrorMsg("testMessage");
		fieldVO.setHelperText("helperText");
		fieldVO.setIcon("testIcon");
		fieldVO.setKey("testKey");
		fieldVO.setLanguageCode("eng");
		fieldVO.setMaxLength(10L);
		fieldVO.setMinLength(5L);
		fieldVO.setMinLengthErrorMsg("minMessage");
		fieldVO.setName("test");
		fieldVO.setRequired(true);
		fieldVO.setRequiredErrorMsg("requiredMsg");
		fieldVO.setType("type");
		fieldVO.setDateConfig(getDateConfig());
		fieldVO.setLabels(getLabelVOs());
		fieldVO.setPermissions(getPermissionVOs());

		return fieldVO;
	}

	private List<DateFieldVO> getDateConfig() {

		List<DateFieldVO> dateFieldVOS = new ArrayList<>();
		dateFieldVOS.add(getDateFieldVO());

		return dateFieldVOS;
	}

	private DateFieldVO getDateFieldVO() {

		DateFieldVO dateFieldVO = new DateFieldVO();
		dateFieldVO.setDateDisplayFormat("yymmdd");
		dateFieldVO.setDisableFuture(false);
		dateFieldVO.setDisablePast(true);
		dateFieldVO.setEmptyDateErrorMsg("date is required");
		dateFieldVO.setFutureDateMessage("date has to be in future");
		dateFieldVO.setInvalidDateMessage("invalid date");
		dateFieldVO.setKeyboardInput(true);
		dateFieldVO.setMaskable(true);
		dateFieldVO.setMaskValue(true);
		dateFieldVO.setMaxDateErrorMessage("date can't be greater than 99");
		dateFieldVO.setMaximumDate("12/31/2099");
		dateFieldVO.setMinDateErrorMessage("date cannot be in past");
		dateFieldVO.setMinimumDate("current date");
		dateFieldVO.setPastDateMessage("date cannot be in past");

		return dateFieldVO;
	}

	@Test
	void importUIConfigTemplatesTest() {

		ExportConfigVO config = getExportConfigVO(TenantManagerConstants.EXPORT_IMPORT_UI_CONFIG_TEMPLATES);
		config.setUserId("101");

		List<UIPageVO> pageList = getPagesV2List();

		List<PageEntityV2> pages = new ArrayList<>();
		PageEntityV2 page = new PageEntityV2();
		page.setPageId(1L);
		page.setKey("PageKey");
		pages.add(page);

		List<UITemplatesEntityV2> templates = new ArrayList<>();
		UITemplatesEntityV2 templatesV2 = new UITemplatesEntityV2();
		templatesV2.setTemplateId(1L);
		templatesV2.setTemplateType("FORM");
		templatesV2.setKey("TemplateKey");
		templates.add(templatesV2);

		List<UIFieldEntityV2> fields = new ArrayList<>();
		UIFieldEntityV2 uiFieldEntityV2 = new UIFieldEntityV2();
		uiFieldEntityV2.setFieldId(1L);
		uiFieldEntityV2.setFieldType("FieldTypeTest");
		uiFieldEntityV2.setKey("FieldKey");
		fields.add(uiFieldEntityV2);

		UIGridEntityV2 gridV2 = new UIGridEntityV2();
		gridV2.setGridId(1L);
		gridV2.setKey("GridKey");

		List<UIGridColumnEntityV2> gridColumnEntity = new ArrayList<>();
		UIGridColumnEntityV2 uiGridColumnEntityV2 = new UIGridColumnEntityV2();
		uiGridColumnEntityV2.setGridColumnId(1L);
		uiGridColumnEntityV2.setKey("ColumnKey");
		uiGridColumnEntityV2.setGridId(1L);
		gridColumnEntity.add(uiGridColumnEntityV2);

		when(pageRepositoryV2.findByProjectId(Mockito.any())).thenReturn(pages);
		when(pageRepositoryV2.save(Mockito.any(PageEntityV2.class))).thenReturn(page);
		when(uiTemplatesRepositoryV2.findByPageId(Mockito.anyLong())).thenReturn(templates);
		when(uiTemplatesRepositoryV2.save(Mockito.any(UITemplatesEntityV2.class))).thenReturn(templatesV2);
		when(uiFieldsRepositoryV2.findByTemplateId(Mockito.any())).thenReturn(fields);
		when(uiFieldsRepositoryV2.save(Mockito.any(UIFieldEntityV2.class))).thenReturn(uiFieldEntityV2);

		importUIConfigService.importUIConfigTemplates(pageList, config);

		List<UIPageVO> pageListWithGrid = getPagesV2ListGridTest();

		when(uiGridsRepositoryV2.findByTemplateId(Mockito.anyLong())).thenReturn(Optional.of(gridV2));
		when(uiGridsRepositoryV2.save(Mockito.any(UIGridEntityV2.class))).thenReturn(gridV2);
		when(uiGridColumnRepositoryV2.findByGridId(Mockito.anyLong())).thenReturn(gridColumnEntity);
		when(uiGridColumnRepositoryV2.save(Mockito.any(UIGridColumnEntityV2.class))).thenReturn(uiGridColumnEntityV2);

		importUIConfigService.importUIConfigTemplates(pageListWithGrid, config);
	}

	private List<UIPageVO> getPagesV2List() {

		List<UIPageVO> pageList = new ArrayList<>();
		UIPageVO pageVo = new UIPageVO();
		pageVo.setKey("PageKey");
		pageVo.setName("PageTest");
		pageVo.setTemplates(getTemplatesV2());
		pageList.add(pageVo);

		return pageList;
	}

	private List<UITemplatesVO> getTemplatesV2() {

		List<UITemplatesVO> templates = new ArrayList<>();
		UITemplatesVO template = new UITemplatesVO();
		template.setKey("TemplateKey");
		template.setName("Template");
		template.setTemplateType("Form");
		template.setConfig("config");
		template.setFields(getFieldsV2());
		templates.add(template);

		return templates;
	}

	private List<UIFieldV2VO> getFieldsV2() {

		List<UIFieldV2VO> fields = new ArrayList<>();
		UIFieldV2VO field = new UIFieldV2VO();
		field.setKey("FieldKey");
		field.setName("Field");
		field.setFieldType("Button");
		field.setConfig("config");
		fields.add(field);

		return fields;
	}

	private List<UIPageVO> getPagesV2ListGridTest() {

		List<UIPageVO> pageList = new ArrayList<>();
		UIPageVO pageVo = new UIPageVO();
		pageVo.setKey("PageKey");
		pageVo.setName("PageTest");
		pageVo.setTemplates(getTemplatesV2GridTest());
		pageList.add(pageVo);

		return pageList;
	}

	private List<UITemplatesVO> getTemplatesV2GridTest() {

		List<UITemplatesVO> templates = new ArrayList<>();
		UITemplatesVO template = new UITemplatesVO();
		template.setKey("TemplateKey");
		template.setName("Template");
		template.setTemplateType("Grid");
		template.setConfig("config");
		template.setGrid(getGridV2());
		templates.add(template);

		return templates;
	}

	private UIGridV2VO getGridV2() {

		UIGridV2VO grid = new UIGridV2VO();
		grid.setKey("GridKey");
		grid.setName("Grid");
		grid.setConfig("config");
		grid.setGridColumns(getColumnsV2());

		return grid;
	}

	private List<UIGridColumnV2VO> getColumnsV2() {

		List<UIGridColumnV2VO> columnsV2 = new ArrayList<>();
		UIGridColumnV2VO columnV2 = new UIGridColumnV2VO();
		columnV2.setKey("ColumnKey");
		columnV2.setName("Column");
		columnV2.setConfig("config");
		columnsV2.add(columnV2);

		return columnsV2;
	}

}
