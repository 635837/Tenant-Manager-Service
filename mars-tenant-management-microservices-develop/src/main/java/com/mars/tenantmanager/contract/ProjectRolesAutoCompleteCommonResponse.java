package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Getter
@Setter
public class ProjectRolesAutoCompleteCommonResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 4400688026779040376L;

	private List<String> autocompleteList;

}
