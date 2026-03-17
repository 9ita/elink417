package com.eactive.eai.rms.onl.statistics.chnlmdiadstcd.service;

import java.util.List;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;

public interface ChnlMdiaDstcdDailyService {

    public List getFindDailyData(StatisticsForm statisticsForm) throws Exception;
}
