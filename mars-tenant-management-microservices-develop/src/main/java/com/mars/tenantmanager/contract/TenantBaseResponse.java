package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Getter
@Setter
public class TenantBaseResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = -8519643565973040949L;

	private ProjectResponse projectResponse;

	private List<ProjectResponse> list;

	private List<String> autocompleteList;

	private List<String> approverList;

	private List<UserResponseAutoComplete> userAutocomplete;

}
