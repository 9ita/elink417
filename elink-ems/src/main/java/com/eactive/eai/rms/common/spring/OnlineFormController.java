package com.eactive.eai.rms.common.spring;//package com.eactive.eai.rms.common.spring;
//
//import java.util.HashMap;
//import java.util.Iterator;
//import java.util.List;
//import java.util.Map;
//
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import jakarta.servlet.http.HttpSession;
//
//import org.springframework.validation.BindException;
//import org.springframework.web.servlet.ModelAndView;
//import org.springframework.web.servlet.mvc.SimpleFormController;
//
//import com.eactive.eai.rms.onl.common.service.EaiServerInfoService;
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
// * @version : $Revision: 1.8 $
// * @since : rts 1.0
// */
//public abstract class OnlineFormController
//        extends SimpleFormController {
//
//
//    /**
//     *
//     */
//    public OnlineFormController() {
//        super();
//        setValidateOnBinding(false);
//        setUseExpiresHeader(false);
//        setUseCacheControlHeader(false);
//    }
//
//    /**
//     * <pre>
//     * 1. ��� :
//     * 2. ó�� ���� :
//     *     -
//     * 3. ���ǻ��� :
//     * </pre>
//     * @author  : �ڱ⼷
//     * @version : $Revision: 1.8 $
//     * @since : rts 1.0
//     * @return
//     * @throws Exception
//     */
//    protected Map createModel(HttpServletRequest request)
//            throws Exception {
//        Map model = new HashMap();
//        return createModel(request, model);
//    }
//
//    protected Map createModel(HttpServletRequest request, Map model)
//            throws Exception {
//        // selectedInstNm�� Ŭ���̾�Ʈ�� ������ ������ �̸��̴�.
//        String selectedServerIp = request.getParameter("eaiSvrIp");
//
//        EaiServerInfoService service = (EaiServerInfoService) this.getApplicationContext().getBean("eaiServerInfoService");
//        List serverList = service.getEaiServerIpList();
//        List hostList = service.getHostServerIpList();
//        setEaiSvrInstInfo(selectedServerIp, model, serverList);
//
//        setHostInfo(selectedServerIp, model, hostList);
//
//        // XXX : ���Ǵ� ���� ���⿡ �ּ�ó���Ѵ�.
//        //       ���� ��뿡 ������ ���°��� Ȯ�εǸ� �����Ѵ�.
//        // model.put("rtsContext", getBean("monitoringContext"));        
//        
//        HttpSession session = request.getSession();
//        String serviceKey = (String)session.getAttribute("TABLE_OWNER");
//
//        model.put("tableOwner", serviceKey);
//        
//        return model;
//    }
//
//    /**
//     * <pre>
//     * 1. ��� :
//     * 2. ó�� ���� :
//     *     -
//     * 3. ���ǻ��� :
//     * </pre>
//     * @author  : �ڱ⼷
//     * @version : $Revision: 1.8 $
//     * @since : rts 1.0
//     * @param selectedHostIp
//     * @param map
//     * @param hostList
//     */
//    private void setHostInfo(String selectedHostIp, Map map, List hostList)
//            throws Exception {
//        if (null != selectedHostIp) {
//
//            // null�� �ƴ� ��� Ŭ���̾�Ʈ�� �������� ���� �����Ƿ� �ش� ��������
//            // Host������ selectedHost or host1�� �ִ´�
//            // ���� �ҽ����� ȣȯ���� ���� host1�� ���� ���� ���� ������
//            // �����δ� selectedHost���� ���� �Ѵ�.
//            for (Iterator it = hostList.iterator(); it.hasNext();) {
//                Map server = (Map) it.next();
//                String eaiSevrIp = (String) server.get("EAISVRIP");
//                if (eaiSevrIp != null && eaiSevrIp.equals(selectedHostIp)) {
//                    // ���� ���� �Ѵ�.
//                    map.put("host1", server);
//                    map.put("selectedHost", server);
//                    break;
//                }
//            }
//        } else {
//            map.put("host1", hostList.get(0));
//            map.put("selectedHost", hostList.get(0));
//        }
//        map.put("hostList", hostList);
//        map.put("hostSize", new Integer(hostList.size()));
//    }
//
//    /**
//     * <pre>
//     * 1. ��� :
//     * 2. ó�� ���� :
//     *     -
//     * 3. ���ǻ��� :
//     * </pre>
//     * @author  : �ڱ⼷
//     * @version : $Revision: 1.8 $
//     * @since : rts 1.0
//     * @param selectedServerIp
//     * @param map
//     * @param serverList
//     */
//    private void setEaiSvrInstInfo(String selectedServerIp, Map map,
//            List serverList)
//            throws Exception {
//        if (null != selectedServerIp) {
//            // null�� �ƴ� ��� Ŭ���̾�Ʈ�� �������� ���� �����Ƿ� �ش� ��������
//            // ������ eaiSvrInst or server1�� �ִ´�
//            // ���� �ҽ����� ȣȯ���� ���� server1�� ���� ���� ���� ������
//            // �����δ� eaiSvrInst���� ���� �Ѵ�.
//
//            for (Iterator it = serverList.iterator(); it.hasNext();) {
//                Map server = (Map) it.next();
//                String eaiSevrIp = (String) server.get("EAISVRIP");
//                if (eaiSevrIp != null && eaiSevrIp.equals(selectedServerIp)) {
//                    // ���� ���� �Ѵ�.
//                    map.put("server1", server);
//                    map.put("selectedInst", server);
//                    break;
//                }
//            }
//        } else {
//            map.put("server1", serverList.get(0));
//            map.put("selectedInst", serverList.get(0));
//        }
//        map.put("serverList", serverList);
//        map.put("serverSize", new Integer(serverList.size()));
//    }
//
//    protected Object getBean(String name) {
//        return getWebApplicationContext().getBean(name);
//    }
//
//    /**
//     * <pre>
//     * 1. ��� :
//     * 2. ó�� ���� :
//     *     -
//     * 3. ���ǻ��� :
//     * </pre>
//     * @author  : �ڱ⼷
//     * @version : $Revision: 1.8 $
//     * @since : rts 1.0
//     * @param form
//     * @param model
//     * @return
//     * @deprecated ������� ����.. -0-
//     */
//    protected ModelAndView findDefaultModelAndView(BaseForm form, Map model) {
//        if (form.hasTransaction()) {
//            return new ModelAndView(form.getTransaction(), "model", model);
//        } else {
//            return new ModelAndView(this.getFormView(), "model", model);
//        }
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
//     * @version : $Revision: 1.8 $
//     * @since : rts 1.0
//     * @see org.springframework.web.servlet.mvc.SimpleFormController#(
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
//    protected abstract ModelAndView onSubmit(HttpServletRequest request,
//            HttpServletResponse response, Object form,
//            BindException bindException)
//            throws Exception;
//
//    protected ModelAndView showForm(HttpServletRequest request,
//            HttpServletResponse response, BindException errors, Map controlModel)
//            throws Exception {
//        return super.showForm(request, response, errors, controlModel);
//    }
//
//    protected ModelAndView showForm(HttpServletRequest request,
//            HttpServletResponse response, BindException errors)
//            throws Exception {
//        return super.showForm(request, response, errors);
//    }
//
//    /**
//     * This implementation calls <code>showForm</code> in case of errors,
//     * and delegates to <code>onSubmit</code>'s full version else.
//     * <p>This can only be overridden to check for an action that should be executed
//     * without respect to binding errors, like a cancel action. To just handle successful
//     * submissions without binding errors, override one of the <code>onSubmit</code>
//     * methods or <code>doSubmitAction</code>.
//     * @see #showForm(HttpServletRequest, HttpServletResponse, BindException)
//     * @see #onSubmit(HttpServletRequest, HttpServletResponse, Object, BindException)
//     * @see #onSubmit(Object, BindException)
//     * @see #onSubmit(Object)
//     * @see #doSubmitAction(Object)
//     */
//    protected ModelAndView processFormSubmission(HttpServletRequest request,
//            HttpServletResponse response, Object command, BindException errors)
//            throws Exception {
//
//        if (errors.hasErrors() || isFormChangeRequest(request)) {
//            if (logger.isDebugEnabled()) {
//                logger.debug("Data binding errors: " + errors.getErrorCount());
//            }
//            return onSubmit(request, response, command, errors);
//        } else {
//            logger.debug("No errors -> processing submit");
//            return onSubmit(request, response, command, errors);
//        }
//    }
//
//    protected boolean isFormSubmission(HttpServletRequest request) {
//        return true;
//    }
//
//}
