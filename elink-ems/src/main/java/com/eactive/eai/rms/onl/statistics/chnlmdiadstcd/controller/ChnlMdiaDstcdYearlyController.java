package com.eactive.eai.rms.onl.statistics.chnlmdiadstcd.controller;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import com.eactive.eai.rms.common.spring.BaseController;
import com.eactive.eai.rms.onl.statistics.chnlmdiadstcd.service.ChnlMdiaDstcdYearlyService;
import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;


/**
 * <pre>
 *     1. 기능 : 매체별 년간 통계 화면의 컨트롤러
 * </pre>
 *
 * @author : music75
 * @version : $Revision: 1.4 $
 * @since : rts 1.0
 */
@Controller
public class ChnlMdiaDstcdYearlyController extends BaseController  {

	@Autowired
	@Qualifier("chnlMdiaDstcdYearlyService")
	private ChnlMdiaDstcdYearlyService chnlMdiaDstcdYearlyService ;
	
	@RequestMapping("/statistics/chnlmdiadstcd/chnlMdiaDstcdYearly.do")
	public ModelAndView handleRequest(HttpServletRequest request,
			HttpServletResponse response) throws Exception {
		//
		StatisticsForm statisticsForm = new StatisticsForm();

		statisticsForm.setChnlMdiaDstcd(request.getParameter("chnlMdiaDstcd"));

		String cmd = "";

		if(request.getParameter("cmd") != null){
			cmd = request.getParameter("cmd");
		}

//		try {
//			if("findData".equals(cmd)){
//				findYearlyData(statisticsForm, request, response);
//			}else if("chat1".equals(cmd)){
//				findYearlyDataObject2_1(statisticsForm, request, response);
//			}else if("chat2".equals(cmd)){
//				findYearlyDataObject2_2(statisticsForm, request, response);
//			}
//		} catch (BizException be) {
//			//be.printStackTrace();
//			logger.error("[BIZ ERROR]");
//			((HttpGauceResponse) response).addException(be);
//		} catch (SysException se) {
//			//se.printStackTrace();
//			logger.error("[SYS ERROR]");
//			((HttpGauceResponse) response).addException(se);
//		} catch (Exception e) {
//			//e.printStackTrace();
//			logger.error("[SYS ERROR]");
//			((HttpGauceResponse) response).addException(e);
//		}
		return null;
	}

