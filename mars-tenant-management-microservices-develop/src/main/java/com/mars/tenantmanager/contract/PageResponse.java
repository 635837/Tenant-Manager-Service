package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Getter
@Setter
public class PageResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = -6331833115327805881L;

	private List<Pages> pages;

}
