package com.eactive.eai.rms.common.login;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.View;

import com.eactive.eai.data.converter.LocalDateTimeFormatters;
import com.eactive.eai.rms.common.context.MonitoringContext;
import com.eactive.eai.rms.common.datasource.DataSourceType;
import com.eactive.eai.rms.common.datasource.DataSourceTypeManager;
import com.eactive.eai.rms.common.interceptor.InterceptorSkipController;
import com.eactive.eai.rms.common.logging.UserAccessLogger;
import com.eactive.eai.rms.common.spring.LocaleMessage;
import com.eactive.eai.rms.common.util.CommonConstants;
import com.eactive.eai.rms.data.entity.man.role.RoleMenuAuthService;
import com.eactive.eai.rms.data.entity.man.user.UserInfo;
import com.eactive.eai.rms.data.entity.man.user.UserInfoService;
import com.eactive.eai.rms.data.entity.man.user.UserRole;
import com.eactive.eai.rms.data.entity.man.user.UserRoleService;
import com.eactive.eai.rms.data.entity.man.user.UserServiceTypeService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class MainController implements InterceptorSkipController {

	private static final Logger logger = Logger.getLogger(MainController.class);
	private static final String LOG_CATEGORY_LOGIN = "Login";
	private static final String RESULT_MSG = "resultMsg";
	private static final String USER_NOT_FOUND_KEY_1 = "login.useridnotfound1";
	private static final String USER_NOT_FOUND_KEY_2 = "login.useridnotfound2";

	private static final String REDIRECT_LOGIN_URL = "redirect:/emergency.jsp";
	private static final String REDIRECT_CHANGE_PASSWORD_URL = "redirect:/emergency.jsp";

	private final LocaleMessage localeMessage;
	private final MonitoringContext monitoringContext;

	private final UserInfoService userInfoService;
	private final UserRoleService userRoleService;
	private final UserServiceTypeService userServiceTypeService;
	private final LoginService loginService;
	private final RoleMenuAuthService roleMenuAuthService;
	private final PasswordEncoder passwordEncoder;

	@RequestMapping(value = "/loginForm.do")
	public String loginForm() {
		return "/common/screen/emergency";
	}

	@RequestMapping("/login.do")
	public String preMain(HttpServletRequest request, LoginVo dto) {

		if (dto == null) {
			dto = new LoginVo();
		}

		HttpSession session = request.getSession();

		try {
			initializeLoginAndSetDashboardImage(session);

			UserInfo userInfo = authenticateAndVerifyUser(request, session, dto);

			if (userInfo == null) {
				return REDIRECT_LOGIN_URL;
			}

			return loadUserInfoAndSetupSession(request, session, dto, userInfo);
		} catch (Exception e) {
			return handleExceptionsAndRedirect(request, session, e);
		}

	}

	// 초기 설정 및 대시보드 이미지 설정
	private void initializeLoginAndSetDashboardImage(HttpSession session) {

		String newTitle = monitoringContext.getStringProperty(MonitoringContext.NEW_DASHBOARD_TITLE, "topLogo.gif");
		session.setAttribute(MonitoringContext.NEW_DASHBOARD_TITLE, newTitle);
	}

	// 사용자 인증 및 검증
	private UserInfo authenticateAndVerifyUser(HttpServletRequest request, HttpSession session, LoginVo dto)
			throws Exception {

		if (dto.getUserId() == null || dto.getPassword() == null) {
			return null;
		}

		// UserInfo 체크.
		Optional<UserInfo> userInfoOptional = userInfoService.findById(dto.getUserId());

		if (!userInfoOptional.isPresent()) {
			setLoginFailure(request, session, USER_NOT_FOUND_KEY_1, USER_NOT_FOUND_KEY_2);
			return null;
		}

		UserInfo userInfo = userInfoOptional.get();

		if (!passwordEncoder.matches(dto.getPassword(), userInfo.getPassword())) {
			// password 다름.
			setLoginFailure(request, session, "login.loginfail1", "login.loginfail2");
			return null;
		}

		return userInfo;
	}

	// 사용자 정보 로드 및 세션 설정
	private String loadUserInfoAndSetupSession(HttpServletRequest request, HttpSession session, LoginVo dto,
			UserInfo userInfo) throws Exception {

		if (loginService.needChangePassword(userInfo)) {
			setLoginFailure(request, session, "login.pwdnotchanged1", "login.pwdnotchanged2");
			return REDIRECT_CHANGE_PASSWORD_URL;
		}

		// 사용자 정보 업데이트
		updateUserInfo(request, userInfo);

		// 사용자 마지막 로그인 정보 로깅 및 세션 설정
		logger.debug("사용자 아이디 : " + userInfo.getUserid());
		logger.info("LastLoginYms : " + userInfo.getLastloginyms() + ", LastLoginIp : " + userInfo.getLastloginip());
		session.setAttribute("LastLoginYms",
				userInfo.getLastloginyms().format(LocalDateTimeFormatters.FORMATTER_YYYYMMDDHHMMSS_14));
		session.setAttribute("LastLoginIp", userInfo.getLastloginip());

		// 사용자 역할 설정
		setUserRolesInSession(dto, userInfo);

		if (!processServiceType(request, dto)) {
			return REDIRECT_LOGIN_URL;
		}

		session.setAttribute(CommonConstants.LOGIN, dto);
		logger.debug(dto.getUseServiceTypes());
		List<String> serviceTypeAuths = roleMenuAuthService
				.findAllServiceTypeByRoleIds(SessionManager.getRoleId(request));
		String serviceType = request.getParameter("serviceType");

		if (serviceTypeAuths.isEmpty() || !serviceTypeAuths.contains(serviceType)) {
			UserAccessLogger.log(request, LOG_CATEGORY_LOGIN, "F",
					localeMessage.getString("login.checkServiceType") + serviceType);
			session.setAttribute(RESULT_MSG, localeMessage.getString("login.checkServiceType") + serviceType);
			session.removeAttribute(CommonConstants.LOGIN);
			return REDIRECT_LOGIN_URL;
		}
		return "redirect:/main.do";
	}

	// 사용자 최신 로그인 정보 업데이트
	private void updateUserInfo(HttpServletRequest request, UserInfo userInfo) {
		String lastLoginIp = request.getRemoteAddr();
		userInfo.setLastloginyms(LocalDateTime.now());
		userInfo.setLastloginip(lastLoginIp);
		userInfoService.save(userInfo);
	}

	// 사용자 역할 정보 세션 설정
	private void setUserRolesInSession(LoginVo dto, UserInfo userInfo) {
		List<UserRole> userRoles = userRoleService.findByUserId(userInfo.getUserid());
		List<String> roles = new ArrayList<>();

		for (UserRole userRole : userRoles) {
			roles.add(userRole.getId().getRoleId());
		}

		dto.setDepartment(userInfo.getDvsnname());
		dto.setUserName(userInfo.getUsername());
		dto.setRoleList(roles);
	}

	// 사용자 서비스타입 검증, 확인
	private boolean processServiceType(HttpServletRequest request, LoginVo dto) {
		String serviceTypeValidationYn = monitoringContext
				.getStringProperty(MonitoringContext.USER_SERVICETYPE_VALIDATION, "N");

		if (serviceTypeValidationYn.equals("Y")) {
			String useServiceTypes = userServiceTypeService.selectLoginUseServiceTypes(dto.getUserId());

			if (serviceTypeValidation(useServiceTypes, request)) {
				dto.setUseServiceTypes(useServiceTypes);
				return true;
			} else {
				return false;
			}

		} else {
			dto.setUseServiceTypes(CommonConstants.USER_SERVICETYPE_NO_CHECK);
			return true;
		}

	}

	// 예외 처리 및 리다이렉션 결정
	private String handleExceptionsAndRedirect(HttpServletRequest request, HttpSession session, Exception e) {
		logger.error(localeMessage.getString("login.grantfail1") + " User=" + SessionManager.getUserId(request), e);
		session.setAttribute(MonitoringContext.RMS_LOGON_ERR_TITLE,
				monitoringContext.getStringProperty(MonitoringContext.RMS_LOGON_ERR_TITLE, "EAI Monitoring System"));
		session.setAttribute(MonitoringContext.RMS_LOGON_ERR_BODY,
				localeMessage.getString("login.grantfail2") + "<BR><BR>" + e.getMessage());
		return "redirect:/common/errors/errorLogon.jsp";
	}

	// 로그인 실패 시 로그 기록, 세션에 실패 메시지 설정
	private void setLoginFailure(HttpServletRequest request, HttpSession session, String logKey, String msgKey) {
		UserAccessLogger.log(request, LOG_CATEGORY_LOGIN, "F", localeMessage.getString(logKey));
		session.setAttribute(RESULT_MSG, localeMessage.getString(msgKey));
	}

	// 서비스 타입 검증
	private boolean serviceTypeValidation(String useServiceTypes, HttpServletRequest request) {
		HttpSession session = request.getSession();

		if (useServiceTypes == null || useServiceTypes.isEmpty()) {
			setLoginFailure(request, session, "login.checkUseYnLog", "login.checkUseYn");
			return false;
		}

		String loginPageServiceType = request.getParameter("serviceType");

		if (loginPageServiceType != null && !loginPageServiceType.isEmpty()
				&& !useServiceTypes.contains(loginPageServiceType)) {
			setLoginFailure(request, session, "login.checkGrantLog", "login.checkGrant");
			return false;
		}

		String[] serviceTypes = useServiceTypes.split(",");

		for (String serviceType : serviceTypes) {
			DataSourceType dataSourceType = DataSourceTypeManager.getDataSourceType(serviceType);

			if (dataSourceType == null) {
				setLoginFailure(request, session, "login.checkServiceTypeLog", "login.checkServiceType");
				return false;
			}

		}

		return true;
	}

	@RequestMapping("/dashboard.do")
	public String goDashboard(HttpServletRequest request,
			@RequestParam(name = "service", required = false) String service) {

		if (logger.isDebugEnabled()) {
			logger.debug("CURRENT SERVICE TYPE => " + service);
			logger.debug("redirectPage =>" + request.getSession().getAttribute("redirectPage"));
		}

		return "redirect:/common/jsp/redirect.jsp";
	}

	@RequestMapping("/main.do")
	public String goMain(HttpServletRequest request, ModelMap model,
			@RequestParam(name = "service", required = false) String service,
			@RequestParam(name = "serviceType", required = false) String serviceType,
			@RequestParam(name = "mainPage", required = false) String mainPage,
			@RequestParam(name = "menuId", required = false) String menuId) throws Exception {

		HttpSession session = request.getSession();
		if (StringUtils.isNotBlank(serviceType) && !roleMenuAuthService
				.findAllServiceTypeByRoleIds(SessionManager.getRoleId(request)).contains(serviceType)) {
			UserAccessLogger.log(request, LOG_CATEGORY_LOGIN, "F", "Invalid Approach. serviceType=" + serviceType);
			session.setAttribute(RESULT_MSG, "Invalid Approach. serviceType=" + serviceType);
			session.removeAttribute(CommonConstants.LOGIN);
			return REDIRECT_LOGIN_URL;
		}

		if (StringUtils.isBlank(serviceType)) {
			List<String> appCodes = roleMenuAuthService.findAllServiceTypeByRoleIds(SessionManager.getRoleId(request));
			model.put("serviceType", appCodes.get(0));
		}

		// 대시보드 상세화면으로부터 특정화면을 지정하여 Open 하는 경우.
		mainPage = mainPage == null ? "" : mainPage;
		menuId = menuId == null ? "" : menuId;
		model.addAttribute("mainPage", mainPage);
		model.addAttribute("menuId", menuId);

		if (logger.isDebugEnabled()) {
			logger.debug("CURRENT SERVICE TYPE : " + service);
			logger.debug("mainPage=" + mainPage);
		}

		return "/common/screen/main";
	}

	@RequestMapping("/changeOwner.do")
	public View changeOwner(HttpServletRequest request,
			@RequestParam(name = "service", required = false) String service,
			@RequestParam(name = "serviceType", required = false) String serviceType) {

		if (logger.isDebugEnabled()) {
			logger.debug("CHANGE OWNER : " + service);
		}

		request.getSession().setAttribute(CommonConstants.SERVICE_TYPE_KEY, serviceType);

		return new View() {
			@Override
			public void render(@SuppressWarnings("rawtypes") Map model, HttpServletRequest request,
					HttpServletResponse response) throws Exception {
				PrintWriter out = new PrintWriter(response.getOutputStream());
				out.println();
				out.flush();
			}

			@Override
			public String getContentType() {
				return "text/html";
			}
		};
	}

	@RequestMapping("/rms/logout.do")
	public String rmsLogout(HttpServletRequest request, HttpServletResponse response) {

		UserAccessLogger.log(request, "Logout", "S", localeMessage.getString("login.logout"));

		// 보안모듈 로그아웃 ( LoginServlet?method=logout )
		// 이 브라우저가 닫히지 않는 오류 가 있어서 logout 페이지 로 직접 redirect 한다.

		HttpSession session = request.getSession();
		session.removeAttribute(CommonConstants.LOGIN);

		session.invalidate();

		// 로그아웃 화면에서 별도의 로직처리 없어서 바로 login 페이지로 이동한다.
		return "redirect:/";
	}

	@RequestMapping("/checkSession.do")
	public View checkSession(HttpServletRequest request, HttpServletResponse response) {
		UserAccessLogger.log(request, "checkSession", "S", "");

		// 한글처리 관련
		response.setContentType("text/xml;charset=utf-8");
		response.setHeader("Cache-Control", "no-cache");

		try {
			ServletOutputStream out = response.getOutputStream();

			String url = "F";
			LoginVo dto = SessionManager.getLoginVo(request);

			if (dto != null && dto.getUserId() != null) {
				url = "T";
			}

			out.print(url);
		} catch (IOException e) {
			logger.error("checkSession error", e);
		}

		return null;
	}

	/**
	 * 신대시보드에 표현할 거래건수 데이터를 어느 DB 에서 읽어 올것인가 하는 정보
	 * 
	 * @return
	 */
	public String getTargetService() {
		String local = "";

		try {
			InetAddress addr = InetAddress.getLocalHost();
			local = addr.getHostAddress();
		} catch (UnknownHostException e) {
			logger.error(e);
		}

		// 타겟서비스에 해당하는 DB 의 거래현황 데이터를 읽어서 해당DB 의 RM11 테이블에 집계데이터를
		// 추가한다.
		// ALL : 온라인용 ( 전체 서비스 )
		// OUTSIDE : 테스트용 ( ZAUA - 192.168.175.82 )
		// COMMON : 테스트용 ( ZAPA - 192.168.175.54 )
		// 현재 사용되고 있지 않은곳이 내부(ZADA) 이므로 일단 ALL 데이터는 ZADA 로 WRITE 한다.
		String targetSvc = "ALL";
		String target = monitoringContext.getStringProperty(MonitoringContext.RMS_TRADE_COUNT_TARGET, "");
		String[] arrTmp = target.split(",");

		if (arrTmp != null && arrTmp.length > 0) {

			for (int i = 0; i < arrTmp.length; i++) {
				String[] arrTmp2 = arrTmp[i].split("=");

				if (arrTmp2 != null && arrTmp2.length == 2 && local.equals(arrTmp2[0])) {
					targetSvc = arrTmp2[1];
					break;
				}

			}

		}

		return targetSvc;
	}

	@RequestMapping("/changePassword.do")
	public String changePassword(HttpServletRequest request,
			@RequestParam(name = "changePassword", required = false) String changePassword,
			@RequestParam(name = "confirmPassword", required = false) String confirmPassword,
			@RequestParam(name = "userId", required = false) String userId,
			@RequestParam(name = "password", required = false) String password) {
		HttpSession session = request.getSession();

		try {

			// 로그인 User ID 체크.
			Optional<UserInfo> userInfoOptional = userInfoService.findById(userId);

			if (!userInfoOptional.isPresent()) {
				UserAccessLogger.log(request, LOG_CATEGORY_LOGIN, "F", localeMessage.getString(USER_NOT_FOUND_KEY_1));
				session.setAttribute(RESULT_MSG, localeMessage.getString(USER_NOT_FOUND_KEY_1));
				return REDIRECT_LOGIN_URL;
			}

			UserInfo userInfo = userInfoOptional.get();

			// 1. check 변경비밀번호와 확인비밀번호 비교
			if (!changePassword.equals(confirmPassword)) {
				UserAccessLogger.log(request, LOG_CATEGORY_LOGIN, "F", localeMessage.getString("login.pwdmismatch1"));
				session.setAttribute(RESULT_MSG, localeMessage.getString("login.pwdmismatch2"));
				return REDIRECT_CHANGE_PASSWORD_URL;
			}

			// 2. 비밀번호 Validation
			if (!isPasswordValid(changePassword)) {
				UserAccessLogger.log(request, LOG_CATEGORY_LOGIN, "F", localeMessage.getString("login.pwdmismatch3"));
				session.setAttribute(RESULT_MSG, localeMessage.getString("login.pwdmismatch4"));
				return REDIRECT_CHANGE_PASSWORD_URL;
			}

			// 3. 비밀번호 체크
			if (!passwordEncoder.matches(password, userInfo.getPassword()) && !userInfo.getUserid().equals(userId)) {
				UserAccessLogger.log(request, LOG_CATEGORY_LOGIN, "F", localeMessage.getString("login.pwdmismatch5"));
				session.setAttribute(RESULT_MSG, localeMessage.getString("login.pwdmismatch6"));
				return REDIRECT_CHANGE_PASSWORD_URL;
			}

			// 4. 비밀번호 변경
			userInfo.setPassword(passwordEncoder.encode(changePassword));
			userInfoService.save(userInfo);

			UserAccessLogger.log(request, LOG_CATEGORY_LOGIN, "S", localeMessage.getString("login.pwdchanged"));
			session.setAttribute(RESULT_MSG, localeMessage.getString("login.pwdchanged"));
			return REDIRECT_LOGIN_URL;

		} catch (Exception e) {
			logger.error("changePassword Error ", e);
			return "redirect:/common/errors/errorLogon.jsp";
		}

	}

	private boolean isPasswordValid(String password) {

		return password != null && password.getBytes().length == password.length() && password.getBytes().length >= 7
				&& isCombination(password) && !isRepeatPassword(password, 5) && !isSerialPassword(password, 5);
	}

	private boolean isRepeatPassword(String password, int count) {
		char preData = " ".charAt(0);
		int loopcount = 1;

		for (int i = 0; i < password.length(); i++) {

			if (preData == password.charAt(i)) {
				loopcount++;
			} else {
				loopcount = 1;
			}

			preData = password.charAt(i);

			if (loopcount == count) {
				return true;
			}

		}

		return false;
	}

	private boolean isSerialPassword(String password, int count) {
		int preData = 0;
		int serialcount = 1;

		for (int i = 0; i < password.length(); i++) {

			if (preData + 1 == password.charAt(i)) {
				serialcount++;
			} else {
				serialcount = 1;
			}

			preData = password.charAt(i);

			if (serialcount == count) {
				return true;
			}

		}

		return false;
	}

	private boolean isCombination(String password) {
		int combicount = 0;
		// 숫자포함여부
		String pattern = "[0-9]+";
		Pattern p = Pattern.compile(pattern);
		Matcher m = p.matcher(password);

		if (m.find()) {
			combicount++;
		}

		// 문자 포함여부
		pattern = "[a-zA-Z]+";
		p = Pattern.compile(pattern);
		m = p.matcher(password);

		if (m.find()) {
			combicount++;
		}

		// 특수문자
		pattern = "[^0-9a-zA-Z]+";
		p = Pattern.compile(pattern);
		m = p.matcher(password);

		if (m.find()) {
			combicount++;
		}

		// combicount가 2 이상이면 true, 그렇지 않으면 false 반환
		return combicount >= 2;

	}

}
