package com.eactive.eai.custom.message;

import org.apache.commons.lang3.StringUtils;

import com.eactive.eai.common.server.EAIServerManager;
import com.eactive.eai.message.StandardItem;
import com.eactive.eai.message.StandardMessage;
import com.eactive.eai.message.service.DefaultInterfaceMapper;
import com.ext.eai.common.stdmessage.STDMessageKeys;

@SuppressWarnings("serial")
public class InterfaceMapperWooriOFEP extends DefaultInterfaceMapper {

	@Override
	public String getOperationEnv(StandardMessage standardMessage) {
		StandardItem envInfDscdItem = standardMessage.findItem("stdHeader.envInfDscd");
		if (envInfDscdItem != null && StringUtils.isNotBlank(envInfDscdItem.getValue())) {
			if (envInfDscdItem.getValue().equals("P")) {
				return STDMessageKeys.OPERATION_ENV_PRODUCT;
			} else {
				return envInfDscdItem.getValue();
			}
		} else {
			return EAIServerManager.getInstance().getSystemEnvTypeConvert();
		}
	}
}
