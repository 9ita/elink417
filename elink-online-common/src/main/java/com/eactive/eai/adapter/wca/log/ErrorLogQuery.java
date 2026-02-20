package com.eactive.eai.adapter.wca.log; 

import com.eactive.eai.adapter.wca.servlet.TableInfoEx;

public interface ErrorLogQuery 
{ 
    /**
    *  에러 추가 query
    */
	// 20191015 Start
	// 쿼리 대소문자 변경으로 인해 변경
	/*
    public static final String INSERT_ERROR_LOG  =  "INSERT INTO "+ TableInfoEx.T_ERROR_LOG +
                                                    " (\"MsgDpstHMS\", \"AdptrGstatSevrName\", \"AdptrGroupName\", \"LUGroupName\", \"LUName\", " + 
                                                    " \"LogPrcssSerno\", \"EAISvcSerno\", \"DataDstcd\", \"EAIErrCtnt\", \"FrtimMsgDpstHMS\" )" + 
                                                    " VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
	 */
    public static final String INSERT_ERROR_LOG  =  "INSERT INTO "+ TableInfoEx.T_ERROR_LOG +
            " (MsgDpstHMS, AdptrGstatSevrName, AdptrGroupName, LUGroupName, LUName, " + 
            " LogPrcssSerno, EAISvcSerno, DataDstcd, EAIErrCtnt, FrtimMsgDpstHMS )" + 
            " VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
	// 20191015 End    
} 
