package com.eactive.eai.common.monitor; 

import java.io.Serializable;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;

import com.eactive.eai.common.dao.DAOFactory;
import com.eactive.eai.common.errorcode.ErrorCodeHandler;
import com.eactive.eai.common.exception.ExceptionUtil;
//import com.eactive.eai.common.logger.EAILogDAO;
//import com.eactive.eai.common.logger.Keys;
//import com.eactive.eai.common.message.IFType;
import com.eactive.eai.common.logger.Keys;
import com.eactive.eai.common.server.EAIServerManager;
import com.eactive.eai.common.util.DatetimeUtil;
import com.eactive.eai.common.util.Logger;
/** 
* 1. 기능 : 해당 EAI Service Code에 대한 처리내역 통계
* 2. 처리 개요 : 
* *     - 해당 EAI Service Code에 대한 처리/에러 누적 건수
*       - 해당 EAI Service Code에 대한 EAI처리시간 합, 수동시스템 처리시간 합
*  
* 3. 주의사항 
*
* @author  : 
* @version : v 1.0.0
* @see : 관련 기능을 참조
* @since   : 
*/
public class MonitorVO implements Serializable
{ 
    /**
    * EAI Framework에서 사용하는 LogSequence의 Array	
    * Keys.LOG_SEQ_1=100, Keys.LOG_SEQ_2=200, Keys.LOG_SEQ_3=300, Keys.LOG_SEQ_4=400, Keys.LOG_SEQ_9=900
    */
    final static String[] LOG_SEQ    = {""+Keys.LOG_SEQ_1, ""+Keys.LOG_SEQ_2, ""+Keys.LOG_SEQ_3, ""+Keys.LOG_SEQ_4,""+Keys.LOG_SEQ_9,
    									"9300", "9400", "9900", // 타임아웃 키 추가
    									"S100", "S200", "S300", "S400", "S900", // 시스템 에러 (에러건수에서 시스템에러건수의 값)
    									};  
   
   /**
   * EAI Framework에서 사용되는 Default Logger
   */
    private static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
    
   /**
   * EAI Service Code
   */
    private String eaiServiceCode;          
    
   /**
   * 업무구분 코드
   */
    private String bwkCls;                  

    
    /**
     * 그룹회사코드 (KB0/KC0)
     * 2010.11.08 : 그룹사라우팅 요건
     */
	private String groupCoCd;                  

      
   /**
   * EAI 일 처리 시간 누적  (24:00)
   * 처리시간 = 메시지처리시각-메시지수신시각 (msgPssTm-msgRcvTm)
   */
    private double  sumOfprocessTime;   
    
    /**
   *  수동 시스템 일 처리 시간 누적  (24:00)
   * 처리시간 = 메시지처리시각-메시지수신시각 (msgPssTm-msgRcvTm)
   */     
    private double  psvSumOfPssTime;
    
    /**
   * EAI 최근시간  처리 시간 누적  (24:00)
   * 처리시간 = 메시지처리시각-메시지수신시각 (msgPssTm-msgRcvTm)
   */
    private double  sumOfProcessTimeInPeriod;           
    
    /**
   *  수동 시스템 최근시간 처리 시간 누적  (24:00)
   * 처리시간 = 메시지처리시각-메시지수신시각 (msgPssTm-msgRcvTm)
   */  
    private double  psvSumOfPssTimeInPeriod;
    
   /**
   *  일일 logSequence별 수신 처리 건수 누적
   */  
    private HashMap pssCnt;     
    
    /**
    *  일일 logSequence별 에러 건수 누적
    */                          
    private HashMap errPssCnt;  
    
    /**
   *  일일 복합거래의 수동시스템 처리시간 누적
   */  
    private HashMap mPsvPssTm;  
    
   /**
   *  최근시간 logSequence별 수신 처리 건수 누적
   */ 
    private HashMap pssCntInPeriod;     
    
   /**
   *  최근시간 logSequence별 에러 건수 누적
   */                 
    private HashMap errPssCntInPeriod;    
    
   /**
   *  최근시간 복합거래의 수동시스템 처리시간 누적
   */ 
    private HashMap mPsvPssTmInPeriod;          
    
   /**
   *  복합거래의 211,221,231, .. 시점의 처리시간
   */ 
    private HashMap mPsvMsgPssTm;                     
    
    /**
   *  거래 인터페이스 유형	IFType.SS || IFType.SA || IFType.AS || IFType.AA
   */ 
    private String  ifType;
    
   /**
   *  거래 유형이 SINGLE 여부인지에 대한 Flag.  거래 유형	SINGLE || COMPLEX || PCOMPLEX
   */ 
    private boolean isSingle;
    
   /**
   *  수동 시스템 처리시간 동기화를 위한 ThreadLocal
   */
    private static ThreadLocal local = new ThreadLocal();
    
    
    // 화면번호별 Count - 20110110
    private transient HashMap mScreenMap;
    
    // 거래코드별 Count - 20110110
    private transient HashMap mTranCdMap;
    
    // 어댑터별(기관) Count - 20110110
    private transient HashMap mAdapterMap;
    
    
    public MonitorVO(String eaiServiceCode) {
        this.eaiServiceCode         = eaiServiceCode;
        isSingle                    = true;
  
        this.mPsvPssTm              = new HashMap();
        this.mPsvPssTmInPeriod      = new HashMap();
        
        this.createSPssCnt();
        this.createSPssCntInPeriod();
        /*
        this.pssCnt                 = new HashMap();
        this.pssCntInPeriod         = new HashMap();      
        this.errPssCnt              = new HashMap();
        this.errPssCntInPeriod      = new HashMap();
        */
        this.mPsvMsgPssTm           = new HashMap();
        
        this.mScreenMap = new HashMap();
        this.mTranCdMap = new HashMap();
        this.mAdapterMap = new HashMap();
    }

    public String getEaiServiceCode() {
        return this.eaiServiceCode;   
    }
    
    public void setEaiServiceCode(String eaiSvcCd){
        this.eaiServiceCode = eaiSvcCd;
    }
    
    public String getBwkCls(){
        return this.bwkCls;   
    }
    
    public void setBwkCls(String bwkcls){
        this.bwkCls = bwkcls;  
    }

    public double  getSumOfprocessTime(){
        return this.sumOfprocessTime;
    }
    
    public void setSumOfprocessTime(double time){
        this.sumOfprocessTime = time;
    }

    public double  getSumOfProcessTimeInPeriod(){
        return this.sumOfProcessTimeInPeriod;
    }
    
    public void  setSumOfProcessTimeInPeriod(double time){
        this.sumOfProcessTimeInPeriod = time;
    }
    
    public String getIfType(){
        return this.ifType;
    }
    
    public void setIfType(String type){
        this.ifType = type;
    }
    
    public boolean getIsSingle(){
        return this.isSingle;
    }
    
    public void setIsSingle(boolean flag){
        this.isSingle = flag;
    }
    
    public double getPsvSumOfPssTime(){
        return this.psvSumOfPssTime;
    }
    
    public void setPsvSumOfPssTime(double time){
        this.psvSumOfPssTime = time;
    }
    
    public double getPsvSumOfPssTimeInPeriod(){
        return this.psvSumOfPssTimeInPeriod;
    }
    
    public void setPsvSumOfPssTimeInPeriod(double time){
        this.psvSumOfPssTimeInPeriod = time;
    }
   
