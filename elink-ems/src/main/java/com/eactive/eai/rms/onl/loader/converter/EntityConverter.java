package com.eactive.eai.rms.onl.loader.converter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.eactive.eai.data.entity.onl.b2bextractor.B2BExtract;
import com.eactive.eai.data.entity.onl.b2bextractor.B2BExtractId;
import com.eactive.eai.data.entity.onl.bizkey.BizKey;
import com.eactive.eai.data.entity.onl.bizkey.BizKeyId;
import com.eactive.eai.data.entity.onl.message.CondPerRtgInfoEntity;
import com.eactive.eai.data.entity.onl.message.CondPerRtgInfoEntityId;
import com.eactive.eai.data.entity.onl.message.EAIMessageEntity;
import com.eactive.eai.data.entity.onl.message.EAIReferenceMessage;
import com.eactive.eai.data.entity.onl.message.EAIReferenceMessageId;
import com.eactive.eai.data.entity.onl.message.ServiceMessageEntity;
import com.eactive.eai.data.entity.onl.message.ServiceMessageEntityId;
import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageInfo;
import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageItem;
import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageItemId;
import com.eactive.eai.data.entity.onl.submessage.SubMessageInfo;
import com.eactive.eai.data.entity.onl.submessage.SubMessageItem;
import com.eactive.eai.data.entity.onl.submessage.SubMessageItemId;
import com.eactive.eai.data.entity.onl.transformer.layout.LayoutEntity;
import com.eactive.eai.data.entity.onl.transformer.layout.LayoutItemEntity;
import com.eactive.eai.data.entity.onl.transformer.layout.LayoutItemEntityId;
import com.eactive.eai.data.entity.onl.transformer.transform.TransformEntity;
import com.eactive.eai.data.entity.onl.transformer.transform.TransformItemEntity;
import com.eactive.eai.data.entity.onl.transformer.transform.TransformItemEntityId;
import com.eactive.eai.data.entity.onl.transformer.transform.TransformTypeEntity;
import com.eactive.eai.data.entity.onl.transformer.transform.TransformTypeEntityId;

/**
 * [추가 2026-01-24] HashMap to JPA Entity 변환 담당 클래스
 * TransactionLoader2ServiceImpl에서 분리
 */
@Component
public class EntityConverter {

	/**
	 * HashMap을 LayoutEntity로 변환
	 */
	public List<LayoutEntity> convertToLayoutEntities(ArrayList<HashMap> mapList) {
		List<LayoutEntity> entities = new ArrayList<>();
		for (HashMap map : mapList) {
			LayoutEntity entity = new LayoutEntity();

			entity.setLoutname((String)map.get("LOUTNAME"));
			entity.setLoutptrnname((String)map.get("LOUTPTRNNAME"));
			entity.setLoutdesc((String)map.get("LOUTDESC"));
			entity.setEaibzwkdstcd((String)map.get("EAIBZWKDSTCD"));
			entity.setUapplname((String)map.get("UAPPLNAME"));
			entity.setSysintfacname((String)map.get("SYSINTFACNAME"));
			entity.setAuthor((String)map.get("AUTHOR"));
			entity.setEaisevrdstcd("F"); // [수정 2026-01-13] EAISEVRDSTCD = F 고정
			entity.setModfimgtstusdstcd((String)map.get("MODFIMGTSTUSDSTCD"));
			entity.setUseyn((String)map.get("USEYN"));
			entity.setVerinfo((String)map.get("VERINFO"));

			entities.add(entity);
		}
		return entities;
	}

