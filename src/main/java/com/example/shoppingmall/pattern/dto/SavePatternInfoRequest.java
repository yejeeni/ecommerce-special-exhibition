package com.example.shoppingmall.pattern.dto;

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

  private List<Create> created = new ArrayList<>(); // 생성 목록
  private List<Update> updated = new ArrayList<>(); // 수정 목록
  private List<Long> deletedIds = new ArrayList<>(); // 삭제할 패턴의 id 목록

  /**
   * 등록할 패턴
   */
  @Getter
  @Setter
  public static class Create {

    private String type;
    private Integer sortOrder;
    private Boolean visible;
  }

  /**
   * 전시여부를 수정할 패턴
   */
  @Getter
  @Setter
  public static class Update {

    private Long id;
    private Boolean visible;
  }
}
