package com.eactive.eai.rms.onl.statistics.eaibzwkdstcd.controller;

import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import com.eactive.eai.rms.common.spring.BaseController;
import com.eactive.eai.rms.onl.statistics.eaibzwkdstcd.service.EaiBzwkDstcdTransitionService;
import com.eactive.eai.rms.onl.statistics.eaisvcname.vo.StatisticsForm;
import com.eactive.eai.rms.onl.statistics.trand.service.TransitionService;


/**
 * <pre>
 *     1. 기능 : 업무별 추이 분석 화면의 컨트롤러
 * </pre>
 *
 * @author : music75
 * @version : $Revision: 1.4 $
 * @since : rts 1.0
 */
@Controller
public class EaiBzwkDstcdTransitionController extends BaseController  {

    @Autowired
    @Qualifier("eaiBzwkDstcdTransitionService")
	private EaiBzwkDstcdTransitionService eaiBzwkDstcdTransitionService ;
	
    @Autowired
    @Qualifier("transitionService")
    private TransitionService transitionService;
    
	
	@RequestMapping("/statistics/eaibzwkdstcd/eaiBzwkDstcdTransition.do")	
	public ModelAndView handleRequest(HttpServletRequest request,
			HttpServletResponse response) throws Exception {
		//
		StatisticsForm statisticsForm = new StatisticsForm();

		statisticsForm.setEaiBzwkDstcd(request.getParameter("eaiBzwkDstcd"));

		String cmd = "";

		if(request.getParameter("cmd") != null){
			cmd = request.getParameter("cmd");
		}

//		try {
//			if("findData".equals(cmd)){
//				findTransitionEaiBzwkDstcdData(statisticsForm, request, response);
//			}else if("trandList".equals(cmd)){
//				findTrandList(statisticsForm, request, response);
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

	private void findTransitionEaiBzwkDstcdData(StatisticsForm statisticsForm, HttpServletRequest request,
			HttpServletResponse response) throws Exception {


		List listData = eaiBzwkDstcdTransitionService
				.getFindTransitionEaiBzwkDstcdData(statisticsForm);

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
//			TransitionVO vo = new TransitionVO();
//
//			for (int i = 0; i < listData.size(); i++) {
//				vo = (TransitionVO) listData.get(i);
//
//				dataSet.put("StatcYm", vo.getStatcYm(), 6,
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

	private void findTrandList(StatisticsForm statisticsForm, HttpServletRequest request,
			HttpServletResponse response) throws Exception {

        List listData = null;
        if (null == statisticsForm.getEaiBzwkDstcd()
                || "".equals(statisticsForm.getEaiBzwkDstcd())) {
        	listData = new ArrayList();
        } else {
            statisticsForm.setSearchField("B");
            statisticsForm.setSearchText(statisticsForm.getEaiBzwkDstcd());
            listData = transitionService.findTrandArray(statisticsForm);
        }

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
//			GauceDataSet dataSet = gis.read("ds_02");
//
//			// 그리드 데이터셋 메핑
//	        TrandBean vo = new TrandBean();
//
//			for (int i = 0; i < listData.size(); i++) {
//				vo = (TrandBean) listData.get(i);
//
//				dataSet.put("TrandBean", vo.getStatcYm(), 6,
//						GauceDataColumn.TB_STRING);
//				dataSet.put("DdTrsmtNoitm", vo.getTrsmtNoitm(), 15,
//						GauceDataColumn.TB_INT);
//				dataSet.put("MM", vo.getMonth(), 2,
//						GauceDataColumn.TB_STRING);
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
