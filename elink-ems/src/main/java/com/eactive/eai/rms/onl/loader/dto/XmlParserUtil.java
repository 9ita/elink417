package com.eactive.eai.rms.onl.loader.dto;

import com.eactive.eai.data.entity.onl.message.EAIMessageEntity;
import com.eactive.eai.data.entity.onl.message.ServiceMessageEntity;
import com.eactive.eai.data.entity.onl.message.ServiceMessageEntityId;
import com.eactive.eai.data.entity.onl.transformer.layout.LayoutEntity;
import com.eactive.eai.data.entity.onl.transformer.layout.LayoutItemEntity;
import com.eactive.eai.data.entity.onl.transformer.layout.LayoutItemEntityId;
import com.eactive.eai.data.entity.onl.transformer.transform.TransformEntity;
import com.eactive.eai.data.entity.onl.transformer.transform.TransformItemEntity;
import com.eactive.eai.data.entity.onl.transformer.transform.TransformItemEntityId;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.input.SAXBuilder;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * XML 파싱 및 DTO/Entity 변환 유틸리티
 */
public class XmlParserUtil {

    /**
     * XML 문자열을 LayoutUploadDto로 변환
     */
    public static LayoutUploadDto parseLayoutXmlToDto(String xmlBody, String bzwkDstcd, String fileName) throws Exception {
        try {
            InputStream inputStream = new ByteArrayInputStream(xmlBody.getBytes(StandardCharsets.UTF_8));
            SAXBuilder saxBuilder = new SAXBuilder();
            Document document = saxBuilder.build(inputStream);
            Element rootElement = document.getRootElement();

            LayoutUploadDto dto = new LayoutUploadDto();
            String layoutName = fileName.replace(".xml", "");
            dto.setLoutname(layoutName);
            dto.setLoutptrnname(getElementText(rootElement, "loutptrnname", ""));
            dto.setLoutdesc(getElementText(rootElement, "loutdesc", "Layout from XML"));
            dto.setEaibzwkdstcd(bzwkDstcd);
            dto.setUapplname(getElementText(rootElement, "uapplname", ""));
            dto.setSysintfacname(getElementText(rootElement, "sysintfacname", ""));
            dto.setAuthor(getElementText(rootElement, "author", "SYSTEM"));
            dto.setEaisevrdstcd(getElementText(rootElement, "eaisevrdstcd", "1"));
            dto.setModfimgtstusdstcd(getElementText(rootElement, "modfimgtstusdstcd", "1"));
            dto.setUseyn(getElementText(rootElement, "useyn", "1"));
            dto.setVerinfo(getElementText(rootElement, "verinfo", "00001"));
            dto.setLastamndhms(LocalDateTime.now());

            List<LayoutUploadDto.LayoutItemDto> items = new ArrayList<>();
            Element itemsElement = rootElement.getChild("items");
            if (itemsElement != null) {
                List<Element> itemElements = itemsElement.getChildren("item");
                int sequenceNo = 0;
                for (Element itemElement : itemElements) {
                    sequenceNo++;
                    LayoutUploadDto.LayoutItemDto itemDto = new LayoutUploadDto.LayoutItemDto();
                    itemDto.setLoutitemname(getElementText(itemElement, "loutitemname", ""));
                    itemDto.setLoutitemserno(sequenceNo);
                    itemDto.setLoutitemidname(getElementInt(itemElement, "loutitemidname", 0));
                    itemDto.setParntloutitemidname(getElementInt(itemElement, "parntloutitemidname", 0));
                    itemDto.setLoutitemdesc(getElementText(itemElement, "loutitemdesc", ""));
                    itemDto.setLoutitemnodeptrnidname(getElementInt(itemElement, "loutitemnodeptrnidname", 0));
                    itemDto.setLoutitemptrnidname(getElementInt(itemElement, "loutitemptrnidname", 0));
                    itemDto.setLoutitempathname(getElementText(itemElement, "loutitempathname", ""));
                    itemDto.setLoutitemlencnt(getElementInt(itemElement, "loutitemlencnt", 0));
                    itemDto.setLoutitemrefinfo(getElementText(itemElement, "loutitemrefinfo", ""));
                    itemDto.setLoutitemrefinfo2(getElementText(itemElement, "loutitemrefinfo2", ""));
                    itemDto.setLoutitemoccurptrndstcd(getElementText(itemElement, "loutitemoccurptrndstcd", ""));
                    itemDto.setLoutitemmaxoccurnoitm(getElementInt(itemElement, "loutitemmaxoccurnoitm", 0));
                    itemDto.setLoutitemminoccurnoitm(getElementInt(itemElement, "loutitemminoccurnoitm", 0));
                    itemDto.setLoutitembascval(getElementText(itemElement, "loutitembascval", ""));
                    itemDto.setLoutitemmskyn(getElementText(itemElement, "loutitemmskyn", "N"));
                    itemDto.setLoutdptcnt(getElementInt(itemElement, "loutdptcnt", 0));
                    items.add(itemDto);
                }
            }
            dto.setItems(items);

            return dto;
        } catch (Exception e) {
            throw new Exception("Layout XML 파싱 오류: " + e.getMessage(), e);
        }
    }

