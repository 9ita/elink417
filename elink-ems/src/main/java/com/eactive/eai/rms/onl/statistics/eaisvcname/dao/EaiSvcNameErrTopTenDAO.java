package com.eactive.eai.rms.onl.statistics.eaisvcname.dao;

import java.util.List;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;

public interface EaiSvcNameErrTopTenDAO {

    public List findByErrEaiSvcNameTopTen(StatisticsForm statisticsForm) throws Exception;

} 
