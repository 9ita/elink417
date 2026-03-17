package com.eactive.eai.rms.common.combo;

import java.util.List;
import java.util.Map;

@Deprecated
public interface IbatisComboService {

	List<Map<String, Object>> selectListComboForTable(String tableName, String codeColumn, String nameColumn);

	List<Map<String, Object>> selectListComboForTable(String tableName, String codeColumn, String nameColumn,
			String where);

	List<Map<String, Object>> selectListComboForTable(String tableName, String codeColumn, String nameColumn,
			String where, String sortColumn);

	List<Map<String, Object>> selectListComboForTableWithCode(String tableName, String codeColumn, String nameColumn);

}
