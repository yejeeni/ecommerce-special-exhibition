package com.example.shoppingmall.pattern.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

/**
 * 관리자 상단 패턴 저장 요청
 * <p>
 * 화면에서 추가한 패턴(created)과 전시여부를 바꾼 기존 패턴(updated)을 한 번에 받음
 */
@Getter
@Setter
public class AdminPatternSaveDto {

  @Valid
  private List<Create> created = new ArrayList<>(); // 생성 목록
  @Valid
  private List<Update> updated = new ArrayList<>(); // 수정 목록
  private List<Long> deletedIds = new ArrayList<>(); // 삭제할 패턴의 id 목록

  @Valid
  private List<DetailCreate> createdDetails = new ArrayList<>(); // 상세 생성 목록
  @Valid
  private List<DetailUpdate> updatedDetails = new ArrayList<>(); // 상세 수정 목록
  private List<Long> deletedDetailIds = new ArrayList<>(); // 삭제할 상세의 id 목록

  /**
   * 등록할 패턴
   */
  @Getter
  @Setter
  public static class Create {

    @NotBlank(message = "패턴 타입을 선택해주세요.")
    private String type;

    @NotNull(message = "패턴 순서를 입력해주세요.")
    @Min(value = 1, message = "패턴 순서는 1 이상이어야 합니다.")
    private Integer sortOrder;

    @NotNull(message = "패턴 전시여부가 없습니다.")
    private Boolean visible;

    @Valid
    private List<DetailCreate> details = new ArrayList<>(); // 새 패턴의 상세 목록
  }

  /**
   * 전시여부를 수정할 패턴
   */
  @Getter
  @Setter
  public static class Update {

    @NotNull(message = "수정할 패턴정보가 없습니다.")
    private Long id;

    @NotNull(message = "패턴 전시여부가 없습니다.")
    private Boolean visible;
  }

  /**
   * 등록할 패턴 상세
   */
  @Getter
  @Setter
  public static class DetailCreate {

    private Long patternInfoId; // 기존 패턴에 추가할 때만 사용, 새 패턴 안에 있을 때는 null

    @NotBlank(message = "패턴 상세 타입을 선택해주세요.")
    private String type;

    private MultipartFile image;
    private String description;
    private String movie;

    @NotNull(message = "패턴 상세 전시여부가 없습니다.")
    private Boolean visible;
  }

  /**
   * 수정할 패턴 상세
   */
  @Getter
  @Setter
  public static class DetailUpdate {

    @NotNull(message = "수정할 패턴 상세정보가 없습니다.")
    private Long id;

    @NotBlank(message = "패턴 상세 타입을 선택해주세요.")
    private String type;

    private MultipartFile image;
    private String description;
    private String movie; // 유튜브 퍼가기 태그 (<iframe src="https://www.youtube.com/embed/영상ID" ...>)

    @NotNull(message = "패턴 상세 전시여부가 없습니다.")
    private Boolean visible;
  }
}
