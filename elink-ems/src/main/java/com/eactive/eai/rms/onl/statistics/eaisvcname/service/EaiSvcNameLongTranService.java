package com.eactive.eai.rms.onl.statistics.eaisvcname.service;

import com.eactive.eai.data.RollingTable;
import com.eactive.eai.data.entity.onl.logger.EAILog;
import com.eactive.eai.data.entity.onl.logger.QEAILog;
import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
import com.eactive.eai.rms.common.datasource.DataSourceTypeManager;
import com.eactive.eai.rms.common.util.CommonUtil;
import com.eactive.eai.rms.common.util.StringUtils;
import com.eactive.eai.rms.onl.statistics.eaisvcname.ui.EaiSvcNameLongTranSearch;
import com.eactive.eai.rms.onl.statistics.eaisvcname.ui.EaiSvcNameLongTranUI;
import com.eactive.eai.rms.onl.statistics.eaisvcname.ui.EaiSvcNameRealTimeSearch;
import com.eactive.eai.rms.onl.statistics.eaisvcname.ui.EaiSvcNameRealTimeUI;
import com.querydsl.core.Tuple;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.CaseBuilder;
import com.querydsl.core.types.dsl.EntityPathBase;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.core.types.dsl.NumberPath;
import com.querydsl.core.types.dsl.StringPath;
import com.querydsl.core.types.dsl.StringTemplate;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
public class EaiSvcNameLongTranService {

    @Autowired
    EaiSvcNameRealTimeService eaiSvcNameRealTimeService;

    public Page<EaiSvcNameLongTranUI> selectList(Pageable pageable, EaiSvcNameLongTranSearch eaiSvcNameLongTranSearch) {
        StringPath tenSec = Expressions.stringPath("tenSec");
        StringPath guid = Expressions.stringPath("guid");
        StringPath eaiSvcNameExpr = Expressions.stringPath("eaisvcname");
        StringPath stm = Expressions.stringPath("stm");
        StringPath t2TmExpr = Expressions.stringPath("t2tm");
        StringPath t3TmExpr = Expressions.stringPath("t3tm");
        StringPath t4TmExpr = Expressions.stringPath("t4tm");

        List<Tuple> tuples = eaiSvcNameRealTimeService.eaiSvcNameRealTimeSearch(eaiSvcNameLongTranSearch.getSearchStartTime(), eaiSvcNameLongTranSearch.getSearchEndTime()
                , "4", eaiSvcNameLongTranSearch.getSearchEaiSvcName());
        boolean isCurrentDataSourceTypeFEP = DataSourceContextHolder.getDataSourceType().equals(DataSourceTypeManager.getDataSourceType(DataSourceTypeManager.FEP));

        List<EaiSvcNameLongTranUI> resultList = new ArrayList<EaiSvcNameLongTranUI>();

        for (Tuple tuple : tuples) {
            EaiSvcNameLongTranUI returnObj = new EaiSvcNameLongTranUI();
            String keyGuid = tuple.get(guid).substring(0,33);
            String minTime = tuple.get(stm);
            String svcName = tuple.get(eaiSvcNameExpr);
            String strTenSec = tuple.get(tenSec);
            String sevrDstcd = "";
            String snreDvcd;

            if(StringUtils.isNotBlank(svcName) ){
                if(isCurrentDataSourceTypeFEP){
                    sevrDstcd = svcName.substring(svcName.length()-2);
                    if( "R1".equals(sevrDstcd) || "S2".equals(sevrDstcd) ){
                        snreDvcd = "타발";
                    } else {
                        snreDvcd = "당발";
                    }
                } else {
                    snreDvcd = "당발";
                }
            } else {
                snreDvcd = "";
            }

            long elMs = eaiSvcNameRealTimeService.calcMillis(tuple.get(t4TmExpr)) - eaiSvcNameRealTimeService.calcMillis(minTime);
            long tgMs = eaiSvcNameRealTimeService.calcMillis(tuple.get(t3TmExpr)) - eaiSvcNameRealTimeService.calcMillis(tuple.get(t2TmExpr));

            if( elMs <= Long.parseLong(eaiSvcNameLongTranSearch.getSearchElMs()) ){
                continue;
            }

            returnObj.setTensec(strTenSec);
            returnObj.setEaisvcname(svcName);
            returnObj.setElms(elMs);
            returnObj.setTgms(tgMs);
            returnObj.setSnredvcd(snreDvcd);
            returnObj.setGuid(keyGuid);

            resultList.add(returnObj);
        }

        // 정렬
        resultList.sort(Comparator
                .comparing(EaiSvcNameLongTranUI::getTensec, Comparator.reverseOrder()));

        int fromIndex = pageable.getPageNumber() * pageable.getPageSize();
        int toIndex = Math.min(fromIndex + pageable.getPageSize(), resultList.size());

        // 페이징 처리
        List<EaiSvcNameLongTranUI> subList = resultList.subList(fromIndex, toIndex);

        return new PageImpl<>(subList, pageable, resultList.size());
    }

}