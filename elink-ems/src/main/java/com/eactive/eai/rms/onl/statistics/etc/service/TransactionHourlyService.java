package com.eactive.eai.rms.onl.statistics.etc.service;

import java.util.List;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;

public interface TransactionHourlyService {
    
    public List getFindHourlyData(StatisticsForm statisticsForm) throws Exception;
}
