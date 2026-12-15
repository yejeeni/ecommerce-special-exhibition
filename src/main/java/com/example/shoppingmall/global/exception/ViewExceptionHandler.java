package com.example.shoppingmall.global.exception;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * 화면 컨트롤러 예외 처리
 * BusinessException을 ErrorCode의 상태 코드로 sendError 메서드를 이용해서 에러 페이지가 보이도록.
 */
@Slf4j
@ControllerAdvice(annotations = Controller.class)
public class ViewExceptionHandler {

  @ExceptionHandler
  public void businessExHandle(BusinessException e, HttpServletResponse response) throws IOException {
    response.sendError(e.getErrorCode().getStatus().value());
  }
}
