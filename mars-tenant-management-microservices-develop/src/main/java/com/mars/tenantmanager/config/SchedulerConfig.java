package com.mars.tenantmanager.config;

import com.maximus.mars.crm.multitenant.config.DataSourceBasedMultiTenantConnectionProviderImpl;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.core.LockProvider;
import net.javacrumbs.shedlock.provider.jdbctemplate.JdbcTemplateLockProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class SchedulerConfig {

	@Bean
	LockProvider lockProvider(DataSourceBasedMultiTenantConnectionProviderImpl dataSourceProvider) {

		log.debug("LockProvider method called");

		return new JdbcTemplateLockProvider(dataSourceProvider.selectAnyDataSource());
	}

}
