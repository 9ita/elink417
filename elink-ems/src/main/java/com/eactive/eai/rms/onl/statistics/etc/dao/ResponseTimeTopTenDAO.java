package com.eactive.eai.rms.onl.statistics.etc.dao;

import java.util.List;

public interface ResponseTimeTopTenDAO {

    public List findRequestTime2Second(String yyyyMM) throws Exception;

} 
