package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.ConfigResponse;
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
import com.mars.tenantmanager.util.TenantManagerConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
@EnableAutoConfiguration(exclude = { FlywayAutoConfiguration.class, DataSourceAutoConfiguration.class })
@ActiveProfiles("test")
@TestPropertySource(properties = { "spring.jpa.database=mysql",
		"spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver", "spring.jpa.hibernate.ddl-auto=none",
		"spring.jmx.default-domain= test3" })
class ProjectConfigPermissionServiceTest {

	@InjectMocks
	ProjectConfigPermissionService projectConfigPermissionService;

	@Mock
	private PageRepositoryV2 pageRepositoryV2;

	@Mock
	private SectionRepositoryV2 sectionRepositoryV2;

	@Mock
	private FieldRepositoryV2 fieldRepositoryV2;

	@Mock
	private GridRepositoryV2 gridRepositoryV2;

	@Mock
	private UiPermissionRepositoryV2 uiPermissionRepositoryV2;

	@Mock
	@SuppressWarnings("unused")
	private GridColumnRepositoryV2 gridColumnRepository;

	@Spy
	@SuppressWarnings("unused")
	private TMDozerMapper mapper;

	@BeforeEach
	void setUp() {

		ReflectionTestUtils.setField(projectConfigPermissionService, "mapper", new TMDozerMapper());
	}

	@Test
	void fetchConfigurationTest() {

		ConfigResponse configResponse;
		List<PageEntityV2> pageEntityV2List = new ArrayList<>();
		Date now = Date.from(ZonedDateTime.now(ZoneOffset.UTC).toInstant());

		PageEntityV2 pageEntityV2 = new PageEntityV2();
		pageEntityV2.setPageId(1L);
		pageEntityV2.setProjectId(1L);
		pageEntityV2.setKey("tenantManagerKey");
		pageEntityV2.setCreatedOn(now);
		pageEntityV2.setCreatedBy("tenantManager");
		pageEntityV2.setUpdatedOn(now);
		pageEntityV2.setUpdatedBy("tenantManager");
		pageEntityV2.setCorrelationId("correlationId");
		pageEntityV2.setUiid("tenantManagerUIID");
		pageEntityV2.setName("prem");

		pageEntityV2List.add(pageEntityV2);

		when(pageRepositoryV2.findByProjectId(Mockito.anyLong())).thenReturn(pageEntityV2List);
		UiPermissionsEntityV2 uiPermissionsEntityV2 = new UiPermissionsEntityV2();
		uiPermissionsEntityV2.setUiPermissionId(1L);
		uiPermissionsEntityV2.setRead(true);
		uiPermissionsEntityV2.setWrite(true);
		uiPermissionsEntityV2.setApplyMask(true);
		uiPermissionsEntityV2.setNoPermission(true);
		uiPermissionsEntityV2.setEffectiveStartDate(ZonedDateTime.now(ZoneOffset.UTC));
		uiPermissionsEntityV2.setEffectiveEndDate(ZonedDateTime.now(ZoneOffset.UTC));
		uiPermissionsEntityV2.setObjectId(1L);
		uiPermissionsEntityV2.setObjectType("ObjectType");
		uiPermissionsEntityV2.setCreatedOn(now);
		uiPermissionsEntityV2.setCreatedBy("createdBy");
		uiPermissionsEntityV2.setUpdatedOn(now);
		uiPermissionsEntityV2.setUpdatedBy("updatedBy");
		List<UiPermissionsEntityV2> uiPermissionsEntityV2List = new ArrayList<>();

		uiPermissionsEntityV2List.add(uiPermissionsEntityV2);

		when(pageRepositoryV2.findByProjectId(Mockito.anyLong())).thenReturn(pageEntityV2List);
		when(uiPermissionRepositoryV2.listPermissionsByObjectTypeAndId(Mockito.anyLong(), Mockito.anyLong(),
				Mockito.anyString())).thenReturn(uiPermissionsEntityV2List);

		configResponse = projectConfigPermissionService.fetchConfiguration(1L, 1L);

		assertEquals(TenantManagerConstants.SUCCESS, configResponse.getStatus());
	}

