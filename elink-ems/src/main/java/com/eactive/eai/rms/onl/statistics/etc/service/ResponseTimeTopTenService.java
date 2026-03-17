package com.eactive.eai.rms.onl.statistics.etc.service;

import java.util.List;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;

/**
 * <pre>
 * 1. 기능 : 응답시간별 Top 10 데이터 조회 서비스 
 * 2. 처리 개요 : 
 *     - 
 * 3. 주의사항 : 
 * </pre>
 * @author  : music75
 * @version : $Revision: 1.2 $
 * @since : rts 1.0
 */
public interface ResponseTimeTopTenService {

   public List findResponseTimeTop10List(StatisticsForm statisticsForm) throws Exception;

}
