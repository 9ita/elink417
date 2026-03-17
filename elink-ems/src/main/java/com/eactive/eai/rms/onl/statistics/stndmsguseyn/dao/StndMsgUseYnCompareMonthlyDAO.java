package com.eactive.eai.rms.onl.statistics.stndmsguseyn.dao;

import java.util.List;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;

public interface StndMsgUseYnCompareMonthlyDAO {

    public List findByTransactionStndMsgUseYnMonthly(StatisticsForm statisticsForm) throws Exception;

} 
