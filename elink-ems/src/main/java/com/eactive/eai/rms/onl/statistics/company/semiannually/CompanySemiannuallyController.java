package com.eactive.eai.rms.onl.statistics.company.semiannually;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.eactive.eai.rms.common.combo.ComboService;
import com.eactive.eai.rms.common.combo.ComboVo;
import com.eactive.eai.rms.common.spring.BaseController;
import com.eactive.eai.rms.common.util.CamelCaseUtil;
import com.eactive.eai.rms.common.vo.JsonPageVo;
import com.google.gson.Gson;



/**
 * <pre>
 *     1. 기능 : 업무별 일별 거래현황 통계 화면의 컨트롤러 
 * </pre>
 * 
 * @author  : yk
 * @version : $Revision: 1.1 $
 */
@Controller
public class CompanySemiannuallyController extends BaseController  {
	
    @Autowired
    @Qualifier("companySemiannuallyService")
    private CompanySemiannuallyService service ;
    
    @Autowired
    private ComboService comboService; 
	
	@RequestMapping(value= "/onl/statistics/company/companySemiannuallyMan.view")
	private String viewList(HttpServletRequest request, @RequestParam(value = "cmd", required = false ) String cmd ) throws Exception {
		if (cmd == null || "LIST".equals(cmd.toUpperCase())){
			cmd = "";
		}else {
			cmd = CamelCaseUtil.converCamelCase(cmd);
		}
		String path = request.getServletPath();
		return path.split("[.]")[0]+cmd;
	}      
    
	@RequestMapping(value= "/onl/statistics/company/companySemiannuallyMan.json",params = "cmd=LIST")
	private ModelAndView selectList(HttpServletRequest request,
			JsonPageVo pageVo ,@RequestParam HashMap<String, Object> paramMap
			) throws Exception {
		HashMap map = service.selectList( pageVo.getStartNum(), pageVo.getEndNum(), paramMap);
		
		pageVo.setTotalCount((Integer)map.get("totalCount"));
		
		Map resultMap = new HashMap();
		resultMap.put("total"  , pageVo.getTotal());  //전체 페이지수
		resultMap.put("page"   , pageVo.getPage());   //현재 페이지수
		resultMap.put("records", pageVo.getTotalCount());//전체 레코드건수	
		resultMap.put("rows"   , map.get("list"));
		
		ModelAndView modelAndView = new ModelAndView("jsonView",resultMap);		
		return modelAndView;
		
	}
	@PostMapping(value= "/onl/statistics/company/companySemiannuallyMan.json", params = "cmd=LIST_INIT_COMBO")
    public ResponseEntity<Map<String, Object>> listInitCombo() {
    	
        List<ComboVo> listSndRecvCd = comboService.getFromCode("SND_RCV_CD");//송수신 구분코드
        List<ComboVo> listBiz            = comboService.getFromBusinessType();//업무구분코드
        List<ComboVo> listAdptrDesc  = comboService.getMonitoringCodeSortedBySeq("ADPTR_DESC");
        
        Map<String, Object> resultMap = new HashMap<>();
		resultMap.put("sndRecvCdRows"   , listSndRecvCd);
		resultMap.put("adptrDescRows"  	, listAdptrDesc);
		resultMap.put("bzwkDstcdRows"  	, listBiz);

		return ResponseEntity.ok(resultMap);            
    } 
	@RequestMapping(value= "/onl/statistics/company/companySemiannuallyMan.json",params = "cmd=DETAIL")
	private ModelAndView selectDetail(HttpServletRequest request,
			HttpServletResponse response,@RequestParam HashMap<String,Object> paramMap) throws Exception {
		HashMap<String, Object> map = service.selectDetail(paramMap);
		ModelAndView modelAndView = new ModelAndView("jsonView",map);	
		
		return modelAndView;
	}
	@RequestMapping(value= "/onl/statistics/company/companySemiannuallyMan.json",params = "cmd=LIST_DETAIL_COMBO")
    public ModelAndView eaiSvcNameCombo( HttpServletRequest request,
            HttpServletResponse response) throws Exception {
    	
        List<ComboVo> listSndRecvCd = comboService.getFromCode("SND_RCV_CD");//송수신 구분코드
        
		
		Map resultMap = new HashMap();
		resultMap.put("sndRecvCdRows"   , listSndRecvCd);
		
		ModelAndView modelAndView = new ModelAndView("jsonView",resultMap);		
		return modelAndView;            
    } 
	@RequestMapping(value= "/onl/statistics/company/companySemiannuallyMan.excel",params = "cmd=LIST_GRID_TO_EXCEL")
	public ModelAndView listGridToExcel(HttpServletRequest request, HttpServletResponse response, @RequestParam HashMap<String,Object> paramMap) throws Exception {
		HashMap<String,Object> resultMap = new HashMap<String,Object>();

		String headersStr = (String) paramMap.get("headersStr"); 
		headersStr = headersStr+"ADPTRINSTICODE";
		paramMap.put("headersStr", headersStr);
		
    	Gson gson = new Gson();
    	@SuppressWarnings("unchecked")
    	HashMap<String, Object> list = service.selectListToExcel(paramMap);
    	
    	String jsonStr = gson.toJson(list.get("list"));
    	HashMap<String, String>[] list2 = gson.fromJson(jsonStr, HashMap[].class);
    	
		String[] headers = gson.fromJson((String) paramMap.get("header"), String[].class);
		String[] headerTitles = gson.fromJson((String)paramMap.get("headerTitle"), String[].class);
		
		HashMap<String, Object>[] lmerge = null; 
		String merge = (String)paramMap.get("merge");
		if (merge !=null){
			lmerge = gson.fromJson(merge, HashMap[].class);
		}
    	
    	resultMap.put("headers", headers);
    	resultMap.put("headerTitles", headerTitles);
    	resultMap.put("datas", list2);
    	resultMap.put("fileName", (String)paramMap.get("fileName"));
    	resultMap.put("merge", lmerge);
		ModelAndView modelAndView = new ModelAndView("excelView",resultMap);	
        return modelAndView;
	}	

}
