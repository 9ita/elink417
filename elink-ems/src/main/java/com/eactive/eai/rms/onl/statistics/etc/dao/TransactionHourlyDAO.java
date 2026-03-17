package com.eactive.eai.rms.onl.statistics.etc.dao;

import java.util.List;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;

public interface TransactionHourlyDAO {

    public List findByTransactionHourly(StatisticsForm statisticsForm) throws Exception;

} 