	/**
	 * HashMap을 LayoutItemEntity로 변환
	 */
	public List<LayoutItemEntity> convertToLayoutItemEntities(ArrayList<HashMap> mapList) {
		List<LayoutItemEntity> entities = new ArrayList<>();
		for (HashMap map : mapList) {
			LayoutItemEntity entity = new LayoutItemEntity();

			LayoutItemEntityId id = new LayoutItemEntityId();
			id.setLoutname((String)map.get("LOUTNAME"));
			id.setLoutitemname((String)map.get("LOUTITEMNAME"));
			id.setLoutitemserno(toInteger((String)map.get("LOUTITEMSERNO")));
			entity.setId(id);

			entity.setLoutitemidname(toInteger((String)map.get("LOUTITEMIDNAME")));
			entity.setParntloutitemidname(toInteger((String)map.get("PARNTLOUTITEMIDNAME")));
			entity.setLoutitemdesc((String)map.get("LOUTITEMDESC"));
			entity.setLoutitemnodeptrnidname(toInteger((String)map.get("LOUTITEMNODEPTRNIDNAME")));
			entity.setLoutitemptrnidname(toInteger((String)map.get("LOUTITEMPTRNIDNAME")));
			entity.setLoutitempathname((String)map.get("LOUTITEMPATHNAME"));
			entity.setLoutitemlencnt(toInteger((String)map.get("LOUTITEMLENCNT")));
			entity.setLoutitemrefinfo((String)map.get("LOUTITEMREFINFO"));
			entity.setLoutitemrefinfo2((String)map.get("LOUTITEMREFINFO2"));
			entity.setLoutitemoccurptrndstcd((String)map.get("LOUTITEMOCCURPTRNDSTCD"));
			entity.setLoutitemmaxoccurnoitm(toInteger((String)map.get("LOUTITEMMAXOCCURNOITM")));
			entity.setLoutitemminoccurnoitm(toInteger((String)map.get("LOUTITEMMINOCCURNOITM")));
			entity.setLoutitembascval((String)map.get("LOUTITEMBASCVAL"));
			entity.setLoutitemmskyn((String)map.get("LOUTITEMMSKYN"));
			entity.setLoutdptcnt(toInteger((String)map.get("LOUTDPTCNT")));
			entity.setDecptlencnt(toInteger((String)map.get("DECPTLENCNT")));
			entity.setLoutitemrefptrnidname((String)map.get("LOUTITEMREFPTRNIDNAME"));
			entity.setLoutitemmasklength(toInteger((String)map.get("LOUTITEMMASKLENGTH")));
			entity.setMultilang((String)map.get("MULTILANG"));

			entities.add(entity);
		}
		return entities;
	}

	/**
	 * HashMap을 TransformEntity로 변환 (TR01, TR02, TR03 포함)
	 */
	public List<TransformEntity> convertToTransformEntities(
			ArrayList<HashMap> transformList,
			ArrayList<HashMap> transformTypeList,
			ArrayList<HashMap> transformItemList) {

		List<TransformEntity> entities = new ArrayList<>();

		if (transformList == null) return entities;

		for (HashMap map : transformList) {
			TransformEntity entity = new TransformEntity();

			String cnvsnname = (String)map.get("CNVSNNAME");
			entity.setCnvsnname(cnvsnname);
			entity.setCnvsndesc((String)map.get("CNVSNDESC"));
			entity.setEaisevrdstcd("F"); // [수정 2026-01-13] EAISEVRDSTCD = F 고정
			entity.setModfimgtstusdstcd((String)map.get("MODFIMGTSTUSDSTCD"));
			entity.setUseyn((String)map.get("USEYN"));
			entity.setVerinfo((String)map.get("VERINFO"));
			entity.setAuthor((String)map.get("AUTHOR"));

			// TransformType (TSEAITR02) 추가
			if (transformTypeList != null) {
				List<TransformTypeEntity> typeEntities = new ArrayList<>();
				for (HashMap typeMap : transformTypeList) {
					if (cnvsnname.equals(typeMap.get("CNVSNNAME"))) {
						TransformTypeEntity typeEntity = new TransformTypeEntity();
						TransformTypeEntityId typeId = new TransformTypeEntityId();
						typeId.setCnvsnname(cnvsnname);
						typeId.setLoutname((String)typeMap.get("LOUTNAME"));
						typeId.setSourcrsultdstcd((String)typeMap.get("SOURCRSULTDSTCD"));
						typeEntity.setId(typeId);
						typeEntities.add(typeEntity);
					}
				}
				entity.setTransformTypeEntities(typeEntities);
			}

			// TransformItem (TSEAITR03) 추가
			if (transformItemList != null) {
				List<TransformItemEntity> itemEntities = new ArrayList<>();
				for (HashMap itemMap : transformItemList) {
					if (cnvsnname.equals(itemMap.get("CNVSNNAME"))) {
						TransformItemEntity itemEntity = new TransformItemEntity();
						TransformItemEntityId itemId = new TransformItemEntityId();
						itemId.setCnvsnname(cnvsnname);
						itemId.setCnvsnrsultitempathname((String)itemMap.get("CNVSNRSULTITEMPATHNAME"));
						itemEntity.setId(itemId);
						itemEntity.setCnvsnitemserno(toInteger((String)itemMap.get("CNVSNITEMSERNO")));
						itemEntity.setCnvsncmdname((String)itemMap.get("CNVSNCMDNAME"));
						itemEntity.setCnvsnitembascval((String)itemMap.get("CNVSNITEMBASCVAL"));
						itemEntities.add(itemEntity);
					}
				}
				entity.setTransformItemEntities(itemEntities);
			}

			entities.add(entity);
		}

		return entities;
	}