   /** 
    * 1. 기능 : logSequence별 처리내역 집계를 위한 메소드 호출
    * 2. 처리 개요 : 
    *      - logSequence별 처리내역 집계를 위한 메소드 호출
    *      - EAI 처리시간 : AA - 200, 400구간에서 집계
    *                     : SA, AS, SS - 400 구간에서 집계
    *      - 수동시스템 처리시간 : AA를 제외하고 300구간에서 집계
    * 3. 주의사항 
    *
    * @param  ifTy - 인터페이스 타입 (AA, AS, SA, SS) 스트링
    * @param  single - 딘일거래일 경우 true, 복합/병렬거래일 경우 false
    * @param  logSequence - 로그처리구간을 나타내는 int. 단일거래의 경우 100, 200, 300, 400, 900. 복합거래의 경우 100, 211, 212, 221, 222...., 400 
    * @param  msgPssTm  - 각 구간 메시지 처리시각
    * @param  msgRcvTm  - EAI Message 수신시각.  EAI 시스템의 최초 수신시각
    * @param  iErrorCode - error 상태: 0 : 정상, 1 : 에러, 2 : 타임아웃, 3 : 시스템에러 
    * @param  svcOgNo - UUID를 나타내는 String
    **/    
    public void onEvent(String ifTy, boolean single, int logSequence, long msgPssTm, long msgRcvTm,  int iErrorCode, String svcOgNo,
    		String screnNo, String intfacSendTranCd, String adapterGroupName) throws Exception{

    	if (logger.isDebug()) {
    		logger.debug("MonitorVO["+this.eaiServiceCode+"] "+svcOgNo+" - "+logSequence+" ["+iErrorCode+"] : "
    				+msgRcvTm+" / "+(msgPssTm-msgRcvTm)+" msec");
    	}
        
        try {
            this.ifType = ifTy;
            this.isSingle = single;
            
            String logSeq = ""+logSequence;
            
            //----------------------------------------------------
            // 복합거래의 Outbound LogSequence 처리
            // TEST Code : dhlee 2006.01.31
        	//----------------------------------------------------
            if((logSequence > 200) && (logSequence < 300)) {
                if( (logSequence % 2) == 1) {
                    logSeq = "200";
                    logSequence = 200;
                }
                else {
                    logSeq = "300";
                    logSequence = 300;
                }
            }
            else if((logSequence > 300) && (logSequence < 400)) {
                if( (logSequence % 2) == 1) {
                    logSeq = "200";
                    logSequence = 200;
                }
                else {
                    logSeq = "300";
                    logSequence = 300;
                }
            }
            //----------------------------------------------------
            
            //if(isSingle == true) {
			if(this.pssCnt.size() <= 0 || this.errPssCnt.size() <= 0){
				createSPssCnt();
			}
			if(this.pssCntInPeriod.size() <= 0 || this.errPssCntInPeriod.size() <= 0){
				createSPssCntInPeriod();
			}
            /*
            } else {
                if(this.pssCnt.get(logSeq) == null){
                    this.createMPssCnt(logSeq); 
                }
                if(this.pssCntInPeriod.get(logSeq) == null){
                    this.createMPssCntInPeriod(logSeq);
                }
            }
    		*/
    		
            switch(logSequence){
                case Keys.LOG_SEQ_1 :   //100
                {      
                    count100(logSeq, msgPssTm, msgRcvTm,  iErrorCode, screnNo, intfacSendTranCd, adapterGroupName); 
                    break;
                }
                case Keys.LOG_SEQ_2 :   //200
                {
                    
                    if("AA".equals(this.ifType)){
                        count200AA(logSeq, msgPssTm, msgRcvTm,  iErrorCode, screnNo, intfacSendTranCd, adapterGroupName);
                    }
                    else{
                        count200(logSeq, msgPssTm, msgRcvTm,  iErrorCode, screnNo, intfacSendTranCd, adapterGroupName);
                    }
                    break;
                }
                case Keys.LOG_SEQ_3 :   //300
                {
                    if("AA".equals(this.ifType)){
                        count300AA(logSeq, msgPssTm, msgRcvTm,  iErrorCode, screnNo, intfacSendTranCd, adapterGroupName);
                    }
                    else{
                        count300(logSeq, msgPssTm, msgRcvTm,  iErrorCode, screnNo, intfacSendTranCd, adapterGroupName);
                    }
                    break;
                }
                case Keys.LOG_SEQ_4 :   //400
                {
                    count400(logSeq, msgPssTm, msgRcvTm,  iErrorCode, screnNo, intfacSendTranCd, adapterGroupName);
                    break;
                }
                case Keys.LOG_SEQ_9 :   //900
                {      
                    count900(logSeq, msgPssTm, msgRcvTm,  iErrorCode, screnNo, intfacSendTranCd, adapterGroupName); 
                    break;
                }
                default :
                {
                     if(this.mPsvPssTm.get(logSeq)==null){
                        this.createMPsvTm(logSeq);
                    }
                    if(this.mPsvPssTmInPeriod.get(logSeq)==null){
                        this.createMPsvTmInPeriod(logSeq); 
                    }
                    if(this.mPsvMsgPssTm.get(logSeq)==null){
                        this.mPsvMsgPssTm = new HashMap();
                    }
                    
                    if((logSequence%2) == 1){//211, 221, 231, ...
                        countM01(logSeq, msgPssTm, msgRcvTm,  iErrorCode);
                    }
                    else{                   //212, 222, 232, ...
                        countM02(logSeq, msgPssTm, msgRcvTm,  iErrorCode);     
                    }   
                    break;
                }
            }
        } catch(Exception e) {
            //if (logger.isError()) logger.error("MonitorVO["+this.eaiServiceCode+"] "+svcOgNo+" - "+logSequence+" ["+iErrorCode+"] : "+msgRcvTm+" / "+(msgPssTm-msgRcvTm)+" msec",e);
            //throw new Exception("RECEAICMT101");   
//            String msg = ErrorCodeHandler.getMessage("RECEAICMT101", new String[]{this.eaiServiceCode, svcOgNo, String.valueOf(logSequence), String.valueOf(iErrorCode), String.valueOf(msgRcvTm), String.valueOf(msgPssTm-msgRcvTm)});
            if (logger.isError()) {
            	logger.error(ExceptionUtil.make(e, "RECEAICMT101"), e);            	
            }
        }
    }
    
    /** 
    * 1. 기능 :  일일 집계를 위한 reset
    * 2. 처리 개요 : 
    *     - 일일 집계를 위한 변수 초기화
    * 3. 주의사항 
    *
    **/

    public void reset() {
         
        this.sumOfprocessTime = 0;
        this.psvSumOfPssTime = 0;     
           
        resetCount();
        
        this.resetPeriod();

    }
   
    /** 
    * 1. 기능 :  최근시간 집계를 위한 reset
    * 2. 처리 개요 : 
    *     - 최근시간 집계를 위한 변수 초기화
    * 3. 주의사항 
    **/
    public void resetPeriod() {
        
        this.sumOfProcessTimeInPeriod = 0;
        this.psvSumOfPssTimeInPeriod = 0;
         
        resetCountInPeriod();
    }
    
