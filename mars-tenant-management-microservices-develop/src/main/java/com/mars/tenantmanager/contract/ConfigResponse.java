package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
public class ConfigResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 7791891681259312063L;

	private List<PageNewVO> pages;

	private List<SectionConfigVO> sections;

	private SectionNewVO fieldsAndGrid;

}
