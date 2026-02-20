<%@ page import="com.eactive.kakao.rolling.TableSuffixResolver" %>
<%@ page import="com.eactive.eai.common.util.ApplicationContextProvider" %>
<%@ page import="com.eactive.kakao.rolling.CurrentCommitIdService" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page trimDirectiveWhitespaces="true" %>
<%
    response.setContentType("text/plain");
    String currentCommitId = null;
    String currentSuffix = null;
    try {
        TableSuffixResolver service = ApplicationContextProvider.getContext().getBean(TableSuffixResolver.class);
        CurrentCommitIdService currentCommitIdService = ApplicationContextProvider.getContext().getBean(CurrentCommitIdService.class);
        currentCommitId = currentCommitIdService.getSystemCommitId();
        currentSuffix = service.getCurrentSuffix();
    } catch (Exception e) {

    }
%>
<%= currentCommitId != null ? currentCommitId : "" %>