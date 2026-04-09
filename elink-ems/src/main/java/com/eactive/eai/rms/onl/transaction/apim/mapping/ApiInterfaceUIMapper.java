package com.eactive.eai.rms.onl.transaction.apim.mapping;

import java.util.ArrayList;
import java.util.List;

import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageItem;
import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageItemId;
import com.eactive.eai.rms.onl.manage.serviceinfo.stdmessage.StdMessageItemUI;
import com.eactive.eai.rms.onl.manage.serviceinfo.stdmessage.StdMessageItemUIMapper;
import org.apache.commons.lang.StringUtils;
import org.mapstruct.AfterMapping;
import org.mapstruct.InheritConfiguration;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import com.eactive.eai.data.entity.onl.message.EAIMessageEntity;
import com.eactive.eai.data.entity.onl.message.ServiceMessageEntity;
import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageInfo;
import com.eactive.eai.data.mapper.BaseMapperConfig;
import com.eactive.eai.rms.onl.transaction.apim.ApiInterfaceService;
import com.eactive.eai.rms.onl.transaction.apim.ui.ApiInterfaceUI;

@Mapper(config = BaseMapperConfig.class, uses = { StdMessageItemUIMapper.class })
public interface ApiInterfaceUIMapper {

    @Mapping(source = "eaiSvcName", target = "eaisvcname")
    @Mapping(source = "eaiBzwkDstcd", target = "eaibzwkdstcd")
    @Mapping(source = "sevrLogLvelNo", target = "sevrloglvelno", defaultValue = "3")
    @Mapping(source = "svcLogLvelNo", target = "svcloglvelno", defaultValue = "3")
    @Mapping(source = "eaiSvcDesc", target = "eaisvcdesc")
    @Mapping(source = "fromAdapter", target = "gstatsysadptrbzwkgroupname")
    @Mapping(source = "lastModifiedDate", target = "eailastamndyms")
    @Mapping(target = "svchmseonot", constant = "0")
    @Mapping(target = "svcmotivusedstcd", constant = "SYNC")
    @Mapping(target = "svcprcesdsticname", constant = "SINGLE")
    @Mapping(target = "flowctrlroutname", constant = "BASEFC")
    @Mapping(target = "intgradsticname", constant = "ONLINE")
    @Mapping(target = "svcbfclmnlogyn", constant = "0")
    @Mapping(target = "useyn", constant = "1")
    EAIMessageEntity toEaiMessageEntity(ApiInterfaceUI vo);

    @InheritInverseConfiguration(name = "toEaiMessageEntity")
    ApiInterfaceUI toVo(EAIMessageEntity eaiMessageEntity);

    @Mapping(target = "eaiSvcName", source = "eaiMessageEntity.eaisvcname")
    @Mapping(target = "eaiBzwkDstcd", source = "eaiMessageEntity.eaibzwkdstcd")
    @Mapping(target = "eaiSvcDesc", source = "eaiMessageEntity.eaisvcdesc")
    @Mapping(target = "fromAdapter", source = "eaiMessageEntity.gstatsysadptrbzwkgroupname")
    @Mapping(target = "author", source = "eaiMessageEntity.author")
    @Mapping(target = "lastModifiedDate", source = "eaiMessageEntity.eailastamndyms")
    @Mapping(target = "svcLogLvelNo", source = "eaiMessageEntity.svcloglvelno")
    @Mapping(target = "toAdapter", source = "serviceMessageEntity.psvsysadptrbzwkgroupname")
    @Mapping(target = "toutVal", source = "serviceMessageEntity.toutval")
    ApiInterfaceUI toVo(EAIMessageEntity eaiMessageEntity, ServiceMessageEntity serviceMessageEntity);

    @InheritConfiguration(name="toEaiMessageEntity")
    void updateEaiMessageEntity(ApiInterfaceUI vo, @MappingTarget EAIMessageEntity entity);

    @AfterMapping
    default void setServiceMessageEntity(ApiInterfaceUI vo, @MappingTarget ServiceMessageEntity entity) {
        String requestTransfrom = StringUtils.defaultString((String) vo.getRequestTransform());
        String requestTransformYn = StringUtils.isBlank(requestTransfrom) ? "0" : "1";

        String responseTransfrom = StringUtils.defaultString((String) vo.getResponseTransform());
        String responseTransfromYn = StringUtils.isBlank(responseTransfrom) ? "0" : "1";

        if("N".equals(vo.getTransformYn())) {
            requestTransformYn = "0";
            responseTransfromYn = "0";
        }

        entity.setChngeonot(requestTransformYn);
        entity.setBascrspnschngeonot(responseTransfromYn);
    }

