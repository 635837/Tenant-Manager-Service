package com.maximus.mars.api.contract.link;

import lombok.Data;
import lombok.Generated;

@Data
@Generated
public class LinkRequest {

	private String correlationId;

	private String uiid;

	private LinkPayload linkPayload;

}
