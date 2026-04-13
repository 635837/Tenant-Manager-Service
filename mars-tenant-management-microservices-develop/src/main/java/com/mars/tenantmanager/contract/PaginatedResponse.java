package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Getter
@Setter
public class PaginatedResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = -3070013651287078798L;

	private List<ProjectResponse> list;

	private int pageSize;

	private int pageNumber;

	private long totalElements;

	private int totalPages;

}
