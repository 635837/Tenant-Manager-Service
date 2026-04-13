package com.mars.tenantmanager.config;

import com.maximus.mars.crm.multitenant.config.DataSourceBasedMultiTenantConnectionProviderImpl;
import net.javacrumbs.shedlock.core.LockProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.sql.DataSource;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
class SchedulerConfigTest {

	@InjectMocks
	SchedulerConfig config;

	@Test
	void schedulerTest(@Mock DataSource datasource,
			@Mock DataSourceBasedMultiTenantConnectionProviderImpl dataSourceProvider) {

		when(dataSourceProvider.selectAnyDataSource()).thenReturn(datasource);

		LockProvider lockProvidr = config.lockProvider(dataSourceProvider);

		assertNotNull(lockProvidr);
	}

}
