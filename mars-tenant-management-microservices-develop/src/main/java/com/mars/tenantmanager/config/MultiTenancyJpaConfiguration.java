package com.mars.tenantmanager.config;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.hibernate.cfg.ManagedBeanSettings;
import org.hibernate.cfg.MultiTenancySettings;
import org.hibernate.cfg.SchemaToolingSettings;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.hibernate.engine.jdbc.connections.spi.MultiTenantConnectionProvider;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.boot.autoconfigure.orm.jpa.JpaProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.hibernate5.SpringBeanContainer;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;

import com.mars.tenantmanager.model.ProjectEntity;
import com.maximus.mars.crm.lookup.pojo.MapEnumsEntity;
import com.maximus.mars.link.management.model.ExternalLinksEntity;

@Configuration
@EnableConfigurationProperties(JpaProperties.class)
public class MultiTenancyJpaConfiguration {

	private final List<DataSource> dataSources;

	private final JpaProperties jpaProperties;

	private final MultiTenantConnectionProvider<String> multiTenantConnectionProvider;

	private final CurrentTenantIdentifierResolver<String> currentTenantIdentifierResolver;

	private final ConfigurableListableBeanFactory beanFactory;

	public MultiTenancyJpaConfiguration(List<DataSource> dataSources, JpaProperties jpaProperties,
			MultiTenantConnectionProvider<String> multiTenantConnectionProvider,
			CurrentTenantIdentifierResolver<String> currentTenantIdentifierResolver,
			ConfigurableListableBeanFactory beanFactory) {

		this.dataSources = dataSources;
		this.jpaProperties = jpaProperties;
		this.multiTenantConnectionProvider = multiTenantConnectionProvider;
		this.currentTenantIdentifierResolver = currentTenantIdentifierResolver;
		this.beanFactory = beanFactory;
	}

	@Bean
	LocalContainerEntityManagerFactoryBean entityManagerFactory(EntityManagerFactoryBuilder builder) {

		Map<String, Object> hibernateProps = new LinkedHashMap<>(jpaProperties.getProperties());
		hibernateProps.put(MultiTenancySettings.MULTI_TENANT_CONNECTION_PROVIDER, multiTenantConnectionProvider);
		hibernateProps.put(MultiTenancySettings.MULTI_TENANT_IDENTIFIER_RESOLVER, currentTenantIdentifierResolver);
		hibernateProps.put(SchemaToolingSettings.HBM2DDL_AUTO, "none");
		hibernateProps.put(ManagedBeanSettings.BEAN_CONTAINER, new SpringBeanContainer(beanFactory));
		return builder.dataSource(dataSources.getFirst())
				.packages(ProjectEntity.class.getPackage().getName(),
						ExternalLinksEntity.class.getPackage().getName(),
						MapEnumsEntity.class.getPackage().getName())
				.properties(hibernateProps).jta(false).build();
	}

	@Bean
	EntityManagerFactoryBuilder entityManagerFactoryBuilder() {

		return new EntityManagerFactoryBuilder(new HibernateJpaVendorAdapter(), dataSource -> new HashMap<>(), null);
	}

	@Bean(name = "transactionManager")
	PlatformTransactionManager dbTransactionManager() {

		var transactionManager = new JpaTransactionManager();
		transactionManager.setEntityManagerFactory(entityManagerFactory(entityManagerFactoryBuilder()).getObject());

		return transactionManager;
	}

}
