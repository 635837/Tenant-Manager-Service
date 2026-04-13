package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
public class CRMConfiguration extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = -8817346780295694353L;

	Long projectId;
	Long roleId;
	String config;

	private List<PageNewVO> pages = new ArrayList<>();

}
