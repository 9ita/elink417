package com.eactive.eai.rms.onl.vo;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class AdaptersVO extends MonitorDataVo {

    private static final long serialVersionUID = 7923019414430933138L;

    // initialize in RMS
    private String service = "";

    // (Total count, running count, stop count, state)

    // SNA 어댑터 : SNA
    public int[] sna = { 0, 0, 0, 0 };
    // 소켓 어댑터 : SOC
    public int[] socket = { 0, 0, 0, 0 };
    // 소켓2 어댑터 : NET
    public int[] socket2 = { 0, 0, 0, 0 };
    // Tuxedo 어댑터 : WTC
    public int[] tuxedo = { 0, 0, 0, 0 };
    // MQ 어댑터 : MQ
    public int[] mq = { 0, 0, 0, 0 };
    // HTTP 어댑터 : HTT
    public int[] http = { 0, 0, 0, 0 };
    // EJB 어댑터 : EJB
    public int[] ejb = { 0, 0, 0, 0 };

    // 전체 어댑터
    public int[] total = { 0, 0, 0, 0 };
    
    // 비정상 어댑터 송신
    public String disconAdaptersGroup = null;

    public static String getColor(List hostList, String hostName, int status) {

        /* 색상은 host 를 그룹으로 해서 같은 host 는 같은 색상으로 표시한다.
         * 정상( blue, black ) 에러 ( red ) 로 다시 세분화 된다.
         * */

        int i = 0;
        for (i = 0; i < hostList.size(); i++) {
            Map map = (Map) hostList.get(i);
            if (hostName.equals((String) map.get("HOSTNAME"))) {
                break;
            }
        }

        int step = 0;
        int size = hostList.size() % 2;
        if (size == 0) {
            step = i % 2; // 짝수인 경우 1,2 중 하나
        } else {
            step = i % 3; // 홀수인 경우 1,2,3 중 하나
        }

        return getColor(step, status);

    }

    /*
     * 대시보드 에서 어댑터 상태에 따른 색상값을 리턴한다.
     * step 값은 동일 차트 에서 여러개의 어댑터를 표현하기 위함인데,
     * 현재는 step 1 만 사용함.
     */
    public static String getColor(int step, int status) {
        String color = "";

        if (step > 2) {
            step = step % 3;
        }

        if (step == 0) {
            if (status == 0) { // 에러
                color = "#FFA500";
            } else if (status == 1) { // 부분정상
                color = "#999999";
            } else if (status == 2) { // 정상
                color = "#6666FF";
            }
        } else if (step == 1) {
            if (status == 0) { // 에러
                color = "#FF6633";
            } else if (status == 1) { // 부분정상
                color = "#999999";
            } else if (status == 2) { // 정상
                color = "#4488FF";
            }
        } else if (step == 2) {
            if (status == 0) { // 에러
                color = "#FF4566";
            } else if (status == 1) { // 부분정상
                color = "#CCCCCC";
            } else if (status == 2) { // 정상
                color = "#9999FF";
            }
        }

        return color;
    }
    
    public String getColor( int v ) {
    	String ret = "r" ;
    	if( v == 0 )
    		ret = "r" ; // red 에러
    	else if( v == 1 )
    		ret = "g" ; // grey 부분정상
    	else if( v == 2 )
    		ret = "b" ; // blue 정상
    	
    	return ret ;
    }

    public int getSna(int t) {
        return sna[t];
    }

    public void setSna(int t, int v) {
        sna[t] = v;
    }

    public int getSocket(int t) {
        return socket[t];
    }

    public void setSocket(int t, int v) {
        socket[t] = v;
    }

    public int getSocket2(int t) {
        return socket2[t];
    }

    public void setSocket2(int t, int v) {
        socket2[t] = v;
    }

    public int getTuxedo(int t) {
        return tuxedo[t];
    }

    public void setTuxedo(int t, int v) {
        tuxedo[t] = v;
    }

    public int getMq(int t) {
        return mq[t];
    }

    public void setMq(int t, int v) {
        mq[t] = v;
    }

    public int getHttp(int t) {
        return http[t];
    }

    public void setHttp(int t, int v) {
        http[t] = v;
    }

    public int getEjb(int t) {
        return ejb[t];
    }

    public void setEjb(int t, int v) {
        ejb[t] = v;
    }

    public int getTotal(int t) {
        return total[t];
    }

    public void setTotal(int t, int v) {
        total[t] = v;
    }

    /**
     * @return the service
     */
    public String getService() {
        return service;
    }
    

    public String getDisconAdaptersGroup() {
		return disconAdaptersGroup;
	}

	public void setDisconAdaptersGroup(String disconAdaptersGroup) {
		this.disconAdaptersGroup = disconAdaptersGroup;
	}

	/**
     * @param service the service to set
     */
    public void setService(String service) {
        this.service = service;
    }

	@Override
	public String toString() {
		return "AdaptersVO [service=" + service + ", sna=" + Arrays.toString(sna) + ", socket="
				+ Arrays.toString(socket) + ", socket2=" + Arrays.toString(socket2) + ", tuxedo="
				+ Arrays.toString(tuxedo) + ", mq=" + Arrays.toString(mq) + ", http=" + Arrays.toString(http) + ", ejb="
				+ Arrays.toString(ejb) + ", total=" + Arrays.toString(total) + ", disconAdaptersGroup="
				+ disconAdaptersGroup + "]";
	}

}
