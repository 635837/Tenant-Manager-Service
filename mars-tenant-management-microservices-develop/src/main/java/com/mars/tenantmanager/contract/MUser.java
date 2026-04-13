package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = false)
public class MUser extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 8234330771260063883L;

	String email;

	String firstName;

	String lastName;

	String accountExpiry;

	String employeeId;

}
