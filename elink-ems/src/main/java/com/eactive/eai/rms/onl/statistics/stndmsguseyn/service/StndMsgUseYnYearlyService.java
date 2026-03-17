package com.eactive.eai.rms.onl.statistics.stndmsguseyn.service;

import java.util.List;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;

public interface StndMsgUseYnYearlyService {
    
    public List getFindYearlyData(StatisticsForm statisticsForm) throws Exception;

    public List getFindYearlyDataObject2_1(StatisticsForm statisticsForm) throws Exception;
    
    public List getFindYearlyDataObject2_2(StatisticsForm statisticsForm) throws Exception;

}
