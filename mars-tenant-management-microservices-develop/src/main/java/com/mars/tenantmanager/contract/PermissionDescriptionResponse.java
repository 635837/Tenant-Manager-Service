package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Getter
@Setter
public class PermissionDescriptionResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = -580147151125081650L;

	private List<String> permDescriptionList;

}
