package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.util.Map;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ConfigFileResponse extends BaseResponse {

	@Serial
	private static final long serialVersionUID = -3371810636021309336L;

	@SuppressWarnings("java:S1948")
	private Map<String, Map> config;

	private String response;

	private Long projectId;

	private Long roleId;

}
