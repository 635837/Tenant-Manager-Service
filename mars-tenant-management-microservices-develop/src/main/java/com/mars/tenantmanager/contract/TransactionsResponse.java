package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = false)
public class TransactionsResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 1235427577100458006L;

	private TransactionsVO transaction;

}
