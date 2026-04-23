package com.eactive.eai.rms.data.entity.onl.transform;

import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.entity.onl.message.QEAIMessageEntity;
import com.eactive.eai.data.entity.onl.message.QServiceMessageEntity;
import com.eactive.eai.data.entity.onl.transformer.transform.QTransformEntity;
import com.eactive.eai.data.entity.onl.transformer.transform.TransformEntity;
import com.eactive.eai.data.jpa.AbstractDataService;
import com.eactive.eai.rms.common.login.LoginVo;
import com.eactive.eai.rms.common.login.SessionManager;
import com.eactive.eai.rms.data.entity.onl.bzwkdstcd.QUserBusiness;
import com.eactive.eai.rms.onl.common.exception.BizException;
import com.querydsl.core.Tuple;
import com.querydsl.jpa.impl.JPAQuery;

@Service
@Transactional
public class TransformService extends AbstractDataService<TransformEntity, String, TransformEMSRepository> {

	public Page<TransformEaiMessage> findAll(Pageable pageable, String searchCnvsnName, String searchCnvsnDesc,
											 String searchBizCode, String searchIfSvcCd) {

		QTransformEntity qTransformEntity = QTransformEntity.transformEntity;
		QUserBusiness qUserBusiness = QUserBusiness.userBusiness;

		QServiceMessageEntity req = new QServiceMessageEntity("req");
		QServiceMessageEntity res = new QServiceMessageEntity("res");
		QServiceMessageEntity err = new QServiceMessageEntity("err");

		QEAIMessageEntity reqMsg = new QEAIMessageEntity("reqMsg");
		QEAIMessageEntity resMsg = new QEAIMessageEntity("resMsg");
		QEAIMessageEntity errMsg = new QEAIMessageEntity("errMsg");

		LoginVo loginVo = SessionManager.getLoginVo();

		if (loginVo == null) {
			throw new BizException("세션 정보가 없습니다.");
		}

		JPAQuery<String> userBusinessSubQuery = new JPAQuery<>()
				.select(qUserBusiness.id.eaiBzwkDstcd)
				.from(qUserBusiness)
				.where(qUserBusiness.id.userId.eq(loginVo.getUserId()));

		JPAQuery<?> baseQuery = getJPAQueryFactory()
				.from(qTransformEntity)
				.leftJoin(req)
				.on(qTransformEntity.cnvsnname.eq(req.chngmsgidname)
						.and(req.id.svcprcssno.eq(1)))
				.leftJoin(res)
				.on(qTransformEntity.cnvsnname.eq(res.bascrspnschngmsgidname)
						.and(res.id.svcprcssno.eq(1)))
				.leftJoin(err)
				.on(qTransformEntity.cnvsnname.eq(err.errrspnschngmsgidname)
						.and(err.id.svcprcssno.eq(1)))
				.leftJoin(reqMsg)
				.on(req.id.eaisvcname.eq(reqMsg.eaisvcname))
				.leftJoin(resMsg)
				.on(res.id.eaisvcname.eq(resMsg.eaisvcname))
				.leftJoin(errMsg)
				.on(err.id.eaisvcname.eq(errMsg.eaisvcname))
				.where(
						reqMsg.eaibzwkdstcd.in(userBusinessSubQuery)
								.or(resMsg.eaibzwkdstcd.in(userBusinessSubQuery))
								.or(errMsg.eaibzwkdstcd.in(userBusinessSubQuery))
								.or(reqMsg.eaibzwkdstcd.isNull()
										.and(resMsg.eaibzwkdstcd.isNull())
										.and(errMsg.eaibzwkdstcd.isNull()))
				);

		if (StringUtils.isNotBlank(searchCnvsnName)) {
			baseQuery.where(qTransformEntity.cnvsnname.containsIgnoreCase(searchCnvsnName));
		}

		if (StringUtils.isNotBlank(searchCnvsnDesc)) {
			baseQuery.where(qTransformEntity.cnvsndesc.containsIgnoreCase(searchCnvsnDesc));
		}

		if (StringUtils.isNotBlank(searchBizCode)) {
			baseQuery.where(
					reqMsg.eaibzwkdstcd.containsIgnoreCase(searchBizCode)
							.or(resMsg.eaibzwkdstcd.containsIgnoreCase(searchBizCode))
							.or(errMsg.eaibzwkdstcd.containsIgnoreCase(searchBizCode)));
		}

		if (StringUtils.isNotBlank(searchIfSvcCd)) {
			baseQuery.where(
					reqMsg.eaisvcname.containsIgnoreCase(searchIfSvcCd)
							.or(resMsg.eaisvcname.containsIgnoreCase(searchIfSvcCd))
							.or(errMsg.eaisvcname.containsIgnoreCase(searchIfSvcCd)));
		}

		Long totalCountObj = baseQuery.clone()
				.select(qTransformEntity.cnvsnname.countDistinct())
				.fetchOne();

		long totalCount = totalCountObj != null ? totalCountObj : 0L;

		List<Tuple> tuples = baseQuery.clone()
				.select(
						qTransformEntity,
						reqMsg.eaisvcname, reqMsg.eaibzwkdstcd, reqMsg.eaisvcdesc,
						resMsg.eaisvcname, resMsg.eaibzwkdstcd, resMsg.eaisvcdesc,
						errMsg.eaisvcname, errMsg.eaibzwkdstcd, errMsg.eaisvcdesc
				)
				.orderBy(qTransformEntity.cnvsnname.asc())
				.offset(pageable.getOffset())
				.limit(pageable.getPageSize())
				.fetch();

		List<TransformEaiMessage> transformEntities = tuples.stream().map(tuple -> {
			TransformEntity transformEntity = tuple.get(qTransformEntity);

			String eaisvcname = null;
			String eaibzwkdstcd = null;
			String eaisvcdesc = null;

			if (StringUtils.isNotBlank(tuple.get(reqMsg.eaisvcname))) {
				eaisvcname = tuple.get(reqMsg.eaisvcname);
				eaibzwkdstcd = tuple.get(reqMsg.eaibzwkdstcd);
				eaisvcdesc = tuple.get(reqMsg.eaisvcdesc);
			} else if (StringUtils.isNotBlank(tuple.get(resMsg.eaisvcname))) {
				eaisvcname = tuple.get(resMsg.eaisvcname);
				eaibzwkdstcd = tuple.get(resMsg.eaibzwkdstcd);
				eaisvcdesc = tuple.get(resMsg.eaisvcdesc);
			} else if (StringUtils.isNotBlank(tuple.get(errMsg.eaisvcname))) {
				eaisvcname = tuple.get(errMsg.eaisvcname);
				eaibzwkdstcd = tuple.get(errMsg.eaibzwkdstcd);
				eaisvcdesc = tuple.get(errMsg.eaisvcdesc);
			}

			return new TransformEaiMessage(transformEntity, eaisvcname, eaibzwkdstcd, eaisvcdesc);
		}).collect(Collectors.toList());

		return new PageImpl<>(transformEntities, pageable, totalCount);
	}
}