    /**
     * LayoutUploadDto를 LayoutEntity로 변환
     */
    public static LayoutEntity convertToLayoutEntity(LayoutUploadDto dto) {
        LayoutEntity entity = new LayoutEntity();
        entity.setLoutname(dto.getLoutname());
        entity.setLoutptrnname(dto.getLoutptrnname());
        entity.setLoutdesc(dto.getLoutdesc());
        entity.setEaibzwkdstcd(dto.getEaibzwkdstcd());
        entity.setUapplname(dto.getUapplname());
        entity.setSysintfacname(dto.getSysintfacname());
        entity.setAuthor(dto.getAuthor());
        entity.setEaisevrdstcd(dto.getEaisevrdstcd());
        entity.setModfimgtstusdstcd(dto.getModfimgtstusdstcd());
        entity.setUseyn(dto.getUseyn());
        entity.setVerinfo(dto.getVerinfo());
        entity.setLastamndhms(dto.getLastamndhms());

        List<LayoutItemEntity> itemEntities = new ArrayList<>();
        if (dto.getItems() != null) {
            for (LayoutUploadDto.LayoutItemDto itemDto : dto.getItems()) {
                LayoutItemEntityId id = new LayoutItemEntityId();
                id.setLoutname(dto.getLoutname());
                id.setLoutitemname(itemDto.getLoutitemname());
                id.setLoutitemserno(itemDto.getLoutitemserno());

                LayoutItemEntity itemEntity = new LayoutItemEntity(id);
                itemEntity.setLoutitemidname(itemDto.getLoutitemidname());
                itemEntity.setParntloutitemidname(itemDto.getParntloutitemidname());
                itemEntity.setLoutitemdesc(itemDto.getLoutitemdesc());
                itemEntity.setLoutitemnodeptrnidname(itemDto.getLoutitemnodeptrnidname());
                itemEntity.setLoutitemptrnidname(itemDto.getLoutitemptrnidname());
                itemEntity.setLoutitempathname(itemDto.getLoutitempathname());
                itemEntity.setLoutitemlencnt(itemDto.getLoutitemlencnt());
                itemEntity.setLoutitemrefinfo(itemDto.getLoutitemrefinfo());
                itemEntity.setLoutitemrefinfo2(itemDto.getLoutitemrefinfo2());
                itemEntity.setLoutitemoccurptrndstcd(itemDto.getLoutitemoccurptrndstcd());
                itemEntity.setLoutitemmaxoccurnoitm(itemDto.getLoutitemmaxoccurnoitm());
                itemEntity.setLoutitemminoccurnoitm(itemDto.getLoutitemminoccurnoitm());
                itemEntity.setLoutitembascval(itemDto.getLoutitembascval());
                itemEntity.setLoutitemmskyn(itemDto.getLoutitemmskyn());
                itemEntity.setLoutdptcnt(itemDto.getLoutdptcnt());

                itemEntities.add(itemEntity);
            }
        }
        entity.setLayoutItemEntities(itemEntities);

        return entity;
    }

