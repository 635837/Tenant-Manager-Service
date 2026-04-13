package com.mars.tenantmanager.contract;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.maximus.mars.contract.BaseResponse;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TeamUserResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = -5754894369684377154L;

	private List<TeamUser> teamUsers = new ArrayList<>();

}
