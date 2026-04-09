package com.eactive.eai.rms.bap.tansaction.transactionStatus;

import com.eactive.eai.agent.command.CommonCommand;
import com.eactive.eai.rms.bap.manage.comm.property.BapTelePropertyService;
import com.eactive.eai.rms.common.base.BapBaseAnnotationController;
import com.eactive.eai.rms.common.combo.ComboService;
import com.eactive.eai.rms.common.combo.ComboVo;
import com.eactive.eai.rms.common.combo.IbatisComboService;
import com.eactive.eai.rms.common.util.CamelCaseUtil;
import com.eactive.eai.rms.common.vo.JsonPageVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Controller;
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
public class BapTransactionStatusController extends BapBaseAnnotationController  {

	@Autowired
	@Qualifier("bapTransactionStatusService")
	private BapTransactionStatusService service;

    @Autowired
    private ComboService comboService;  
    
    @Autowired
    @Qualifier("bapTelePropertyService")
    private BapTelePropertyService prptyService;

   @Autowired
   private IbatisComboService ibatisComboService;

	@RequestMapping(value= "/bap/transaction/transactionStatusMan.view")
	public String viewList(HttpServletRequest request, @RequestParam(value = "cmd", required = false ) String cmd ) throws Exception {
		if (cmd == null || "LIST".equals(cmd.toUpperCase())){
			cmd = "";
		}else {
			cmd = CamelCaseUtil.converCamelCase(cmd);
		}
		String path = request.getServletPath();
		return path.split("[.]")[0]+cmd;
	}
	
	/**
	 * @param request
	 * @param response
	 * @throws Exception
	 */
	@RequestMapping(value= "/bap/transaction/transactionStatusMan.json", params = "cmd=LIST")
	public ModelAndView selectList(HttpServletRequest request, JsonPageVo pageVo,
			@RequestParam HashMap<String, Object> paramMap) throws Exception {
		
		String date = (String)paramMap.get("searchStartYYYYMMDD");
		date = date.replace("-", "");
      CommonCommand command = new CommonCommand("com.eactive.eai.agent.schedule.GetScheduleBasisListCommand",date);
      
      Map<String, Object> returnMap = agentUtilService.broadcast(command);
      Iterator<String> iter = returnMap.keySet().iterator();
      String svrName = iter.next();

      //String[] basis = (String[])returnMap.get(svrName);
//      if ( basis == null ){
//         basis = new String[1];
//         basis[0] = "D";
//      }
      String[] basis = new String[] {String.valueOf(returnMap.get(svrName))};
      if( basis.length == 0 ) {
			basis = new String[1];
         basis[0] = "D";         
		}
		
		paramMap.put("basis", basis);
		
		String activeTab = (String)paramMap.get("activeTab");
		if (  activeTab.equals("tabS") ){
         command = new CommonCommand("com.eactive.eai.agent.transaction.ProcessingFileTransferCommand","");
         returnMap = agentUtilService.broadcast(command);
         iter = returnMap.keySet().iterator();
         svrName = iter.next();
			@SuppressWarnings("unchecked")
			List<Map<String, Serializable>> list = (List<Map<String, Serializable>>)returnMap.get(svrName);
			paramMap.put("procList", list);
		}
		
		Map<String, Object> listMap = service.selectList(pageVo.getStartNum(), pageVo.getEndNum(), paramMap);

		pageVo.setTotalCount((Integer)listMap.get("totalCount"));
		
		Map<String, Object> resultMap = new HashMap<String, Object>();
		resultMap.put("total"  , pageVo.getTotal());  		//전체 페이지수
		resultMap.put("page"   , pageVo.getPage());   		//현재 페이지수
		resultMap.put("records", pageVo.getTotalCount());	//전체 레코드건수	
		resultMap.put("rows"   , listMap.get("rows"));
		
		ModelAndView modelAndView = new ModelAndView("jsonView",resultMap);		
		
		return modelAndView;
	}

