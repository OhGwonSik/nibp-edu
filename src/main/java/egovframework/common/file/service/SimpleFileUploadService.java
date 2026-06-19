package egovframework.common.file.service;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import egovframework.common.file.domain.FileUploadCategory;

public interface SimpleFileUploadService {
    public List<Map<String, Object>> uploadFiles(MultipartHttpServletRequest multiReq, FileUploadCategory category, String apiPath) throws IOException;
    public List<Map<String, Object>> uploadFiles(List<MultipartFile> files, FileUploadCategory category, String apiPath) throws IOException;
    public Map<String, Object> uploadFile(MultipartFile file, FileUploadCategory category, String apiPath) throws IOException;
}
