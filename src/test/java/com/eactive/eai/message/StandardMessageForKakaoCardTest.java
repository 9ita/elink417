package com.eactive.eai.message;

import java.util.ArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.eactive.eai.message.parser.StandardReader;

public class StandardMessageForKakaoCardTest {
   static Logger logger = LoggerFactory.getLogger(StandardMessageForKakaoCardTest.class);
   /*
    * 공통부 까지 : 702
    * 메시지부   : 510
    */
   
   static String strString ="";

   static String jsonString =
       "{                                                      "
      +"  \"HEADER\":{                                         "
      +"    \"GUID\":\"20240430144504425-MCIXXXXXX00001-001\", "
      +"    \"FMSG_REQ_RES_DSTCD\":\"S\",                      "
      +"    \"CHNL_CLCD\":\"ITR\",                             "
      +"    \"FRST_TRNM_IPAD\":\"127.0.0.1\",                  "
      +"    \"GNRZ_TMOT_TM\":\"050\",                          "
      +"    \"SYS_ENV_DSTCD\":\"D\",                           "
      +"    \"CARD_TX_TYP_DSTCD\" : \"O\",                     "
      +"    \"MICRO_SVC_UUID\":\"\"                            "
      +"  },                                                   "
      +"  \"COMMON\":{                                         "
      +"    \"GROUP_CMP_CD\":\"090\",                          "
      +"    \"TX_BRCD\":\"0000\",                              "
      +"    \"RLTR_BRCD\":\"0000\",                            "
      +"    \"TLRNO\":\"000000\",                              "
      +"    \"TX_DT\":\"20240507\",                             "
      +"    \"TX_TM\":\"120000\",                            "
      +"    \"PROCS_RSLT_DSTCD\":\"\",                         "
      +"    \"OUT_FMSG_DSTCD\":\"\"                            "
      +"  },                                                   "
      +"  \"INTERFACE_COMMON\":{                               "
      +"    \"IF_ID\":\"ITR_TMP_00001\",                       "
      +"    \"API_PATH\":\"\",                                 "
      +"    \"PRCS_RSLT_RCV_API_PATH\":\"\",                   "
      +"    \"IOSD_DSTCD\":\"1\",                              "
      +"    \"OTSD_INST_CHNL_CD\":\"\",                        "
      +"    \"OTX_RSTR_YN\":\"N\",                             "
      +"    \"MCI_SESN_ID\":\"\",                              "
      +"    \"MCI_INSTNC_ID\":\"\",                            "
      +"    \"GTWY_SESN_ID\":\"\",                             "
      +"    \"GTWY_INSTNC_ID\":\"\"                            "
      +"  },                                                   "
      +"  \"DATA\":{                                           "
      +"    \"data1\":\"ITR_TMP_00001\",                       "
      +"    \"date2\":\"\"                                     "
      +"  }                                                    "
      +"}                                                      "
      ;
   
   
//   static String flatString = "20240430144504425-MCIXXXXXX00001-001RITR127.0.0.1                              050DO                                    0900000000000000020240507120000      ITR_TMP_00001                                                                                                                                                                                                                                                                                                                                                                                                                       1   N                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      12345678900987654321@@";
   static String flatString = "20240430144504425-MCIXXXXXX00001-001SITR127.0.0.1                              050DO                                    0900000000000000020240507120000      ITR_TMP_00001                                                                                                                                                                                                                                                                                                                                                                                                                       1   N                                                                                                                        12345678900987654321@@";

   public StandardMessageForKakaoCardTest() {

   }
	public static StandardItem getFactory(String name, int level, int type, int size, int fieldType, int length,
			int dataType, String refPath, String refValue, String value, String desc) {
		return StandardItemFactory.createStandardItem(name, level, type, size, fieldType, length, dataType, refPath,
				refValue, value, desc);
	}
   
