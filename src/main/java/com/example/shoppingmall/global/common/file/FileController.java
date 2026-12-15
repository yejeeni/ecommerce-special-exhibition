package com.example.shoppingmall.global.common.file;

import com.example.shoppingmall.global.exception.BusinessException;
import com.example.shoppingmall.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * FileService 테스트용 컨트롤러.
 * 파일 저장/조회/삭제 기능이 정상 동작하는지 수동 확인하기 위한 API를 제공합니다.
 * 운영용 도메인 API가 아니며, 테스트 후 정리 대상입니다.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/test/files")
public class FileController {

    private final FileService fileService;

    /**
     * 파일 업로드(저장) 테스트 API.
     *
     * @param file   업로드할 파일 (multipart/form-data의 file)
     * @param subDir 저장할 하위 디렉터리명 (선택, 예: "exhibition")
     * @return 저장된 파일의 상대 경로와 접근용 URL 경로
     * @throws IOException              파일 저장 실패 시
     * @throws IllegalArgumentException 요청 값 또는 파일이 유효하지 않은 경우
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "subDir", required = false) String subDir
    ) {
        String storedPath = fileService.storeFile(file, subDir);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("storedPath", storedPath);
        response.put("urlPath", "/" + storedPath);
        response.put("originalFilename", file.getOriginalFilename());
        response.put("size", file.getSize());

        return ResponseEntity.ok(response);
    }

    /**
     * 파일 조회(읽기) 테스트 API.
     * 저장된 파일을 읽어 응답 본문으로 반환합니다. (브라우저/HTTP 클라이언트 확인용)
     *
     * @param path 조회할 파일의 상대 경로 (storeFile 반환값)
     * @return 파일 리소스 응답 (파일이 없으면 404)
     * @throws IOException 파일 읽기/경로 처리 중 I/O 오류가 발생한 경우
     */
    @GetMapping
    public ResponseEntity<Resource> getFile(@RequestParam("path") String path) throws IOException {
        try {
            Resource resource = fileService.loadAsResource(path);
            Path filePath = Path.of(resource.getURI());

            String contentType = Files.probeContentType(filePath);
            MediaType mediaType = (contentType != null)
                    ? MediaType.parseMediaType(contentType)
                    : MediaType.APPLICATION_OCTET_STREAM;

            String filename = resource.getFilename() != null ? resource.getFilename() : "file";
            String contentDisposition = "inline; filename*=UTF-8''" + UriUtils.encode(filename, StandardCharsets.UTF_8);

            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition)
                    .body(resource);
        } catch (BusinessException e) {
            if (e.getErrorCode() == ErrorCode.FILE_NOT_FOUND) {
                return ResponseEntity.notFound().build();
            }
            throw e;
        }
    }

    /**
     * 파일 삭제 테스트 API.
     *
     * @param path 삭제할 파일의 상대 경로 (storeFile 반환값)
     * @return 삭제 요청 결과
     * @throws IOException              파일 삭제 실패 시
     * @throws IllegalArgumentException 경로가 유효하지 않은 경우
     */
    @DeleteMapping
    public ResponseEntity<Map<String, Object>> deleteFile(@RequestParam("path") String path) {
        fileService.deleteFile(path);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("deleted", true);
        response.put("storedPath", path);
        return ResponseEntity.ok(response);
    }
}
