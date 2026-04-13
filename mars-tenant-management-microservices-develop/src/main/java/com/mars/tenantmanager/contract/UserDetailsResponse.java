package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Getter
@Setter
public class UserDetailsResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = -9143474095547938086L;

	private List<UserDetails> userDetails;

}
