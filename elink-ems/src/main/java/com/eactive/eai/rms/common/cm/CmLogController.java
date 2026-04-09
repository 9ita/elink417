package com.eactive.eai.rms.common.cm;

import com.eactive.eai.common.util.ApplicationContextProvider;
import com.eactive.eai.rms.common.cm.ui.CmLogDetailUI;
import com.eactive.eai.rms.common.cm.ui.CmLogUI;
import com.eactive.eai.rms.common.cm.ui.CmLogUISearch;
import com.eactive.eai.rms.common.combo.ComboService;
import com.eactive.eai.rms.common.context.MonitoringContext;
import com.eactive.eai.rms.common.datasource.DataSourceType;
import com.eactive.eai.rms.common.datasource.DataSourceTypeManager;
import com.eactive.eai.rms.common.spring.BaseController;
import com.eactive.eai.rms.common.vo.GridResponse;
import com.eactive.eai.rms.common.vo.JsonPageVo;
import com.eactive.eai.rms.ext.kakaocard.aws.AWS_S3BucketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.env.Environment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.SortDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.core.io.InputStreamResource;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;

@Controller
public class CmLogController extends BaseController {

   @Autowired @Qualifier("monitoringContext")
   private MonitoringContext monitoringContext;

   @Autowired private ComboService comboService;
   @Autowired private CmLogService cmLogService;
   @Autowired private AWS_S3BucketService awsS3BucketService;

   @GetMapping(value = "/common/acl/cmLog/cmLog.view")
   public String view() {
      return "/common/acl/cmLog/cmLog";
   }

   @GetMapping(value = "/common/acl/cmLog/cmLog.view", params = "cmd=DETAIL")
   public String viewDetail() {
      return "/common/acl/cmLog/cmLogDetail";
   }

   @PostMapping(value= "/common/acl/cmLog/cmLog.json", params = "cmd=LIST_INIT_COMBO")
   public ResponseEntity<Map<String, Object>> initCombo() throws Exception {
      Map<String, Object> resultMap = new HashMap<>();

      resultMap.put("ynCombo", comboService.getFromCode("YN"));
      resultMap.put("serviceTypeCombo", serviceTypeCombo());
//      resultMap.put("bzwkNameCombo", ibatisComboService.selectListComboForTable("TSEAICM01", "EAIBZWKDSTCD","BZWKDSTICNAME", "", "EAIBZWKDSTCD"));
      resultMap.put("bzwkNameCombo", new ArrayList<>());

      return ResponseEntity.ok(resultMap);
   }
   
   
   private List<Map<String, Object>> serviceTypeCombo() {
      List<DataSourceType> dynamicDataSourceTypes = DataSourceTypeManager.getDynamicDataSourceTypes();

      List<Map<String, Object>> comboList = dynamicDataSourceTypes.stream()
              .filter(d -> !d.getName().contains("GW"))
              .map(d -> new HashMap<String, Object>(){{ put("CODE", d.getName()); put("NAME", d.getName()); }})
              .collect(Collectors.toList());

//      comboList.add(new HashMap<String, Object>() {{put("CODE", "BAT"); put("NAME", "BAT");}});
//      comboList.add(new HashMap<String, Object>() {{put("CODE", "BAP"); put("NAME", "BAP");}});
      return comboList;
   }

   @PostMapping(value= "/common/acl/cmLog/cmLog.json", params = "cmd=LIST")
   public ResponseEntity<GridResponse<CmLogUI>> selectList(CmLogUISearch cmLogUISearch, Pageable pageable) throws Exception {

      Page<CmLogUI> page = cmLogService.selectList(cmLogUISearch, pageable);
      return ResponseEntity.ok(new GridResponse<>(page));
   }

   @PostMapping(value = "/common/acl/cmLog/cmLog.json", params = "cmd=LIST_BUCKET")
   public @ResponseBody GridResponse<Map<String, Object>> retriveFiles(@RequestParam Map<String, String> paramMap) {

      String bucketName = monitoringContext.getStringProperty(MonitoringContext.AWS_S3_CM_BUCKET_NAME);
      String prefix = paramMap.get("prefix");

      Environment env = ApplicationContextProvider.getContext().getBean(Environment.class);
      if (Arrays.stream(env.getActiveProfiles()).anyMatch(Predicate.isEqual("aws"))) {
         GridResponse<Map<String, Object>> bucketFileListGrid = awsS3BucketService.bucketFileList(bucketName, prefix);
         return bucketFileListGrid;
      } else {
         GridResponse<Map<String, Object>> localTemp = new GridResponse<Map<String, Object>>() {{setRows(new ArrayList<>());}};
         return localTemp;
      }

   }
   
   final static Pattern pattern = Pattern.compile("[^/]+$");

   @RequestMapping(value = "/common/acl/cmLog/cmLog.json", params = "cmd=DETAIL_S3_DOWNLOAD")
   public ResponseEntity<Object> downloadFile(@RequestParam(name = "objectKey", required = false) String objectKey) {

      String bucketName = monitoringContext.getStringProperty(MonitoringContext.AWS_S3_CM_BUCKET_NAME);

      try {
         String fileName = "";
         Matcher matcher = pattern.matcher(objectKey);

         if (matcher.find()) {
            fileName = matcher.group();
         } else {
            fileName = "errorParseFileName";
         }

         ResponseInputStream<GetObjectResponse> fileStream = awsS3BucketService.getFileStream(bucketName, objectKey);

         InputStreamResource streamBody = new InputStreamResource(fileStream);

         return ResponseEntity.ok()
                 .header("Content-Disposition", "attachment; filename=" + fileName)
                 .contentLength(fileStream.response().contentLength())
                 .body(streamBody);

      } catch (Exception e) {

         logger.error(e);
         return ResponseEntity.internalServerError().contentType(new MediaType("text", "plain", StandardCharsets.UTF_8)).body(e.getMessage());
      }

   }

   @PostMapping(value= "/common/acl/cmLog/cmLog.json", params = "cmd=DETAIL")
   public ResponseEntity<GridResponse<CmLogDetailUI>> selectDetailList(CmLogUISearch cmLogUISearch, @SortDefault(sort = {"id.resourcePath", "id.resourceName"}) Pageable pageable) throws Exception {

      Page<CmLogDetailUI> page = cmLogService.selectDetailList(cmLogUISearch, pageable);
//      Map<String, Object> map = cmLogService.selectDetailList(pageVo.getStartNum(), pageVo.getEndNum(), paramMap);

      return ResponseEntity.ok(new GridResponse<>(page));
   }
   
}