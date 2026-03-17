package com.eactive.eai.rms.onl.statistics.eaisvcname.service;

import java.util.List;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;

public interface EaiSvcNameCompareMonthlyService {

	public List getFindEaiSvcNameMonthlyData(StatisticsForm statisticsForm) throws Exception;

}
