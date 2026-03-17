package com.eactive.eai.rms.onl.statistics.backup.service;

import java.math.BigDecimal;
import java.util.Set;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.eactive.eai.rms.common.base.BaseService;
import com.eactive.eai.rms.common.datasource.DataSourceContextHolder;
import com.eactive.eai.rms.common.datasource.DataSourceType;
import com.eactive.eai.rms.common.datasource.DataSourceTypeManager;
import com.eactive.eai.rms.common.util.StringUtils;
import com.eactive.eai.rms.onl.common.util.DateUtil;
import com.eactive.eai.rms.onl.statistics.backup.AlreadyBackupException;
import com.eactive.eai.rms.onl.statistics.backup.BackupException;
import com.eactive.eai.rms.onl.statistics.backup.dao.DailyBackupDAO;
import com.eactive.eai.rms.onl.statistics.backup.dao.Tseaist01DAO;
import com.eactive.eai.rms.onl.statistics.backup.vo.Tseaist01VO;
import com.eactive.eai.rms.onl.statistics.backup.vo.Tseaist02VO;

@Service("dailyBackupService")
public class DailyBackupService extends BaseService{
    /**
    * Logger for this class
    */
    private static final Logger logger = Logger.getLogger(DailyBackupService.class);

    private static final String STATC_JOB_CYCL_DSTCD = "D";
    private static final String BACKUP_SUCCESS = "1";
    private static final String BACKUP_SUCCESS_MESSAGE = "정상";
    private static final String BACKUP_EMPTY_MESSAGE = "백업할 데이터가 없습니다.";
   // private static final String BACKUP_ALREADY_MESSAGE = "이미 백업이 정상적으로 처리 되었습니다.";
    private static final String BACKUP_FAIL = "0";

    @Autowired
    private DailyBackupDAO dao;

    @Autowired
    private Tseaist01DAO tseaist01DAO;
    
    @Autowired
    private BackupResultService backupResultService;
    
    public void doAction(final String date){
    	doAction(date,null);
    }
    public void doAction(final String date, final String serviceType){
    	//self 로 하는 이유는 proxy를 설정해서 transaction을 삽입하기 위해서
    	//datasource는 transaction이 시작하면 바꿀수 없음.
    	DailyBackupService self =(DailyBackupService)appContext.getBean("dailyBackupService");
    	
    	if (logger.isInfoEnabled()){
    		logger.info("Daily Backup Begin date="+date +" serviceType="+serviceType);
    	}
    	if(serviceType == null)
    	{
    		for (DataSourceType dataSourceType : DataSourceTypeManager.getOnlineDataSourceTypes())
    		{
    			DataSourceContextHolder.setDataSourceType(dataSourceType);
    			self.backup(date);
	    	}
    	}
    	else
    	{
    		DataSourceType dataSourceType = DataSourceTypeManager.getDataSourceType(serviceType);
    		DataSourceContextHolder.setDataSourceType(dataSourceType);
    		self.backup(date);
    	}
    	if (logger.isInfoEnabled()){
    		logger.info("Daily Backup End date="+date+" serviceType="+serviceType);
    	}
    }
    public void doDelete(final String date, final String serviceType) throws Exception{
    	if(serviceType == null){
    		throw new Exception("서비스 타입 코드가 존재하지 않습니다. serviceType="+serviceType);
    	}
    	if ( BigDecimal.ZERO.compareTo(dao.selectLogCount(date))==0){
			throw new Exception("집계할 거래로그가 없습니다.(집계일자=" + date + ", 로그건수=0)");
		}
    	if (logger.isInfoEnabled()){
    		logger.info("Daily Backup Delete Begin date="+date +" serviceType="+serviceType);
    	}

		DataSourceType dataSourceType = DataSourceTypeManager.getDataSourceType(serviceType);
		DataSourceContextHolder.setDataSourceType(dataSourceType);
		
		tseaist01DAO.deleteTseaist01(date, STATC_JOB_CYCL_DSTCD);
		try {
			dao.deleteDailBackupData(date);
		} catch (Exception e) {
			logger.error("DailyBackUp Data delete fail date ="+ date,e);
		}
    	if (logger.isInfoEnabled()){
    		logger.info("Daily Backup Delete End date="+date+" serviceType="+serviceType);
    	}
    }
    
    public void backup(String date ){

    	
        String sucssYn = BACKUP_FAIL;
        String errMsg = "";
        String statcJobCyclDstcd = STATC_JOB_CYCL_DSTCD;
        String statcJobStartHMS = DateUtil.getDateTimeMilliSecound();

        try {
        	
        	final Set<Tseaist02VO> list = dao.findDailyTseaist02(date);
            if (list == null || list.size() < 1) {
                throw new BackupException(BACKUP_EMPTY_MESSAGE);
            }
            
            Tseaist01VO tseaist01VO = tseaist01DAO.findTseaist01(date, statcJobCyclDstcd);

            if (tseaist01VO == null) {
            	// 백업로그 생성
            	backupResultService.requiresNewInsertBackupResult(date, statcJobCyclDstcd, statcJobStartHMS, " ", " ", " ");
                
                dao.insertDailyBackupData(date, list);
                sucssYn = BACKUP_SUCCESS;
                errMsg  = BACKUP_SUCCESS_MESSAGE;
            } else if (BACKUP_FAIL.equals(tseaist01VO.getSucssYn())) {
            	//inboundErrorInfoDao.deleteDailBackupData(date);
                dao.insertDailyBackupData(date, list);
                sucssYn = BACKUP_SUCCESS;
                errMsg  = BACKUP_SUCCESS_MESSAGE;
            } else {
            	logger.info("백업 진행을 중단합니다.");
            	return;
            }
        } catch (AlreadyBackupException e) {
            sucssYn = BACKUP_SUCCESS;
            errMsg = StringUtils.cutting(e.getMessage(), 2000, "");
        } catch (BackupException e) { // 백업할 데이터가 없습니다.
            sucssYn = BACKUP_SUCCESS;
            errMsg = StringUtils.cutting(e.getMessage(), 2000, "");
        } catch (Exception e) {
            sucssYn = BACKUP_FAIL;
            errMsg = StringUtils.cutting(e.getMessage(), 2000, "");
        }

        String statcJobEndHMS = DateUtil.getDateTimeMilliSecound();

        backupResultService.requiresNewInsertBackupResult(date, statcJobCyclDstcd, statcJobStartHMS, statcJobEndHMS, sucssYn, errMsg);
    	
    }
    

}
