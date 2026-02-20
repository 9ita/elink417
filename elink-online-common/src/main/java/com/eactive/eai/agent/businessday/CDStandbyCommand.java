//package com.eactive.eai.agent.businessday; 
//
//import com.eactive.eai.agent.AgentUtil;
//import com.eactive.eai.agent.command.Command;
//import com.eactive.eai.agent.command.CommandException;
//import com.eactive.eai.common.property.PropManager;
//import com.eactive.eai.common.util.Logger;
//import com.kbstar.eai.common.businessday.BusinessDayManager;
//import com.kbstar.eai.common.businessday.BusinessDayVO;
//
///** 
//* 1. 기능 : 일자전환 통지 Command
//* 2. 처리 개요 : EAI의 영업이랒를 변경
//* 3. 주의사항 
//*
//* @author  
//* @version  v 1.0.0
//* @see  관련 기능을 참조
//* @since   
//*   
//*/
//public class CDStandbyCommand extends Command
//{ 
//    /**
//	 * 
//	 */
//	private static final long serialVersionUID = 1L;
//
//	/** 
//    * 1. 기능 :  CDPrepareCommand 생성자
//    * 2. 처리 개요 : 
//    * 3. 주의사항 
//    *
//    **/
//    public CDStandbyCommand(String name) {
//        super(name);
//    }
//    
//    public CDStandbyCommand() {
//        super("CDStandbyCommand");
//    }
//    /** 
//    * 1. 기능 : 일자전환 통지 Command
//    * 2. 처리 개요 : EAI의 일자전환상태를 Prepare로 변경
//    * 3. 주의사항 
//    *
//    * @exception CommandException	Argument Type이 다르거나 Command 수행중 Excpetion이 발생할 경우
//    **/
//    public Object execute() throws CommandException
//    {
//        Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
//        if (logger.isWarn()) logger.warn(this.name + " is executed");
//        
//        try{
//        	PropManager pMan = PropManager.getInstance();
//        	pMan.setProperty("BUSINESS_DAY_CHANGE", "CHANGE_STATUS", "S");
//        	if (logger.isWarn()) logger.warn(this.name + "] 일자전환 : 일자변환상태[standby]가  사전변경으로 변경되었습니다.");
//        }catch (Exception e){
//            String rspErrorCode = "RECEAIMIM002";
//            String msg = makeException(rspErrorCode, e);
//            if (logger.isError()) logger.error(msg);
////            e.printStackTrace();
//            throw new CommandException(msg);
//        }
//        return "success";
//    }
//    
//	//	   public static void main(String args[]) throws Exception {
////	   test(String args[]);
////}
//
////private static void test(String args[]) throws Exception {
////        Command command = new CDStandbyCommand("CDPrepareCommand");
////        AgentUtil.broadcast(command);
////    }
//} 
