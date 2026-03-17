package com.eactive.eai.rms.onl.common.service;

/**
 * 대시보드에서 사용하기 위한 DB Query 서비스
 * 거래로그건수, 타임아웃건수, 에러로그 건수를 조회하여 리턴한다.
 */

public interface ImaService {
        
	public int updateAdapterStatus(String otsdChnlDvcd,String otsdChnlInstCd, String osdchCoId, String type,String status);
}
