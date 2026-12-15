package com.example.shoppingmall.global.common.file;

import com.example.shoppingmall.global.exception.BusinessException;
import com.example.shoppingmall.global.exception.ErrorCode;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

/**
 * 기획전 등록 이미지 및 상단 패턴 상세 이미지 등 여러 기능에서 공통으로 활용할 수 있는 파일 업로드, 저장/조회, 삭제 처리 기능을 구현합니다.
 *
 *  - 파일 업로드 API 및 저장 처리 구현 (파일명/경로 생성, 확장자·용량 등 기본 검증)
 *  - 업로드된 파일 조회 및 삭제 처리 기능 구현
 *  - 기획전 등록 및 패턴 등록 등 관련 기능에서 호출할 수 있도록 공통 모듈/서비스 형태로 구성
 *
 *  application.yml에 spring.web.resources.static-locations를 설정하면 http://localhost:8080/[파일명] 요청 시 Spring이 자동으로 파일을 찾아 응답함 -> 별도의 파일 반환(스트리밍) 컨트롤러 개발 불필요
 *
 */
@Service
@Slf4j
public class FileService {

    // 허용할 확장자 관리
    private static final Set<String> ALLOWED_IMAGE_EXTENSIONS = Set.of(
            "jpg", "jpeg", "png", "gif", "webp", "bmp"
    );

    @Value("${file.upload-dir:C:/uploads/shoppingmall/}")
    private String uploadsDir;

    public FileService() {}

    /**
     * 애플리케이션 시작 시 업로드 루트 디렉터리를 생성합니다.
     * Spring이 빈 생성 및 의존성 주입을 완료한 뒤 호출됩니다.
     *
     * @throws IOException 디렉터리 생성에 실패한 경우
     */
    @PostConstruct
    private void init() {
        Path rootPath = getRootPath();
        try {
            Files.createDirectories(rootPath);
        } catch (IOException e) {
            log.error("업로드 루트 디렉터리 생성 실패. rootPath={}", rootPath, e);
            throw new IllegalStateException("업로드 루트 디렉터리 생성 실패: " + rootPath, e);
        }
    }

    /**
     * 업로드 파일을 검증한 뒤 지정한 하위 디렉터리에 저장합니다.
     * 파일명 충돌을 방지하기 위해 UUID 기반 저장 파일명을 생성합니다.
     *
     * @param file   업로드할 파일
     * @param subDir 업로드 루트 하위에 저장할 디렉터리명 (예: "exhibition"), 없으면 루트에 저장
     * @return 저장된 파일의 상대 경로 (예: "exhibition/uuid.png"). DB 저장용으로 사용합니다.
     * @throws IOException              파일 저장/디렉터리 생성에 실패한 경우
     * @throws IllegalArgumentException 파일이 비어있거나 파일명/확장자/경로가 유효하지 않은 경우
     */
    public String storeFile(MultipartFile file, String subDir) {
        validateFile(file);

        String originalFilename = extractOriginalFilename(file);
        String storedFileName = createStoredFileName(originalFilename);
        String relativePath = createRelativePath(subDir, storedFileName);

        Path targetPath = resolvePath(relativePath);

        try {
            Files.createDirectories(targetPath.getParent());
        } catch (IOException e) {
            log.error("파일 저장을 위한 디렉터리 생성 실패. targetPath={}", targetPath, e);
            throw new BusinessException(ErrorCode.FILE_DIRECTORY_FAILED);
        }

        try {
            file.transferTo(targetPath.toFile());
        } catch (IOException e) {
            log.error("파일 저장 실패. targetPath={}", targetPath, e);
            throw new BusinessException(ErrorCode.FILE_STORE_FAILED);
        }

        return normalizePath(relativePath);
    }

    /**
     * 저장된 파일을 삭제합니다.
     *
     * @param storedPath 삭제할 파일의 상대 경로 또는 저장 파일명 (storeFile 반환값)
     * @throws IOException              파일 삭제 중 I/O 오류가 발생한 경우
     * @throws IllegalArgumentException 삭제 경로가 비어있거나 업로드 루트 밖을 가리키는 경우
     */
    public void deleteFile(String storedPath) {
        if (storedPath == null || storedPath.isBlank()) {
            throw new BusinessException(ErrorCode.FILE_PATH_INVALID);
        }

        Path targetPath = resolvePath(storedPath);

        try {
            Files.deleteIfExists(targetPath);
        } catch (IOException e) {
            log.error("파일 삭제 실패. targetPath={}", targetPath, e);
            throw new BusinessException(ErrorCode.FILE_DELETE_FAILED);
        }
    }

