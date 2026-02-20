package com.eactive.eai.adapter.wca.command; 

import com.eactive.eai.adapter.wca.cfg.SNAAdapterManager;
import com.eactive.eai.adapter.wca.cfg.SessionGroupDataEx;
import com.eactive.eai.adapter.wca.global.WCADefine;
import com.eactive.eai.agent.command.Command;
import com.eactive.eai.agent.command.CommandException;
import com.eactive.eai.common.util.Logger;

/** 
* 1. 기능 : EAI 서버에 실시간 LU 세션 그룹 삭제
* 2. 처리 개요 : 
*       - SNAAdapterManager 클래스에 deleteSessionGroup 함수 실행
*       - softlink에  notify 해준다.
* 3. 주의사항 
*
* @author  : 
* @version : 
* @see : 
* @since   :
*/
public class DeleteSessionGroupEx extends Command
{
	/** 
    * 1. 기능 :  Default Constructor
    * 2. 처리 개요 : 
    * 3. 주의사항 
    **/
    public DeleteSessionGroupEx() {
        super("DeleteSessionGroup");   
    }
    
   /** 
    * 1. 기능 :  LU 세션 그룹 삭제
    * 2. 처리 개요 : 
    * 3. 주의사항
    * 
    * @exception CommandException	command  실행 시 발생하는 예외 상황
    **/
    public Object execute() throws CommandException
    {
        Logger adapter_logger = Logger.getLogger(WCADefine.ADAPTER_LOGGER_NAME);

       	adapter_logger.warn("DeleteSessionGroupEx:execute> Start Execute Command, Command = " + this.name);
       	
        if(!(args instanceof SessionGroupDataEx) ) {
            String rspErrorCode = "RECEAIMCM001";
            String msg = makeException(rspErrorCode, null);
            adapter_logger.error("DeleteSessionGroupEx:execute> Invalid Data Type, Msg = " + msg);            
            throw new CommandException(msg);
        }
        
        try {          
            SessionGroupDataEx data = (SessionGroupDataEx)args;
        	SNAAdapterManager.getInstance().deleteLuGroupInfoEx(data);
        }
        catch (Exception e) {
            String rspErrorCode = "RECEAIMCM002";
            String msg = makeException(rspErrorCode, e);
            adapter_logger.error("InsertSessionGroupEx:execute> Exception Occur, Msg = " + msg, e);            
//            e.printStackTrace();
            throw new CommandException(msg);
        }
        return "success";
    }
}
