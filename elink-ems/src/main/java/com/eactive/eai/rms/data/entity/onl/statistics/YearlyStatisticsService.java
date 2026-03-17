package com.eactive.eai.rms.data.entity.onl.statistics;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.jpa.AbstractDataService;

@Service
@Transactional
public class YearlyStatisticsService
		extends AbstractDataService<YearlyStatistics, YearlyStatisticsId, YearlyStatisticsRepository> {

}