	/**
	 * HashMap을 EAIMessageEntity (HE01)로 변환
	 */
	public List<EAIMessageEntity> convertToEAIMessageEntities(ArrayList<HashMap> mapList) {
		List<EAIMessageEntity> entities = new ArrayList<>();
		for (HashMap map : mapList) {
			EAIMessageEntity entity = new EAIMessageEntity();

			entity.setEaisvcname((String)map.get("EAISVCNAME"));
			entity.setAuthor((String)map.get("AUTHOR"));
			entity.setDmnderrchngidname((String)map.get("DMNDERRCHNGIDNAME"));
			entity.setDmnderrfldname((String)map.get("DMNDERRFLDNAME"));
			entity.setEaibzwkdstcd((String)map.get("EAIBZWKDSTCD"));
			entity.setEaigroupcocd((String)map.get("EAIGROUPCOCD"));
			// [추가 2026-01-03] EAILASTAMNDYMS 필드 설정 (NOT NULL 제약 조건)
			entity.setEailastamndyms(LocalDateTime.now());
			entity.setEaisevrdstcd("F"); // [수정 2026-01-13] EAISEVRDSTCD = F 고정
			entity.setEaisvcdesc((String)map.get("EAISVCDESC"));
			entity.setErreaisvcname((String)map.get("ERREAISVCNAME"));
			entity.setExtbizcd((String)map.get("EXTBIZCD"));
			entity.setFlowctrlroutname((String)map.get("FLOWCTRLROUTNAME"));
			entity.setGstatsysadptrbzwkgroupname((String)map.get("GSTATSYSADPTRBZWKGROUPNAME"));
			entity.setInternalexternaldvcd((String)map.get("INTERNALEXTERNALDVCD"));
			entity.setIntgradsticname((String)map.get("INTGRADSTICNAME"));
			entity.setModfimgtstusdstcd((String)map.get("MODFIMGTSTUSDSTCD"));
			entity.setRefkey((String)map.get("REFKEY"));
			entity.setRspnserrchngidname((String)map.get("RSPNSERRCHNGIDNAME"));
			entity.setRspnserrfldname((String)map.get("RSPNSERRFLDNAME"));
			entity.setSevrloglvelno(toInteger((String)map.get("SEVRLOGLVELNO")));
			entity.setSvcbfclmnlogyn((String)map.get("SVCBFCLMNLOGYN"));
			entity.setSvchmseonot((String)map.get("SVCHMSEONOT"));
			entity.setSvcloglvelno(toInteger((String)map.get("SVCLOGLVELNO")));
			entity.setSvcmotivusedstcd((String)map.get("SVCMOTIVUSEDSTCD"));
			entity.setSvcprcesdsticname((String)map.get("SVCPRCESDSTICNAME"));
			entity.setTrantype("R"); // [수정 2026-01-13] TRANTYPE = R 고정
			entity.setTxid((String)map.get("TXID"));
			entity.setUseyn((String)map.get("USEYN"));
			entity.setVerinfo((String)map.get("VERINFO"));

			entities.add(entity);
		}
		return entities;
	}

