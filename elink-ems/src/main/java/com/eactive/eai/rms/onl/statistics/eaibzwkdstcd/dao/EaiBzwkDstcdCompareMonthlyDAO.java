package com.eactive.eai.rms.onl.statistics.eaibzwkdstcd.dao;

import java.util.List;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;

public interface EaiBzwkDstcdCompareMonthlyDAO {

    public List findByTransactionEaiBzwkDstcdMonthly(StatisticsForm statisticsForm) throws Exception;

} 