    /**
     * XML 문자열을 TransformUploadDto로 변환
     */
    public static TransformUploadDto parseTransformXmlToDto(String xmlBody, String fileName) throws Exception {
        try {
            InputStream inputStream = new ByteArrayInputStream(xmlBody.getBytes(StandardCharsets.UTF_8));
            SAXBuilder saxBuilder = new SAXBuilder();
            Document document = saxBuilder.build(inputStream);
            Element rootElement = document.getRootElement();

            TransformUploadDto dto = new TransformUploadDto();
            String transformName = fileName.replace(".xml", "");
            dto.setCnvsnname(transformName);
            dto.setCnvsndesc(getElementText(rootElement, "cnvsndesc", "Transform from XML"));
            dto.setAuthor(getElementText(rootElement, "author", "SYSTEM"));
            dto.setEaisevrdstcd(getElementText(rootElement, "eaisevrdstcd", "1"));
            dto.setModfimgtstusdstcd(getElementText(rootElement, "modfimgtstusdstcd", "1"));
            dto.setUseyn(getElementText(rootElement, "useyn", "1"));
            dto.setVerinfo(getElementText(rootElement, "verinfo", "00001"));
            dto.setLastamndhms(LocalDateTime.now());

            List<TransformUploadDto.TransformItemDto> items = new ArrayList<>();
            Element itemsElement = rootElement.getChild("items");
            if (itemsElement != null) {
                List<Element> itemElements = itemsElement.getChildren("item");
                int sequenceNo = 0;
                for (Element itemElement : itemElements) {
                    sequenceNo++;
                    TransformUploadDto.TransformItemDto itemDto = new TransformUploadDto.TransformItemDto();
                    itemDto.setCnvsnrsultitempathname(getElementText(itemElement, "cnvsnrsultitempathname", ""));
                    itemDto.setCnvsncmdname(getElementText(itemElement, "cnvsncmdname", ""));
                    itemDto.setCnvsnitembascval(getElementText(itemElement, "cnvsnitembascval", ""));
                    itemDto.setCnvsnitemserno(sequenceNo);
                    items.add(itemDto);
                }
            }
            dto.setItems(items);

            return dto;
        } catch (Exception e) {
            throw new Exception("Transform XML 파싱 오류: " + e.getMessage(), e);
        }
    }

    /**
     * TransformUploadDto를 TransformEntity로 변환
     */
    public static TransformEntity convertToTransformEntity(TransformUploadDto dto) {
        TransformEntity entity = new TransformEntity();
        entity.setCnvsnname(dto.getCnvsnname());
        entity.setCnvsndesc(dto.getCnvsndesc());
        entity.setAuthor(dto.getAuthor());
        entity.setEaisevrdstcd(dto.getEaisevrdstcd());
        entity.setModfimgtstusdstcd(dto.getModfimgtstusdstcd());
        entity.setUseyn(dto.getUseyn());
        entity.setVerinfo(dto.getVerinfo());
        entity.setLastamndhms(dto.getLastamndhms());

        List<TransformItemEntity> itemEntities = new ArrayList<>();
        if (dto.getItems() != null) {
            for (TransformUploadDto.TransformItemDto itemDto : dto.getItems()) {
                TransformItemEntityId id = new TransformItemEntityId();
                id.setCnvsnname(dto.getCnvsnname());
                id.setCnvsnrsultitempathname(itemDto.getCnvsnrsultitempathname());

                TransformItemEntity itemEntity = new TransformItemEntity();
                itemEntity.setId(id);
                itemEntity.setCnvsncmdname(itemDto.getCnvsncmdname());
                itemEntity.setCnvsnitembascval(itemDto.getCnvsnitembascval());
                itemEntity.setCnvsnitemserno(itemDto.getCnvsnitemserno());

                itemEntities.add(itemEntity);
            }
        }
        entity.setTransformItemEntities(itemEntities);

        return entity;
    }