	private void findYearlyData(StatisticsForm statisticsForm, HttpServletRequest request,
			HttpServletResponse response) throws Exception {



		List listData = chnlMdiaDstcdYearlyService
				.getFindYearlyData(statisticsForm);

//		GauceInputStream gis = null;
//		GauceOutputStream gos = null;
//
//		//
//		try {
//			gis = ((HttpGauceRequest) request).getGauceInputStream();
//			gos = ((HttpGauceResponse) response).getGauceOutputStream();
//
//			GauceDataSet dataSet = gis.read("ds_01");
//
//			// 그리드 데이터셋 메핑
//			ChnlMdiaDstcdYearlyVO vo = new ChnlMdiaDstcdYearlyVO();
//
//			for (int i = 0; i < listData.size(); i++) {
//				vo = (ChnlMdiaDstcdYearlyVO) listData.get(i);
//
//				dataSet.put("StatcY", vo.getStatcY(), 4,
//						GauceDataColumn.TB_STRING);
//				dataSet.put("ChnlMdiaDstcd", vo.getChnlMdiaDstcd(), 4,
//						GauceDataColumn.TB_STRING);
//				dataSet.put("YnTrsmtNoitm", vo.getYnTrsmtNoitm(), 15,
//						GauceDataColumn.TB_INT);
//				dataSet.put("YnErrNoitm", vo.getYnErrNoitm(), 15,
//						GauceDataColumn.TB_INT);
//
//				dataSet.heap();
//			}
//
//			gos.write(dataSet);
//		} catch (IOException e) {
//			//
//			logger.error("[GAUCE SEND ERROR]");
//			//e.printStackTrace();
//			throw new SysException("[GAUCE SEND ERROR]", e); // 에러발생
//		}finally{
//			if (gos != null)
//			{
//				try
//				{
//					gos.close();
//				}
//				catch (Exception e)
//				{
//					gos = null;
//				}
//			}
//		}
//	}
//
//	private void findYearlyDataObject2_1(StatisticsForm statisticsForm, HttpServletRequest request,
//			HttpServletResponse response) throws Exception {
//
//		List listData = chnlMdiaDstcdYearlyService
//				.getFindYearlyDataObject2_1(statisticsForm);
//
//		GauceInputStream gis = null;
//		GauceOutputStream gos = null;
//
//		//
//		try {
//			gis = ((HttpGauceRequest) request).getGauceInputStream();
//			gos = ((HttpGauceResponse) response).getGauceOutputStream();
//
//			GauceDataSet dataSet = gis.read("ds_chat1");
//
//			// 그리드 데이터셋 메핑
//			ChnlMdiaDstcdYearlyVO vo = new ChnlMdiaDstcdYearlyVO();
//
//			for (int i = 0; i < listData.size(); i++) {
//				vo = (ChnlMdiaDstcdYearlyVO) listData.get(i);
//
//				dataSet.put("StatcY", vo.getStatcY(), 4,
//						GauceDataColumn.TB_STRING);
//				dataSet.put("ChnlMdiaDstcd", vo.getChnlMdiaDstcd(), 4,
//						GauceDataColumn.TB_STRING);
//				dataSet.put("YnTrsmtNoitm", vo.getYnTrsmtNoitm(), 15,
//						GauceDataColumn.TB_INT);
//
//				dataSet.heap();
//			}
//
//			gos.write(dataSet);
//		} catch (IOException e) {
//			//
//			logger.error("[GAUCE SEND ERROR]");
//			//e.printStackTrace();
//			throw new SysException("[GAUCE SEND ERROR]", e); // 에러발생
//		}finally{
//			if (gos != null)
//			{
//				try
//				{
//					gos.close();
//				}
//				catch (Exception e)
//				{
//					gos = null;
//				}
//			}
//		}

	}

	private void findYearlyDataObject2_2(StatisticsForm statisticsForm, HttpServletRequest request,
			HttpServletResponse response) throws Exception {

		List listData = chnlMdiaDstcdYearlyService
				.getFindYearlyDataObject2_2(statisticsForm);

//		GauceInputStream gis = null;
//		GauceOutputStream gos = null;
//
//		//
//		try {
//			gis = ((HttpGauceRequest) request).getGauceInputStream();
//			gos = ((HttpGauceResponse) response).getGauceOutputStream();
//
//			GauceDataSet dataSet = gis.read("ds_chat2");
//
//			// 그리드 데이터셋 메핑
//			ChnlMdiaDstcdYearlyVO vo = new ChnlMdiaDstcdYearlyVO();
//
//			for (int i = 0; i < listData.size(); i++) {
//				vo = (ChnlMdiaDstcdYearlyVO) listData.get(i);
//
//				dataSet.put("StatcY", vo.getStatcY(), 4,
//						GauceDataColumn.TB_STRING);
//				dataSet.put("ChnlMdiaDstcd", vo.getChnlMdiaDstcd(), 4,
//						GauceDataColumn.TB_STRING);
//				dataSet.put("YnErrNoitm", vo.getYnErrNoitm(), 15,
//						GauceDataColumn.TB_INT);
//
//				dataSet.heap();
//			}
//
//			gos.write(dataSet);
//		} catch (IOException e) {
//			//
//			logger.error("[GAUCE SEND ERROR]");
//			//e.printStackTrace();
//			throw new SysException("[GAUCE SEND ERROR]", e); // 에러발생
//		}finally{
//			if (gos != null)
//			{
//				try
//				{
//					gos.close();
//				}
//				catch (Exception e)
//				{
//					gos = null;
//				}
//			}
//		}

	}

}
