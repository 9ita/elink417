package com.eactive.eai.rms.onl.statistics.stndmsguseyn.service;

import java.util.List;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;

public interface StndMsgUseYnMonthlyService {

    public List getFindMonthlyData(StatisticsForm statisticsForm) throws Exception;
}
