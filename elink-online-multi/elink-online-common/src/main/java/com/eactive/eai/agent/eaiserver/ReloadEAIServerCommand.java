package com.eactive.eai.agent.eaiserver;

import com.eactive.eai.agent.command.Command;
import com.eactive.eai.agent.command.CommandException;
import com.eactive.eai.common.server.EAIServerManager;
import com.eactive.eai.common.util.Logger;

public class ReloadEAIServerCommand extends Command {
	private static final long serialVersionUID = 1L;

	public ReloadEAIServerCommand() {
		super("ReloadEAIServerCommand");
	}

	public Object execute() throws CommandException {
		Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
		if (logger.isInfo())
			logger.info(this.name + " is executed");

		if (!(args instanceof String)) {
			String rspErrorCode = "RECEAIMCM001";
			String msg = makeException(rspErrorCode, null);
			if (logger.isError())
				logger.error(msg);
			throw new CommandException(msg);
		}

		try {
			EAIServerManager manager = EAIServerManager.getInstance();
			String name = null;

			name = (String) args;
			if(name != null){
				if("ALL".equals(name)){
					manager.reload();
				}else{
					manager.reloadEAIServer(name);
				}
			}

		} catch (Exception e) {
			String rspErrorCode = "RECEAIMCM002";
			String msg = makeException(rspErrorCode, e);
			if (logger.isError())
				logger.error(msg, e);
			throw new CommandException(msg);
		}
		return "success";

	}

}