	/**
	 * HashMap을 ServiceMessageEntity (HE02)로 변환 (Map 사용, DB 조회 없이)
	 */
	public List<ServiceMessageEntity> convertToServiceMessageEntitiesWithMap(ArrayList<HashMap> mapList, Map<String, EAIMessageEntity> eaiMessageMap) {
		List<ServiceMessageEntity> entities = new ArrayList<>();
		for (HashMap map : mapList) {
			ServiceMessageEntity entity = new ServiceMessageEntity();

			ServiceMessageEntityId id = new ServiceMessageEntityId();
			id.setEaisvcname((String)map.get("EAISVCNAME"));
			id.setSvcprcssno(toInteger((String)map.get("SVCPRCSSNO")));
			entity.setId(id);

			// Map에서 EAIMessageEntity 가져오기 (DB 조회 없이)
			String eaisvcname = (String)map.get("EAISVCNAME");
			if (eaisvcname != null && eaiMessageMap.containsKey(eaisvcname)) {
				entity.setEaimessage(eaiMessageMap.get(eaisvcname));
			}

			entity.setBascrspnschngeonot((String)map.get("BASCRSPNSCHNGEONOT"));
			entity.setBascrspnschngmsgidname((String)map.get("BASCRSPNSCHNGMSGIDNAME"));
			entity.setBascrspnsmsgcmprctnt((String)map.get("BASCRSPNSMSGCMPRCTNT"));
			entity.setChngeonot((String)map.get("CHNGEONOT"));
			entity.setChngmsgidname((String)map.get("CHNGMSGIDNAME"));
			entity.setCmpensvcprcssdsticname((String)map.get("CMPENSVCPRCSSDSTICNAME"));
			entity.setErrrspnschngeonot((String)map.get("ERRRSPNSCHNGEONOT"));
			entity.setErrrspnschngmsgidname((String)map.get("ERRRSPNSCHNGMSGIDNAME"));
			entity.setErrrspnsmsgcmprctnt((String)map.get("ERRRSPNSMSGCMPRCTNT"));
			entity.setFlovryn((String)map.get("FLOVRYN"));
			entity.setHdrctrldstcd((String)map.get("HDRCTRLDSTCD"));
			entity.setHdrrefclsname((String)map.get("HDRREFCLSNAME"));
			entity.setNextsvcprcssno(toInteger((String)map.get("NEXTSVCPRCSSNO")));
			entity.setOutbndroutname((String)map.get("OUTBNDROUTNAME"));
			entity.setPsvintfacdsticname((String)map.get("PSVINTFACDSTICNAME"));
			entity.setPsvsysadptrbzwkgroupname((String)map.get("PSVSYSADPTRBZWKGROUPNAME"));
			entity.setPsvsysbzwkdstcd((String)map.get("PSVSYSBZWKDSTCD"));
			entity.setPsvsysidname((String)map.get("PSVSYSIDNAME"));
			entity.setPsvsyssvcdsticname((String)map.get("PSVSYSSVCDSTICNAME"));
			entity.setRestoption((String)map.get("RESTOPTION"));
			entity.setSuppldelyn((String)map.get("SUPPLDELYN"));
			entity.setTimeoutcode((String)map.get("TIMEOUTCODE"));
			String toutval = (String)map.get("TOUTVAL");
			if (toutval != null && !toutval.trim().isEmpty()) {
				try {
					entity.setToutval(Long.parseLong(toutval.trim()));
				} catch (NumberFormatException e) {
					entity.setToutval(null);
				}
			}

			entities.add(entity);
		}
		return entities;
	}