   public static StandardMessage generateMessageFromItemList() {
      // Test generator from List definition (with default values)
      logger.debug("\n>> ----------------------------------------------------------------------------------");
      logger.debug(">> Test generator from List definition ( with default values)");
      ArrayList<StandardItem> list = new ArrayList<StandardItem>();
      StandardItem group = null;
      StandardItem item = null;
      group  = getFactory("HEADER",1,3,1,1,0,1,"","","","표준전문헤더부");//표준전문헤더부\n 
      list.add(group );
      item  = getFactory("GUID",2,2,1,1,36,1,"","","","GUID");//GUID
      list.add(item );
      item  = getFactory("FMSG_REQ_RES_DSTCD",2,2,1,1,1,1,"","","","전문요청응답구별코드");//전문요청응답구별코드
      list.add(item );
      item  = getFactory("CHNL_CLCD",2,2,1,1,3,1,"","","","채널분류코드");//채널분류코드
      list.add(item );
      item  = getFactory("FRST_TRNM_IPAD",2,2,1,1,39,1,"","","","최초전송IP주소");//최초전송IP주소
      list.add(item );
      item  = getFactory("GNRZ_TMOT_TM",2,2,1,1,3,1,"","","","총괄타임아웃시간");//총괄타임아웃시간
      list.add(item );
      item  = getFactory("SYS_ENV_DSTCD",2,2,1,1,1,1,"","","","시스템환경구별코드");//시스템환경구별코드
      list.add(item );
      item  = getFactory("CARD_TX_TYP_DSTCD",2,2,1,1,1,1,"","","","거래유형구별코드");//거래유형구별코드
      list.add(item );
      item  = getFactory("MICRO_SVC_UUID",2,2,1,1,36,1,"","","","마이크로서비스UUID");//마이크로서비스UUID
      list.add(item );
      group  = getFactory("COMMON",1,3,1,1,0,1,"","","","표준전문공통부");//표준전문공통부
      list.add(group );
      item  = getFactory("GROUP_CMP_CD",2,2,1,1,3,1,"","","","그룹회사코드");//그룹회사코드
      list.add(item );
      item  = getFactory("TX_BRCD",2,2,1,1,4,1,"","","","거래부점코드");//거래부점코드
      list.add(item );
      item  = getFactory("RLTR_BRCD",2,2,1,1,4,1,"","","","실거래부점코드");//실거래부점코드
      list.add(item );
      item  = getFactory("TLRNO",2,2,1,1,6,1,"","","","텔러번호");//텔러번호
      list.add(item );
      item  = getFactory("TX_DT",2,2,1,1,8,1,"","","","거래일자");//거래일자
      list.add(item );
      item  = getFactory("TX_TM",2,2,1,1,9,1,"","","","거래시간");//거래시간
      list.add(item );
      item  = getFactory("PROCS_RSLT_DSTCD",2,2,1,1,2,1,"","","","처리결과구별코드");//처리결과구별코드
      list.add(item );
      item  = getFactory("OUT_FMSG_DSTCD",2,2,1,1,1,1,"","","","출력전문구별코드");//출력전문구별코드
      list.add(item );
      group  = getFactory("INTERFACE_COMMON",1,3,1,1,0,1,"","","","통합IF공통부");//통합IF공통부
      list.add(group );
      item  = getFactory("IF_ID",2,2,1,1,20,1,"","","","인터페이스ID");//인터페이스ID
      list.add(item );
      item  = getFactory("API_PATH",2,2,1,1,200,1,"","","","API경로");//API경로
      list.add(item );
      item  = getFactory("PROCS_RSLT_RCV_API_PATH",2,2,1,1,200,1,"","","","처리결과수신API경로");//처리결과수신API경로
      list.add(item );
      item  = getFactory("IOSD_DSTCD",2,2,1,1,1,1,"","","","대내외구별코드");//대내외구별코드
      list.add(item );
      item  = getFactory("OTSD_INST_CHNL_CD",2,2,1,1,3,1,"","","","대외기관채널코드");//대외기관채널코드
      list.add(item );
      item  = getFactory("OTX_RSTR_YN",2,2,1,1,1,1,"","","","원거래복원여부");//원거래복원여부
      list.add(item );
      item  = getFactory("MCI_SESN_ID",2,2,1,1,40,1,"","","","MCI세션ID");//MCI세션ID
      list.add(item );
      item  = getFactory("MCI_INSTNC_ID",2,2,1,1,20,1,"","","","MCI인스턴스ID");//MCI인스턴스ID
      list.add(item );
      item  = getFactory("GTWY_SESN_ID",2,2,1,1,40,1,"","","","G/W세션ID");//G/W세션ID
      list.add(item );
      item  = getFactory("GTWY_INSTNC_ID",2,2,1,1,20,1,"","","","G/W인스턴스ID");//G/W인스턴스ID
      list.add(item );
      group  = getFactory("CHL_COMMON ",1,3,1,1,0,1,"","","","표준전문채널공통부");//표준전문채널공통부
      list.add(group );
      group  = getFactory("MESSAGE",1,3,0,1,0,1,"HEADER.FMSG_REQ_RES_DSTCD","R","","표준전문메시지부");//표준전문메시지부
      list.add(group );
      item  = getFactory("OUT_ATRB_CD",2,2,1,1,1,1,"","","","출력속성코드");//출력속성코드
      list.add(item );
      item  = getFactory("OUT_MSG_CD",2,2,1,1,9,1,"","","","출력메시지코드");//출력메시지코드
      list.add(item );
      item  = getFactory("OUT_MSG_CTNT",2,2,1,1,200,1,"","","","출력메시지내용");//출력메시지내용
      list.add(item );
      item  = getFactory("OUT_MSG_DESC",2,2,1,1,300,1,"","","","출력메시지설명");//출력메시지설명
      list.add(item );
      item  = getFactory("DATA",1,9,1,1,0,1,"","","","표준전문데이터부");//표준전문데이터부
      list.add(item );
      item  = getFactory("END",1,2,1,1,2,11,"","","@@","종료부");//종류부
      list.add(item );
      
      StandardMessage message = null;;
      try {
         message = StandardMessageUtil.generate(list);
      } catch (Exception e) {
         e.printStackTrace();
         return null;
      }
      
      // TODO
      // 1. CSV -> List -> gen
      // 2. XML -> List -> gen
      // 3. JSON -> List -> gen
      logger.debug("@toCSVString\n" + message.toCSVString());
      logger.debug("@toString\n" + message.toString());
      logger.debug("@toJson\n" + message.toJson());
      
      // Test initialize getter
      logger.debug("\n>> ----------------------------------------------------------------------------------");
      logger.debug(">> Test initialize getter");
      String findItem = "StndCicsTrncd";
      logger.debug(findItem + " => " +message.findItemValue(findItem));
      
      findItem = "Header.StndCicsTrncd";
      logger.debug(findItem + " => " +message.findItemValue(findItem));
      
      findItem = "Common.TranInfo.StndCicsTrncd";
      logger.debug(findItem + " => " +message.findItemValue(findItem));
      
      logger.debug("\n>> ----------------------------------------------------------------------------------");
      logger.debug(">> Test file item with path & set value");
      StandardItem it = message.findItem(findItem);
      if(it !=null) {
         it.setValue("changed!");
      }
      logger.debug(findItem + " => " +message.findItemValue(findItem));
      
      findItem = "Common.TranInfo.StndCicsTrncd1";
      logger.debug(findItem + " => " +message.findItemValue(findItem));
      
      findItem = "Array[0].Group.gitem2";
      logger.debug(findItem + " => " +message.findItemValue(findItem));
      
      findItem = "Array[0]";
      logger.debug(findItem + " => " +message.findItem(findItem));
      
      return message;
   }
   
