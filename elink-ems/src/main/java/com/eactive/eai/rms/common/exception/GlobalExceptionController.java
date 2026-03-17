package com.eactive.eai.rms.common.exception;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Optional;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
public class GlobalExceptionController {

	protected final Logger logger = LoggerFactory.getLogger(GlobalExceptionController.class);

	private static final String JSON_REQUEST = ".json";

	@ExceptionHandler(Exception.class)
	public ModelAndView handleAllException(Exception e, HttpServletRequest request, HttpServletResponse response) {
		logger.error("GlobalExceptionController] handleAllException", e);
		response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
		String errMsg = e.getMessage();
		return createJsonErrorModelAndView(request, response, errMsg);
	}

	@ExceptionHandler({ DuplicateKeyException.class })
	public ModelAndView handleDuplicateKeyException(DuplicateKeyException e, HttpServletRequest request,
			HttpServletResponse response) {

		logger.error("GlobalExceptionController] handleDuplicateKeyException", e);

		// DB Insert 중 무결성(중복) 체크
		String errMsg = Optional
				.ofNullable((SQLException) ((DataAccessException) e).getRootCause())
				.map(SQLException::getMessage)
				.orElse("");
		errMsg = errMsg + "중복 KEY 에러발생.\n자세한 사항은 관리자에게 문의바랍니다. ";

		return createJsonErrorModelAndView(request, response, errMsg);
	}

	@ExceptionHandler({ DataIntegrityViolationException.class, MethodArgumentNotValidException.class,
			BindException.class })
	public ModelAndView handleDataAccessException(Exception e, HttpServletRequest request,
			HttpServletResponse response) {
		logger.error("GlobalExceptionController] handleDataAccessException", e);
		String errMsg = "잘못된 입력 값입니다 : " + e.getMessage();
		return createJsonErrorModelAndView(request, response, errMsg);
	}

	@ExceptionHandler(RuntimeException.class)
	public ModelAndView handleRuntimeException(Exception e, HttpServletRequest request, HttpServletResponse response) {
		logger.error("GlobalExceptionController] handleRuntimeException ", e);
		response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

		String message = e.getMessage();
		return createJsonErrorModelAndView(request, response, message);
	}

	private ModelAndView createJsonErrorModelAndView(HttpServletRequest request,
			HttpServletResponse response, String errMsg) {
		response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

		if (request.getServletPath().endsWith(JSON_REQUEST)) {
			HashMap<String, String> resultMap = new HashMap<>();
			resultMap.put("status", "fail");
			resultMap.put("errorMsg", errMsg);
			return new ModelAndView("jsonView", resultMap);
		} else {
			return null;
		}
	}
}