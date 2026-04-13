package com.mars.tenantmanager.services;

import com.mars.tenantmanager.contract.*;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public interface PermissionServices {

	PermissionResponse getPermissions(Long projectId, Pageable pageable);

	PermissionRoleResponse viewPermissions(PermissionRoleResponse permissionName, Long permissionId);

	PermissionRoleResponse savePermissions(PermissionGroupVO permissionVO);

	PermissionRoleResponse getPermissionName(Long projectId, String permissionName);

	PermissionDescriptionResponse getPermissionDescription(Long projectId, PermissionGroupVO permissionGroupVO);

	ProjectSaveResponse updatePermission(PermissionConfigurationRequest permissionConfigurationRequest);

}