    /** 
    * 1. 기능 : 단일 거래의 처리 집계에 대한 key 값 반환
    * 2. 처리 개요 : 
    *     - 각 로그 구간별 처리 집계를 위한 HashMap key값을 String[] 타입으로 반환
    * 3. 주의사항 
    *
    * @return key값에 대한 String[]
    **/
    public String[] getAllPssCntKey() {  
        Iterator it = this.pssCnt.keySet().iterator();
         
        String[] psskey = new String[this.pssCnt.size()];
        String key = null;
        for(int i = 0; it.hasNext(); i++){
            key = (String)it.next();
        	if(key == null) key = "";
        	psskey[i] = key;
        }
        
        Arrays.sort(psskey);
        
        return psskey;
    }
    
    
    /** 
     * 1. 기능 : 단일 거래의 에러 처리 집계에 대한 key 값 반환
     * 2. 처리 개요 : 
     *     - 각 로그 구간별 처리 집계를 위한 HashMap key값을 String[] 타입으로 반환
     * 3. 주의사항 
     *
     * @return key값에 대한 String[]
     **/
     public String[] getAllErrPssCntKey() {  
         Iterator it = this.errPssCnt.keySet().iterator();
          
         String[] psskey = new String[this.errPssCnt.size()];  
         
         String key = null;
         for(int i = 0; it.hasNext(); i++){
             key = (String)it.next();
         	if(key == null) key = "";
         	psskey[i] = key;
         }
         
         Arrays.sort(psskey);
         return psskey;
     }
     
    
    /** 
    * 1. 기능 : 복합 거래의 처리 집계에 대한 key 값 반환
    * 2. 처리 개요 : 
    *     - 각 로그 구간별 처리 집계를 위한 HashMap key값을 String[] 타입으로 반환
    * 3. 주의사항 
    *
    * @return key값에 대한 String[]
    **/
    public String[] getAllmPsvCntKey() {  
        Iterator it = this.mPsvPssTm.keySet().iterator();
         
        String[] psskey = new String[this.mPsvPssTm.size()];  
        String key = null;
        for(int i = 0; it.hasNext(); i++){
            key = (String)it.next();
        	if(key == null) key = "";
        	psskey[i] = key;
        }
        Arrays.sort(psskey);
        return psskey;
    }
    
    public HashMap getPssCnt(){
        return this.pssCnt;
    }
    
    public void setPssCnt(HashMap map){
        this.pssCnt = map;
    }
    
    public HashMap getPssCntInPeriod(){
        return this.pssCntInPeriod;
    }
 
    public void setPssCntInPeriod(HashMap map){
        this.pssCntInPeriod = map;
    }
    
    public HashMap getErrPssCnt(){
        return this.errPssCnt;
    }
    
    public void setErrPssCnt(HashMap map){
        this.errPssCnt = map;   
    }
    
    public HashMap getErrPssCntInPeriod(){
        return this.errPssCntInPeriod;
    }
    
    public void setErrPssCntInPeriod(HashMap map){
        this.errPssCntInPeriod = map;
    }
 
    public String toString() {
        StringBuffer sb = new StringBuffer();
        sb.append("eaiServiceCode ["+eaiServiceCode+"] : ");
        
        String key[] = this.getAllPssCntKey();
        String mkey[] = this.getAllmPsvCntKey();
        if(key !=null){
            sb.append("pssCount" + "[");
            for(int i=0; i< key.length; i++) {
                if (i!=0) sb.append(",");
                sb.append(key[i]).append(":").append(this.pssCnt.get(key[i]));
            }
            sb.append("]").append(",");
            sb.append("errCount" + "[");
            for(int i=0; i< key.length; i++) {
                if (i!=0) sb.append(",");
                sb.append(key[i]).append(":").append(this.errPssCnt.get(key[i]) );
            }
            sb.append("]").append(",");
            sb.append("pssCountInPeriod" + "[");
            for(int i=0; i< key.length; i++) {
                if (i!=0) sb.append(",");
                sb.append(key[i]).append(":").append( this.pssCntInPeriod.get(key[i]) );
            }
            sb.append("]").append(",");
            sb.append("errCountInPeriod" + "[");
            for(int i=0; i< key.length; i++){
                if (i!=0) sb.append(",");
                sb.append(key[i]).append(":").append( this.errPssCntInPeriod.get(key[i]));
            }
            sb.append("]").append(",");

            sb.append("sumOfprocessTime ["+this.sumOfprocessTime+"]").append(",");
            sb.append("sumOfProcessTimeInPeriod ["+this.sumOfProcessTimeInPeriod+"]").append(",");
            sb.append("psvSumOfPssTime ["+this.psvSumOfPssTime+"]").append(",");
            sb.append("psvSumOfPssTimeInPeriod ["+this.psvSumOfPssTimeInPeriod+"]").append(",");
        }
            
        if(mkey != null) {
            sb.append("mPsvPssTm" + "[");
            for(int i=0; i < mkey.length; i++) {
                if (i!=0) sb.append(",");
                sb.append(mkey[i]).append(":").append(this.mPsvPssTm.get(mkey[i]) );
            }
            sb.append("]").append(",");
            sb.append("mPsvPssTmInPeriod [ ");
            for(int i=0; i < mkey.length; i++){
                if (i!=0) sb.append(",");
                sb.append(mkey[i]).append(":").append(this.mPsvPssTmInPeriod.get(mkey[i]));
            }
            sb.append("]");
        }
        return sb.toString();
    }

    /** 
    * 1. 기능 : 로그처리구간 100을 위한 집계 메소드
    * 2. 처리 개요 : 
    *     - 에러와 정상의 각 처리건수 누적
    *     - 여러 쓰레드가 동시에 사용되지 않도록 synchronized 됨
    * 3. 주의사항 
    *
    * @param  logSeq - 로그처리구간을 나타내는 int. 단일거래의 경우 100, 200, 300, 400, 900. 복합거래의 경우 100, 211, 212, 221, 222...., 400 
    * @param  msgPssTm  - 각 구간 메시지 처리시각
    * @param  msgRcvTm  - EAI Message 수신시각.  EAI 시스템의 최초 수신시각
    * @param  iErrorCode - error 상태 - 0 정상, 1 에러, 2 타임아웃, 3 : 시스템에러
    * @param  screnNo - 화면번호
    * @param  intfacSendTranCd - 거래코드
    * @param  adapterGroupName - 기관명/어댑터명
    **/
    synchronized private void count100(String logSeq, long msgPssTm, long msgRcvTm,  int iErrorCode,
    		String screnNo, String intfacSendTranCd, String adapterGroupName) {
    	if(iErrorCode == 0){
    		long psstmp = Long.parseLong((this.pssCnt.get(logSeq).toString()));    
		    long psstmpIn = Long.parseLong((this.pssCntInPeriod.get(logSeq).toString()));
		    psstmp++;
		    psstmpIn++;
		        
		    this.pssCnt.put(logSeq,""+psstmp);
		    this.pssCntInPeriod.put(logSeq,""+psstmpIn);  
    	}
        else {
        	if(iErrorCode == 2) {
        		logSeq = "9" + logSeq;
        	}
        	
        	
        	long errtmp = Long.parseLong((this.errPssCnt.get(logSeq).toString()));
        	long errtmpIn = Long.parseLong((this.errPssCntInPeriod.get(logSeq)).toString());
        	errtmp++;
        	errtmpIn++;
        
        	this.errPssCnt.put(logSeq,""+errtmp);
        	this.errPssCntInPeriod.put(logSeq,""+errtmpIn);
        	
        	if(iErrorCode == 3) {
        		logSeq = "S" + logSeq;
        		long s_errtmp = Long.parseLong((this.errPssCnt.get(logSeq).toString()));
            	long s_errtmpIn = Long.parseLong((this.errPssCntInPeriod.get(logSeq)).toString());
            	s_errtmp++;
            	s_errtmpIn++;
            
            	this.errPssCnt.put(logSeq,""+s_errtmp);
            	this.errPssCntInPeriod.put(logSeq,""+s_errtmpIn);
            }
        }
    	addStatCount("100", iErrorCode, screnNo, intfacSendTranCd, adapterGroupName,
    			0, 0);
	}
    
