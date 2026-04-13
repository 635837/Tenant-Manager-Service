package com.mars.tenantmanager.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mars.tenantmanager.contract.ConfigFileResponse;
import com.mars.tenantmanager.model.v2.ProjectConfigEntity;
import com.mars.tenantmanager.repository.v2.ProjectConfigRepository;
import com.mars.tenantmanager.util.TenantManagerConstants;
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

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
@EnableAutoConfiguration(exclude = { FlywayAutoConfiguration.class, DataSourceAutoConfiguration.class })
@ActiveProfiles("test")
@TestPropertySource(properties = { "spring.jpa.database=mysql",
		"spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver", "spring.jpa.hibernate.ddl-auto=none",
		"spring.jmx.default-domain=test3", "user-report.report-generation-date=25" })
class ConfigServiceImplTest {

	@InjectMocks
	ConfigServicesImpl configServices;

	@Spy
	@SuppressWarnings("unused")
	private ObjectMapper objectMapper;

	@Mock
	private ProjectConfigRepository projectConfigRepository;

	@Test
	void getConfigTest() {

		ProjectConfigEntity projectConfigEntity = new ProjectConfigEntity();
		projectConfigEntity.setProjectId(1L);
		projectConfigEntity.setConfiguration("{\"key\": {}}"); // valid JSON
		projectConfigEntity.setRoleId(1L);

		when(projectConfigRepository.findByProjectIdAndRoleId(Mockito.anyLong(), Mockito.anyLong()))
				.thenReturn(Optional.of(projectConfigEntity));

		ConfigFileResponse response = configServices.getConfig(1L, 1L);

		assertEquals(TenantManagerConstants.SUCCESS, response.getStatus());
	}

	@Test
	void getConfigTestWithNegativeScenario1() {

		ProjectConfigEntity projectConfigEntity = new ProjectConfigEntity();
		projectConfigEntity.setProjectId(1L);
		projectConfigEntity.setConfiguration(null);
		projectConfigEntity.setRoleId(1L);

		when(projectConfigRepository.findByProjectIdAndRoleId(Mockito.any(), Mockito.any())).thenReturn(
				Optional.of(projectConfigEntity));

		ConfigFileResponse response = configServices.getConfig(null, null);

		assertEquals(TenantManagerConstants.FAIL, response.getStatus());
	}

}
