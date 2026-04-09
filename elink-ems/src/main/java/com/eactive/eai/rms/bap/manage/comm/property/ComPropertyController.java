package com.eactive.eai.rms.bap.manage.comm.property;

import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.eactive.eai.agent.command.CommonCommand;
import com.eactive.eai.rms.bat.manage.comm.property.BatPropertyService;
import com.eactive.eai.rms.common.base.BapBaseAnnotationController;
import com.eactive.eai.rms.common.util.CamelCaseUtil;
import com.eactive.eai.rms.common.vo.JsonPageVo;
import com.google.gson.Gson;

@Controller
public class ComPropertyController extends BapBaseAnnotationController  {

	@Autowired
	@Qualifier("bapPropertyService")
	private BapPropertyService bapService;
	
	@Autowired
	@Qualifier("batPropertyService")
	private BatPropertyService batService;
	
	@RequestMapping(value= "/bap/admin/common/comPropertyMan.view")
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
	@RequestMapping(value= "/bap/admin/common/comPropertyMan.json", params = "cmd=LIST")
	public ModelAndView selectList(HttpServletRequest request,
			JsonPageVo pageVo , @RequestParam HashMap<String,Object> paramMap, @RequestParam(name = "searchSvrDstcd", required = false) String searchSvrDstcd) throws Exception {
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		if(null!=searchSvrDstcd && "BAT".equals(searchSvrDstcd)){
			paramMap.put("searchPrptyGroupId", paramMap.get("searchPrptyGroupName"));
			paramMap.put("searchPrptyGroupName", paramMap.get("searchPrptyGroupDesc"));
			map = batService.selectList( pageVo.getStartNum(), pageVo.getEndNum(), paramMap);
		}else{
			map = bapService.selectList( pageVo.getStartNum(), pageVo.getEndNum(), paramMap);
		}
		
		pageVo.setTotalCount((Integer)map.get("totalCount"));
		
		Map<String, Object> resultMap = new HashMap<String, Object>();
		resultMap.put("total"  , pageVo.getTotal());  //전체 페이지수
		resultMap.put("page"   , pageVo.getPage());   //현재 페이지수
		resultMap.put("records", pageVo.getTotalCount());//전체 레코드건수	
		resultMap.put("rows"   , map.get("list"));
		
		ModelAndView modelAndView = new ModelAndView("jsonView",resultMap);		
		return modelAndView;
		
	}

	@RequestMapping(value= "/bap/admin/common/comPropertyMan.json",params = "cmd=DETAIL")
	public ModelAndView selectDetail(HttpServletRequest request,
			HttpServletResponse response,@RequestParam(name = "prptyGroupName", required = false) String prptyGroupName, @RequestParam(name = "searchSvrDstcd", required = false) String searchSvrDstcd) throws Exception {
		HashMap<String, Object> map = new HashMap<String, Object>();
		if(null!=searchSvrDstcd && "BAT".equals(searchSvrDstcd)){
			map = batService.selectDetail(prptyGroupName);
		}else{
			map = bapService.selectDetail(prptyGroupName);
		}

		ModelAndView modelAndView = new ModelAndView("jsonView",map);	
		
		return modelAndView;
	}
	@RequestMapping(value= "/bap/admin/common/comPropertyMan.json",params = "cmd=INSERT")
	public String insert(HttpServletRequest request,
			HttpServletResponse response,@RequestParam HashMap<String,Object> map, @RequestParam(name = "gridData", required = false) String gridData , @RequestParam(name = "searchSvrDstcd", required = false) String searchSvrDstcd) throws Exception {
    	Gson gson = new Gson();
    	@SuppressWarnings("unchecked")
		HashMap<String, Object>[] list = gson.fromJson(gridData, HashMap[].class);
    	if(null!=searchSvrDstcd && "BAT".equals(searchSvrDstcd)){
    		batService.insert(map,list);
    	}else{
    		bapService.insert(map,list);
    	}

    	CommonCommand command = new CommonCommand("com.eactive.eai.agent.property.UpdatePropertyCommand",(String)map.get("prptyGroupName"));
		agentUtilService.broadcast(command);

    	return null;            
		
	}	
	@RequestMapping(value= "/bap/admin/common/comPropertyMan.json",params = "cmd=UPDATE")
	public String update(HttpServletRequest request,
			HttpServletResponse response,@RequestParam HashMap<String,Object> map, @RequestParam(name = "gridData", required = false) String gridData , @RequestParam(name = "searchSvrDstcd", required = false) String searchSvrDstcd) throws Exception {
    	Gson gson = new Gson();
    	@SuppressWarnings("unchecked")
		HashMap<String, Object>[] list = gson.fromJson(gridData, HashMap[].class);
    	if(null!=searchSvrDstcd && "BAT".equals(searchSvrDstcd)){
    		batService.update(map,list);
    	}else{
    		bapService.update(map,list);
    	}

    	CommonCommand command = new CommonCommand("com.eactive.eai.agent.property.UpdatePropertyCommand",(String)map.get("prptyGroupName"));
		agentUtilService.broadcast(command);
		
		return null;
		
	}
	@RequestMapping(value= "/bap/admin/common/comPropertyMan.json",params = "cmd=DELETE")
	public String delete(HttpServletRequest request,
			HttpServletResponse response, @RequestParam(name = "prptyGroupName", required = false) String prptyGroupName , @RequestParam(name = "searchSvrDstcd", required = false) String searchSvrDstcd) throws Exception {
		HashMap<String, Object> paramMap = new HashMap<String, Object>();
		if(null!=searchSvrDstcd && "BAT".equals(searchSvrDstcd)){
			paramMap.put("prptyGroupId", prptyGroupName);					
			batService.delete(paramMap);
		}else{
			paramMap.put("prptyGroupName", prptyGroupName);		
			bapService.delete(paramMap);
		}

		CommonCommand command = new CommonCommand("com.eactive.eai.agent.property.RemovePropertyCommand",prptyGroupName);
		agentUtilService.broadcast(command);

		return null;
	}
	@RequestMapping(value= "/bap/admin/common/comPropertyMan.json",params = "cmd=LIST_DOWNLOAD_SQL")
	public ModelAndView downloadSql(HttpServletRequest request,
			HttpServletResponse response, @RequestParam HashMap<String,Object> map) throws Exception {		
		
		HashMap<String, Object> propDetail = new HashMap<String,Object>();
		String searchSvrDstcd = map.get("searchSvrDstcd").toString();
		ModelAndView modelAndView = null;
		if (null!=searchSvrDstcd && "BAT".equals(searchSvrDstcd)) {
			propDetail = batService.selectDetail(map.get("prptyGroupId").toString());
			propDetail.putAll(map);
			
	    	modelAndView = new ModelAndView("jsonView",batService.mkInsertSqlForProperty(propDetail));			
		} else {
			propDetail = bapService.selectDetail(map.get("prptyGroupName").toString());
			propDetail.putAll(map);
			
			modelAndView = new ModelAndView("jsonView",bapService.mkInsertSqlForProperty(propDetail));
		}
		
		return modelAndView;
	}
	
	@RequestMapping(value= "/bap/admin/common/comPropertyMan.view",params = "cmd=LIST_FILE_DOWNLOAD")
	public String fileDownload(HttpServletRequest request) throws Exception {
		
		return "/bap/admin/common/filedownload";
	}	
}