    /** 
    * 1. 기능 : 로그처리구간 200을 위한 집계 메소드
    * 2. 처리 개요 : 
    *     - 에러와 정상의 각 처리건수 누적
    *     - 여러 쓰레드가 동시에 사용되지 않도록 synchronized 됨
    *     - AA가 아닌 경우 수동시스템 처리시간을 집계하기위해 수동 시스템으로 전송한 시각 저장
    * 3. 주의사항 
    *
    * @param  logSeq - 로그처리구간을 나타내는 int. 단일거래의 경우 100, 200, 300, 400, 900. 복합거래의 경우 100, 211, 212, 221, 222...., 400 
    * @param  msgPssTm  - 각 구간 메시지 처리시각
    * @param  msgRcvTm  - EAI Message 수신시각.  EAI 시스템의 최초 수신시각
    * @param  iErrorCode - error 상태 - 0 정상, 1 에러, 2 타임아웃
    **/
    synchronized private void count200(String logSeq, long msgPssTm, long msgRcvTm, int iErrorCode,
    		String screnNo, String intfacSendTranCd, String adapterGroupName){
        if(iErrorCode == 0) {
            long psstmp = Long.parseLong((this.pssCnt.get(logSeq).toString()));    
            long psstmpIn = Long.parseLong((this.pssCntInPeriod.get(logSeq).toString()));
            psstmp++;
            psstmpIn++;
                
            this.pssCnt.put(logSeq,""+psstmp);
            this.pssCntInPeriod.put(logSeq,""+psstmpIn);  
            
            local.set(new Long(msgPssTm));
        }
        else{
        	if(iErrorCode == 2) {
      		  logSeq = "9" + logSeq;
        	}
        	        	
        	long errtmp = Long.parseLong((this.errPssCnt.get(logSeq).toString()));
            long errtmpIn = Long.parseLong((this.errPssCntInPeriod.get(logSeq)).toString());
            errtmp++;
            errtmpIn++;
                    
            this.errPssCnt.put(logSeq,""+errtmp);
            this.errPssCntInPeriod.put(logSeq,""+errtmpIn);
            
            if(iErrorCode == 3) {
        		logSeq = "S" + logSeq;
        		long s_errtmp = Long.parseLong((this.errPssCnt.get(logSeq).toString()));
            	long s_errtmpIn = Long.parseLong((this.errPssCntInPeriod.get(logSeq)).toString());
            	s_errtmp++;
            	s_errtmpIn++;
            
            	this.errPssCnt.put(logSeq,""+s_errtmp);
            	this.errPssCntInPeriod.put(logSeq,""+s_errtmpIn);
            }
        }
        
        addStatCount("200", iErrorCode, screnNo, intfacSendTranCd, adapterGroupName,
    			0, 0);
    }
    
    /** 
    * 1. 기능 : AA 요청거래에 대한 로그처리구간 200을 위한 집계 메소드
    * 2. 처리 개요 : 
    *     - 에러와 정상의 각 처리건수 누적
    *     - 여러 쓰레드가 동시에 사용되지 않도록 synchronized 됨
    *     - EAI 서비스 시간 = 200구간 처리시각 - 메시지 수신시각
    * 3. 주의사항 
    *
    * @param  logSeq - 로그처리구간을 나타내는 int. 단일거래의 경우 100, 200, 300, 400, 900. 복합거래의 경우 100, 211, 212, 221, 222...., 400 
    * @param  msgPssTm  - 각 구간 메시지 처리시각
    * @param  msgRcvTm  - EAI Message 수신시각.  EAI 시스템의 최초 수신시각
    * @param  iErrorCode - error 상태 - 0 정상, 1 에러, 2 타임아웃
    **/
    synchronized private void count200AA(String logSeq, long msgPssTm, long msgRcvTm,  int iErrorCode,
    		String screnNo, String intfacSendTranCd, String adapterGroupName){
        if(iErrorCode == 0) {
            long psstmp = Long.parseLong((this.pssCnt.get(logSeq).toString()));    
            long psstmpIn = Long.parseLong((this.pssCntInPeriod.get(logSeq).toString()));
            psstmp++;
            psstmpIn++;
                
            this.pssCnt.put(logSeq,""+psstmp);
            this.pssCntInPeriod.put(logSeq,""+psstmpIn);  
            
            long tmpPssTm = msgPssTm - msgRcvTm;
            this.sumOfprocessTime = this.sumOfprocessTime + tmpPssTm;
            this.sumOfProcessTimeInPeriod = this.sumOfProcessTimeInPeriod + tmpPssTm ;
            
            addStatCount("200", iErrorCode, screnNo, intfacSendTranCd, adapterGroupName,
            		tmpPssTm, 0);

        }
        else{
        	if(iErrorCode == 2) {
      		  logSeq = "9" + logSeq;
        	}
        	
        	long errtmp = Long.parseLong((this.errPssCnt.get(logSeq).toString()));
            long errtmpIn = Long.parseLong((this.errPssCntInPeriod.get(logSeq)).toString());
            errtmp++;
            errtmpIn++;
                    
            this.errPssCnt.put(logSeq,""+errtmp);
            this.errPssCntInPeriod.put(logSeq,""+errtmpIn);
            
            if(iErrorCode == 3) {
        		logSeq = "S" + logSeq;
        		long s_errtmp = Long.parseLong((this.errPssCnt.get(logSeq).toString()));
            	long s_errtmpIn = Long.parseLong((this.errPssCntInPeriod.get(logSeq)).toString());
            	s_errtmp++;
            	s_errtmpIn++;
            
            	this.errPssCnt.put(logSeq,""+s_errtmp);
            	this.errPssCntInPeriod.put(logSeq,""+s_errtmpIn);
            }
            
            addStatCount("200", iErrorCode, screnNo, intfacSendTranCd, adapterGroupName,
            		0, 0);
        }
    }
    
    /** 
    * 1. 기능 : AA인터페이스를 제외한 인터페이스의 로그처리구간 300을 위한 집계 메소드
    * 2. 처리 개요 : 
    *     - 에러와 정상의 각 처리건수 누적
    *     - 여러 쓰레드가 동시에 사용되지 않도록 synchronized 됨
    *     - 수동시스템 처리 시간 = 300구간 처리시각 - 200구간 처리시각
    * 3. 주의사항 
    *
    * @param  logSeq - 로그처리구간을 나타내는 int. 단일거래의 경우 100, 200, 300, 400, 900. 복합거래의 경우 100, 211, 212, 221, 222...., 400 
    * @param  msgPssTm  - 각 구간 메시지 처리시각
    * @param  msgRcvTm  - EAI Message 수신시각.  EAI 시스템의 최초 수신시각
    * @param  iErrorCode - error 상태 - 0 정상, 1 에러, 2 타임아웃
    **/
    synchronized private void count300(String logSeq, long msgPssTm, long msgRcvTm,  int iErrorCode,
    		String screnNo, String intfacSendTranCd, String adapterGroupName) throws Exception{
        if(iErrorCode == 0) {
            long psstmp = Long.parseLong((this.pssCnt.get(logSeq).toString()));    
            long psstmpIn = Long.parseLong((this.pssCntInPeriod.get(logSeq).toString()));
            psstmp++;
            psstmpIn++;
                
            this.pssCnt.put(logSeq,""+psstmp);
            this.pssCntInPeriod.put(logSeq,""+psstmpIn);  
            
            Long threadData = (Long)local.get();
            if(threadData==null) {
                String errorText = ErrorCodeHandler.getMessage("RECEAICMT102");
                if (logger.isError()) logger.error(ExceptionUtil.make("RECEAICMT102", errorText));
                //throw new Exception("RECEAICMT102");   
            }
            long msgPssTime = threadData.longValue();
           
            if(msgPssTime <= 0){
                if (logger.isDebug()) 
                logger.debug(">> MonitorVO ] count300() 수동시스템으로 전송된  시각이 없어  수동시스템 처리시간을 계산할 수 없습니다.");
            }
            else{        
                this.psvSumOfPssTime = this.psvSumOfPssTime + (msgPssTm - msgPssTime);
                this.psvSumOfPssTimeInPeriod = this.psvSumOfPssTimeInPeriod + (msgPssTm - msgPssTime);
            }
            addStatCount("300", iErrorCode, screnNo, intfacSendTranCd, adapterGroupName,
        			0, (msgPssTm - msgPssTime));
        }
        else {
        	if(iErrorCode == 2) {
      		  logSeq = "9" + logSeq;
        	}
        	
        	long errtmp = Long.parseLong((this.errPssCnt.get(logSeq).toString()));
            long errtmpIn = Long.parseLong((this.errPssCntInPeriod.get(logSeq)).toString());
            errtmp++;
            errtmpIn++;
                    
            this.errPssCnt.put(logSeq,""+errtmp);
            this.errPssCntInPeriod.put(logSeq,""+errtmpIn);   
            
            if(iErrorCode == 3) {
        		logSeq = "S" + logSeq;
        		long s_errtmp = Long.parseLong((this.errPssCnt.get(logSeq).toString()));
            	long s_errtmpIn = Long.parseLong((this.errPssCntInPeriod.get(logSeq)).toString());
            	s_errtmp++;
            	s_errtmpIn++;
            
            	this.errPssCnt.put(logSeq,""+s_errtmp);
            	this.errPssCntInPeriod.put(logSeq,""+s_errtmpIn);
            }
            addStatCount("300", iErrorCode, screnNo, intfacSendTranCd, adapterGroupName,
        			0, 0);
        }
    }
    
