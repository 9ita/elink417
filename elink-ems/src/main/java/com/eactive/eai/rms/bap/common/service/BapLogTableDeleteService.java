package com.eactive.eai.rms.bap.common.service;

import java.util.HashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service("bapLogTableDeleteService")
public class BapLogTableDeleteService {

    /**
    * Logger for this class
    */

    @Autowired
    @Qualifier("bapLogTableDao")
    private BapLogTableDao bapLogTableDao;
    
    public long [] clearLogTable(HashMap<String, String> paramMap, int keyLevel) {
    	return bapLogTableDao.clearLogTable(paramMap, keyLevel);
    }
    
}
