package com.eactive.eai.agent.adapter;

import com.eactive.eai.adapter.AdapterGroupVO;
import com.eactive.eai.adapter.AdapterManager;
import com.eactive.eai.agent.command.Command;
import com.eactive.eai.agent.command.CommandException;
import com.eactive.eai.common.dao.DAOException;
import com.eactive.eai.common.util.Logger;

/**
 * 부가정보만 값을 변경하고 Adapter 의 start stop 은 하지 않는다.
 */
public class ReloadAdapterDetailCommand extends Command {

    private final Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

    private static final long serialVersionUID = 1L;

    public ReloadAdapterDetailCommand() {
        super("ReloadAdapterDetailCommand");
    }

    @Override
    public Object execute() throws CommandException {

        if (logger.isInfo())
            logger.info(this.name + " is executed");

        if (!(args instanceof String)) {
            String rspErrorCode = "RECEAIMCM001";
            String msg = makeException(rspErrorCode, null);
            if (logger.isError())
                logger.error(msg);
            throw new CommandException(msg);
        }

        synchronized (ReloadAdapterGroupCommand.getSyncKey()) {
            try {
                String adapterGroupName = (String) args;
                AdapterManager manager = AdapterManager.getInstance();

                AdapterGroupVO gvoFromMemory = manager.getAdapterGroupVO(adapterGroupName);
                AdapterGroupVO gvoFromDB = manager.loadAdapterGroup(adapterGroupName);

                gvoFromMemory.setMoniuseyn(gvoFromDB.getMoniuseyn());
                gvoFromMemory.setMonicndnctnt(gvoFromDB.getMonicndnctnt());
            } catch (DAOException e) {
                String rspErrorCode = "RECEAIMCM002";
                String msg = makeException(rspErrorCode, e);
                if (logger.isError())
                    logger.error(msg, e);
                throw new CommandException(msg);
            }
        }

        return "success";
    }

}
