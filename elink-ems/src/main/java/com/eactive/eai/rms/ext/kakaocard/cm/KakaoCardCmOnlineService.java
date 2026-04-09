package com.eactive.eai.rms.ext.kakaocard.cm;

import com.eactive.eai.agent.command.CommonCommand;
import com.eactive.eai.common.util.DatetimeUtil;
import com.eactive.eai.rms.common.cm.CmLogService;
import com.eactive.eai.rms.common.context.MonitoringContext;
import com.eactive.eai.rms.common.datasource.DataSourceType;
import com.eactive.eai.rms.common.datasource.DataSourceTypeManager;
import com.eactive.eai.rms.common.util.CommonUtil;
import com.eactive.eai.rms.ext.kakaocard.cm.except.CmInsertException;
import com.eactive.eai.rms.ext.kakaocard.cm.except.CmReloadException;
import com.eactive.eai.rms.onl.common.service.AgentUtilService;
import com.eactive.eai.rms.onl.common.util.FileWriteUtil;
import com.eactive.eai.rms.onl.loader.service.DeployTableTruncateService;
import com.eactive.eai.rms.onl.loader.service.TransactionDeployJsonService;
import com.eactive.kakao.rolling.CurrentCommitIdService;
import com.eactive.kakao.rolling.RollingSuffixService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;

import jakarta.transaction.Transactional;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Properties;

@Profile("rolling")
@Service("kakaoCardCmOnlineService")
@Transactional(rollbackOn = Exception.class)
public class KakaoCardCmOnlineService extends KakaoCardCmAbstractService {

   public static final String LAYOUT_KEY          = "layoutList";
   public static final String TRANSFORM_KEY       = "transformList";
   public static final String ADDI_TRANSFORM_KEY    = "addiTransformKey";
   public static final String INTERFACE_KEY       = "interfaceList";
   public static final String INTERFACE_EXT_KEY    = "interfaceExtList";

   @Autowired @Qualifier("onlAgentUtilService")
   private AgentUtilService onlAgentUtilService;

   @Autowired
   @Qualifier("deployJsonServiceOnline")
   private TransactionDeployJsonService loaderService;

   @Autowired
   private CurrentCommitIdService currentCommitIdService;

   @Autowired
   private RollingSuffixService rollingSuffixService;

   @Autowired
   private KakaoCardCmDeploySuffixContextHolder deploySuffixContextHolder;

   @Autowired
   private DeployTableTruncateService deployTableTruncateService;

   @Autowired
   private KakaoCardCmOnlineService self;

   @Override
   public boolean supportsType(String serviceType) {
      return DataSourceTypeManager.getDataSourceType(serviceType).isOnline();
   }

   public void startDeploy(String serviceType, String commitId) throws Exception {

      final String deployId = commitId;
      final String rollbackYn = "N"; // FIXME
      final String deployStartTime = DatetimeUtil.getCurrentDateTime();

      Properties prop = monitoringContext.getProperties();
      String uploadPath   = prop.getProperty(MonitoringContext.CM_DEVELOPER_UPLOAD_PATH,    CM_DEVELOPER_UPLOAD_PATH_DEFAULT);

      try {

         storeResourceFilesFromAWS_S3(serviceType, commitId);

         List<String> appCodes = getAppCodesFromDirectory(serviceType, commitId);

         this.transactionDeployResources(serviceType, commitId, appCodes);

         try {
            cmLogging(uploadPath, serviceType, "ALL", deployId, CmLogService.DEPOLY_SUCCESS, rollbackYn, "", deployStartTime, DatetimeUtil.getCurrentDateTime());
         } catch (Exception log_e) {
            logger.error("CM작업이 정상적으로 종료되었으나, 로깅 중 에러가 발생하였습니다. 해당 에러는 throw되지 않습니다.", log_e);
         }

      } catch (Exception e) {

         /** Error Log **/
         try {
            cmLogging(uploadPath, serviceType, "ALL", deployId, CmLogService.DEPOLY_FAIL, rollbackYn, e.getMessage(), deployStartTime, DatetimeUtil.getCurrentDateTime());
         } catch (Exception log_e) {
            logger.error("CM작업의 실패로깅 중 에러가 발생하였습니다. 해당 에러는 throw되지 않습니다.", log_e);
         }

         throw e;
      }

   }

