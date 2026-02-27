package com.eactive.eai.adapter.socket2.protocol.udp;

import com.eactive.eai.adapter.socket2.protocol.ISocketAdapter;
import com.eactive.eai.adapter.socket2.protocol.ProtocolHandler;

public class UdpHandler extends ProtocolHandler {

//	typedef struct {
//    char    dgubun          [ 4]; /* DATA구분                                */
//                                  /* "IXIJ" : 업종지수       */
//    char    upcode          [ 3]; /* 업종코드                                */
//                                  /* 001:코스피종합, 201:코스피200 */
//                                  /* 301:코스닥종합                */
//    char    date            [ 8]; /* 날짜                          YYYYMMDD  */
//    char    time            [ 6]; /* 시간                            HHMMSS  */
//    char    jisu            [ 8]; /* 지수                          9(6)v9(2) */
//    char    sign            [ 1]; /* 부호                                    */
//                                  /* '+':상승 '-':하락 ' ':보합      */
//    char    change          [ 8]; /* 대비                          9(6)v9(2) */
//    char    drate           [ 5]; /* 등락율                        9(3)v9(2) */
//    char    filler          [20]; /* FILLER             */
//}
	
	public UdpHandler(ISocketAdapter adapter) {
		super(adapter);
	}
}
