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
import com.eactive.eai.rms.onl.statistics.chnlmdiadstcd.service.ChnlMdiaDstcdMonthlyService;
import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;


/**
 * <pre>
 *     1. 기능 : 매체별 월별 통계 화면의 컨트롤러
 * </pre>
 *
 * @author : music75
 * @version : $Revision: 1.4 $
 * @since : rts 1.0
 */
@Controller
public class ChnlMdiaDstcdMonthlyController extends BaseController  {

	@Autowired
	@Qualifier("chnlMdiaDstcdMonthlyService")
	private ChnlMdiaDstcdMonthlyService chnlMdiaDstcdMonthlyService ;
	
	
	@RequestMapping("/statistics/chnlmdiadstcd/chnlMdiaDstcdMonthly.do")
	public ModelAndView handleRequest(HttpServletRequest request,
			HttpServletResponse response) throws Exception {
		//
		StatisticsForm statisticsForm = new StatisticsForm();

		statisticsForm.setStartDate(request.getParameter("startDate"));
		statisticsForm.setEndDate(request.getParameter("endDate"));
		statisticsForm.setChnlMdiaDstcd(request.getParameter("chnlMdiaDstcd"));

//		try {
//			findMonthlyData(statisticsForm, request, response);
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

	private void findMonthlyData(StatisticsForm statisticsForm, HttpServletRequest request,
			HttpServletResponse response) throws Exception {


        List monthlyData = chnlMdiaDstcdMonthlyService.getFindMonthlyData(statisticsForm);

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
//			ChnlMdiaDstcdMonthlyVO vo = new ChnlMdiaDstcdMonthlyVO();
//
//			for (int i = 0; i < monthlyData.size(); i++) {
//				vo = (ChnlMdiaDstcdMonthlyVO) monthlyData.get(i);
//
//				dataSet.put("ChnlMdiaDstcd", vo.getChnlMdiaDstcd(), 4,
//						GauceDataColumn.TB_STRING);
//				dataSet.put("MnTrsmtNoitm1", vo.getMnTrsmtNoitm1(), 15,
//						GauceDataColumn.TB_INT);
//				dataSet.put("MnTrsmtNoitm2", vo.getMnTrsmtNoitm2(), 15,
//						GauceDataColumn.TB_INT);
//				dataSet.put("MnTrsmtNoitm3", vo.getMnTrsmtNoitm3(), 15,
//						GauceDataColumn.TB_INT);
//				dataSet.put("MnTrsmtNoitm4", vo.getMnTrsmtNoitm4(), 15,
//						GauceDataColumn.TB_INT);
//				dataSet.put("MnTrsmtNoitm5", vo.getMnTrsmtNoitm5(), 15,
//						GauceDataColumn.TB_INT);
//				dataSet.put("MnTrsmtNoitm6", vo.getMnTrsmtNoitm6(), 15,
//						GauceDataColumn.TB_INT);
//				dataSet.put("MnTrsmtNoitm7", vo.getMnTrsmtNoitm7(), 15,
//						GauceDataColumn.TB_INT);
//				dataSet.put("MnTrsmtNoitm8", vo.getMnTrsmtNoitm8(), 15,
//						GauceDataColumn.TB_INT);
//				dataSet.put("MnTrsmtNoitm9", vo.getMnTrsmtNoitm9(), 15,
//						GauceDataColumn.TB_INT);
//				dataSet.put("MnTrsmtNoitm10", vo.getMnTrsmtNoitm10(), 15,
//						GauceDataColumn.TB_INT);
//				dataSet.put("MnTrsmtNoitm11", vo.getMnTrsmtNoitm11(), 15,
//						GauceDataColumn.TB_INT);
//				dataSet.put("MnTrsmtNoitm12", vo.getMnTrsmtNoitm12(), 15,
//						GauceDataColumn.TB_INT);
//				dataSet.put("MnErrNoitm1", vo.getMnErrNoitm1(), 15,
//						GauceDataColumn.TB_INT);
//				dataSet.put("MnErrNoitm2", vo.getMnErrNoitm2(), 15,
//						GauceDataColumn.TB_INT);
//				dataSet.put("MnErrNoitm3", vo.getMnErrNoitm3(), 15,
//						GauceDataColumn.TB_INT);
//				dataSet.put("MnErrNoitm4", vo.getMnErrNoitm4(), 15,
//						GauceDataColumn.TB_INT);
//				dataSet.put("MnErrNoitm5", vo.getMnErrNoitm5(), 15,
//						GauceDataColumn.TB_INT);
//				dataSet.put("MnErrNoitm6", vo.getMnErrNoitm6(), 15,
//						GauceDataColumn.TB_INT);
//				dataSet.put("MnErrNoitm7", vo.getMnErrNoitm7(), 15,
//						GauceDataColumn.TB_INT);
//				dataSet.put("MnErrNoitm8", vo.getMnErrNoitm8(), 15,
//						GauceDataColumn.TB_INT);
//				dataSet.put("MnErrNoitm9", vo.getMnErrNoitm9(), 15,
//						GauceDataColumn.TB_INT);
//				dataSet.put("MnErrNoitm10", vo.getMnErrNoitm10(), 15,
//						GauceDataColumn.TB_INT);
//				dataSet.put("MnErrNoitm11", vo.getMnErrNoitm11(), 15,
//						GauceDataColumn.TB_INT);
//				dataSet.put("MnErrNoitm12", vo.getMnErrNoitm12(), 15,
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
