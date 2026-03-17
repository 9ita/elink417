package com.eactive.eai.rms.onl.statistics.stndmsguseyn.service;

import java.util.List;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;

public interface StndMsgUseYnDailyService {
    
    public List getFindDailyData(StatisticsForm statisticsForm) throws Exception;
}
