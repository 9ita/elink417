package com.eactive.eai.rms.onl.common.service;

import java.util.HashMap;

import com.eactive.eai.agent.command.Command;

public interface AgentUtilService {

	public HashMap<String, Object> broadcast(Command command) throws Exception;

	public HashMap<String, Object> broadcast(Command command, String instanceName) throws Exception;

}
