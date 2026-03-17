package com.eactive.eai.rms.onl.statistics.chnlmdiadstcd.service;

import java.util.List;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;

public interface ChnlMdiaDstcdMonthlyService {
    
    public List getFindMonthlyData(StatisticsForm statisticsForm) throws Exception;
}
