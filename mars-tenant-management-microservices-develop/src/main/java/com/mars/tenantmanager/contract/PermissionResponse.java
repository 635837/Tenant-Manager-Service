package com.mars.tenantmanager.contract;

import com.mars.tenantmanager.model.PermissionGroupEntity;
import com.maximus.mars.contract.BaseResponse;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Page;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
public class PermissionResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 3880829557869293920L;

	private String message;

	private Page<PermissionGroupEntity> pageablePermissionRoleResponse;

	private Page<PermissionGroupVO> permissionRoleResponse;

	private int pageSize;

	private int pageNumber;

	private long totalElements;

	private int totalPages;

}