	@Test
	void fetchPageConfiguration() {

		SectionEntityV2 sectionEntityV2 = new SectionEntityV2();
		sectionEntityV2.setSectionId(1L);
		sectionEntityV2.setPageId(1L);
		sectionEntityV2.setCreatedBy("pragmatic");
		List<SectionEntityV2> sectionEntityV2s = new ArrayList<>();
		sectionEntityV2s.add(sectionEntityV2);
		when(sectionRepositoryV2.findByPageId(Mockito.any())).thenReturn(sectionEntityV2s);
		UiPermissionsEntityV2 uiPermissionsEntityV2 = new UiPermissionsEntityV2();
		uiPermissionsEntityV2.setPermissionGroupId(1L);
		uiPermissionsEntityV2.setUiPermissionId(1L);
		List<UiPermissionsEntityV2> uiPermissionsEntityV2s = new ArrayList<>();

		when(uiPermissionRepositoryV2.listPermissionsByObjectTypeAndId(Mockito.any(), Mockito.any(),
				Mockito.any())).thenReturn(uiPermissionsEntityV2s);

		ConfigResponse configResponse = projectConfigPermissionService.fetchPageConfiguration(1L, 1L);

		assertTrue(configResponse.getStatus().equalsIgnoreCase(TenantManagerConstants.SUCCESS));
	}

	@Test
	void fetchSectionConfigurationTest() {

		SectionEntityV2 sectionEntityV2 = new SectionEntityV2();
		sectionEntityV2.setSectionId(1L);
		sectionEntityV2.setPageId(1L);
		sectionEntityV2.setKey("key");
		Optional<SectionEntityV2> sectionEntityV2s = Optional.of(sectionEntityV2);

		when(sectionRepositoryV2.findById(Mockito.any())).thenReturn(sectionEntityV2s);

		FieldEntityV2 fieldEntityV2 = new FieldEntityV2();
		fieldEntityV2.setFieldId(1L);
		List<FieldEntityV2> fieldEntityV2s = new ArrayList<>();
		fieldEntityV2s.add(fieldEntityV2);

		when(fieldRepositoryV2.findBySectionId(Mockito.anyLong())).thenReturn(fieldEntityV2s);

		List<GridEntityV2> gridEntityV2s = new ArrayList<>();
		GridEntityV2 gridEntityV2 = new GridEntityV2();
		gridEntityV2.setGridId(1L);
		gridEntityV2s.add(gridEntityV2);

		when(gridRepositoryV2.findBySectionId(Mockito.anyLong())).thenReturn(gridEntityV2s);

		List<GridColumnEntityV2> gridColumnEntityV2s = new ArrayList<>();
		GridColumnEntityV2 gridColumnEntityV2 = new GridColumnEntityV2();
		gridColumnEntityV2.setGridColumnId(1L);
		gridColumnEntityV2s.add(gridColumnEntityV2);

		when(gridColumnRepository.findByGridId(Mockito.anyLong())).thenReturn(gridColumnEntityV2s);

		List<UiPermissionsEntityV2> uiPermissionsEntityV2Fields = new ArrayList<>();
		UiPermissionsEntityV2 uiPermissionsEntityV2 = new UiPermissionsEntityV2();
		uiPermissionsEntityV2Fields.add(uiPermissionsEntityV2);

		when(uiPermissionRepositoryV2.listPermissionsByObjectTypeAndId(Mockito.any(), Mockito.any(),
				Mockito.any())).thenReturn(uiPermissionsEntityV2Fields);

		ConfigResponse configResponse = projectConfigPermissionService.fetchSectionConfiguration(1L, 1L);

		assertEquals(TenantManagerConstants.SUCCESS, configResponse.getStatus());
	}

}
