package com.eactive.eai.rms.onl.transaction.gwlog;

import com.eactive.eai.common.logger.GatewayLogLogger;
import com.eactive.eai.data.entity.onl.logger.*;
import com.eactive.eai.rms.common.util.StringUtils;

import com.querydsl.jpa.impl.JPAQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;

@Service
@Transactional
public class GwLogService extends GatewayLogLogger {

    public Page<GatewayLog> selectList(Pageable pageable, GwLogSearch gwLogSearch){
        QGatewayLog qGatewayLog = QGatewayLog.gatewayLog;
        JPAQuery<?> query = getJPAQueryFactory().from(qGatewayLog);

        if (StringUtils.isNotBlank(gwLogSearch.getSearchAppcode())) {
            query.where(qGatewayLog.id.appCode.containsIgnoreCase(gwLogSearch.getSearchAppcode()));
        }
        if (StringUtils.isNotBlank(gwLogSearch.getSearchEndTime())){
            query.where(qGatewayLog.id.msgYms
                    .between(gwLogSearch.getSearchStartTime(), gwLogSearch.getSearchEndTime()));
        }
        if (StringUtils.isNotBlank(gwLogSearch.getSearchUuid())) {
            query.where(qGatewayLog.id.uuid.containsIgnoreCase(gwLogSearch.getSearchUuid()));
        }
        if (StringUtils.isNotBlank(gwLogSearch.getSearchLogSeq())) {
            query.where(qGatewayLog.id.logSeq.containsIgnoreCase(gwLogSearch.getSearchLogSeq()));
        }
        if (StringUtils.isNotBlank(gwLogSearch.getSearchSendrecv())) {
            query.where(qGatewayLog.sendRecv.containsIgnoreCase(gwLogSearch.getSearchSendrecv()));
        }
        if (StringUtils.isNotBlank(gwLogSearch.getSearchAdapterName())) {
            query.where(qGatewayLog.adapterName.containsIgnoreCase(gwLogSearch.getSearchAdapterName()));
        }

        if (StringUtils.isNotBlank(gwLogSearch.getSearchTraceKey())){
            query.where(qGatewayLog.traceKey.containsIgnoreCase(gwLogSearch.getSearchTraceKey()));
        }
        long totalCount = query.select(qGatewayLog.count()).fetchOne();

        List<GatewayLog> list = query
                .select(qGatewayLog)
                .orderBy(qGatewayLog.id.uuid.desc(), qGatewayLog.id.msgYms.asc())
                .limit(1000)
                .fetch();

        return new PageImpl<>(list, pageable, totalCount);
    }

    public Page<GatewayErrorLog> selectErrList(Pageable pageable, GwLogSearch gwLogSearch){
        QGatewayErrorLog qGatewayErrorLog = QGatewayErrorLog.gatewayErrorLog;
        JPAQuery<?> query = getJPAQueryFactory().from(qGatewayErrorLog);

        if (StringUtils.isNotBlank(gwLogSearch.getSearchAppcode())) {
            query.where(qGatewayErrorLog.id.appCode.containsIgnoreCase(gwLogSearch.getSearchAppcode()));
        }
        if (StringUtils.isNotBlank(gwLogSearch.getSearchEndTime())){
            query.where(qGatewayErrorLog.id.msgYms
                    .between(gwLogSearch.getSearchStartTime(), gwLogSearch.getSearchEndTime()));
        }
        if (StringUtils.isNotBlank(gwLogSearch.getSearchUuid())) {
            query.where(qGatewayErrorLog.id.uuid.containsIgnoreCase(gwLogSearch.getSearchUuid()));
        }
        if (StringUtils.isNotBlank(gwLogSearch.getSearchLogSeq())) {
            query.where(qGatewayErrorLog.id.logSeq.containsIgnoreCase(gwLogSearch.getSearchLogSeq()));
        }
        if (StringUtils.isNotBlank(gwLogSearch.getSearchSendrecv())) {
            query.where(qGatewayErrorLog.sendRecv.containsIgnoreCase(gwLogSearch.getSearchSendrecv()));
        }
        if (StringUtils.isNotBlank(gwLogSearch.getSearchAdapterName())) {
            query.where(qGatewayErrorLog.adapterName.containsIgnoreCase(gwLogSearch.getSearchAdapterName()));
        }

        if (StringUtils.isNotBlank(gwLogSearch.getSearchTraceKey())){
            query.where(qGatewayErrorLog.traceKey.containsIgnoreCase(gwLogSearch.getSearchTraceKey()));
        }
        long totalCount = query.select(qGatewayErrorLog.count()).fetchOne();

        List<GatewayErrorLog> list = query
                .select(qGatewayErrorLog)
                .orderBy(qGatewayErrorLog.id.uuid.desc(), qGatewayErrorLog.id.msgYms.asc())
                .limit(1000)
                .fetch();

        return new PageImpl<>(list, pageable, totalCount);
    }

    public GatewayLog selectDetail(GatewayLogId gatewayLogId) {
        QGatewayLog qGatewayLog = QGatewayLog.gatewayLog;

        return getJPAQueryFactory()
                .select(qGatewayLog)
                .from(qGatewayLog)
                .where(qGatewayLog.id.eq(gatewayLogId))
                .fetchOne();
    }
}