package com.eactive.eai.rms.onl.common.sql;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class BatInterfaceSqlService extends ExtractSqlService {

   public String batInterfaceSql(String interfaceId) throws Exception {

		StringBuilder sqlBuilder = new StringBuilder();

		/** Interface **/
		List<Map<String, Object>> ea04_queryResult = select("TSEAIEA04", "INTFID", interfaceId);
		sqlBuilder.append(makeSql("TSEAIEA04", "INTFID", interfaceId, ea04_queryResult));

      /** Interface Detail (FF) **/
		List<Map<String, Object>> ea03_queryResult = select("TSEAIEA03", "INTFID", interfaceId);
		sqlBuilder.append(makeSql("TSEAIEA03", "INTFID", interfaceId, ea03_queryResult));

      /** Interface Detail (DD) **/
		List<Map<String, Object>> ea05_queryResult = select("TSEAIEA05", "INTFID", interfaceId);
		sqlBuilder.append(makeSql("TSEAIEA05", "INTFID", interfaceId, ea05_queryResult));

      /** Layout **/
      List<Map<String, Object>> es06_queryResult = select("TSEAIES06", "INTFID", interfaceId);
      sqlBuilder.append(makeSql("TSEAIES06", "INTFID", interfaceId, es06_queryResult));

      /** Schedule-InterfaceId Mapping **/
      List<Map<String, Object>> es09_queryResult = select("TSEAIES09", "INTFID", interfaceId);
      sqlBuilder.append(makeSql("TSEAIES09", "INTFID", interfaceId, es09_queryResult));

      /** Schedule **/
      String[] keysForES07 = extractKeys(es09_queryResult, "BJOBMSGSCHEID");
      List<Map<String, Object>> es07_queryResult = select("TSEAIES07", "BJOBMSGSCHEID", keysForES07);
      sqlBuilder.append(makeSql("TSEAIES07", "BJOBMSGSCHEID", keysForES07, es07_queryResult));

		return sqlBuilder.toString();
	}

}
