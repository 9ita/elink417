package com.eactive.eai.adapter.http.dynamic;

import io.undertow.servlet.handlers.DefaultServlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@SuppressWarnings("serial")
public class UndertowHealthCheckServlet extends DefaultServlet {

	protected void service(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		response.getWriter().print("");
	}
}
