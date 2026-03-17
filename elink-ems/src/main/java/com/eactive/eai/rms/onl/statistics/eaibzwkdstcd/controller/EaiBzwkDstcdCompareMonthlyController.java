package com.eactive.eai.rms.onl.statistics.eaibzwkdstcd.controller;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import com.eactive.eai.rms.common.spring.BaseController;
import com.eactive.eai.rms.onl.statistics.eaibzwkdstcd.service.EaiBzwkDstcdCompareMonthlyService;
import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;


/**
 * <pre>
 *     1. 기능 : 업무별 전월대비 증감현황 통계 화면의 컨트롤러
 * </pre>
 *
 * @author : music75
 * @version : $Revision: 1.4 $
 * @since : rts 1.0
 */
@Controller
public class EaiBzwkDstcdCompareMonthlyController extends BaseController  {

    @Autowired
    @Qualifier("eaiBzwkDstcdCompareMonthlyService")
	private EaiBzwkDstcdCompareMonthlyService eaiBzwkDstcdCompareMonthlyService;
	
	
	@RequestMapping("/statistics/eaibzwkdstcd/eaiBzwkDstcdCompareMonthly.do")	
	public ModelAndView handleRequest(HttpServletRequest request,
			HttpServletResponse response) throws Exception {
		//
		StatisticsForm statisticsForm = new StatisticsForm();

		statisticsForm.setStartDate(request.getParameter("startDate"));

//		try {
//			findEaiBzwkDstcdMonthlyData(statisticsForm, request, response);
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

	private void findEaiBzwkDstcdMonthlyData(StatisticsForm statisticsForm, HttpServletRequest request,
			HttpServletResponse response) throws Exception {


		List listData = eaiBzwkDstcdCompareMonthlyService.getFindEaiBzwkDstcdMonthlyData(statisticsForm);

//		GauceInputStream gis = null;
//		GauceOutputStream gos = null;
//
//		//
//		try {
//			gis = ((HttpGauceRequest) request)
//					.getGauceInputStream();
//			gos = ((HttpGauceResponse) response)
//					.getGauceOutputStream();
//
//			GauceDataSet dataSet = gis.read("ds_01");
//
//			// 그리드 데이터셋 메핑
//			EaiBzwkDstcdCompareMonthlyVO vo = new EaiBzwkDstcdCompareMonthlyVO();
//
//			double sumLastProcAmount = 0;
//			double sumProcAmount = 0;
//			for (int i = 0; i < listData.size(); i++) {
//				vo = (EaiBzwkDstcdCompareMonthlyVO) listData.get(i);
//				sumLastProcAmount += vo.getLastMonthProcColumnName();
//				sumProcAmount += vo.getThisMonthProcColumnName();
//			}
//
//			double lastOccupyRate = 0;
//			double occupyRate = 0;
//			double procRate = 0;
//
//			for (int i = 0; i < listData.size(); i++) {
//				vo = (EaiBzwkDstcdCompareMonthlyVO) listData.get(i);
//				lastOccupyRate = 0;
//				occupyRate = 0;
//				procRate = 0;
//				if (vo.getLastMonthProcColumnName() != 0) {
//					lastOccupyRate = Math.round(vo.getLastMonthProcColumnName()
//							/ sumLastProcAmount * 100 * 100) / 100.;
//				}
//				if (vo.getThisMonthProcColumnName() != 0) {
//					occupyRate = Math.round(vo.getThisMonthProcColumnName()
//							/ sumProcAmount * 100 * 100) / 100.;
//				}
//				if (vo.getLastMonthProcColumnName() != 0) {
//					procRate = Math.round((vo.getThisMonthProcColumnName() - vo
//							.getLastMonthProcColumnName())
//							/ (vo.getLastMonthProcColumnName() * 1.)
//							* 100.
//							* 100.) / 100.;
//				}
//
//				vo = (EaiBzwkDstcdCompareMonthlyVO) listData.get(i);
//
//				dataSet.put("EaiBzwkDstcd", vo.getEaiBzwkDstcd(), 4,
//						GauceDataColumn.TB_STRING);
//				dataSet.put("LastMonthProcColumnName", vo
//						.getLastMonthProcColumnName(), 15,
//						GauceDataColumn.TB_INT);
//				dataSet.put("LastOccupyRate", lastOccupyRate, 15.2,
//						GauceDataColumn.TB_DECIMAL);
//				dataSet.put("ThisMonthProcColumnName", vo
//						.getThisMonthProcColumnName(), 15,
//						GauceDataColumn.TB_INT);
//				dataSet.put("OccupyRate", occupyRate, 15.2,
//						GauceDataColumn.TB_DECIMAL);
//				dataSet.put("ProcRate", procRate, 15.2,
//						GauceDataColumn.TB_DECIMAL);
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
