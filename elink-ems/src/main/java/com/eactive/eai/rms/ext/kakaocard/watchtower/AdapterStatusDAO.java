package com.eactive.eai.rms.ext.kakaocard.watchtower;

import com.eactive.eai.rms.common.base.SqlMapClientTemplateDao;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class AdapterStatusDAO extends SqlMapClientTemplateDao {

    public List<Map<String, String>> selectAdapterNameDesc() {
        return template.queryForList("AdapterStatus.selectAdapterNameDesc", new HashMap<>());
    }

}