   public void transactionDeployResources(String serviceType, String commitId, List<String> appCodes) throws Exception {

      final DataSourceType dt = DataSourceTypeManager.getDataSourceType(serviceType+"DEP");

      final String rollbackYn = "N"; // FIXME

      Properties prop = monitoringContext.getProperties();
      String uploadPath   = prop.getProperty(MonitoringContext.CM_DEVELOPER_UPLOAD_PATH,    CM_DEVELOPER_UPLOAD_PATH_DEFAULT);

      rollingSuffixService.insertRollingSuffix(commitId);
      deploySuffixContextHolder.setDeploySuffix(rollingSuffixService.getCurrentSuffixByCommitId(commitId));

      deployTableTruncateService.truncateTables();

      /** db insert **/
      insertCmData(uploadPath, serviceType, appCodes, commitId, rollbackYn, dt);
   }

   public void promote(String serviceType, String commitId) {
      rollingSuffixService.changeCurrentCommitId(commitId);
   }

   public void rollback(String serviceType, String commitId) {

      boolean autoRollback = "auto-rollback".equalsIgnoreCase(commitId);

      // For DB Log
      Properties prop = monitoringContext.getProperties();
      String uploadPath = prop.getProperty(MonitoringContext.CM_DEVELOPER_UPLOAD_PATH, CM_DEVELOPER_UPLOAD_PATH_DEFAULT);
      final String deployStartTime = DatetimeUtil.getCurrentDateTime();

      try {
         logger.info("Rollback: Run ReloadDeveloperCommand with: " + commitId);

         // 1. Change Current Commit ID / out of transaction
         if (autoRollback) {
            self.changeCurrentCommitId(currentCommitIdService.getPreviousCommitId(), true);
         } else {
            self.changeCurrentCommitId(commitId, true);
         }

         // 2. Send ReloadDeveloperCommand
         CommonCommand command = new CommonCommand("com.eactive.eai.custom.agent.ReloadDeveloperCommand", commitId);
         HashMap<String, Object> returnMap = onlAgentUtilService.broadcast(command);
         if (!syncValidate(returnMap)) {
            throw new Exception(CommonUtil.getMapString(returnMap, true));
         }

         // SUCCESS Log
         try {
            cmEmptyLogging(uploadPath, serviceType, "ALL", commitId, CmLogService.DEPOLY_SUCCESS, "Y", "Rollback Complete", deployStartTime, DatetimeUtil.getCurrentDateTime());
         } catch (Exception log_e) {
            logger.error("CM작업이 정상적으로 종료되었으나, 로깅 중 에러가 발생하였습니다. 해당 에러는 throw되지 않습니다.", log_e);
         }

      } catch (Exception e) {

         logger.error("Metadata Deploy ROLLBACK ERROR. ", e);

         // Fail Log
         try {
            cmEmptyLogging(uploadPath, serviceType, "ALL", commitId, CmLogService.DEPOLY_FAIL, "Y", "Rollback Fail: " + e.getMessage(), deployStartTime, DatetimeUtil.getCurrentDateTime());
         } catch (Exception log_e) {
            logger.error("CM작업이 정상적으로 종료되었으나, 로깅 중 에러가 발생하였습니다. 해당 에러는 throw되지 않습니다.", log_e);
         }

         throw new CmReloadException(e);
      }

   }

   public void insertCmData(String uploadPath, String serviceType, List<String> appCodes, String deployId, String rollbackYn, DataSourceType dt) throws Exception {
      try {
         for (String appCode : appCodes) {
            String path = uploadPath + serviceType + File.separator + deployId + File.separator + appCode;
            File uploadDir = new File(path);
            if (!uploadDir.exists()) {
               throw new Exception("폴더존재안함 : " + uploadDir.getAbsolutePath());
            }
            //layout 식별
            File layoutDir = new File(path + File.separator + FileWriteUtil.LAYOUT);
            if (layoutDir.exists()) {
               insertLayoutFile(dt, layoutDir);
            }
            //변환 식별
            File transformDir = new File(path + File.separator + FileWriteUtil.TRANSFORM);
            if (transformDir.exists()) {
               insertTransformFile(dt, transformDir);
            }
            //인터페이스 식별
            File interfaceDir = new File(path + File.separator + FileWriteUtil.INTERFACE);
            if (interfaceDir.exists()) {
               insertInterfaceFile(dt, interfaceDir);
            }
         }
      } catch (Exception e) {
         logger.error("Metadata Deploy INSERT ERROR. ", e);
         throw new CmInsertException(e);
      }
   }

