package com.mars.tenantmanager.contract;

import lombok.Data;
import lombok.Generated;

import java.io.Serial;
import java.io.Serializable;

@Data
@Generated
public class TeamUserAutoCompleteRequest implements Serializable {

	@Serial
	private static final long serialVersionUID = 2118358232157550380L;

	private String firstName;
	private String lastName;
	private String middleName;
	private String email;
	private String maxId;
	private long projectId;

}
