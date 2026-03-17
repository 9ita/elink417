package com.eactive.eai.rms.onl.statistics.stndmsguseyn.dao;

import java.util.List;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;

public interface StndMsgUseYnMonthlyDAO {

    public List findByStndMsgUseYn(StatisticsForm statisticsForm) throws Exception;

} 
