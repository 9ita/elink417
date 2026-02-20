<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%
	String context = request.getContextPath();
	if ("/".equals(context) ){
		context ="";
	}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="EUC-KR">
<link rel="stylesheet" type="text/css" media="screen"
	href="<%=context %>/addon/bootstrap.min.css" />
<link rel="stylesheet" type="text/css" media="screen"
	href="<%=context %>/addon/codemirror/lib/codemirror.css" />
<link rel="stylesheet" type="text/css" media="screen"
	href="<%=context %>/addon/codemirror/theme/dracula.css" />
<script language="javascript" src="<%=context %>/addon/jquery-1.12.4.min.js"></script>
<script language="javascript" src="<%=context %>/addon/bootstrap.min.js"></script>
<script language="javascript"
	src="<%=context %>/addon/codemirror/lib/codemirror.js"></script>
<script language="javascript"
	src="<%=context %>/addon/codemirror/mode/javascript/javascript.js"></script>
<script language="javascript"
	src="<%=context %>/addon/codemirror/addon/edit/matchbrackets.js"></script>
<script language="javascript"
	src="<%=context %>/addon/codemirror/addon/comment/comment.js"></script>
<script language="javascript"
	src="<%=context %>/addon/codemirror/addon/comment/continuecomment.js"></script>

<link rel="stylesheet" type="text/css" media="screen"
	href="<%=context %>/addon/codemirror/addon/lint/lint.css" />
<script language="javascript"
	src="<%=context %>/addon/codemirror/addon/lint/lint.js"></script>
<script language="javascript"
	src="<%=context %>/addon/codemirror/addon/lint/javascript-lint.js"></script>
<script language="javascript"
	src="<%=context %>/addon/codemirror/addon/lint/json-lint.js"></script>
<title>EDIT MOCK FILES</title>
<style type="text/css">
.CodeMirror {
	font-size: 18px;
}
</style>
</head>
<body>
	<div class="container" style="width: 95%">
		<div clas="row">
			<div class="col">
				<h1>SETTING MOCK FILES</h1>
				<h5>대상 파일 경로 : /tmp/mock/, 호출 주소 - http://{IP}:{PORT}<%=context %>/mock.jsp, 표준전문 호출 시 MCI_IF_ID와 일치하는 파일 호출</h5>
			</div>
		</div>
		<div class="row">
			<div class="col-lg-3 col-md-5 col-sm-6">
				<div class="panel panel-info">
					<div class="panel-heading">MOCK FILES</div>
					<div class="panel-body">
						<div style="text-align: right">
							<button class="btn btn-success" data-toggle="modal"
								data-target="#newModal">CREATE</button>
						</div>
						<p>
						<div id="fileList" class="list-group"></div>
					</div>
				</div>
			</div>
			<div class="col-lg-9 col-md-7  col-sm-6">
				<div class="panel panel-info">
					<div id="contentTitle" class="panel-heading">CONTENT</div>
					<div class="panel-body">
						<div style="text-align: right">
							<button id="saveButton" class="btn btn-success"
								onclick="saveMock()">SAVE</button>
							<button class="btn btn-danger">DELETE</button>
						</div>
						<div class=form-group>
							<label>File Content</label>
							<div style="overflow:auto; max-height: calc(100vh - 280px); margin-top:0px;">
								<textarea id="contentText" class="form-control"></textarea>
							</div>
						</div>
					</div>
				</div>
			</div>
		</div>
	</div>
	<div class="modal fade" id="newModal" tabindex="-1" role="dialog"
		aria-labelledby="newModalLabel">
		<div class="modal-dialog" role="document">
			<div class="modal-content">
				<div class="modal-header">
					<h4>New Mock File</h4>
				</div>
				<div class="modal-body">
					<input id="createFileName" type="text" class="form-control" placeholder="fileName"
						aria-label="fileName" ></input>
				</div>
				<div class="modal-footer">
					<button type="button" class="btn btn-default" data-dismiss="modal">Close</button>
					<button type="button" class="btn btn-primary" data-dismiss="modal" onclick="createMock()">Save</button>
				</div>
			</div>
		</div>
	</div>
	<script language="javascript">
		var editor;
		var activeFileName;
		$(document).ready(function() {
			init();
			var textArea = document.getElementById('contentText');
			editor = CodeMirror.fromTextArea(textArea, {
				lineNumbers : false,
				matchBrackets : true,
				autoCloseBrackets : true,
				theme: 'dracula',
				mode : "application/json"
			});
			editor.setSize('100%', '100%');
			$('.modal').on('hidden.bs.modal', function(){
				$('#createFileName').val('');
				//console.log('hidden.bs.modal');
			});
		});
		function init() {
			$.ajax({
				//호출 URL << 키를 만드는 url 입니다
				url : "<%=context %>/editmock/listmock.jsp",
				type : "get",
				dataType : "json",
				//보낼폼
				success : function(data) {
					$.each(data, function(i, val) {
						appendFile(val);
					});
				}
			});
		}
		function appendFile(fileName){
			$("#fileList").append(
					'<button type="button" class="list-group-item">'
							+ fileName + '</button>');
			setFileClickEvent();
		}
		function createMock(){
			var createFile = $('#createFileName').val();
			appendFile(createFile);
			updateMock(createFile, '{}',createFile+' 파일 생성.');
			//console.log($('#createFileName').val())
		}
		function saveMock() {
			if (activeFileName == null) {
				alert("선택 된 파일이 없습니다.")
				return;
			}
			var contentText = editor.getDoc().getValue();
			updateMock(activeFileName, contentText, activeFileName+" 저장");
		}
		function updateMock(fileName, contentText, message) {
			$.ajax({
				//호출 URL << 키를 만드는 url 입니다
				url : "<%=context %>/editmock/updatemock.jsp",
				type : "post",
				dataType : "json",
				data : {
					file : fileName,
					content : contentText
				},
				//보낼폼
				success : function(data) {
					alert(message);
				}
			});
		}
		function setFileClickEvent() {
			$("#fileList>button").unbind('click');
			$("#fileList>button").click(
					function() {
						$("#fileList>button").removeClass("active");
						$(this).addClass("active");
						activeFileName = $(this).text();
						$("#contentTitle").text(activeFileName);
						$.ajax({
							//호출 URL << 키를 만드는 url 입니다
							url : "<%=context %>/editmock/viewmock.jsp",
							type : "get",
							data : {
								file : activeFileName
							},
							dataType : "json",
							//보낼폼
							success : function(data) {
								//$("#contentText").text(JSON.stringify(data, null, 2));
								editor.getDoc().setValue(
										JSON.stringify(data, null, 2));
								editor.clearHistory();
							},
							error : function() {
								editor.getDoc().setValue('');
								editor.clearHistory();
								alert('대상 파일 호출 실패');
							}
						});
					});
		}
	</script>
</body>
</html>