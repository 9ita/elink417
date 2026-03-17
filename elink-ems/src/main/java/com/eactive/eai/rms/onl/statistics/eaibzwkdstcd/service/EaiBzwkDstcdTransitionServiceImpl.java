package com.eactive.eai.rms.onl.statistics.eaibzwkdstcd.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.eactive.eai.rms.onl.statistics.eaibzwkdstcd.dao.EaiBzwkDstcdTransitionDAO;
import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;

/**
 * <pre>
 * 1. 기능 : 
 * 2. 처리 개요 : 
 *     - 
 * 3. 주의사항 : 
 * </pre>
 * @author  : music75
 * @version : $Revision: 1.1 $
 * @since : rts 1.0
 * @spring.bean id="eaiBzwkDstcdTransitionServiceImpl" 
 * @spring.property name="eaiBzwkDstcdTransitionDAO" ref="eaiBzwkDstcdTransitionDAO"
 */
@Service("eaiBzwkDstcdTransitionService")
public class EaiBzwkDstcdTransitionServiceImpl
        implements EaiBzwkDstcdTransitionService {
    @Autowired
    @Qualifier("eaiBzwkDstcdTransitionDAO")
    private EaiBzwkDstcdTransitionDAO eaiBzwkDstcdTransitionDAO = null;

    public List getFindTransitionEaiBzwkDstcdData(StatisticsForm statisticsForm) throws Exception {
        return eaiBzwkDstcdTransitionDAO.findByTransitionEaiBzwkDstcd(statisticsForm);
    }
    

}