    /** 
    * 1. 기능 : AA인터페이스의 로그처리구간 300을 위한 집계 메소드
    * 2. 처리 개요 : 
    *     - 에러와 정상의 각 처리건수 누적
    *     - 여러 쓰레드가 동시에 사용되지 않도록 synchronized 됨
    * 3. 주의사항 
    *
    * @param  logSeq - 로그처리구간을 나타내는 int. 단일거래의 경우 100, 200, 300, 400, 900. 복합거래의 경우 100, 211, 212, 221, 222...., 400 
    * @param  msgPssTm  - 각 구간 메시지 처리시각
    * @param  msgRcvTm  - EAI Message 수신시각.  EAI 시스템의 최초 수신시각
    * @param  iErrorCode - error 상태 - 0 정상, 1 에러, 2 타임아웃
    **/
    synchronized private void count300AA(String logSeq, long msgPssTm, long msgRcvTm,  int iErrorCode,
    		String screnNo, String intfacSendTranCd, String adapterGroupName) throws Exception{
        if(iErrorCode == 0) {
            long psstmp = Long.parseLong((this.pssCnt.get(logSeq).toString()));    
            long psstmpIn = Long.parseLong((this.pssCntInPeriod.get(logSeq).toString()));
            psstmp++;
            psstmpIn++;
                
            this.pssCnt.put(logSeq,""+psstmp);
            this.pssCntInPeriod.put(logSeq,""+psstmpIn);
        }
        else {
        	if(iErrorCode == 2) {
      		  logSeq = "9" + logSeq;
        	}
        	
        	long errtmp = Long.parseLong((this.errPssCnt.get(logSeq).toString()));
            long errtmpIn = Long.parseLong((this.errPssCntInPeriod.get(logSeq)).toString());
            errtmp++;
            errtmpIn++;
                    
            this.errPssCnt.put(logSeq,""+errtmp);
            this.errPssCntInPeriod.put(logSeq,""+errtmpIn);    
            
            if(iErrorCode == 3) {
        		logSeq = "S" + logSeq;
        		long s_errtmp = Long.parseLong((this.errPssCnt.get(logSeq).toString()));
            	long s_errtmpIn = Long.parseLong((this.errPssCntInPeriod.get(logSeq)).toString());
            	s_errtmp++;
            	s_errtmpIn++;
            
            	this.errPssCnt.put(logSeq,""+s_errtmp);
            	this.errPssCntInPeriod.put(logSeq,""+s_errtmpIn);
            }
        }
        addStatCount("300", iErrorCode, screnNo, intfacSendTranCd, adapterGroupName,
    			0, 0);
    }
    
    /** 
    * 1. 기능 : 모든인터페이스 로그처리구간 400을 위한 집계 메소드
    * 2. 처리 개요 : 
    *     - 에러와 정상의 각 처리건수 누적
    *     - 여러 쓰레드가 동시에 사용되지 않도록 synchronized 됨
    *     - EAI 서비스 시간 = 400구간 처리시각 - 메시지 수신시각
    * 3. 주의사항 
    *
    * @param  logSeq - 로그처리구간을 나타내는 int. 단일거래의 경우 100, 200, 300, 400, 900. 복합거래의 경우 100, 211, 212, 221, 222...., 400 
    * @param  msgPssTm  - 각 구간 메시지 처리시각
    * @param  msgRcvTm  - EAI Message 수신시각.  EAI 시스템의 최초 수신시각
    * @param  iErrorCode - error 상태 - 0 정상, 1 에러, 2 타임아웃
    **/
    synchronized private void count400(String logSeq, long msgPssTm, long msgRcvTm,  int iErrorCode,
    		String screnNo, String intfacSendTranCd, String adapterGroupName){
        if(iErrorCode == 0) {
            long psstmp = Long.parseLong((this.pssCnt.get(logSeq).toString()));    
            long psstmpIn = Long.parseLong((this.pssCntInPeriod.get(logSeq).toString()));
            psstmp++;
            psstmpIn++;
                
            this.pssCnt.put(logSeq,""+psstmp);
            this.pssCntInPeriod.put(logSeq,""+psstmpIn);  
            
            long tmpPssTm = msgPssTm - msgRcvTm;
            this.sumOfprocessTime = this.sumOfprocessTime + tmpPssTm;
            this.sumOfProcessTimeInPeriod = this.sumOfProcessTimeInPeriod + tmpPssTm ;
            addStatCount("400", iErrorCode, screnNo, intfacSendTranCd, adapterGroupName,
            		tmpPssTm, 0);
        }
        else{
        	if(iErrorCode == 2) {
      		  logSeq = "9" + logSeq;
        	}
        	
        	long errtmp = Long.parseLong((this.errPssCnt.get(logSeq).toString()));
            long errtmpIn = Long.parseLong((this.errPssCntInPeriod.get(logSeq)).toString());
            errtmp++;
            errtmpIn++;
                    
            this.errPssCnt.put(logSeq,""+errtmp);
            this.errPssCntInPeriod.put(logSeq,""+errtmpIn); 
            
            if(iErrorCode == 3) {
        		logSeq = "S" + logSeq;
        		long s_errtmp = Long.parseLong((this.errPssCnt.get(logSeq).toString()));
            	long s_errtmpIn = Long.parseLong((this.errPssCntInPeriod.get(logSeq)).toString());
            	s_errtmp++;
            	s_errtmpIn++;
            
            	this.errPssCnt.put(logSeq,""+s_errtmp);
            	this.errPssCntInPeriod.put(logSeq,""+s_errtmpIn);
            }
            addStatCount("400", iErrorCode, screnNo, intfacSendTranCd, adapterGroupName,
            		0, 0);
        }
    }
    
