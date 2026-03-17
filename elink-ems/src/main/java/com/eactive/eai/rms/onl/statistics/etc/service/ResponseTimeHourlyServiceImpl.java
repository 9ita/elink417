package com.eactive.eai.rms.onl.statistics.etc.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;
import com.eactive.eai.rms.onl.statistics.etc.dao.ResponseTimeHourlyDAO;

/**
 * <pre>
 * 1. 기능 :
 * 2. 처리 개요 :
 *     -
 * 3. 주의사항 :
 * </pre>
 * @author  : music75
 * @version : $Revision: 1.2 $
 * @since : rts 1.0
 * @spring.bean id="responseTimeHourlyServiceImpl"
 * @spring.property name="responseTimeHourlyDAO" ref="responseTimeHourlyDAO"
 */
@Service("responseTimeHourlyService")
public class ResponseTimeHourlyServiceImpl
        implements ResponseTimeHourlyService {

	@Autowired
	@Qualifier("responseTimeHourlyDAO")
    private ResponseTimeHourlyDAO responseTimeHourlyDAO = null;

    public List getFindResponseTimeHourlyData(StatisticsForm statisticsForm) throws Exception {
        return responseTimeHourlyDAO.findByResponseTimeHourly(statisticsForm);
    }


}
