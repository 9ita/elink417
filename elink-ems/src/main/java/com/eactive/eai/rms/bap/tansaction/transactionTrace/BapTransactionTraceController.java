package com.eactive.eai.rms.bap.tansaction.transactionTrace;

import com.eactive.eai.agent.command.CommonCommand;
import com.eactive.eai.rms.bap.manage.comm.property.BapTelePropertyService;
import com.eactive.eai.rms.bap.tansaction.transactionStatus.BapTransactionStatusService;
import com.eactive.eai.rms.common.base.BapBaseAnnotationController;
import com.eactive.eai.rms.common.combo.ComboService;
import com.eactive.eai.rms.common.combo.ComboVo;
import com.eactive.eai.rms.common.combo.IbatisComboService;
import com.eactive.eai.rms.common.login.SessionManager;
import com.eactive.eai.rms.common.util.CamelCaseUtil;
import com.eactive.eai.rms.common.vo.JsonPageVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

@Controller
public class BapTransactionTraceController extends BapBaseAnnotationController  {

	@Autowired
	@Qualifier("bapTransactionStatusService")
	private BapTransactionStatusService statusService;
	
	@Autowired
	@Qualifier("bapTransactionTraceService")
	private BapTransactionTraceService service;

	@Autowired
	@Qualifier("bapTelePropertyService")
	private BapTelePropertyService prptyService;

    @Autowired
    private ComboService comboService;

   @Autowired
   private IbatisComboService ibatisComboService;

	@RequestMapping(value= "/bap/transaction/transactionTraceMan.view")
	public String viewList(HttpServletRequest request, @RequestParam(value = "cmd", required = false ) String cmd ) throws Exception {
		if (cmd == null || "LIST".equals(cmd.toUpperCase())){
			cmd = "";
		}else {
			cmd = CamelCaseUtil.converCamelCase(cmd);
		}
		String path = request.getServletPath();
		return path.split("[.]")[0]+cmd;
	}

	@GetMapping(value = "/bap/transaction/transactionTraceMan.view", params = "cmd=DETAIL")
	private String detailPage() { return "/bap/transaction/transactionTraceManDetail"; }

	@GetMapping(value = "/bap/transaction/transactionTraceMan.view", params = "cmd=DETAIL_NDM")
	private String ndmDetailPage() { return "/bap/transaction/transactionTraceManNdmDetail"; }
	
	/**
	 * @param request
	 * @param response
	 * @throws Exception
	 */
	@RequestMapping(value= "/bap/transaction/transactionTraceMan.json", params = "cmd=LIST")
	public ModelAndView selectList(HttpServletRequest request,
			JsonPageVo pageVo , @RequestParam HashMap<String, Object> paramMap) throws Exception {
		
		HashMap<String, Object> map = service.selectList( pageVo.getStartNum(), pageVo.getEndNum(), paramMap);
		
		pageVo.setTotalCount((Integer)map.get("totalCount"));
		
		Map<String, Object> resultMap = new HashMap<String, Object>();
		resultMap.put("total"  , pageVo.getTotal());  //전체 페이지수
		resultMap.put("page"   , pageVo.getPage());   //현재 페이지수
		resultMap.put("records", pageVo.getTotalCount());//전체 레코드건수	
		resultMap.put("rows"   , map.get("list"));
		
		ModelAndView modelAndView = new ModelAndView("jsonView",resultMap);		
		return modelAndView;
		
	}

	@RequestMapping(value= "/bap/transaction/transactionTraceMan.json", params = "cmd=LIST_ERROR")
	public ModelAndView selectErrorList(HttpServletRequest request,
			JsonPageVo pageVo , @RequestParam HashMap<String, Object> paramMap) throws Exception {
		
		HashMap<String, Object> map = service.errorList( pageVo.getStartNum(), pageVo.getEndNum(), paramMap);
		
		pageVo.setTotalCount((Integer)map.get("totalCount"));
		
		Map<String, Object> resultMap = new HashMap<String, Object>();
		resultMap.put("total"  , pageVo.getTotal());  //전체 페이지수
		resultMap.put("page"   , pageVo.getPage());   //현재 페이지수
		resultMap.put("records", pageVo.getTotalCount());//전체 레코드건수	
		resultMap.put("rows"   , map.get("list"));
		
		ModelAndView modelAndView = new ModelAndView("jsonView",resultMap);		
		return modelAndView;
		
	}