    /** 
     * 1. 기능 : 로그처리구간 900을 위한 집계 메소드
     * 2. 처리 개요 : 
     *     - 에러와 정상의 각 처리건수 누적
     *     - 여러 쓰레드가 동시에 사용되지 않도록 synchronized 됨
     * 3. 주의사항 
     *
     * @param  logSeq - 로그처리구간을 나타내는 int. 단일거래의 경우 100, 200, 300, 400, 900. 복합거래의 경우 100, 211, 212, 221, 222...., 400 
     * @param  msgPssTm  - 각 구간 메시지 처리시각
     * @param  msgRcvTm  - EAI Message 수신시각.  EAI 시스템의 최초 수신시각
     * @param  iErrorCode - error 상태 - 0 정상, 1 에러, 2 타임아웃
     **/
	synchronized private void count900(String logSeq, long msgPssTm, long msgRcvTm, int iErrorCode,
			String screnNo, String intfacSendTranCd, String adapterGroupName){
		if(iErrorCode == 0){
			long psstmp = Long.parseLong((this.pssCnt.get(logSeq).toString()));    
			long psstmpIn = Long.parseLong((this.pssCntInPeriod.get(logSeq).toString()));
			psstmp++;
			psstmpIn++;
			     
			this.pssCnt.put(logSeq,""+psstmp);
			this.pssCntInPeriod.put(logSeq,""+psstmpIn);  
        }
        else {
        	if(iErrorCode == 2) {
        		logSeq = "9" + logSeq;
        	}
        	
        	long errtmp = Long.parseLong((this.errPssCnt.get(logSeq).toString()));
        	long errtmpIn = Long.parseLong((this.errPssCntInPeriod.get(logSeq)).toString());
        	errtmp++;
        	errtmpIn++;
				         
        	this.errPssCnt.put(logSeq,""+errtmp);
        	this.errPssCntInPeriod.put(logSeq,""+errtmpIn);
        	
        	if(iErrorCode == 3) {
        		logSeq = "S" + logSeq;
        		long s_errtmp = Long.parseLong((this.errPssCnt.get(logSeq).toString()));
            	long s_errtmpIn = Long.parseLong((this.errPssCntInPeriod.get(logSeq)).toString());
            	s_errtmp++;
            	s_errtmpIn++;
            
            	this.errPssCnt.put(logSeq,""+s_errtmp);
            	this.errPssCntInPeriod.put(logSeq,""+s_errtmpIn);
            }
        }
		addStatCount("900", iErrorCode, screnNo, intfacSendTranCd, adapterGroupName,
    			0, 0);
	}
    
    /** 
    * 1. 기능 : 복합거래 인터페이스 요청 (211, 221, 231,... )집계 메소드
    * 2. 처리 개요 : 
    *     - 에러와 정상의 각 처리건수 누적
    *     - 여러 쓰레드가 동시에 사용되지 않도록 synchronized 됨
    *     - EAI 서비스 시간 = 400구간 처리시각 - 메시지 수신시각
    * 3. 주의사항 
    *
    * @param  logSeq - 로그처리구간을 나타내는 int. 211, 221, 231,... 
    * @param  msgPssTm  - 각 구간 메시지 처리시각
    * @param  msgRcvTm  - EAI Message 수신시각.  EAI 시스템의 최초 수신시각
    * @param  iErrorCode - error 상태 - 0 정상, 1 에러, 2 타임아웃
    **/
    
    synchronized private void countM01(String logSeq, long msgPssTm, long msgRcvTm,  int iErrorCode){
        if(iErrorCode == 0){
            long psstmp = Long.parseLong((this.pssCnt.get(logSeq).toString()));    
            long psstmpIn = Long.parseLong((this.pssCntInPeriod.get(logSeq).toString()));
            psstmp++;
            psstmpIn++;
                
            this.pssCnt.put(logSeq,""+psstmp);
            this.pssCntInPeriod.put(logSeq,""+psstmpIn);  
            
                //수동시스템으로 보낸 시각을 저장
            this.mPsvMsgPssTm.put(logSeq, ""+msgPssTm);
                
        }
        else {
        	if(iErrorCode == 2) {
      		  logSeq = "9" + logSeq;
        	}
        	
        	long errtmp = Long.parseLong((this.errPssCnt.get(logSeq).toString()));
            long errtmpIn = Long.parseLong((this.errPssCntInPeriod.get(logSeq)).toString());
            errtmp++;
            errtmpIn++;
                    
            this.errPssCnt.put(logSeq,""+errtmp);
            this.errPssCntInPeriod.put(logSeq,""+errtmpIn);
            
            if(iErrorCode == 3) {
        		logSeq = "S" + logSeq;
        		long s_errtmp = Long.parseLong((this.errPssCnt.get(logSeq).toString()));
            	long s_errtmpIn = Long.parseLong((this.errPssCntInPeriod.get(logSeq)).toString());
            	s_errtmp++;
            	s_errtmpIn++;
            
            	this.errPssCnt.put(logSeq,""+s_errtmp);
            	this.errPssCntInPeriod.put(logSeq,""+s_errtmpIn);
            }
        }
    }
    
    /** 
    * 1. 기능 : 복합거래 인터페이스 응답 (212, 222, 232,... )집계 메소드
    * 2. 처리 개요 : 
    *     - 에러와 정상의 각 처리건수 누적
    *     - 여러 쓰레드가 동시에 사용되지 않도록 synchronized 됨
    *     - EAI 서비스 시간 = 400구간 처리시각 - 메시지 수신시각
    * 3. 주의사항 
    *
    * @param  logSeq - 로그처리구간을 나타내는 int. 212, 222, 232,... 
    * @param  msgPssTm  - 각 구간 메시지 처리시각
    * @param  msgRcvTm  - EAI Message 수신시각.  EAI 시스템의 최초 수신시각
    * @param  iErrorCode - error 상태 - 0 정상, 1 에러, 2 타임아웃
    **/
    synchronized private void countM02(String logSeq, long msgPssTm, long msgRcvTm,  int iErrorCode){
        if(iErrorCode == 0){
            long psstmp = Long.parseLong((this.pssCnt.get(logSeq).toString()));    
            long psstmpIn = Long.parseLong((this.pssCntInPeriod.get(logSeq).toString()));
            psstmp++;
            psstmpIn++;
                
            this.pssCnt.put(logSeq,""+psstmp);
            this.pssCntInPeriod.put(logSeq,""+psstmpIn);  
            
            long tmpMsgPss  = Long.parseLong(this.mPsvMsgPssTm.get(""+(Integer.parseInt(logSeq)-1)).toString());
            long processTm  = 0;
                
            if(tmpMsgPss <= 0){
                if (logger.isDebug()) logger.debug(">> MonitorVO ] countM02() 수동시스템으로 전송된  시각이 없어  수동시스템 처리시간을 계산할 수 없습니다.");
            }else{
                processTm  = msgPssTm - tmpMsgPss;
            }
                
            double tmpSum   = Long.parseLong((this.mPsvPssTm.get(logSeq).toString()));
            double tmpSumIn = Long.parseLong((this.mPsvPssTmInPeriod.get(logSeq).toString()));
                        
            tmpSum          = tmpSum + processTm;
            tmpSumIn        = tmpSumIn + processTm;
                
            this.mPsvPssTm.put(logSeq, ""+tmpSum);
            this.mPsvPssTmInPeriod.put(logSeq, ""+tmpSumIn);
              
            this.mPsvMsgPssTm.put(""+(Integer.parseInt(logSeq)-1), ""+0);
        }
        else {
        	if(iErrorCode == 2) {
      		  logSeq = "9" + logSeq;
        	}
        	
        	long errtmp = Long.parseLong((this.errPssCnt.get(logSeq).toString()));
            long errtmpIn = Long.parseLong((this.errPssCntInPeriod.get(logSeq)).toString());
            errtmp++;
            errtmpIn++;
                    
            this.errPssCnt.put(logSeq,""+errtmp);
            this.errPssCntInPeriod.put(logSeq,""+errtmpIn);
            
            if(iErrorCode == 3) {
        		logSeq = "S" + logSeq;
        		long s_errtmp = Long.parseLong((this.errPssCnt.get(logSeq).toString()));
            	long s_errtmpIn = Long.parseLong((this.errPssCntInPeriod.get(logSeq)).toString());
            	s_errtmp++;
            	s_errtmpIn++;
            
            	this.errPssCnt.put(logSeq,""+s_errtmp);
            	this.errPssCntInPeriod.put(logSeq,""+s_errtmpIn);
            }
        }
    }
    
