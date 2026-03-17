package com.eactive.eai.rms.onl.statistics.eaisvcname.service;

import com.eactive.eai.data.RollingTable;
import com.eactive.eai.data.entity.onl.logger.EAILog;
import com.eactive.eai.data.entity.onl.logger.QEAILog;
import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
import com.eactive.eai.rms.common.datasource.DataSourceTypeManager;
import com.eactive.eai.rms.common.util.CommonUtil;
import com.eactive.eai.rms.onl.statistics.eaisvcname.ui.EaiSvcNameRealTimeSearch;
import com.eactive.eai.rms.onl.statistics.eaisvcname.ui.EaiSvcNameRealTimeUI;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.Tuple;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.CaseBuilder;
import com.querydsl.core.types.dsl.EntityPathBase;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.core.types.dsl.NumberExpression;
import com.querydsl.core.types.dsl.NumberPath;
import com.querydsl.core.types.dsl.StringPath;
import com.querydsl.core.types.dsl.StringTemplate;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EaiSvcNameRealTimeService {

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private ApplicationContext applicationContext;

    public static final String BID_INTERFACE = "XXX_CRD_00001R1";

    public Page<EaiSvcNameRealTimeUI> selectList(Pageable pageable, EaiSvcNameRealTimeSearch eaiSvcNameRealTimeSearch) {
        StringPath tenSec = Expressions.stringPath("tenSec");
        StringPath minMsgdpstymsExpr = Expressions.stringPath("minmsgdpstyms");
        StringPath eaiSvcNameExpr = Expressions.stringPath("eaisvcname");
        NumberPath<Long> logSeqSumExpr = Expressions.numberPath(Long.class, "logseqsum");
        StringPath eaiErrCdExpr = Expressions.stringPath("eaierrcd");
        StringPath stm = Expressions.stringPath("stm");
        StringPath t2TmExpr = Expressions.stringPath("t2tm");
        StringPath t3TmExpr = Expressions.stringPath("t3tm");
        StringPath t4TmExpr = Expressions.stringPath("t4tm");

        List<Tuple> tuples = eaiSvcNameRealTimeSearch(eaiSvcNameRealTimeSearch.getSearchStartTime(), eaiSvcNameRealTimeSearch.getSearchEndTime()
                , eaiSvcNameRealTimeSearch.getSearchTimeType(), eaiSvcNameRealTimeSearch.getSearchEaiSvcName());

        Map<String, EaiSvcNameRealTimeUI> map = new HashMap<>();

        for (Tuple tuple : tuples) {
            String minTime = tuple.get(stm);
            String svcName = tuple.get(eaiSvcNameExpr).substring(0,3);
            String sourceName = tuple.get(eaiSvcNameExpr).substring(0,3);
            String targetName = tuple.get(eaiSvcNameExpr).substring(4,7);
            long logSum = tuple.get(logSeqSumExpr);
            String errCd = tuple.get(eaiErrCdExpr);
            String strTenSec = tuple.get(tenSec);

            boolean isErr = logSum != 1000 || (errCd != null && !errCd.trim().isEmpty());
            long rawElMs = calcMillis(tuple.get(t4TmExpr)) - calcMillis(minTime);
            long rawTgMs = calcMillis(tuple.get(t3TmExpr)) - calcMillis(tuple.get(t2TmExpr));

            final long elMs = isErr ? 0 : rawElMs;
            final long tgMs = isErr ? 0 : rawTgMs;

            //맵에서 찾을 키로설정
            String findKey = strTenSec + "|" + svcName;

            map.compute(findKey, (k, val) -> {
                if (val == null) {
                    return new EaiSvcNameRealTimeUI(strTenSec, svcName, sourceName, targetName, 1, isErr ? 1 : 0,
                            elMs, elMs, elMs, tgMs, tgMs, tgMs);
                } else {
                    val.setCountall(val.getCountall() + 1);
                    if (isErr) val.setCounterr(val.getCounterr() + 1);
                    val.setTotmintime(Math.min(val.getTotmintime(), elMs));
                    val.setTotmaxtime(Math.max(val.getTotmaxtime(), elMs));
                    val.setTotavrtime(val.getTotavrtime() + elMs);
                    val.setCrdmintime(Math.min(val.getCrdmintime(), tgMs));
                    val.setCrdmaxtime(Math.max(val.getCrdmaxtime(), tgMs));
                    val.setCrdavrtime(val.getCrdavrtime() + tgMs);
                    return val;
                }
            });
        }

        List<EaiSvcNameRealTimeUI> resultList = new ArrayList<>(map.values());
        // 평균
        for (EaiSvcNameRealTimeUI ui : resultList) {
            int count = ui.getCountall();
            if (count > 0) {
                ui.setTotavrtime(Math.round((float)ui.getTotavrtime() / count));
                ui.setCrdavrtime(Math.round((float)ui.getCrdavrtime() / count));
            }
        }
        // 정렬
        resultList.sort(Comparator
                .comparing(EaiSvcNameRealTimeUI::getEaisvcname)
                .thenComparing(EaiSvcNameRealTimeUI::getTensec));

        return new PageImpl<>(resultList, pageable, resultList.size());
    }

    public long calcMillis(String timestamp) {
        if (timestamp == null || timestamp.length() < 17) return 0;
        try {
            int hh = Integer.parseInt(timestamp.substring(8, 10));
            int mm = Integer.parseInt(timestamp.substring(10, 12));
            int ss = Integer.parseInt(timestamp.substring(12, 14));
            int ms = Integer.parseInt(timestamp.substring(14, 17));
            return hh * 3600000L + mm * 60000L + ss * 1000L + ms;
        } catch (Exception e) {
            return 0;
        }
    }

    public List<Tuple> eaiSvcNameRealTimeSearch(String searchStartTime, String searchEndTime, String searchTimeType, String eaiSvcName){
        QEAILog qeaiLog = QEAILog.eAILog;
        long time = CommonUtil.getCalendar(searchStartTime.substring(0,8)).getTimeInMillis();
        EAILog eaiLog = (EAILog) applicationContext.getBean(RollingTable.class, EAILog.class, time);
        EntityPathBase<?> path = new EntityPathBase<>(eaiLog.getClass(), qeaiLog.getMetadata().getName());
        JPAQuery<?> query = new JPAQueryFactory(entityManager).from(path);

        StringTemplate groupKey = Expressions.stringTemplate("substr({0},1,33)||{1}", qeaiLog.pguid,qeaiLog.keymgtmsgctnt);
        StringPath tenSec = Expressions.stringPath("tenSec");
        StringPath guid = Expressions.stringPath("guid");
        StringPath eaiSvcNameExpr = Expressions.stringPath("eaisvcname");
        NumberPath<Long> logSeqSumExpr = Expressions.numberPath(Long.class, "logseqsum");
        // 2026.03.12 Querydsl 호환성: Querydsl 6 집계 API에 맞춰 합계 expression을 분리한다.
        NumberExpression<Long> logSeqSumAggregateExpr = qeaiLog.id.logprcssserno.castToNum(Long.class).sumAggregate();
        StringPath eaiErrCdExpr = Expressions.stringPath("eaierrcd");
        StringPath stm = Expressions.stringPath("stm");
        StringPath t2TmExpr = Expressions.stringPath("t2tm");
        StringPath t3TmExpr = Expressions.stringPath("t3tm");
        StringPath t4TmExpr = Expressions.stringPath("t4tm");

        BooleanBuilder predicate = new BooleanBuilder();

        predicate.and(qeaiLog.id.msgdpstyms.between(searchStartTime,searchEndTime));

        if (StringUtils.isNotBlank(eaiSvcName)) {
            String[] svcNames = eaiSvcName.split(",");
            BooleanBuilder svcCondition = new BooleanBuilder();

            for(String svc : svcNames){
                if(StringUtils.isNotBlank(svc)){
                    svcCondition.or(qeaiLog.eaisvcname.like(svc.trim().concat("%")));
                }
            }

            predicate.and(svcCondition);
        }

        boolean isCurrentDataSourceTypeMCI = DataSourceContextHolder.getDataSourceType().equals(DataSourceTypeManager.getDataSourceType(DataSourceTypeManager.MCI));

        if( isCurrentDataSourceTypeMCI ){
            predicate.and(qeaiLog.eaisvcname.ne(BID_INTERFACE));
        }

        int searchTime = Integer.parseInt(searchTimeType) + 8;

        List<Tuple> returnObj = query.select(
                        qeaiLog.id.msgdpstyms.substring(8,searchTime).min().as(tenSec)
                        , groupKey.as(guid)
                        , qeaiLog.eaisvcname.min().as(eaiSvcNameExpr)
                        , logSeqSumAggregateExpr.as(logSeqSumExpr)
                        , qeaiLog.eaierrcd.max().as(eaiErrCdExpr)
                        , qeaiLog.id.msgdpstyms.min().as(stm)
                        , new CaseBuilder().when(qeaiLog.id.logprcssserno.eq("200")).then(qeaiLog.msgprcssyms).otherwise("00000000000000000").max().as(t2TmExpr)
                        , new CaseBuilder().when(qeaiLog.id.logprcssserno.eq("300")).then(qeaiLog.msgprcssyms).otherwise("00000000000000000").max().as(t3TmExpr)
                        , new CaseBuilder().when(qeaiLog.id.logprcssserno.eq("400")).then(qeaiLog.msgprcssyms).otherwise("00000000000000000").max().as(t4TmExpr)
                )
                .from(qeaiLog)
                .where(predicate)
                .groupBy(groupKey)
                .fetch();

        return returnObj;
    }

}
