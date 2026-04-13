package com.mars.tenantmanager.aop;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class TenantManagerLoggerAspect {

	private static final String CONFIG_PACKAGE = "execution( * com.mars.tenantmanager.config.*.*(..))";

	private static final String CONTROLLER_PACKAGE = "execution( * com.mars.tenantmanager.controller.*.*(..))";

	private static final String REPOSITORY_PACKAGE = "execution( * com.mars.tenantmanager.repository.*.*(..))";

	private static final String SERVICES_PACKAGE = "execution( * com.mars.tenantmanager.services.*.*(..))";

	private static final String UTIL_PACKAGE = "execution( * com.mars.tenantmanager.util.*.*(..))";

	private static final String DAO_PACKAGE = "execution( * com.mars.tenantmanager.*.*(..))";

	private static final String QUEUE_INIT_PACKAGE = "execution( * com.mars.tenantmanager.solace.*.*(..))";

	private static final String TOGGLE_PACKAGE = "execution( * com.mars.tenantmanager.cmd.*.*(..))";

	private static final String OR = "||";

	@AfterThrowing(pointcut = CONFIG_PACKAGE + OR + CONTROLLER_PACKAGE + OR + REPOSITORY_PACKAGE + OR + SERVICES_PACKAGE
			+ OR + UTIL_PACKAGE + OR + DAO_PACKAGE + OR + QUEUE_INIT_PACKAGE + OR
			+ TOGGLE_PACKAGE, throwing = "exception")
	public void logExceptions(JoinPoint joinPoint, Exception exception) {

		log.error("AOP reporting exception in \n CLASS --> {}\n METHOD --> {}\n MESSAGE ->",
				joinPoint.getTarget().getClass().getName(), joinPoint.getSignature().getName(), exception);
	}

}
