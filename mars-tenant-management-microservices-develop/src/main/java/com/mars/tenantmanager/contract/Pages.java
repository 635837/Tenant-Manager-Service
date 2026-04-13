package com.mars.tenantmanager.contract;

import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
public class Pages implements Serializable {

	@Serial
	private static final long serialVersionUID = 8221595267736118840L;

	private String key;

	private Long pageId;

	private Long projectId;

}
