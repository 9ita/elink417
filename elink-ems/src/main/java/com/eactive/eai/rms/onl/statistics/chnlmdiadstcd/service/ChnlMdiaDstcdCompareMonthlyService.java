package com.eactive.eai.rms.onl.statistics.chnlmdiadstcd.service;

import java.util.List;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;

public interface ChnlMdiaDstcdCompareMonthlyService {
    
    public List getFindChnlMdiaDstcdMonthlyData(StatisticsForm statisticsForm) throws Exception;
}
