package com.eactive.eai.rms.onl.statistics.eaibzwkdstcd.service;

import java.util.List;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;

public interface EaiBzwkDstcdCompareMonthlyService {
    
    public List getFindEaiBzwkDstcdMonthlyData(StatisticsForm statisticsForm) throws Exception;
}
