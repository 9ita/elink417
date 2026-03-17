package com.eactive.eai.rms.onl.statistics.etc.service;

import java.util.List;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;

public interface ResponseTimeHourlyService {

    public List getFindResponseTimeHourlyData(StatisticsForm statisticsForm) throws Exception;
}
