package com.eactive.eai.rms.onl.statistics.intfacptrncd.dao;

import java.util.List;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;

public interface IntfacPtrnCdDailyDAO {

    public List findByIntfacPtrnCd(StatisticsForm statisticsForm) throws Exception;

} 
