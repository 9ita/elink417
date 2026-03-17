package com.eactive.eai.rms.onl.adapter.http.controller;//package com.eactive.eai.rms.onl.adapter.http.controller;
//
//import java.util.Map;
//
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//
//import org.springframework.stereotype.Controller;
//import org.springframework.validation.BindException;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.servlet.ModelAndView;
//
//import com.eactive.eai.rms.common.spring.OnlineFormController;
//import com.eactive.eai.rms.onl.common.vo.BaseForm;
//
///**
// * <pre>
// * 1. ��� : 
// * 2. ó�� ���� : 
// *     - 
// * 3. ���ǻ��� : 
// * </pre>
// * @author  : �ڱ⼷
// * @version : $Revision: 1.2 $
// * @since : rts 1.0
// */
//@Controller
//public class HttpLogInfomationController
//        extends OnlineFormController {
//
//    /**
//     * 
//     */
//    public HttpLogInfomationController() {
//        super();
//        setValidateOnBinding(false);
//        setFormView("adapter.http.logInfomation");
//        setCommandName("baseForm");
//        setCommandClass(BaseForm.class);        
//    }
//
//    /**
//     * <pre>
//     * 1. ��� : 
//     * 2. ó�� ���� : 
//     *     - 
//     * 3. ���ǻ��� : Overriden 
//     * </pre>
//     * @author  : �ڱ⼷
//     * @version : $Revision: 1.2 $
//     * @since : rts 1.0
//     * @see org.springframework.web.servlet.mvc.SimpleFormController#onSubmit(
//     *      jakarta.servlet.http.HttpServletRequest, 
//     *      jakarta.servlet.http.HttpServletResponse, 
//     *      java.lang.Object, org.springframework.validation.BindException)
//     * @param request
//     * @param response
//     * @param form
//     * @param bindException
//     * @return
//     * @throws Exception
//     */
//    
//    @RequestMapping("/adapter/http/logInfomation.do")	
//    protected ModelAndView onSubmit(HttpServletRequest request,
//            HttpServletResponse response, Object form,
//            BindException bindException)
//            throws Exception {
//
//        //BaseForm baseForm = (BaseForm) form;
//        Map model = createModel(request);
//
//        return new ModelAndView("adapter.http.logInfomation", "model", model);
//    }
//
//}