    /** 
    * 1. 기능 : 단일 일 거래 집계를 위한 HashMap 생성
    * 2. 처리 개요 : 
    *     - 단일 일일 거래 집계를 위한 HashMap의 초기화
    * 3. 주의사항 
    *
    **/
    private void createSPssCnt() {
        if(this.pssCnt == null)
            this.pssCnt = new HashMap();
        
        for(int i=0;  i< (LOG_SEQ.length-1); i++){
            this.pssCnt.put(LOG_SEQ[i],""+0);
        }
        
        if(this.errPssCnt == null)
            this.errPssCnt = new HashMap();
    
        for(int i=0;  i< LOG_SEQ.length; i++){
            this.errPssCnt.put(LOG_SEQ[i],""+0);
        }  
          
    }
    
    /** 
    * 1. 기능 : 단일 최근시간 거래 집계를 위한 HashMap 생성
    * 2. 처리 개요 : 
    *     - 단일 최근시간 거래 집계를 위한 HashMap의 초기화
    * 3. 주의사항 
    **/
    private void createSPssCntInPeriod() {

        if(this.pssCntInPeriod  == null)
            this.pssCntInPeriod = new HashMap();
        if(this.errPssCntInPeriod == null)
            this.errPssCntInPeriod = new HashMap();
        
        for(int i=0;  i< LOG_SEQ.length; i++){
            this.errPssCntInPeriod.put(LOG_SEQ[i],""+0);
        }  
        
        for(int i=0;  i< (LOG_SEQ.length-1); i++){
            this.pssCntInPeriod.put(LOG_SEQ[i],""+0);
        }  
    }    
    
    /** 
    * 1. 기능 : 복합 일일 거래 집계를 위한 HashMap 생성
    * 2. 처리 개요 : 
    *     - 복합 일일 거래 집계를 위한 HashMap의 초기화
    * 3. 주의사항 
    *
    **/
//    private void createMPssCnt(String logSequence) {
//        if(this.pssCnt == null)
//            this.pssCnt = new HashMap();
//        if(this.errPssCnt == null)
//            this.errPssCnt = new HashMap();
//        
//        if(this.pssCnt.get(logSequence) == null)
//            this.pssCnt.put(logSequence, ""+0); 
//        if(this.errPssCnt.get(logSequence) == null)   
//            this.errPssCnt.put(logSequence, ""+0); 
//    }
    
    /** 
    * 1. 기능 : 복합 일일 거래 수동시스템 처리시간 집계를 위한 HashMap 생성
    * 2. 처리 개요 : 
    *     - 복합 일일 거래 수동시스템 처리시간 집계를 위한 HashMap의 초기화
    * 3. 주의사항 
    **/
    private void createMPsvTm(String logSequence) {
        if(this.mPsvPssTm == null)
            this.mPsvPssTm = new HashMap();
        
        if(this.mPsvPssTm.get(logSequence) == null)
            this.mPsvPssTm.put(logSequence, ""+0);
    }

    /** 
    * 1. 기능 : 복합 최근시간 거래  집계를 위한 HashMap 생성
    * 2. 처리 개요 : 
    *     - 복합 최근시간 거래 집계를 위한 HashMap의 초기화
    * 3. 주의사항 
    *
    **/
//    private void createMPssCntInPeriod(String logSequence) {
//        if(this.pssCntInPeriod == null)
//            this.pssCntInPeriod = new HashMap();
//        if(this.errPssCntInPeriod == null)
//            this.errPssCntInPeriod = new HashMap();
//        
//        if(this.pssCntInPeriod.get(logSequence) == null)
//            this.pssCntInPeriod.put(logSequence, ""+0); 
//        if(this.errPssCntInPeriod.get(logSequence) == null)   
//            this.errPssCntInPeriod.put(logSequence, ""+0); 
//    }
    
    
    /** 
    * 1. 기능 : 복합 최신시각 거래 수동시스템 처리시간 집계를 위한 HashMap 생성
    * 2. 처리 개요 : 
    *     - 복합 최신시각 거래 수동시스템 처리시간 집계를 위한 HashMap의 초기화
    * 3. 주의사항 
    **/
    private void createMPsvTmInPeriod(String logSequence) {
        if(this.mPsvPssTmInPeriod == null)
            this.mPsvPssTmInPeriod = new HashMap();
          
        if(this.mPsvPssTmInPeriod.get(logSequence) == null)
            this.mPsvPssTmInPeriod.put(logSequence, ""+0);

    }
    
    /** 
    * 1. 기능 : 일일 집계를 위한 초기화
    * 2. 처리 개요 : 
    *     - 일일 집계를 위한 HashMap 초기화
    * 3. 주의사항 
    *
    **/
    synchronized private void resetCount(){
        
        String[] key    = this.getAllPssCntKey();
        String[] mkey   = this.getAllmPsvCntKey();
        String[] ekey 	= this.getAllErrPssCntKey();
        
        int length      = key.length;
        int mlength     = mkey.length;
        int elength 	= ekey.length;
        
        for(int i=0; i<length; i++){
            this.pssCnt.put(key[i], ""+0);
        }
        for(int i=0; i<mlength; i++){
            this.mPsvPssTm.put(mkey[i], ""+0);
        }
        
        for(int i=0; i<elength; i++){
            this.errPssCnt.put(ekey[i], ""+0);
        }
        
    }
    
     /** 
    * 1. 기능 : 최근시간 집계를 위한 초기화
    * 2. 처리 개요 : 
    *     - 최근시간 집계를 위한 HashMap 초기화
    * 3. 주의사항 
    *
    **/
    synchronized private void resetCountInPeriod(){
        
        String[] key    = this.getAllPssCntKey();
        String[] mkey   = this.getAllmPsvCntKey();
        String[] ekey	= this.getAllErrPssCntKey();
        
        int length      = key.length;
        int mlength     = mkey.length;
        int elength		= ekey.length;
        
        for(int i=0; i<length; i++){
            this.pssCntInPeriod.put(key[i], ""+0);
        }
        
        for(int i=0; i<elength; i++){
            this.errPssCntInPeriod.put(ekey[i], ""+0);
        }
        
        for(int i=0; i<mlength; i++){
            this.mPsvPssTmInPeriod.put(mkey[i], ""+0);
           
        }
        
    }

	public String getGroupCoCd() {
		return groupCoCd;
	}

	public void setGroupCoCd(String groupCoCd) {
		this.groupCoCd = groupCoCd;
	}
	