	/**
	 * HashMap을 EAIReferenceMessage (MS02)로 변환 (Map 사용, DB 조회 없이)
	 */
	public List<EAIReferenceMessage> convertToEAIReferenceMessageEntitiesWithMap(ArrayList<HashMap> mapList, Map<String, ServiceMessageEntity> serviceMessageMap) {
		List<EAIReferenceMessage> entities = new ArrayList<>();
		for (HashMap map : mapList) {
			EAIReferenceMessage entity = new EAIReferenceMessage();

			EAIReferenceMessageId id = new EAIReferenceMessageId();
			id.setEaisvcname((String)map.get("EAISVCNAME"));
			id.setSvcprcssno(toInteger((String)map.get("SVCPRCSSNO")));
			id.setRefmsgidno(toInteger((String)map.get("REFMSGIDNO")));
			entity.setId(id);

			entity.setRefmsgidname((String)map.get("REFMSGIDNAME"));

			// Map에서 ServiceMessageEntity 가져오기 (DB 조회 없이)
			String eaisvcname = (String)map.get("EAISVCNAME");
			Integer svcprcssno = toInteger((String)map.get("SVCPRCSSNO"));
			if (eaisvcname != null && svcprcssno != null) {
				String key = eaisvcname + "_" + svcprcssno;
				if (serviceMessageMap.containsKey(key)) {
					entity.setServiceMessageEntity(serviceMessageMap.get(key));
				}
			}

			entities.add(entity);
		}
		return entities;
	}

	/**
	 * HashMap을 CondPerRtgInfoEntity (FR01)로 변환 (Map 사용, DB 조회 없이)
	 */
	public List<CondPerRtgInfoEntity> convertToCondPerRtgInfoEntitiesWithMap(ArrayList<HashMap> mapList, Map<String, ServiceMessageEntity> serviceMessageMap) {
		List<CondPerRtgInfoEntity> entities = new ArrayList<>();
		for (HashMap map : mapList) {
			CondPerRtgInfoEntity entity = new CondPerRtgInfoEntity();

			CondPerRtgInfoEntityId id = new CondPerRtgInfoEntityId();
			id.setEaisvcname((String)map.get("EAISVCNAME"));
			id.setSvcprcssno(toInteger((String)map.get("SVCPRCSSNO")));
			id.setRuleserno(toInteger((String)map.get("RULESERNO")));
			entity.setId(id);

			entity.setCmprctnt((String)map.get("CMPRCTNT"));
			entity.setRsultprcssno(toInteger((String)map.get("RSULTPRCSSNO")));
			entity.setRulefldgroupname((String)map.get("RULEFLDGROUPNAME"));
			entity.setRulefldname((String)map.get("RULEFLDNAME"));

			// Map에서 ServiceMessageEntity 가져오기 (DB 조회 없이)
			String eaisvcname = (String)map.get("EAISVCNAME");
			Integer svcprcssno = toInteger((String)map.get("SVCPRCSSNO"));
			if (eaisvcname != null && svcprcssno != null) {
				String key = eaisvcname + "_" + svcprcssno;
				if (serviceMessageMap.containsKey(key)) {
					entity.setServiceMessageEntity(serviceMessageMap.get(key));
				}
			}

			entities.add(entity);
		}
		return entities;
	}

	/**
	 * HashMap을 BizKey (HS01)로 변환
	 */
	public List<BizKey> convertToBizKeyEntities(ArrayList<HashMap> mapList) {
		List<BizKey> entities = new ArrayList<>();
		for (HashMap map : mapList) {
			BizKey entity = new BizKey();

			BizKeyId id = new BizKeyId();
			id.setEaisvcname((String)map.get("EAISVCNAME"));
			id.setEtractdstcd((String)map.get("ETRACTDSTCD"));
			id.setFldprcssno(toInteger((String)map.get("FLDPRCSSNO")));
			entity.setId(id);

			entity.setBzwkfldname((String)map.get("BZWKFLDNAME"));
			entity.setEaisevrdstcd("F"); // [수정 2026-01-13] EAISEVRDSTCD = F 고정
			entity.setModfimgtstusdstcd((String)map.get("MODFIMGTSTUSDSTCD"));
			entity.setMsgdstcd((String)map.get("MSGDSTCD"));

			entities.add(entity);
		}
		return entities;
	}

