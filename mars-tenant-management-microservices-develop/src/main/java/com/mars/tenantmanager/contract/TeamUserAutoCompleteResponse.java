package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
public class TeamUserAutoCompleteResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 5901018645961453770L;

	private String firstName;

	private String lastName;

	private String middleName;

	private String email;

	private String maxId;

	private long userId;

}
