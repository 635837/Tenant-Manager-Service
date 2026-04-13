package com.mars.tenantmanager.config;

import com.mars.tenantmanager.model.ProjectEntity;
import com.maximus.mars.crm.lookup.pojo.MapEnumsEntity;
import com.maximus.mars.crm.multitenant.test.FakeMultiTenantConnectionProvider;
import com.maximus.mars.link.management.model.ExternalLinksEntity;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.hibernate.engine.jdbc.connections.spi.MultiTenantConnectionProvider;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.boot.autoconfigure.orm.jpa.JpaProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder.Builder;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.test.util.ReflectionTestUtils;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
class MultiTenancyJpaConfigurationTest {

	@InjectMocks
	MultiTenancyJpaConfiguration multiTenancyJpaConfiguration;

	@Mock
	List<DataSource> dataSources;

	@Mock
	JpaProperties jpaProperties;

	private final MultiTenantConnectionProvider<String> multiTenantConnectionProvider = new FakeMultiTenantConnectionProvider();

	@Mock
	@SuppressWarnings("unused")
	CurrentTenantIdentifierResolver<String> currentTenantIdentifierResolver;

	@Mock
	EntityManagerFactoryBuilder builder;

	@Mock
	DataSource datasource;

	@Mock
	Builder build;

	@Mock
	LocalContainerEntityManagerFactoryBean localContainerEntityManagerFactoryBean;

	@Mock
	JpaTransactionManager jpaTransactionManager;

	@Mock
	@SuppressWarnings("unused")
	ConfigurableListableBeanFactory beanFactory;

	@BeforeEach
	void setUp() {

		ReflectionTestUtils.setField(multiTenancyJpaConfiguration, "multiTenantConnectionProvider",
				multiTenantConnectionProvider);
	}

	@Test
	void entityManagerFactoryTest() {

		Map<String, Object> hibernateProps = new LinkedHashMap<>();
		hibernateProps.put("string", "string");
		Map<String, String> value = new HashMap<>();
		value.put("string", "string");
		dataSources.add(datasource);
		when(jpaProperties.getProperties()).thenReturn(value);
		when(dataSources.getFirst()).thenReturn(datasource);
		localContainerEntityManagerFactoryBean.setPersistenceUnitName("persistenceUnitName");
		when(builder.dataSource(dataSources.getFirst())).thenReturn(build);
		when(builder.dataSource(dataSources.getFirst())
				.packages(ProjectEntity.class.getPackage().getName(), ExternalLinksEntity.class.getPackage().getName(),
						MapEnumsEntity.class.getPackage().getName())).thenReturn(build);
		when(builder.dataSource(dataSources.getFirst())
				.packages(ProjectEntity.class.getPackage().getName(), ExternalLinksEntity.class.getPackage().getName(),
						MapEnumsEntity.class.getPackage().getName()).properties(Mockito.anyMap())).thenReturn(build);
		when(builder.dataSource(dataSources.getFirst())
				.packages(ProjectEntity.class.getPackage().getName(), ExternalLinksEntity.class.getPackage().getName(),
						MapEnumsEntity.class.getPackage().getName()).properties(Mockito.anyMap())
				.jta(false)).thenReturn(build);
		when(builder.dataSource(dataSources.getFirst())
				.packages(ProjectEntity.class.getPackage().getName(), ExternalLinksEntity.class.getPackage().getName(),
						MapEnumsEntity.class.getPackage().getName()).properties(hibernateProps).jta(false)
				.build()).thenReturn(localContainerEntityManagerFactoryBean);

		multiTenancyJpaConfiguration.entityManagerFactory(builder);

		Assertions.assertEquals(localContainerEntityManagerFactoryBean.getClass(),
				multiTenancyJpaConfiguration.entityManagerFactory(builder).getClass());
	}

	@Test
	void entityManagerFactoryBuilderTest() {

		multiTenancyJpaConfiguration.entityManagerFactoryBuilder();

		Assertions.assertEquals(builder.getClass(),
				multiTenancyJpaConfiguration.entityManagerFactoryBuilder().getClass());
	}

	@Test
	void dbTransactionManagerTest() {

		dataSources.add(datasource);
		when(dataSources.getFirst()).thenReturn(datasource);

		multiTenancyJpaConfiguration.dbTransactionManager();

		Assertions.assertEquals(jpaTransactionManager.getClass(),
				multiTenancyJpaConfiguration.dbTransactionManager().getClass());
	}

}
