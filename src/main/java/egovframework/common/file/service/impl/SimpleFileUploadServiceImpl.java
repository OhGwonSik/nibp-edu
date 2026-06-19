package egovframework.common.file.service.impl;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import egovframework.common.exception.BusinessException;
import egovframework.common.exception.ErrorCode;
import egovframework.common.file.config.FileConfig;
import egovframework.common.file.config.FileStorageType;
import egovframework.common.file.domain.FileUploadCategory;
import egovframework.common.file.service.SimpleFileUploadService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SimpleFileUploadServiceImpl extends EgovAbstractServiceImpl implements SimpleFileUploadService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter YEAR_FORMATTER = DateTimeFormatter.ofPattern("yyyy");
    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("MM");
    private static final DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.ofPattern("dd");
    private static final List<String> DEFAULT_ALLOWED_EXTENSIONS = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "bmp",
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx",
            "txt", "hwp", "hwpx", "rtf", "zip", "rar", "7z"
    );

    private final FileUploadServiceImpl fileUploadService;
    private final SftpTransferServiceImpl sftpTransferService;
    private final FileConfig fileConfig;

    private volatile Set<String> cachedAllowedExtensions;
    private volatile String allowedExtensionsText;

    public List<Map<String, Object>> uploadFiles(MultipartHttpServletRequest multiReq, FileUploadCategory category,
            String apiPath) throws IOException {
        if (multiReq == null) {
            return Collections.emptyList();
        }
        return uploadFiles(multiReq.getFiles("files"), category, apiPath);
    }

    public List<Map<String, Object>> uploadFiles(List<MultipartFile> files, FileUploadCategory category,
            String apiPath) throws IOException {
        if (CollectionUtils.isEmpty(files)) {
            return Collections.emptyList();
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) {
                continue;
            }
            result.add(uploadFile(file, category, apiPath));
        }
        return result;
    }

    public Map<String, Object> uploadFile(MultipartFile file, FileUploadCategory category, String apiPath) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("업로드할 파일이 존재하지 않습니다.");
        }
        validateExtension(file.getOriginalFilename());
        return saveFile(file, category, apiPath);
    }

    private Map<String, Object> saveFile(MultipartFile file, FileUploadCategory category, String apiPath) throws IOException {
        Map<String, Object> fileInfo = new HashMap<>();
        LocalDateTime now = LocalDateTime.now();
        List<String> relativeSegments = buildRelativeSegments(category, apiPath, now);

        Path uploadDir = resolveUploadDir(relativeSegments);
        boolean useSftp = fileConfig.getStorageType() == FileStorageType.SFTP && sftpTransferService.isSftpEnabled();
        if (!useSftp) {
            try {
                Files.createDirectories(uploadDir);
            } catch (IOException e) {
                throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "디렉토리 생성 중 오류가 발생했습니다.", e);
            }
            
        }

        String originalFileName = file.getOriginalFilename();
        String extension = getFileExtension(originalFileName);
        String storedFileName = UUID.randomUUID().toString() + (extension.isEmpty() ? "" : "." + extension);

        Path savedFile = uploadDir.resolve(storedFileName);
        String relativePath = String.join("/", relativeSegments);

        if (useSftp) {
            try (InputStream inputStream = file.getInputStream()) {
                sftpTransferService.uploadStream(inputStream, relativePath, storedFileName);
            }
        } else {
            file.transferTo(savedFile.toFile());
        }

        fileInfo.put("originalFileName", originalFileName);
        fileInfo.put("storedFileName", storedFileName);
        fileInfo.put("filePath", relativePath);
        String webPath = relativePath.isEmpty() ? "/files" : "/files/" + relativePath;
        fileInfo.put("webPath", webPath);
        fileInfo.put("fileSize", file.getSize());
        fileInfo.put("fileExt", extension);
        fileInfo.put("fileType", getSimpleFileType(extension));
        fileInfo.put("status", "A");
        fileInfo.put("uploadDate", now.format(DATE_TIME_FORMATTER));

        return fileInfo;
    }

    private Path resolveUploadDir(List<String> relativeSegments) {
        Path baseDir = fileUploadService.getBaseUploadPath();
        Path target = baseDir;
        for (String segment : relativeSegments) {
            if (segment.isEmpty()) {
                continue;
            }
            target = target.resolve(segment);
        }
        return target;
    }

    private List<String> buildRelativeSegments(FileUploadCategory category, String apiPath, LocalDateTime now) {
        List<String> segments = new ArrayList<>();
        segments.addAll(splitAndSanitize(resolveCategorySegment(category)));
        segments.addAll(splitAndSanitize(apiPath));
        segments.add(now.format(YEAR_FORMATTER));
        segments.add(now.format(MONTH_FORMATTER));
        segments.add(now.format(DAY_FORMATTER));
        return segments;
    }

    private List<String> splitAndSanitize(String raw) {
        if (!StringUtils.hasText(raw)) {
            return Collections.emptyList();
        }
        String normalized = raw.trim().replace("\\", "/");
        return Arrays.stream(normalized.split("/"))
                .map(String::trim)
                .filter(segment -> !segment.isEmpty())
                .filter(segment -> !".".equals(segment))
                .filter(segment -> !"..".equals(segment))
                .collect(Collectors.toList());
    }

    private String resolveCategorySegment(FileUploadCategory category) {
        Map<String, String> categoryDirectories = fileConfig.getCategoryDirectories();
        if (categoryDirectories != null) {
            String key = category.name().toLowerCase(Locale.ROOT);
            if (categoryDirectories.containsKey(key)) {
                return categoryDirectories.get(key);
            }
        }
        return category.getDefaultDirectory();
    }

    private void validateExtension(String fileName) {
        String extension = getFileExtension(fileName);
        if (extension.isEmpty()) {
            throw new IllegalArgumentException("확장자를 확인할 수 없는 파일은 업로드할 수 없습니다.");
        }
        Set<String> allowedExtensions = getAllowedExtensions();
        if (!allowedExtensions.isEmpty() && !allowedExtensions.contains(extension.toLowerCase(Locale.ROOT))) {
            String allowedText = allowedExtensionsText != null ? allowedExtensionsText : String.join(", ", allowedExtensions);
            throw new IllegalArgumentException(
                    "허용되지 않는 파일 형식입니다. (" + extension + ") 허용 확장자: " + allowedText);
        }
    }

    private Set<String> getAllowedExtensions() {
        Set<String> cached = cachedAllowedExtensions;
        if (cached != null) {
            return cached;
        }
        synchronized (this) {
            if (cachedAllowedExtensions == null) {
                Set<String> built = buildAllowedExtensions();
                cachedAllowedExtensions = Collections.unmodifiableSet(built);
                allowedExtensionsText = String.join(", ", built);
            }
            return cachedAllowedExtensions;
        }
    }

    private Set<String> buildAllowedExtensions() {
        Set<String> extensions = new LinkedHashSet<>();
        if (StringUtils.hasText(fileConfig.getAllowedExtensions())) {
            extensions.addAll(parseExtensions(fileConfig.getAllowedExtensions()));
        } else if (!CollectionUtils.isEmpty(fileConfig.getExtensionGroups())) {
            fileConfig.getExtensionGroups().values().forEach(value -> extensions.addAll(parseExtensions(value)));
        }
        if (extensions.isEmpty()) {
            extensions.addAll(DEFAULT_ALLOWED_EXTENSIONS);
        }
        return extensions.stream()
                .map(value -> value.toLowerCase(Locale.ROOT).trim())
                .filter(value -> !value.isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private List<String> parseExtensions(String rawExtensions) {
        if (!StringUtils.hasText(rawExtensions)) {
            return Collections.emptyList();
        }
        String normalized = rawExtensions.replace(";", ",");
        return Arrays.stream(normalized.split(","))
                .map(String::trim)
                .map(value -> value.startsWith(".") ? value.substring(1) : value)
                .filter(value -> !value.isEmpty())
                .collect(Collectors.toList());
    }

    private String getFileExtension(String fileName) {
        if (!StringUtils.hasText(fileName)) {
            return "";
        }
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex < 0 || lastDotIndex == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(lastDotIndex + 1).toLowerCase(Locale.ROOT);
    }

    private String getSimpleFileType(String extension) {
        if (!StringUtils.hasText(extension)) {
            return "기타";
        }
        String lower = extension.toLowerCase(Locale.ROOT);
        if (lower.matches("jpg|jpeg|png|gif|bmp")) {
            return "이미지";
        } else if (lower.matches("pdf")) {
            return "PDF";
        } else if (lower.matches("doc|docx")) {
            return "문서";
        } else if (lower.matches("xls|xlsx")) {
            return "엑셀";
        } else if (lower.matches("ppt|pptx")) {
            return "프레젠테이션";
        } else if (lower.matches("zip|rar|7z")) {
            return "압축파일";
        }
        return "기타";
    }
}
