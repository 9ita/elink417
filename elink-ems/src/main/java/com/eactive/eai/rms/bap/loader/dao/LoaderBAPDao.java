package com.eactive.eai.rms.bap.loader.dao;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import com.eactive.eai.rms.common.datasource.DataSourceType;

/**
 * The Class LayoutDao.
 * <ul>
 * <li>1. Function :</li>
 * <li>2. Summary :</li>
 * <li>3. Notification :</li>
 * </ul>
 */
public interface LoaderBAPDao {
	
    public int load(DataSourceType dt,String table, ArrayList list) ;
    
    public List<LinkedHashMap> selectTableData( DataSourceType dataSourceType, String tableName, String key1, String param1 ) ;

}