    /**
     * 저장된 파일을 조회용 Resource로 반환합니다.
     * 컨트롤러에서 파일 다운로드/미리보기 응답을 만들 때 사용합니다.
     *
     * @param storedPath 조회할 파일의 상대 경로 (storeFile 반환값)
     * @return 읽기 가능한 파일 Resource
     * @throws IOException              파일 접근 중 I/O 오류가 발생한 경우
     * @throws IllegalArgumentException 경로가 비어있거나 업로드 루트 밖을 가리키는 경우
     */
    public Resource loadAsResource(String storedPath) {
        Path filePath = resolvePath(storedPath);
        if (!Files.exists(filePath) || Files.isDirectory(filePath)) {
            throw new BusinessException(ErrorCode.FILE_NOT_FOUND);
        }

        try {
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new BusinessException(ErrorCode.FILE_READ_FAILED);
            }
            return resource;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("파일 리소스 조회 실패. filePath={}", filePath, e);
            throw new BusinessException(ErrorCode.FILE_READ_FAILED);
        }
    }

    /**
     * 업로드 파일의 기본 유효성을 검증합니다.
     *
     * @param file 검증할 업로드 파일
     * @throws BusinessException 파일이 null/비어있음, 파일명 누락, 확장자 누락/허용되지 않음인 경우
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.FILE_EMPTY);
        }

        String originalFilename = extractOriginalFilename(file);
        if (originalFilename.isBlank()) {
            throw new BusinessException(ErrorCode.FILE_NAME_INVALID);
        }

        String extension = extractExtension(originalFilename);
        if (extension.isBlank() || !ALLOWED_IMAGE_EXTENSIONS.contains(extension)) {
            throw new BusinessException(ErrorCode.FILE_EXTENSION_INVALID);
        }
    }

    /**
     * 원본 파일명을 기반으로 UUID 저장 파일명을 생성합니다.
     *
     * @param originalFilename 원본 파일명
     * @return UUID와 확장자를 조합한 저장 파일명 (예: "550e8400-e29b-41d4-a716-446655440000.png")
     */
    private String createStoredFileName(String originalFilename) {
        String extension = extractExtension(originalFilename);
        return UUID.randomUUID() + (extension.isBlank() ? "" : "." + extension);
    }

    /**
     * 파일명에서 확장자를 추출합니다.
     * 허용 확장자 목록은 {@link #ALLOWED_IMAGE_EXTENSIONS}에서 관리합니다.
     *
     * @param originalFilename 원본 파일명 또는 경로가 포함된 파일명
     * @return 소문자 확장자 (점 제외). 확장자가 없으면 빈 문자열
     */
    private String extractExtension(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            return "";
        }

        String sanitized = Paths.get(originalFilename).getFileName().toString();
        int dotIndex = sanitized.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == sanitized.length() - 1) {
            return "";
        }

        return sanitized.substring(dotIndex + 1).toLowerCase();
    }

    /**
     * 업로드 루트 디렉터리 기준의 실제 저장 경로를 생성합니다.
     * 경로 정규화를 통해 업로드 루트 밖으로 벗어나는 접근을 차단합니다.
     *
     * @param storedPathOrName 저장 상대 경로 또는 파일명
     * @return 업로드 루트 기준으로 해석된 실제 절대 경로
     * @throws BusinessException 경로가 비어있거나 업로드 루트 밖을 가리키는 경우
     */
    private Path resolvePath(String storedPathOrName) {
        if (storedPathOrName == null || storedPathOrName.isBlank()) {
            throw new BusinessException(ErrorCode.FILE_PATH_INVALID);
        }

        Path root = getRootPath();
        Path resolved = root.resolve(storedPathOrName).normalize();
        if (!resolved.startsWith(root)) {
            throw new BusinessException(ErrorCode.FILE_PATH_INVALID);
        }

        return resolved;
    }

    /**
     * MultipartFile에서 경로 정보를 제거한 원본 파일명을 추출합니다.
     *
     * @param file 업로드 파일
     * @return 경로 정보가 제거된 원본 파일명. 파일명이 없으면 빈 문자열
     */
    private String extractOriginalFilename(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            return "";
        }

        Path fileName = Paths.get(originalFilename).getFileName();
        return fileName == null ? "" : fileName.toString();
    }

    /**
     * 하위 디렉터리와 저장 파일명을 조합해 상대 경로를 생성합니다.
     *
     * @param subDir         업로드 루트 하위 디렉터리명 (nullable)
     * @param storedFileName 저장 파일명
     * @return 정규화된 상대 경로
     * @throws BusinessException 하위 디렉터리 경로가 절대 경로인 경우
     */
    private String createRelativePath(String subDir, String storedFileName) {
        if (subDir == null || subDir.isBlank()) {
            return storedFileName;
        }

        Path subDirPath = Paths.get(subDir.trim());
        if (subDirPath.isAbsolute()) {
            throw new BusinessException(ErrorCode.FILE_PATH_INVALID);
        }

        return subDirPath.resolve(storedFileName).toString();
    }

    /**
     * 경로 구분자를 URL/저장용으로 일관되게 '/'로 정규화합니다.
     *
     * @param path 정규화할 경로 문자열
     * @return '/' 구분자를 사용하는 경로 문자열
     */
    private String normalizePath(String path) {
        return path.replace("\\", "/");
    }

    /**
     * 설정된 업로드 루트 디렉터리의 절대 정규화 경로를 반환합니다.
     *
     * @return 업로드 루트 절대 경로
     */
    private Path getRootPath() {
        return Paths.get(uploadsDir).toAbsolutePath().normalize();
    }
}
