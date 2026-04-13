package com.mars.tenantmanager.app;

import com.maximus.mars.common.credentials.service.CredentialsService;
import com.maximus.mars.common.solace.service.MarsCommonApp;
import com.maximus.mars.common.solace.util.MarsMessageBrokerException;
import com.maximus.mars.link.management.listener.LinkManagementMessageListener;
import jakarta.annotation.PostConstruct;
import net.javacrumbs.shedlock.spring.annotation.EnableSchedulerLock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class })
@ComponentScan(basePackages = { "com.mars.tenantmanager.*", "com.maximus.mars.*" }, excludeFilters = {
		@ComponentScan.Filter(type = FilterType.REGEX, pattern = "com.maximus.mars.common.solace.admin.controller.*") })
@EnableJpaRepositories(basePackages = { "com.mars.tenantmanager.repository",
		"com.maximus.mars.link.management.repository" })
@EntityScan(basePackages = { "com.mars.tenantmanager.model", "com.maximus.mars.link.management.model",
		"com.maximus.mars.crm.lookup.pojo" })
@EnableScheduling
@EnableAspectJAutoProxy
@EnableSchedulerLock(defaultLockAtMostFor = "PT5M")
public class TenantManagerMicroservice extends MarsCommonApp {

	@Value("${mars.tenant.link.queue.name}")
	private String linkQueueName;

	@Value("${mars.tenant.link.topic.name}")
	private String linkTopicName;

	private final LinkManagementMessageListener linkMessageListener;

	public TenantManagerMicroservice(LinkManagementMessageListener linkMessageListener,
			CredentialsService credentialsService) {

		super(credentialsService);

		this.linkMessageListener = linkMessageListener;
	}

	public static void main(String[] args) {

		SpringApplication.run(TenantManagerMicroservice.class);
	}

	@PostConstruct
	public void init() throws MarsMessageBrokerException {

		setupHybridTopicQueue(createSolaceFactory(), linkMessageListener, linkQueueName, linkTopicName);
	}

}