	//----------------------------------------------
    /** 
	    * 1. 기능 : 통계을 위한 집계 메소드
	    * 2. 처리 개요 : 
	    * @param  logSeq - 로그처리구간을 나타내는 SEQ 
	    * @param  iErrorCode - error 상태 - 0 정상, 1 에러, 2 타임아웃, 3 : 시스템에러
	    * @param  screnNo - 화면번호
	    * @param  intfacSendTranCd - 거래코드
	    * @param  adapterGroupName - 기관명/어댑터명
	    * @param  sumOfprocessTime - 처리시각 합
	    * @param  psvSumOfPssTime - 수동처리시각  
	    **/
	public void addStatCount(String logSeq, int iErrorCode, String screnNo, String intfacSendTranCd, String adapterGroupName,
			double sumOfprocessTime, double psvSumOfPssTime) {
		
		if(screnNo == null) {
			screnNo = "";
		}
		else {
			screnNo = screnNo.trim(); 
		}
		
		if(intfacSendTranCd == null) {
			intfacSendTranCd = "";
		}
		else {
			intfacSendTranCd = intfacSendTranCd.trim(); 
		}
		
		
		StatMonitorVO sVo = (StatMonitorVO)mScreenMap.get(screnNo);
    	if(sVo == null) {
    		sVo = new StatMonitorVO();
    		mScreenMap.put(screnNo, sVo);
    	}
    	
    	StatMonitorVO iVo = (StatMonitorVO)mTranCdMap.get(intfacSendTranCd);
    	if(iVo == null) {
    		iVo = new StatMonitorVO();
    		mTranCdMap.put(intfacSendTranCd, iVo);
    	}
    	
    	StatMonitorVO qVo = (StatMonitorVO)mAdapterMap.get(adapterGroupName);
    	if(qVo == null) {
    		qVo = new StatMonitorVO(); 
    		mAdapterMap.put(adapterGroupName, qVo);
    	}
    	
    	// 정상
    	if(iErrorCode == 0) {
	    	if("100".equals(logSeq)) {
	    		sVo.addCount100();
	    		iVo.addCount100();
	    		qVo.addCount100();
	    	}
	    	else if("200".equals(logSeq)) {
	    		sVo.addCount200();
	    		iVo.addCount200();
	    		qVo.addCount200();
	    	}
	    	else if("300".equals(logSeq)) {
	    		sVo.addCount300();
	    		iVo.addCount300();
	    		qVo.addCount300();
	    	}
	    	else if("400".equals(logSeq)) {
	    		sVo.addCount400();
	    		iVo.addCount400();
	    		qVo.addCount400();
	    	}
    	}
    	// 에러
    	else if(iErrorCode == 1) {
    		if("100".equals(logSeq)) {
	    		sVo.addErr100();
	    		iVo.addErr100();
	    		qVo.addErr100();
	    	}
	    	else if("200".equals(logSeq)) {
	    		sVo.addErr200();
	    		iVo.addErr200();
	    		qVo.addErr200();
	    	}
	    	else if("300".equals(logSeq)) {
	    		sVo.addErr300();
	    		iVo.addErr300();
	    		qVo.addErr300();
	    	}
	    	else if("400".equals(logSeq)) {
	    		sVo.addErr400();
	    		iVo.addErr400();
	    		qVo.addErr400();
	    	}
	    	else if("900".equals(logSeq)) {
	    		sVo.addErr900();
	    		iVo.addErr900();
	    		qVo.addErr900();
	    	}
    	}
    	//  타임아웃
    	else if(iErrorCode == 2) {
    		if("300".equals(logSeq)) {
	    		sVo.addTimeout300();
	    		iVo.addTimeout300();
	    		qVo.addTimeout300();
	    	}
	    	else if("400".equals(logSeq)) {
	    		sVo.addTimeout400();
	    		iVo.addTimeout400();
	    		qVo.addTimeout400();
	    	}
	    	else if("900".equals(logSeq)) {
	    		sVo.addTimeout900();
	    		iVo.addTimeout900();
	    		qVo.addTimeout900();
	    	}
    	}
    	// 시스템 에러
    	else if(iErrorCode == 3) {
    		if("100".equals(logSeq)) {
	    		sVo.addErr100();
	    		sVo.addSystem100();
	    		iVo.addErr100();
	    		iVo.addSystem100();
	    		qVo.addErr100();
	    		iVo.addSystem100();
	    	}
	    	else if("200".equals(logSeq)) {
	    		sVo.addErr200();
	    		sVo.addSystem200();
	    		iVo.addErr200();
	    		iVo.addSystem200();
	    		qVo.addErr200();
	    		qVo.addSystem200();
	    	}
	    	else if("300".equals(logSeq)) {
	    		sVo.addErr300();
	    		sVo.addSystem300();
	    		iVo.addErr300();
	    		iVo.addSystem300();
	    		qVo.addErr300();
	    		qVo.addSystem300();
	    	}
	    	else if("400".equals(logSeq)) {
	    		sVo.addErr400();
	    		sVo.addSystem400();
	    		iVo.addErr400();
	    		iVo.addSystem400();
	    		qVo.addErr400();
	    		qVo.addSystem400();
	    	}
	    	else if("900".equals(logSeq)) {
	    		sVo.addErr900();
	    		sVo.addSystem900();
	    		iVo.addErr900();
	    		iVo.addSystem900();
	    		qVo.addErr900();
	    		qVo.addSystem900();
	    	}
    	}
    	
    	if(sumOfprocessTime > 0) {
    		sVo.addSumOfprocessTime(sumOfprocessTime);
    		iVo.addSumOfprocessTime(sumOfprocessTime);
    		qVo.addSumOfprocessTime(sumOfprocessTime);
    	}
    	
    	if(psvSumOfPssTime > 0) {
    		sVo.addPsvSumOfPssTime(psvSumOfPssTime);
    		iVo.addPsvSumOfPssTime(psvSumOfPssTime);
    		qVo.addPsvSumOfPssTime(psvSumOfPssTime);
    	}
	}

//	private StatMonitorLogVO convertLogVO(StatMonitorLogVO logVo, StatMonitorVO statVo,
//			String ifType, char rType) {
//
//		long totCnt = 0;
//		long errCnt = 0;
//		long toCnt = 0;
//		long succCnt = 0;
//
//		logVo.setPrcssTtmVal((statVo.getSumOfprocessTime() - statVo.getPsvSumOfPssTime()));
//		logVo.setPsvPrcssTtmVal(statVo.getPsvSumOfPssTime());
//		logVo.setTotalPrcssTtmVal(statVo.getSumOfprocessTime());
//
//		if("AA".equals(ifType)) {
//			if( rType == 'S') {
//				totCnt = statVo.getCnt100() + statVo.getErr100();
//    		} else {
//    			totCnt = statVo.getCnt300() + statVo.getErr300();
//    		}
//			errCnt = statVo.getErr900();
//			toCnt = statVo.getTimeout900();
//			succCnt = totCnt - (errCnt + toCnt);
//		}
//		// 2011.04.28 이동훈
//		//SA 응답일 경우에는 건수를 0으로 한다.
//		else if("SA".equals(ifType) && rType == 'R') {
//			totCnt = 0;
//			errCnt = 0;
//			toCnt = 0;
//			succCnt = 0;
//		}
//		else {
//			totCnt =statVo.getCnt100() + statVo.getErr100();
//			errCnt = statVo.getErr400() + statVo.getErr900();
//			toCnt = statVo.getTimeout400();
//			succCnt = totCnt - (errCnt + toCnt);
//		}
//		logVo.setWholPrcssNoitm(totCnt);
//		logVo.setErrzNoitm(errCnt);
//		logVo.setToutNoitm(toCnt);
//		logVo.setNomalNoitm(succCnt);
//
//		return logVo;
//	}
	
	public void clearStatic() {
		this.mScreenMap.clear();
        this.mTranCdMap.clear();
        this.mAdapterMap.clear();
	}

    public Iterator iteratorTranCdMap() {
        return mTranCdMap.keySet().iterator();
    }

    public StatMonitorVO getTranCdMonitorVo(String key) {
        return (StatMonitorVO) mTranCdMap.get(key);
    }

    public Iterator iteratorAdapterMap() {
        return mAdapterMap.keySet().iterator();
    }

    public StatMonitorVO getAdapterMonitorVo(String key) {
        return (StatMonitorVO) mAdapterMap.get(key);
    }
}