   private void insertLayoutFile(DataSourceType dt, File layoutDir) throws Exception {
      String path = layoutDir.getAbsolutePath() + File.separator;
      File subDir = new File(path);
      String[] sublistFiles = subDir.list();
      if (sublistFiles != null) {
         for (String fileName : sublistFiles) {
            logger.info("CmService layout : fileName =" + fileName + " , path = " + path);
            try {
               loaderService.insertLayoutLoading(path, fileName);
            } catch (Exception e) {
               throw new Exception("Exception FileName : " + fileName + "\n" + e.getMessage(), e);
            }
         }
      }
   }

   private void insertTransformFile(DataSourceType dt, File transformDir) throws Exception {
      String path = transformDir.getAbsolutePath() + File.separator;
      File subDir = new File(path);
      String[] sublistFiles = subDir.list();
      if (sublistFiles != null) {
         for (String fileName : sublistFiles) {
            logger.info("CmService interface : fileName =" + fileName + " , path = " + path);
            loaderService.insertTransformLoading(path, fileName);
         }
      }
   }

   private void insertInterfaceFile(DataSourceType dt, File interfaceDir) throws Exception {
      String path = interfaceDir.getAbsolutePath() + File.separator;
      File subDir = new File(path);
      String[] sublistFiles = subDir.list();
      if (sublistFiles != null) {
         for (String fileName : sublistFiles) {
            logger.info("CmService interface : fileName =" + fileName + " , path = " + path);
            loaderService.insertInterfaceLoading(path, fileName);
         }
      }
   }

   @Override
   public void reload(String serviceType, String commitId) {

      // For DB Log
      Properties prop = monitoringContext.getProperties();
      String uploadPath = prop.getProperty(MonitoringContext.CM_DEVELOPER_UPLOAD_PATH, CM_DEVELOPER_UPLOAD_PATH_DEFAULT);
      final String deployStartTime = DatetimeUtil.getCurrentDateTime();

      try {
         logger.info("After Metadata deploy, Run ReloadDeveloperCommand with: " + commitId);

         // 1. Change Current Commit ID / out of transaction
         self.changeCurrentCommitId(commitId);

         // 2. Send ReloadDeveloperCommand
         CommonCommand command = new CommonCommand("com.eactive.eai.custom.agent.ReloadDeveloperCommand", commitId);
         HashMap<String, Object> returnMap = onlAgentUtilService.broadcast(command);
         if (!syncValidate(returnMap)) {
            throw new Exception(CommonUtil.getMapString(returnMap, true));
         }

         // SUCCESS Log
         try {
            cmEmptyLogging(uploadPath, serviceType, "ALL", commitId, CmLogService.DEPOLY_SUCCESS, "N", "Reload Complete", deployStartTime, DatetimeUtil.getCurrentDateTime());
         } catch (Exception log_e) {
            logger.error("CM작업이 정상적으로 종료되었으나, 로깅 중 에러가 발생하였습니다. 해당 에러는 throw되지 않습니다.", log_e);
         }

      } catch (Exception e) {

         logger.error("Metadata Deploy RELOAD ERROR. ", e);

         // Fail Log
         try {
            cmEmptyLogging(uploadPath, serviceType, "ALL", commitId, CmLogService.DEPOLY_FAIL, "N", "Reload Fail: " + e.getMessage(), deployStartTime, DatetimeUtil.getCurrentDateTime());
         } catch (Exception log_e) {
            logger.error("CM작업이 정상적으로 종료되었으나, 로깅 중 에러가 발생하였습니다. 해당 에러는 throw되지 않습니다.", log_e);
         }

         throw new CmReloadException(e);
      }
   }

   @org.springframework.transaction.annotation.Transactional(propagation = Propagation.REQUIRES_NEW)
   public void changeCurrentCommitId(String commitId) {
      rollingSuffixService.changeCurrentCommitId(commitId);
   }

   @org.springframework.transaction.annotation.Transactional(propagation = Propagation.REQUIRES_NEW)
   public void changeCurrentCommitId(String commitId, boolean rollback) {
      rollingSuffixService.changeCurrentCommitId(commitId, rollback);
   }

}