	/**
	 * HashMap을 StandardMessageInfo (HS04)로 변환
	 */
	public List<StandardMessageInfo> convertToStandardMessageInfoEntities(ArrayList<HashMap> mapList) {
		List<StandardMessageInfo> entities = new ArrayList<>();
		for (HashMap map : mapList) {
			StandardMessageInfo entity = new StandardMessageInfo();

			entity.setBzwksvckeyname((String)map.get("BZWKSVCKEYNAME"));
			entity.setEaisvcname((String)map.get("EAISVCNAME"));
			entity.setEaitranname((String)map.get("EAITRANNAME"));
			entity.setEaisendrecv((String)map.get("EAISENDRECV"));
			entity.setEaidirection((String)map.get("EAIDIRECTION"));
			entity.setEaisevrdstcd("F"); // [수정 2026-01-13] EAISEVRDSTCD = F 고정
			entity.setModfimgtstusdstcd((String)map.get("MODFIMGTSTUSDSTCD"));

			entities.add(entity);
		}
		return entities;
	}

	/**
	 * HashMap을 StandardMessageItem (HS05)로 변환
	 */
	public List<StandardMessageItem> convertToStandardMessageItemEntities(ArrayList<HashMap> mapList) {
		List<StandardMessageItem> entities = new ArrayList<>();
		for (HashMap map : mapList) {
			StandardMessageItem entity = new StandardMessageItem();

			StandardMessageItemId id = new StandardMessageItemId();
			id.setBzwksvckeyname((String)map.get("BZWKSVCKEYNAME"));
			id.setColumnname((String)map.get("COLUMNNAME"));
			entity.setId(id);

			entity.setColumnvalue((String)map.get("COLUMNVALUE"));

			entities.add(entity);
		}
		return entities;
	}

	/**
	 * HashMap을 B2BExtract (HS02)로 변환
	 */
	public List<B2BExtract> convertToB2BExtractEntities(ArrayList<HashMap> mapList) {
		List<B2BExtract> entities = new ArrayList<>();
		for (HashMap map : mapList) {
			B2BExtract entity = new B2BExtract();

			B2BExtractId id = new B2BExtractId();
			id.setEaisvcname((String)map.get("EAISVCNAME"));
			id.setSvcprcssno(toInteger((String)map.get("SVCPRCSSNO")));
			entity.setId(id);

			entity.setAdptrroutclsname((String)map.get("ADPTRROUTCLSNAME"));
			entity.setSvcroutclsname((String)map.get("SVCROUTCLSNAME"));
			entity.setEaisevrdstcd("F"); // [수정 2026-01-13] EAISEVRDSTCD = F 고정
			entity.setModfimgtstusdstcd((String)map.get("MODFIMGTSTUSDSTCD"));

			entities.add(entity);
		}
		return entities;
	}

	/**
	 * HashMap을 SubMessageInfo (HS06)로 변환
	 */
	public List<SubMessageInfo> convertToSubMessageInfoEntities(ArrayList<HashMap> mapList) {
		List<SubMessageInfo> entities = new ArrayList<>();
		for (HashMap map : mapList) {
			SubMessageInfo entity = new SubMessageInfo();

			entity.setBzwksvckeyname((String)map.get("BZWKSVCKEYNAME"));
			entity.setModfimgtstusdstcd((String)map.get("MODFIMGTSTUSDSTCD"));

			entities.add(entity);
		}
		return entities;
	}

	/**
	 * HashMap을 SubMessageItem (HS07)로 변환
	 */
	public List<SubMessageItem> convertToSubMessageItemEntities(ArrayList<HashMap> mapList) {
		List<SubMessageItem> entities = new ArrayList<>();
		for (HashMap map : mapList) {
			SubMessageItem entity = new SubMessageItem();

			SubMessageItemId id = new SubMessageItemId();
			id.setBzwksvckeyname((String)map.get("BZWKSVCKEYNAME"));
			id.setColumnname((String)map.get("COLUMNNAME"));
			entity.setId(id);

			entity.setColumnvalue((String)map.get("COLUMNVALUE"));

			entities.add(entity);
		}
		return entities;
	}

	/**
	 * String을 Integer로 안전하게 변환
	 */
	public Integer toInteger(String value) {
		if (value == null || value.trim().isEmpty()) return null;
		try {
			return Integer.parseInt(value.trim());
		} catch (NumberFormatException e) {
			return null;
		}
	}
}