   public static void testJsonReader() throws Exception {
      StandardMessage message = null;;
//      message = generateMessage();
      message = generateMessageFromItemList();
      if(message == null) {
         return;
      }
      
      logger.debug(">> Test Json Parsing");
      
      logger.debug("jsonString = " +jsonString);
      
      // Test Json parsing
//      StandardReader jsonReader = new JsonReader();
      
      // Test Dynamic Loading
      StandardReader reader = null;
      String readerName = "com.eactive.eai.message.parser.JsonReader";
      Class cl = null;
      try {
         cl = Class.forName(readerName);
         reader = (StandardReader)cl.newInstance();
      } catch (ClassNotFoundException | InstantiationException | IllegalAccessException e) {
         e.printStackTrace();
         return;
      }
      reader.parse(message, jsonString);
      
      String charset = "utf-8";
      message.setBizDataCharset(charset);
      logger.debug(">> message=\n" + message);
      logger.debug(">> message.toJson()=\n" + message.toJson());
      logger.debug(">> message.toJson(false)=\n" + message.toJson(false));
      logger.debug(">> message.toPrettyJson()=\n" + message.toPrettyJson());
      logger.debug(">> message.toPrettyJson(false)=\n" + message.toPrettyJson(false));
      logger.debug(">> message.toLogList()=\n" + message.toLogList());
      // Test getter after parsing
      logger.debug("\n>> ----------------------------------------------------------------------------------");
      logger.debug(">> message.toFixedString(false)="+message.toFixedString(false).getBytes().length+"\n" + message.toFixedString(false));
      logger.debug(">> message.toFixedString(true)="+message.toFixedString(true).getBytes().length+"\n" + message.toFixedString(true));

      String findItem = null;
      logger.debug(">> Test getter after parsing");
//      findItem = "global_id";
//      logger.debug(findItem + " => " +message.findItemValue(findItem));
   }
   public static void testFlatReader() throws Exception {
      StandardMessage message = null;;
//      message = generateMessage();
      message = generateMessageFromItemList();
      if(message == null) {
         return;
      }
      
      logger.debug(">> Test Flat Parsing");
      
      logger.debug("flatString = " +flatString);
      
      // Test Dynamic Loading
      StandardReader reader = null;
      String readerName = "com.eactive.eai.message.parser.FlatReader";
      Class cl = null;
      try {
         cl = Class.forName(readerName);
         reader = (StandardReader)cl.newInstance();
      } catch (ClassNotFoundException | InstantiationException | IllegalAccessException e) {
         e.printStackTrace();
         return;
      }
      reader.parse(message, flatString);
      
      String charset = "utf-8";
      message.setBizDataCharset(charset);
      logger.debug(">> message=\n" + message);
      logger.debug(">> message.toFixedString(false)="+message.toFixedString(false).getBytes().length+"\n" + message.toFixedString(false));
      logger.debug(">> message.toFixedString(true)="+message.toFixedString(true).getBytes().length+"\n" + message.toFixedString(true));
      logger.debug(">> message.toLogList()=\n" + message.toLogList());
      // Test getter after parsing
      logger.debug("\n>> ----------------------------------------------------------------------------------");
      
   }
   
   public static void main(String[] args) throws Exception {
      //testJsonReader();
      testFlatReader();
   }

}