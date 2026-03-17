package com.eactive.eai.rms.onl.statistics.intfacptrncd.service;

import java.util.List;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;

public interface IntfacPtrnCdCompareMonthlyService {
    
    public List getFindIntfacPtrnCdMonthlyData(StatisticsForm statisticsForm) throws Exception;
}
