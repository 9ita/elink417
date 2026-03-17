package com.eactive.eai.rms.onl.statistics.eaisvcname.service;

import java.util.List;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;

public interface EaiSvcNameErrMonthlyService {

	public List getFindErrEaiSvcNameMonthlyData(StatisticsForm statisticsForm) throws Exception;

}
