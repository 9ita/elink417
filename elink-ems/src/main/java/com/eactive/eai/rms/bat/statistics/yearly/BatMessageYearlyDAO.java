package com.eactive.eai.rms.bat.statistics.yearly;

import java.util.HashMap;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;

@Repository("batMessageYearlyDAO")
public class BatMessageYearlyDAO extends SqlMapClientTemplateDao {

    public List selectByIntfId(HashMap<String,Object> paramMap) throws Exception{
        return this.template.queryForList("BatMessageYearly.selectByIntfId", paramMap);
    }
}
