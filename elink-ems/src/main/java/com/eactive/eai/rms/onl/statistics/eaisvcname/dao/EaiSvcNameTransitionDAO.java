package com.eactive.eai.rms.onl.statistics.eaisvcname.dao;

import java.util.List;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;

public interface EaiSvcNameTransitionDAO {

    public List findByTransitionEaiSvcName(StatisticsForm statisticsForm) throws Exception;

} 
