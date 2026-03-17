package com.eactive.eai.rms.onl.statistics.intfacptrncd.service;

import java.util.List;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;

public interface IntfacPtrnCdDailyService {

    public List getFindDailyData(StatisticsForm statisticsForm) throws Exception;
}
