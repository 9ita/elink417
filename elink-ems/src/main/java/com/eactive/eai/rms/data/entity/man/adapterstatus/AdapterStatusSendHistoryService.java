package com.eactive.eai.rms.data.entity.man.adapterstatus;

import com.eactive.eai.data.jpa.AbstractDataService;
import com.eactive.eai.rms.ext.kakaocard.watchtower.man.AdapterStatusSendHistoryMapper;
import com.eactive.eai.rms.ext.kakaocard.watchtower.man.AdapterStatusSendHistoryUI;
import com.eactive.eai.rms.ext.kakaocard.watchtower.man.AdapterStatusSendHistoryUISearch;
import com.querydsl.core.types.dsl.BooleanExpression;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(transactionManager = "transactionManagerForEMS")
public class AdapterStatusSendHistoryService extends AbstractDataService<AdapterStatusSendHistory, Long, AdapterStatusSendHistoryRepository> {

    @Autowired
    AdapterStatusSendHistoryMapper historyMapper;

    public Page<AdapterStatusSendHistoryUI> selectList(Pageable pageable, AdapterStatusSendHistoryUISearch uiSearch) {

        QAdapterStatusSendHistory qHistory = QAdapterStatusSendHistory.adapterStatusSendHistory;

        BooleanExpression predicate =
                qHistory.datasourcename.eq(uiSearch.getServiceType());

        if (StringUtils.isNotBlank(uiSearch.getSearchChannel())) {
            predicate = predicate.and(qHistory.channel.containsIgnoreCase(uiSearch.getSearchChannel()));
        }
        if (StringUtils.isNotBlank(uiSearch.getSearchLevel())) {
            predicate = predicate.and(qHistory.level.containsIgnoreCase(uiSearch.getSearchLevel()));
        }
        if (StringUtils.isNotBlank(uiSearch.getSearchType())) {
            predicate = predicate.and(qHistory.type.containsIgnoreCase(uiSearch.getSearchType()));
        }
        if (StringUtils.isNotBlank(uiSearch.getSearchAdaptergroup())) {
            predicate = predicate.and(qHistory.adaptergroup.containsIgnoreCase(uiSearch.getSearchAdaptergroup()));
        }
        if (StringUtils.isNotBlank(uiSearch.getSearchInstance())) {
            predicate = predicate.and(qHistory.instance.containsIgnoreCase(uiSearch.getSearchInstance()));
        }
        if (StringUtils.isNotBlank(uiSearch.getSearchStatus())) {
            predicate = predicate.and(qHistory.status.containsIgnoreCase(uiSearch.getSearchStatus()));
        }
        if (uiSearch.getSearchStartTime() != null && uiSearch.getSearchEndTime() != null) {
            predicate = predicate
                    .and(qHistory.sendtime.after(uiSearch.getSearchStartTime()))
                    .and(qHistory.sendtime.before(uiSearch.getSearchEndTime()));
        }

        return repository.findAll(predicate, pageable).map(historyMapper::toVo);
    }

}