    /**
     * XML 문자열을 InterfaceUploadDto로 변환
     */
    public static InterfaceUploadDto parseInterfaceXmlToDto(String xmlBody, String bzwkDstcd, String fileName) throws Exception {
        try {
            InputStream inputStream = new ByteArrayInputStream(xmlBody.getBytes(StandardCharsets.UTF_8));
            SAXBuilder saxBuilder = new SAXBuilder();
            Document document = saxBuilder.build(inputStream);
            Element rootElement = document.getRootElement();

            InterfaceUploadDto dto = new InterfaceUploadDto();
            String serviceName = fileName.replace(".xml", "");
            dto.setEaisvcname(serviceName);
            dto.setEaisvcdesc(getElementText(rootElement, "eaisvcdesc", "Interface from XML"));
            dto.setEaibzwkdstcd(bzwkDstcd);
            dto.setAuthor(getElementText(rootElement, "author", "SYSTEM"));
            dto.setEaisevrdstcd(getElementText(rootElement, "eaisevrdstcd", "1"));
            dto.setModfimgtstusdstcd(getElementText(rootElement, "modfimgtstusdstcd", "1"));
            dto.setUseyn(getElementText(rootElement, "useyn", "1"));
            dto.setVerinfo(getElementText(rootElement, "verinfo", "00000"));
            dto.setTrantype(getElementText(rootElement, "trantype", "R"));
            dto.setEailastamndyms(LocalDateTime.now());

            dto.setFlowctrlroutname(getElementText(rootElement, "flowctrlroutname", null));
            dto.setDmnderrchngidname(getElementText(rootElement, "dmnderrchngidname", null));
            dto.setRspnserrchngidname(getElementText(rootElement, "rspnserrchngidname", null));
            dto.setRspnserrfldname(getElementText(rootElement, "rspnserrfldname", null));
            dto.setEaigroupcocd(getElementText(rootElement, "eaigroupcocd", null));
            dto.setSvcmotivusedstcd(getElementText(rootElement, "svcmotivusedstcd", null));
            dto.setSvchmseonot(getElementText(rootElement, "svchmseonot", null));
            dto.setSvcprcesdsticname(getElementText(rootElement, "svcprcesdsticname", null));
            dto.setIntgradsticname(getElementText(rootElement, "intgradsticname", null));
            dto.setSvcbfclmnlogyn(getElementText(rootElement, "svcbfclmnlogyn", null));
            dto.setGstatsysadptrbzwkgroupname(getElementText(rootElement, "gstatsysadptrbzwkgroupname", null));
            dto.setSevrloglvelno(getElementInt(rootElement, "sevrloglvelno", 0));
            dto.setSvcloglvelno(getElementInt(rootElement, "svcloglvelno", 0));

            List<InterfaceUploadDto.ServiceMessageDto> serviceMessages = new ArrayList<>();
            Element messagesElement = rootElement.getChild("serviceMessages");
            if (messagesElement != null) {
                List<Element> messageElements = messagesElement.getChildren("serviceMessage");
                for (Element messageElement : messageElements) {
                    InterfaceUploadDto.ServiceMessageDto messageDto = new InterfaceUploadDto.ServiceMessageDto();
                    messageDto.setSvcprcssno(getElementInt(messageElement, "svcprcssno", 0));
                    messageDto.setBascrspnschngeonot(getElementText(messageElement, "bascrspnschngeonot", null));
                    messageDto.setBascrspnschngmsgidname(getElementText(messageElement, "bascrspnschngmsgidname", null));
                    messageDto.setBascrspnsmsgcmprctnt(getElementText(messageElement, "bascrspnsmsgcmprctnt", null));
                    messageDto.setChngeonot(getElementText(messageElement, "chngeonot", null));
                    messageDto.setChngmsgidname(getElementText(messageElement, "chngmsgidname", null));
                    messageDto.setCmpensvcprcssdsticname(getElementText(messageElement, "cmpensvcprcssdsticname", null));
                    messageDto.setErrrspnschngeonot(getElementText(messageElement, "errrspnschngeonot", null));
                    messageDto.setErrrspnschngmsgidname(getElementText(messageElement, "errrspnschngmsgidname", null));
                    messageDto.setErrrspnsmsgcmprctnt(getElementText(messageElement, "errrspnsmsgcmprctnt", null));
                    messageDto.setFlovryn(getElementText(messageElement, "flovryn", null));
                    messageDto.setHdrctrldstcd(getElementText(messageElement, "hdrctrldstcd", null));
                    messageDto.setHdrrefclsname(getElementText(messageElement, "hdrrefclsname", null));
                    messageDto.setNextsvcprcssno(getElementInt(messageElement, "nextsvcprcssno", 0));
                    messageDto.setOutbndroutname(getElementText(messageElement, "outbndroutname", null));
                    messageDto.setPsvintfacdsticname(getElementText(messageElement, "psvintfacdsticname", null));
                    messageDto.setPsvsysadptrbzwkgroupname(getElementText(messageElement, "psvsysadptrbzwkgroupname", null));
                    messageDto.setPsvsysbzwkdstcd(getElementText(messageElement, "psvsysbzwkdstcd", null));
                    messageDto.setPsvsysidname(getElementText(messageElement, "psvsysidname", null));
                    messageDto.setPsvsyssvcdsticname(getElementText(messageElement, "psvsyssvcdsticname", null));
                    messageDto.setRestoption(getElementText(messageElement, "restoption", null));
                    messageDto.setSuppldelyn(getElementText(messageElement, "suppldelyn", null));
                    messageDto.setTimeoutcode(getElementText(messageElement, "timeoutcode", null));
                    messageDto.setToutval(getElementLong(messageElement, "toutval", 0L));
                    serviceMessages.add(messageDto);
                }
            }
            dto.setServiceMessages(serviceMessages);

            return dto;
        } catch (Exception e) {
            throw new Exception("Interface XML 파싱 오류: " + e.getMessage(), e);
        }
    }

