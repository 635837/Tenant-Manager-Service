package com.mars.tenantmanager.contract;

import com.mars.tenantmanager.model.ProjectRoleEntity;
import com.mars.tenantmanager.model.UserProjectRoleEntity;
import com.maximus.mars.contract.BaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Generated;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
@Generated
public class RoleResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 8556874398830854162L;

	private List<ProjectRoleEntity> role;

	private ProjectRoleResponse roles;

	private List<String> autocompleteList;

	private List<String> rolesDropdown;

	private List<ZonedDateTime> datesDropdown;

	private String creationDate;

	private String modifiedDate;

	private String roleStatus;

	private String roleDescription;

	private UserProjectRoleVO userProjectRoleVO;

	private List<UserProjectRoleVO> userProjectRoleVOList;

	private UserProjectRoleEntity userProjectRole;

	private List<FilteredRoleVO> permissionRoles;

	private List<ProjectRoles> projectRoles;

}
