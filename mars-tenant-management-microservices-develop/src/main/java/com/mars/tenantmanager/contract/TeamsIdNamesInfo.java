package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class TeamsIdNamesInfo implements Serializable {

	@Serial
	private static final long serialVersionUID = 2876820399509415263L;

	private Long teamId;
	private String teamName;

}
