package com.eactive.eai.rms.client.agent;

import com.eactive.eai.adapter.AdapterGroupVO;
import com.eactive.eai.adapter.AdapterManager;
import com.eactive.eai.rms.client.SocketClient;
import com.eactive.eai.rms.onl.vo.AdaptersStatusVO;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Iterator;

public class AdaptersStatusAgent extends AbstractScheduledAgent {

	private SocketClient socketClient;

	public void run() {
		AdaptersStatusVO adaptersStatusVO = (AdaptersStatusVO) applicationContext.getBean("adaptersStatusVO");
		setAdapters(adaptersStatusVO);
		socketClient.send(adaptersStatusVO);
		logger.debug("SEND AdaptersStatusAgent : " + adaptersStatusVO );
	}

	public void setSocketClient(SocketClient socketClient) {
		this.socketClient = socketClient;
	}

	public AdaptersStatusVO getAdapterStatusInfo() {
		AdaptersStatusVO adaptersStatusVO = new AdaptersStatusVO();
		setAdapters(adaptersStatusVO);
		return adaptersStatusVO;
	}

	public void setAdapters(AdaptersStatusVO adapterStatus) {
		AdapterManager manager = AdapterManager.getInstance();
		HashMap<String, AdapterGroupVO> voMap = manager.getAllAdapterGroupVO();

		Iterator<String> it = voMap.keySet().iterator();

		String[] groupNames = new String[voMap.size()];

		for (int i = 0; it.hasNext(); i++) {
			groupNames[i] = it.next();
		}

		Arrays.sort(groupNames);

        Calendar cal = Calendar.getInstance();
        int weekCount = cal.get(Calendar.DAY_OF_WEEK);

        // 20190214 dhlee
        // BugFix : 11시 1분의 경우 : 111   -> 1101
//	    String timeCtnt = String.valueOf(cal.get(Calendar.HOUR_OF_DAY)) + String.valueOf(cal.get(Calendar.MINUTE));

        String timeCtnt = String.format("%02d", cal.get(Calendar.HOUR_OF_DAY))
                + String.format("%02d", cal.get(Calendar.MINUTE));

        for (int i = 0; i < groupNames.length; i++) {


            AdapterGroupVO gvo = manager.getAdapterGroupVO(groupNames[i]);

            //------------------------------------------
            // 모니터링 제외 N 어댑터 SKIP. - 2025.04.17 Query 제거, Memory 기준으로 변경
            //------------------------------------------
            if ("N".equals(gvo.getMoniuseyn())) {
                continue;
            }
            //------------------------------------------
            // 모니터링 시간 조건 체크 - 2025.04.17 Query 제거, Memory 기준으로 변경
            //------------------------------------------
            if (StringUtils.isNotBlank(gvo.getMonicndnctnt())) {
                String conditionString = gvo.getMonicndnctnt();
                if (conditionString != null) {
                    try {
                        String[] ctntTemp = conditionString.split(",");
                        if (ctntTemp[0].equals("Y")) {
                            if (ctntTemp[2].compareTo(timeCtnt) > 0 || ctntTemp[3].compareTo(timeCtnt) < 0) {
                                continue;
                            }
                            if (ctntTemp[1].equals("WEEKDAY")) {
                                switch (weekCount) {
                                    case 1:
                                    case 7:
                                        continue;
                                    default:
                                        ;
                                }
                            }
                        }
                    } catch (Exception e) {
                        logger.error("Monitoring codition code parse Error - Plz check the rule.", e);
                    }
                }
            }

            adapterStatus.setAdapter(groupNames[i], gvo.isAlive());

        }
    }
}