	@RequestMapping(value= "/bap/transaction/transactionStatusMan.json",params = "cmd=DETAIL")
	public ModelAndView selectDetail(HttpServletRequest request,
			HttpServletResponse response, JsonPageVo pageVo ,@RequestParam HashMap<String,Object> param) throws Exception {

//      System.out.println("### param : "+param);
//      System.out.println("### pageVo.getPage() : "+pageVo.getPage());
//      System.out.println("### pageVo.getRows() : "+pageVo.getRows());
//      
//      if (pageVo.getPage() == 0) pageVo.setPage(Integer.valueOf(param.get("page").toString()));
//      if (pageVo.getRows() == 0) pageVo.setRows(Integer.valueOf(param.get("rows").toString()));

		HashMap<String, Object> map = service.selectDetail(pageVo.getStartNum(), pageVo.getEndNum(), param);

      pageVo.setTotalCount((Integer)map.get("totalCount"));

//      System.out.println("### pageVo.getStartNum() :"+pageVo.getStartNum());
//      System.out.println("### pageVo.getEndNum() :"+pageVo.getEndNum());
//      System.out.println("### pageVo.getRows() : "+pageVo.getRows());
//      System.out.println("### pageVo.getPage() : "+pageVo.getPage());
//      System.out.println("### pageVo.getTotal() : "+pageVo.getTotal());
//      System.out.println("### pageVo.getTotalCount() : "+pageVo.getTotalCount());
		
		Map<String, Object> resultMap = new HashMap<String, Object>();
      resultMap.put("total"  , pageVo.getTotal());        //전체 페이지수
      resultMap.put("page"   , pageVo.getPage());         //현재 페이지수
      resultMap.put("records", pageVo.getTotalCount());   //전체 레코드건수   
      resultMap.put("rows"   , map.get("stage"));
		resultMap.putAll(map);  // map(detail,file,stage,totalCount)
      
//      System.out.println("### resultMap : "+resultMap);

		ModelAndView modelAndView = new ModelAndView("jsonView", resultMap);	
		
		return modelAndView;
	}

	@RequestMapping(value= "/bap/transaction/transactionStatusMan.json",params = "cmd=LIST_INIT_COMBO")
    public ModelAndView initCombo( HttpServletRequest request,
            HttpServletResponse response) throws Exception {

      List<ComboVo> groupCoCd      = comboService.getFromCode("EAIGROUPCOCD");
      List<Map<String, Object>> bjobBzwkDstcd  = ibatisComboService.selectListComboForTableWithCode("TSEAIBJ02", "BJOBBZWKDSTCD", "BJOBBZWKNAME");
      List<Map<String, Object>> osidInstiDstcd  = service.selectOsidInstiDstcd("");
      List<Map<String, Object>> uapplCd        = ibatisComboService.selectListComboForTableWithCode("TSEAICM01", "TRIM(EAIBZWKDSTCD)", "BZWKDSTICNAME");
        
		Map<String, Object> resultMap = new HashMap<String, Object>();

		resultMap.put("bjobBzwkDstcd" , bjobBzwkDstcd);
		resultMap.put("osidInstiDstcd" , osidInstiDstcd);
		resultMap.put("groupCoCd"     , groupCoCd);
		resultMap.put("uapplCd"       , uapplCd);
		
		ModelAndView modelAndView = new ModelAndView("jsonView",resultMap);		
		return modelAndView;            
    }     

	@RequestMapping(value= "/bap/transaction/transactionStatusMan.json",params = "cmd=LIST_ORGN_COMBO")
    public ModelAndView initOrgnCombo( HttpServletRequest request,
            HttpServletResponse response, @RequestParam(name = "bjobBzwkDstcd", required = false) String bjobBzwkDstcd) throws Exception {
    	
		List<Map<String, Object>> osidInstiDstcd  = service.selectOsidInstiDstcd(bjobBzwkDstcd);		
        
		Map<String, Object> resultMap = new HashMap<String, Object>();

		resultMap.put("osidInstiDstcd" , osidInstiDstcd);
		
		ModelAndView modelAndView = new ModelAndView("jsonView",resultMap);		
		return modelAndView;            
    }     
	
	@RequestMapping(value= "/bap/transaction/transactionStatusMan.json",params = "cmd=LIST_DETAIL_COMBO")
    public ModelAndView initDetailCombo( HttpServletRequest request,
            HttpServletResponse response, @RequestParam(name = "key", required = false) String key) throws Exception {
    	
		List<Map<String, Object>> rspnCdRows  = prptyService.selectPropertyGroupList("ResponseCode", key);		
        
		Map<String, Object> resultMap = new HashMap<String, Object>();

		resultMap.put("rspnCdRows" , rspnCdRows);
		
		ModelAndView modelAndView = new ModelAndView("jsonView",resultMap);		
		return modelAndView;            
    } 

}