	@RequestMapping(value= "/bap/transaction/transactionTraceMan.json",params = "cmd=NDM_DETAIL")
	public ModelAndView selectDetail(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String, Object> paramMap) throws Exception {
		
		Map<String, Object> detail = service.selectDetail(paramMap);

		String[] args = new String[4];
		args[0] = (String)detail.get("ndmPrcesNoName");
		args[1] = (String)detail.get("fileTrsmtStartHMS");
		args[2] = (String)detail.get("fileTrsmtEndHMS");
		args[3] = (String)detail.get("ndmRspnsCd");
		
		CommonCommand command = new CommonCommand("com.eactive.eai.agent.ftp.RemoteTransferLogCommand",args);
		HashMap<String, Object> returnMap = agentUtilService.broadcast(command);

		Iterator<String> iter = returnMap.keySet().iterator();
		String svrName = iter.next();
		Object object = returnMap.get(svrName);

		if ( object != null && ( object instanceof Map ) ){
			@SuppressWarnings("unchecked")
			Map<String, Serializable> result = (Map<String, Serializable>)object;
			detail.putAll(result);
		}
		
		ModelAndView modelAndView = new ModelAndView("jsonView",detail);	
		
		return modelAndView;
	}
	
	@RequestMapping(value= "/bap/transaction/transactionTraceMan.json",params = "cmd=LIST_INIT_COMBO")
    public ModelAndView initCombo( HttpServletRequest request,
            HttpServletResponse response) throws Exception {

      List<ComboVo> groupCoCd      = comboService.getFromCode("EAIGROUPCOCD");
		List<Map<String, Object>> bjobBzwkDstcd  = ibatisComboService.selectListComboForTableWithCode("TSEAIBJ02", "BJOBBZWKDSTCD", "BJOBBZWKNAME");
      List<Map<String, Object>> osidInstiDstcd  = statusService.selectOsidInstiDstcd("");
      List<Map<String, Object>> uapplCd        = ibatisComboService.selectListComboForTableWithCode("TSEAICM01", "TRIM(EAIBZWKDSTCD)", "BZWKDSTICNAME");
        
		Map<String, Object> resultMap = new HashMap<String, Object>();

		resultMap.put("bjobBzwkDstcd" , bjobBzwkDstcd);
		resultMap.put("osidInstiDstcd"	, osidInstiDstcd);		
		resultMap.put("groupCoCd"     , groupCoCd);
		resultMap.put("uapplCd"       , uapplCd);
		
		ModelAndView modelAndView = new ModelAndView("jsonView",resultMap);		
		return modelAndView;            
    }     

	@RequestMapping(value= "/bap/transaction/transactionTraceMan.json",params = "cmd=TRANSACTION_CHECK_AUTH")
	public ModelAndView checkAuth(HttpServletRequest request, HttpServletResponse response) throws Exception {
		
		Map<String, Object> returnMap = new HashMap<String, Object>();
		String role = SessionManager.getRoleIdString(request);
		boolean result = true;
		
		// 관리자권한여부 확인
		if ( role.indexOf("admin") < 0 ) {
			result = false;
		}

		returnMap.put("result"   , result);
		ModelAndView modelAndView = new ModelAndView("jsonView",returnMap);		
		return modelAndView;
	}
	
	@RequestMapping(value= "/bap/transaction/transactionTraceMan.json",params = "cmd=TRANSACTION_DECRYPT")
	public ModelAndView decrypt(HttpServletRequest request, @RequestParam(name = "rqstRecvFileStorgDirName", required = false) String rqstRecvFileStorgDirName, @RequestParam(name = "bkupSndrcvFileName", required = false) String bkupSndrcvFileName) throws Exception {
		
		Map<String, Object> returnMap = new HashMap<String, Object>();
		String message = "";
		
		// 전문 복호화 수행
		String fileName = rqstRecvFileStorgDirName + "/" + bkupSndrcvFileName + "_enc";
		fileName = fileName.replace("/fsbatch", "/fsbatch/encrypt");

		String[] args = null;
		CommonCommand command = null;
		
		args = new String[1];
		args[0] = fileName;
		command = new CommonCommand("com.eactive.eai.agent.transaction.RemoteDecryptCommand",args);
		
		HashMap<String, Object> resultMap = agentUtilService.broadcast(command);
		Iterator<String> iter = resultMap.keySet().iterator();
		String svrName = iter.next();
		message = (String)resultMap.get(svrName);
		
		returnMap.put("result_decrypt"   , message);
		
		ModelAndView modelAndView = new ModelAndView("jsonView",returnMap);		
		return modelAndView;
	}
	
