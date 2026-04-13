package com.mars.tenantmanager.util;

import com.mars.tenantmanager.contract.StaffVO;
import com.mars.tenantmanager.contract.User;
import com.mars.tenantmanager.model.ProjectRoleEntity;
import com.mars.tenantmanager.model.StaffEntity;
import com.mars.tenantmanager.model.UserEntity;
import com.mars.tenantmanager.repository.ProjectRepository;
import com.maximus.mars.crm.multitenant.config.CurrentTenantIdentifierResolverImpl;
import com.maximus.mars.crm.multitenant.service.DateTimeProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Slf4j
@RequiredArgsConstructor
public class UpdateUtility {

	private final ProjectRepository projectRepository;

	@Value("${mars.multitenant.defaultTenant}")
	String defaultTenant;

	public static void copyNonNullProperties(Object src, Object target) {

		BeanUtils.copyProperties(src, target, getNullPropertyNames(src));
	}

	public static String[] getNullPropertyNames(Object source) {

		final BeanWrapper src = new BeanWrapperImpl(source);
		java.beans.PropertyDescriptor[] pds = src.getPropertyDescriptors();

		Set<String> emptyNames = new HashSet<>();

		for (java.beans.PropertyDescriptor pd : pds) {

			Object srcValue = src.getPropertyValue(pd.getName());

			if (srcValue == null) {

				emptyNames.add(pd.getName());
			}
		}

		String[] result = new String[emptyNames.size()];

		return emptyNames.toArray(result);
	}

	public static StaffEntity getUser(StaffEntity staffEntity, StaffVO request) {

		User user = request.getUser();
		List<UserEntity> userEntities = new ArrayList<>();

		if (staffEntity != null && user != null) {

			UserEntity userEntity = ConversionUtility.mapUserToUserEntity(user);
			userEntities.add(userEntity);
			staffEntity.setUsersList(userEntities);
		}

		return staffEntity;
	}

	public static ProjectRoleEntity getDates(String roleDate) {

		ProjectRoleEntity roles = new ProjectRoleEntity();
		LocalDate localStartDate = DateTimeProvider.get().timeNow().withZoneSameInstant(ZoneOffset.UTC).toLocalDate();

		if (StringUtils.isBlank(roleDate)) {

			return null;
		}

		switch (roleDate) {
			case TenantManagerConstants.ENUM_DATES_DROPDOWN_THIS_MONTH:
				localStartDate = localStartDate.minusDays(localStartDate.getDayOfMonth() - 1L);
				log.info("localStartDate-->>{}", localStartDate);
				roles.setStartDate(localStartDate);
				return roles;
			case TenantManagerConstants.ENUM_DATES_DROPDOWN_LAST_MONTH:
				localStartDate = localStartDate.minusMonths(1L);
				localStartDate = localStartDate.minusDays(localStartDate.getDayOfMonth() - 1L);
				roles.setStartDate(localStartDate);
				return roles;
			case TenantManagerConstants.ENUM_DATES_DROPDOWN_LAST2MONTHS:
				localStartDate = localStartDate.minusMonths(2L);
				localStartDate = localStartDate.minusDays(localStartDate.getDayOfMonth() - 1L);
				roles.setStartDate(localStartDate);
				return roles;
			case TenantManagerConstants.ENUM_DATES_DROPDOWN_LAST3MONTHS:
				localStartDate = localStartDate.minusMonths(3L);
				localStartDate = localStartDate.minusDays(localStartDate.getDayOfMonth() - 1L);
				roles.setStartDate(localStartDate);
				return roles;
			case TenantManagerConstants.ENUM_DATES_DROPDOWN_LAST6MONTHS:
				localStartDate = localStartDate.minusMonths(6L);
				localStartDate = localStartDate.minusDays(localStartDate.getDayOfMonth() - 1L);
				roles.setStartDate(localStartDate);
				return roles;
			case TenantManagerConstants.ENUM_DATES_DROPDOWN_LAST12MONTHS:
				localStartDate = localStartDate.minusMonths(12L);
				localStartDate = localStartDate.minusDays(localStartDate.getDayOfMonth() - 1L);
				roles.setStartDate(localStartDate);
				return roles;
			default:
				return null;
		}
	}

	public void resetMultiTenantRequestContext() {

		CurrentTenantIdentifierResolverImpl.setProjectName(defaultTenant);
	}

	public String getProjectName(Long projectId) {

		return projectId != null ? projectRepository.getProjectName(projectId) : null;
	}

}
