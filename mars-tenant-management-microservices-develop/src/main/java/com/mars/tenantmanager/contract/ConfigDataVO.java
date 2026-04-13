package com.mars.tenantmanager.contract;

import lombok.Data;

@Data
public class ConfigDataVO {

	private String fieldKey;
	private String sectionKey;
	private String pageKey;
	private String columnKey;
	private String gridKey;

}