	@RequestMapping(value= "/bap/transaction/transactionTraceMan.json",params = "cmd=TRANSACTION_RESEND")
	public ModelAndView resend(HttpServletRequest request, @RequestParam(name = "bjobDmndMsgID", required = false) String bjobDmndMsgID, @RequestParam(name = "bjobDmndSubMsgID", required = false) String bjobDmndSubMsgID, 
			@RequestParam(name = "rqstRecvFileStorgDirName", required = false) String rqstRecvFileStorgDirName, @RequestParam(name = "sndRecvFileName", required = false) String sndRecvFileName) throws Exception {
		
		Map<String, Object> returnMap = new HashMap<String, Object>();
		String message = "";
		
		// 전문 재전송 수행
		String[] args = null;
		CommonCommand command = null;
		if (bjobDmndMsgID != null && (!bjobDmndMsgID.trim().equals(""))) {
			if (bjobDmndSubMsgID != null && sndRecvFileName != null) {
				args = new String[3];
				args[0] = bjobDmndMsgID;
				args[1] = bjobDmndSubMsgID;
				args[2] = sndRecvFileName;
				command = new CommonCommand("com.eactive.eai.agent.transaction.ReSendRSDataCommand",args);
			}
		}else{
			if (rqstRecvFileStorgDirName != null && sndRecvFileName != null) {
				args = new String[3];
				args[0] = SessionManager.getUserId(request);
				args[1] = rqstRecvFileStorgDirName;
				args[2] = sndRecvFileName;
				command = new CommonCommand("com.eactive.eai.agent.ftp.RemoteTransferCommand",args);
			}
		}
		
		HashMap<String, Object> resultMap = agentUtilService.broadcast(command);
		Iterator<String> iter = resultMap.keySet().iterator();
		String svrName = iter.next();
		message = (String)resultMap.get(svrName);
		
		returnMap.put("result_resend", message);
		
		ModelAndView modelAndView = new ModelAndView("jsonView",returnMap);		
		return modelAndView;
	}

	@RequestMapping(value= "/bap/transaction/transactionTraceMan.json",params = "cmd=LIST_DETAIL_COMBO")
	public ModelAndView initDetailCombo( HttpServletRequest request,
										 HttpServletResponse response, @RequestParam(name = "key", required = false) String key) throws Exception {

		List<Map<String, Object>> rspnCdRows  = prptyService.selectPropertyGroupList("ResponseCode", key);

		Map<String, Object> resultMap = new HashMap<String, Object>();

		resultMap.put("rspnCdRows" , rspnCdRows);

		ModelAndView modelAndView = new ModelAndView("jsonView",resultMap);
		return modelAndView;
	}

	@RequestMapping(value= "/bap/transaction/transactionTraceMan.json",params = "cmd=DETAIL")
	public ModelAndView selectDetail(HttpServletRequest request,
									 HttpServletResponse response, JsonPageVo pageVo ,@RequestParam HashMap<String,Object> param) throws Exception {

		HashMap<String, Object> map = statusService.selectDetail(pageVo.getStartNum(), pageVo.getEndNum(), param);

		pageVo.setTotalCount((Integer)map.get("totalCount"));

		Map<String, Object> resultMap = new HashMap<String, Object>();
		resultMap.put("total"  , pageVo.getTotal());        //전체 페이지수
		resultMap.put("page"   , pageVo.getPage());         //현재 페이지수
		resultMap.put("records", pageVo.getTotalCount());   //전체 레코드건수
		resultMap.put("rows"   , map.get("stage"));
		resultMap.putAll(map);  // map(detail,file,stage,totalCount)

		ModelAndView modelAndView = new ModelAndView("jsonView", resultMap);

		return modelAndView;
	}

}