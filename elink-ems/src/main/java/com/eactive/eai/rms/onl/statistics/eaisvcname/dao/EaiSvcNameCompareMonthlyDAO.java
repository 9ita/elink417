package com.eactive.eai.rms.onl.statistics.eaisvcname.dao;

import java.util.List;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;

public interface EaiSvcNameCompareMonthlyDAO {

    public List findByTransactionEaiSvcNameMonthly(StatisticsForm statisticsForm) throws Exception;

} 
