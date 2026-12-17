package com.example.shoppingmall.pattern.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

/**
 * 상단 패턴 저장 요청
 * <p>
 * 화면에서 추가한 패턴(created)과 전시여부를 바꾼 기존 패턴(updated)을 한 번에 받음
 */
@Getter
@Setter
public class SavePatternInfoRequest {

  @Valid
  private List<Create> created = new ArrayList<>(); // 생성 목록
  @Valid
  private List<Update> updated = new ArrayList<>(); // 수정 목록
  private List<Long> deletedIds = new ArrayList<>(); // 삭제할 패턴의 id 목록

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
}
