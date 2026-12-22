# 쇼핑몰 기획전

상품 기획전을 구성하고 전시하는 쇼핑몰 프로젝트입니다.

## 팀원

| 이름  | GitHub                                | 담당 |
|-----|---------------------------------------|---|
| 김예진 | [@yejeeni](https://github.com/yejeeni) | |
| 이승건 | [@Seung-Geon](https://github.com/Seung-Geon)                    | |

## 기술 스택

- Java 17, Spring Boot 4.1
- Spring Data JPA, Thymeleaf
- Oracle 21
- Maven

## 실행 방법

1. **DB 테이블 생성**: 따로 실행하지 않습니다. 앱을 실행하면 Flyway가 `src/main/resources/db/migration/` 의 SQL 파일 중 아직 적용되지 않은 파일을 번호 순서대로 자동 실행합니다.
   더미 데이터가 필요하면 `db/seed/` 의 SQL 파일은 직접 실행합니다.

2. **로컬 설정 파일 생성**: `src/main/resources/application-local.yaml` 을 만들고 본인 DB 정보를 입력합니다.
   이 파일은 `.gitignore` 에 포함되어 있어 각자 만들어야 합니다.

   ```yaml
   spring:
     datasource:
       url: jdbc:oracle:thin:@localhost:1521/XEPDB1
       username: 본인계정
       password: 본인비밀번호
     jpa:
       hibernate:
         ddl-auto: validate   # 테이블은 Flyway(db/migration SQL)로 관리
       show-sql: true
   ```

3. **실행**

   ```bash
   ./mvnw spring-boot:run
   ```

   IntelliJ에서는 `ShoppingmallApplication` 을 실행하면 됩니다. (`local` 프로필이 기본으로 켜져 있습니다)
   실행 후 http://localhost:8080 에 접속합니다.

## ERD

![ERD](docs/쇼핑몰ERD.png)

## 패키지 구조

```
com.example.shoppingmall
├── product/       상품 (PRODUCTINFO)
├── exhibition/    기획전 (PRODUCTGROUPINFO, PRODUCTGROUPPRODUCT)
├── pattern/       기획전 상단 패턴 (PRODUCTPATTERNINFO, PRODUCTPATTERNDETAIL)
└── global/        공통 설정, 예외 처리
```

각 도메인은 `controller / service / repository / entity / dto` 로 나눕니다.

## API 응답과 예외

- **응답**: 목록은 `Result` 로 감싸서 `{ "data": [...] }` 로 반환하고, 단건은 DTO를 그대로 반환합니다.
- **에러 응답**: `{ "code": "...", "message": "..." }` (`ErrorResult`)
- **예외 던지기**: `throw new BusinessException(ErrorCode.XXX)`
  - 에러 코드는 `ErrorCode` 에 `도메인_상황` 형식으로 추가합니다. (예: `EXHIBITION_NOT_FOUND`)
  - 그 외 예외는 500으로 처리되고 내부 메시지는 노출되지 않습니다.
- **화면 에러**: 화면 컨트롤러에서 발생한 예외는 `templates/error/` 의 에러 페이지(`404`, `4xx`, `5xx`)로 보여줍니다.

## 협업 규칙

- 브랜치: `main` ← `develop` ← `feature/*`
- 커밋: `feat: 기획전 목록 조회 추가 (#5)`
- DB 변경 시 기존 SQL을 고치지 않고 `src/main/resources/db/migration/` 에 새 파일을 추가합니다.

자세한 내용은 [컨벤션 문서](docs/convention.md)를 참고하세요.