    @Mapping(target = "psvsysbzwkdstcd", source = "eaiBzwkDstcd")
    @Mapping(target = "psvsysadptrbzwkgroupname", source = "toAdapter")
    @Mapping(target = "chngmsgidname", source = "requestTransform")
    @Mapping(target = "bascrspnschngmsgidname", source = "responseTransform")
    @Mapping(target = "toutval", source = "toutVal", defaultValue = "0L")
    @Mapping(target = "psvsysidname", constant = "EAIDOM")
    @Mapping(target = "psvintfacdsticname", constant = "SYNC")
    @Mapping(target = "psvsyssvcdsticname", constant = " ")
    @Mapping(target = "flovryn", constant = "0")
    @Mapping(target = "bascrspnsmsgcmprctnt", constant = " ")
    @Mapping(target = "errrspnsmsgcmprctnt", constant = " ")
    @Mapping(target = "errrspnschngeonot", constant = "0")
    @Mapping(target = "errrspnschngmsgidname", constant = " ")
    @Mapping(target = "nextsvcprcssno", constant = "1")
    @Mapping(target = "cmpensvcprcssdsticname", constant = " ")
    @Mapping(target = "suppldelyn", constant = "0")
    @Mapping(target = "hdrctrldstcd", constant = "01")
    @Mapping(target = "hdrrefclsname", constant = " ")
    void updateServiceMessageEntity(ApiInterfaceUI vo, @MappingTarget ServiceMessageEntity entity);

    @InheritConfiguration(name="updateServiceMessageEntity")
    @Mapping(target = "id.eaisvcname", source = "eaiSvcName")
    @Mapping(target = "id.svcprcssno", constant = "1")
    ServiceMessageEntity toServiceMessageEntity(ApiInterfaceUI vo);

    @Mapping(target = "eaisvcname", source = "eaiSvcName")
    @Mapping(target = "eaisendrecv", source = "sendRecvType")
    @Mapping(target = "eaidirection", source = "inOutType")
    @Mapping(target = "standardMessageItems", source = "standardMessageItems")
    StandardMessageInfo toStandardMessageInfo(ApiInterfaceUI vo);

    @AfterMapping
    default void setStandardMessageInfo(ApiInterfaceUI vo, @MappingTarget StandardMessageInfo entity) throws RuntimeException {
        String eaiSvcName = entity.getEaisvcname();
        String inboundAdapterGroupName = (String) vo.getFromAdapter();
        String inboundRestPath = (String) vo.getInboundRestPath();
        String inboundHttpMethod = (String) vo.getInboundHttpMethod();

        String inboundMethod = StringUtils.defaultString(inboundHttpMethod, "POST").toUpperCase();

        List<String> headerValues = vo.getHeaderValues();

        String stdMessageKey = inboundAdapterGroupName + ApiInterfaceService.STEMSG_METHOD_DELIMITER + inboundMethod;

        if(vo.getIsHeaderRouting() != null && vo.getIsHeaderRouting() && headerValues != null && headerValues.size() > 0){
            stdMessageKey += ApiInterfaceService.STEMSG_SERVICE_HEADER_DELIMITER + String.join(ApiInterfaceService.STEMSG_HEADER_SEPARATOR, headerValues);
        }else{
            if(StringUtils.isBlank(inboundRestPath)) {
                throw new RuntimeException("inbound 서비스 URL이 정의되어 있지 않습니다.");
            }
            stdMessageKey += ApiInterfaceService.STEMSG_SERVICE_URL_DELIMITER + inboundRestPath;
        }

        entity.setBzwksvckeyname(stdMessageKey);

        List<StandardMessageItem> standardMessageItems = entity.getStandardMessageItems();
        if(standardMessageItems != null){
            for (StandardMessageItem standardMessageItem : standardMessageItems){
                standardMessageItem.getId().setBzwksvckeyname(stdMessageKey);
            }
        }

        String eaiTranName = eaiSvcName.substring(0, eaiSvcName.length() - 2);
        entity.setEaitranname(eaiTranName);
    }

}
