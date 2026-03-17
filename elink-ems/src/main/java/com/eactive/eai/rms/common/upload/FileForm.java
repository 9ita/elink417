package com.eactive.eai.rms.common.upload;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

public class FileForm {
	private List<MultipartFile> files;
	private String uploadDir;

	public List<MultipartFile> getFiles() {
		return files;
	}
	public void setFiles(List<MultipartFile> files) {
		this.files = files;
	}
	public String getUploadDir() {
		return uploadDir;
	}
	public void setUploadDir(String uploadDir) {
		this.uploadDir = uploadDir;
	}	
}
