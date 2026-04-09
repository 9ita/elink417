<%@ page language="java" contentType="text/html; charset=utf-8"%>
<%@ page import="java.io.*, 
java.util.*
,com.eactive.eai.adapter.socket2.common.Env
,jakarta.servlet.http.*
"%>
<%!

	static final int BUFFER_SIZE = 1024; 

    public void call(HttpServletRequest request, HttpServletResponse response) throws Exception {
    	
    	byte[] data = null;
		try (DataInputStream inStream = new DataInputStream(request.getInputStream());
			 ByteArrayOutputStream outStream = new ByteArrayOutputStream();) {

			int c = -1;
			byte[] bytes = new byte[BUFFER_SIZE];

			while ((c = inStream.read(bytes, 0, bytes.length)) != -1) {
				outStream.write(bytes, 0, c);
			}

			data = new byte[outStream.toByteArray().length];
			data = outStream.toByteArray();
			System.out.println("echo] recv full data " + new String(data) );
			
		} catch (IOException e1) {
			System.out.println("echo] IOException Error>> " + e1.getMessage());
			response.setStatus(500);
			response.getWriter().println(e1.getMessage());
		}
		
		
	    try {
	    	response.setCharacterEncoding("utf-8");
//	    	response.setContentType("text/plain; charset=utf-8");
	        response.getWriter().print(new String(data,"utf-8"));	    	
	        
            System.out.println("echo]########################################");            
            System.out.println("echo]########## SYNC 泥섎━ ?뺤긽 泥섎━ ?꾨즺 ##########");
            System.out.println("echo]########################################");            
	        
	    } catch (Exception e) {
	        //e.printStackTrace();
	        response.setStatus(500);
	        response.getWriter().println(e.getMessage());
	        throw e;
	    }
    }  
%>


<%
	response.setHeader("Pragma", "No-cache");
	response.setHeader("Cache-Control", "no-cache");
	response.setHeader("Expires", "0");
%>
<%
	call(request,response);
 %>


