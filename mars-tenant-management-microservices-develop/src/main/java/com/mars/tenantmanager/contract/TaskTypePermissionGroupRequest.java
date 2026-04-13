package com.mars.tenantmanager.contract;

import lombok.Data;

import java.util.List;

@Data
public class TaskTypePermissionGroupRequest {

	List<TaskTypePermissionGroup> payload;

}