    /**
     * InterfaceUploadDto를 EAIMessageEntity로 변환
     */
    public static EAIMessageEntity convertToInterfaceEntity(InterfaceUploadDto dto) {
        EAIMessageEntity entity = new EAIMessageEntity();
        entity.setEaisvcname(dto.getEaisvcname());
        entity.setEaisvcdesc(dto.getEaisvcdesc());
        entity.setEaibzwkdstcd(dto.getEaibzwkdstcd());
        entity.setAuthor(dto.getAuthor());
        entity.setEaisevrdstcd(dto.getEaisevrdstcd());
        entity.setModfimgtstusdstcd(dto.getModfimgtstusdstcd());
        entity.setUseyn(dto.getUseyn());
        entity.setVerinfo(dto.getVerinfo());
        entity.setTrantype(dto.getTrantype());
        entity.setEailastamndyms(dto.getEailastamndyms());

        entity.setFlowctrlroutname(dto.getFlowctrlroutname());
        entity.setDmnderrchngidname(dto.getDmnderrchngidname());
        entity.setRspnserrchngidname(dto.getRspnserrchngidname());
        entity.setRspnserrfldname(dto.getRspnserrfldname());
        entity.setEaigroupcocd(dto.getEaigroupcocd());
        entity.setSvcmotivusedstcd(dto.getSvcmotivusedstcd());
        entity.setSvchmseonot(dto.getSvchmseonot());
        entity.setSvcprcesdsticname(dto.getSvcprcesdsticname());
        entity.setIntgradsticname(dto.getIntgradsticname());
        entity.setSvcbfclmnlogyn(dto.getSvcbfclmnlogyn());
        entity.setGstatsysadptrbzwkgroupname(dto.getGstatsysadptrbzwkgroupname());
        entity.setSevrloglvelno(dto.getSevrloglvelno());
        entity.setSvcloglvelno(dto.getSvcloglvelno());

        List<ServiceMessageEntity> messageEntities = new ArrayList<>();
        if (dto.getServiceMessages() != null) {
            for (InterfaceUploadDto.ServiceMessageDto messageDto : dto.getServiceMessages()) {
                ServiceMessageEntityId id = new ServiceMessageEntityId();
                id.setEaisvcname(dto.getEaisvcname());
                id.setSvcprcssno(messageDto.getSvcprcssno());

                ServiceMessageEntity messageEntity = new ServiceMessageEntity();
                messageEntity.setId(id);
                messageEntity.setBascrspnschngeonot(messageDto.getBascrspnschngeonot());
                messageEntity.setBascrspnschngmsgidname(messageDto.getBascrspnschngmsgidname());
                messageEntity.setBascrspnsmsgcmprctnt(messageDto.getBascrspnsmsgcmprctnt());
                messageEntity.setChngeonot(messageDto.getChngeonot());
                messageEntity.setChngmsgidname(messageDto.getChngmsgidname());
                messageEntity.setCmpensvcprcssdsticname(messageDto.getCmpensvcprcssdsticname());
                messageEntity.setErrrspnschngeonot(messageDto.getErrrspnschngeonot());
                messageEntity.setErrrspnschngmsgidname(messageDto.getErrrspnschngmsgidname());
                messageEntity.setErrrspnsmsgcmprctnt(messageDto.getErrrspnsmsgcmprctnt());
                messageEntity.setFlovryn(messageDto.getFlovryn());
                messageEntity.setHdrctrldstcd(messageDto.getHdrctrldstcd());
                messageEntity.setHdrrefclsname(messageDto.getHdrrefclsname());
                messageEntity.setNextsvcprcssno(messageDto.getNextsvcprcssno());
                messageEntity.setOutbndroutname(messageDto.getOutbndroutname());
                messageEntity.setPsvintfacdsticname(messageDto.getPsvintfacdsticname());
                messageEntity.setPsvsysadptrbzwkgroupname(messageDto.getPsvsysadptrbzwkgroupname());
                messageEntity.setPsvsysbzwkdstcd(messageDto.getPsvsysbzwkdstcd());
                messageEntity.setPsvsysidname(messageDto.getPsvsysidname());
                messageEntity.setPsvsyssvcdsticname(messageDto.getPsvsyssvcdsticname());
                messageEntity.setRestoption(messageDto.getRestoption());
                messageEntity.setSuppldelyn(messageDto.getSuppldelyn());
                messageEntity.setTimeoutcode(messageDto.getTimeoutcode());
                messageEntity.setToutval(messageDto.getToutval());

                messageEntities.add(messageEntity);
            }
        }
        entity.setServiceMessages(messageEntities);

        return entity;
    }

    // Helper methods
    private static String getElementText(Element parent, String childName, String defaultValue) {
        Element child = parent.getChild(childName);
        if (child != null && child.getTextTrim() != null && !child.getTextTrim().isEmpty()) {
            return child.getTextTrim();
        }
        return defaultValue;
    }

    private static Integer getElementInt(Element parent, String childName, Integer defaultValue) {
        Element child = parent.getChild(childName);
        if (child != null && child.getTextTrim() != null && !child.getTextTrim().isEmpty()) {
            try {
                return Integer.parseInt(child.getTextTrim());
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    private static Long getElementLong(Element parent, String childName, Long defaultValue) {
        Element child = parent.getChild(childName);
        if (child != null && child.getTextTrim() != null && !child.getTextTrim().isEmpty()) {
            try {
                return Long.parseLong(child.getTextTrim());
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }
}
