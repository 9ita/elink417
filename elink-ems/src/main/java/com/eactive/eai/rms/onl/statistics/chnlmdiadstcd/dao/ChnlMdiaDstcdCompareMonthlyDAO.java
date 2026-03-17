package com.eactive.eai.rms.onl.statistics.chnlmdiadstcd.dao;

import java.util.List;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;

public interface ChnlMdiaDstcdCompareMonthlyDAO {

    public List findByTransactionChnlMdiaDstcdMonthly(StatisticsForm statisticsForm) throws Exception;

} 
