//package com.eactive.eai.custom.common.logger;
//
//import java.io.ByteArrayInputStream;
//import java.io.IOException;
//import java.io.InputStream;
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.Map.Entry;
//
//import org.apache.commons.fileupload.FileItem;
//import org.apache.commons.fileupload.FileItemFactory;
//import org.apache.commons.fileupload.FileUpload;
//import org.apache.commons.fileupload.FileUploadException;
//import org.apache.commons.fileupload.UploadContext;
//import org.apache.commons.fileupload.disk.DiskFileItemFactory;
//
//public class MultipartBodyParser implements UploadContext {
//	private byte[] postBody;
//	private String contentType;
//	private String characterEncoding;
//	private Map<String, List<String>> parameters = new HashMap<>();
//
//	public MultipartBodyParser(byte[] postBody, String contentType, String characterEncoding)
//			throws FileUploadException {
//		this.postBody = postBody;
//		this.contentType = contentType;
//		this.characterEncoding = characterEncoding;
//
//		final FileItemFactory factory = new DiskFileItemFactory();
//		FileUpload upload = new FileUpload(factory);
////		List<FileItem> fileItemList = upload.parseRequest(this);
//		Map<String, List<FileItem>> fileItemMap = upload.parseParameterMap(this);
//		for (Entry<String, List<FileItem>> entry : fileItemMap.entrySet()) {
//			List<FileItem> fileItemList = entry.getValue();
//			List<String> list = new ArrayList<>();
//			for (FileItem fileItem : fileItemList) {
//				if (fileItem.isFormField()) {
//					list.add(fileItem.getString());
//				} else {
//					list.add(String.format("fileName=%s, contentType=%s, size=%d", fileItem.getName(),
//							fileItem.getContentType(), fileItem.getSize()));
//				}
//			}
//			parameters.put(entry.getKey(), list);
//		}
//	}
//
//	public Map<String, List<String>> getParameters() {
//		return this.parameters;
//	}
//
//	@Override
//	public String getCharacterEncoding() {
//		return this.characterEncoding;
//	}
//
//	@Override
//	public String getContentType() {
//		return this.contentType;
//	}
//
//	@Override
//	public int getContentLength() {
//		return -1;
//	}
//
//	@Override
//	public InputStream getInputStream() throws IOException {
//		return new ByteArrayInputStream(this.postBody);
//	}
//
//	@Override
//	public long contentLength() {
//		return this.postBody.length;
//	}
//}
