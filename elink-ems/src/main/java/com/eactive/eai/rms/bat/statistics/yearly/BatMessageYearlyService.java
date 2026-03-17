package com.eactive.eai.rms.bat.statistics.yearly;

import java.util.HashMap;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service("batMessageYearlyService")
public class BatMessageYearlyService {
	@Autowired
	@Qualifier("batMessageYearlyDAO")
    private BatMessageYearlyDAO dao = null;
    
    public List selectByIntfId(HashMap<String,Object> param) throws Exception{
        return dao.selectByIntfId(param);
    }

}
