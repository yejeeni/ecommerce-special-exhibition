# 협업 컨벤션

## 브랜치

| 브랜치 | 용도 |
|---|---|
| `main` | 배포(제출) 버전. `develop` 에서 PR로만 머지 |
| `develop` | 개발 통합 브랜치. 작업 브랜치에서 PR로만 머지 |
| `feature/기능명` | 기능 개발 (예: `feature/exhibition-list`) |
| `fix/버그명` | 버그 수정 (예: `fix/cart-quantity`) |
| `chore/작업명` | 설정, 빌드 등 기타 작업 |

**작업 순서**

1. `develop` 을 최신으로 pull
2. `develop` 에서 작업 브랜치 생성
3. 작업 후 push, `develop` 으로 PR
4. 상대방 리뷰 후 머지, 작업 브랜치 삭제

## 커밋 메시지

```
타입: 제목 (#이슈번호)

본문 (선택: 무엇을, 왜 바꿨는지)
```

| 타입 | 용도 |
|---|---|
| `feat` | 새 기능 |
| `fix` | 버그 수정 |
| `refactor` | 동작 변화 없는 코드 개선 |
| `db` | 스키마, SQL 변경 |
| `docs` | 문서 |
| `test` | 테스트 |
| `chore` | 빌드, 설정, 의존성 등 |

- 제목은 한국어로 50자 이내, 마침표 없이 씁니다.
- 커밋 하나에는 변경 하나만 담습니다.

## 이슈와 PR

- 작업 전에 이슈를 만들고, 브랜치와 PR에 이슈 번호를 연결합니다.
- PR 본문에 `close #이슈번호` 를 적으면 머지 시 이슈가 자동으로 닫힙니다.
- PR은 상대방이 리뷰하고 머지합니다.

## DB 변경

- 테이블은 Flyway로 관리합니다. SQL 파일은 `src/main/resources/db/migration/` 에 두고, 앱 실행 시 아직 적용되지 않은 파일이 자동 실행됩니다.
- 이미 올라간 `db/migration/` 파일은 수정하지 않습니다. (수정하면 체크섬이 달라져 앱이 실행되지 않습니다.)
- 변경 사항은 다음 번호로 새 파일을 추가합니다. 예: `V003__alter_productinfo_add_stock.sql`
- SQL을 직접 실행할 필요는 없습니다. PR에는 어떤 DB 변경인지만 적습니다.

## 코드

- 패키지는 도메인별로 나눕니다: `product`, `group`, `pattern`, `global`
- 도메인 안에서 `controller / service / repository / entity / dto` 로 나눕니다.
- Entity를 Controller에서 직접 반환하지 않고 DTO로 변환합니다.

## Controller와 URL

**URL**

```
페이지: /(admin/)[도메인]/...
JSON:   /api/(admin/)[도메인]/...
```

- JSON 응답이면 맨 앞에 `/api` 를 붙입니다. (페이지와 JSON을 앞에서 바로 구분)
- 관리자 기능이면 `/admin` 을 붙이고, 사용자 기능은 붙이지 않습니다.
- `.do` 같은 접미사는 붙이지 않습니다.
- 공통 경로는 클래스 위 `@RequestMapping` 에 적습니다.

**클래스 이름**

```
[Admin] + [도메인] + [Api] + Controller
```

| 클래스 | 애너테이션 | URL |
|---|---|---|
| `AdminPatternController` | `@Controller` (페이지) | `/admin/pattern` |
| `AdminPatternApiController` | `@RestController` (JSON) | `/api/admin/pattern` |
| `PatternController` | `@Controller` (페이지) | `/pattern` |
| `PatternApiController` | `@RestController` (JSON) | `/api/pattern` |

- 관리자와 사용자, 페이지와 JSON을 각각 다른 Controller로 나눕니다.
- 이름에 `Api` 가 있으면 `@RestController`, 없으면 `@Controller` 를 붙입니다.

**페이지 반환값**

- 템플릿 경로의 접두사(`classpath:/templates/`)와 접미사(`.html`)는 스프링 부트가 기본으로 붙여 주므로 따로 설정하지 않습니다.

```java
return "admin/pattern/patternRegister"; // templates/admin/pattern/patternRegister.html
```

## JPA Entity

- 필드명은 읽기 쉬운 Java 이름으로 짓고, DB 이름은 `@Table`, `@Column` 으로 연결합니다.
- `@Table`, `@Column` 의 이름은 **DB 그대로 대문자**로 적습니다.
  (`"prdIdx"` 처럼 대소문자를 섞으면 `PRD_IDX` 로 변환되어 컬럼을 찾지 못합니다)
- PK는 `@GeneratedValue(strategy = GenerationType.IDENTITY)` 를 사용합니다.
- 노출 여부 컬럼(`*VIEW`, `NUMBER(1)`)은 `Boolean` 으로 받습니다.

```java
@Entity
@Table(name = "PRODUCTINFO")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PRDIDX")
    private Long id;

    @Column(name = "PRDNAME", nullable = false)
    private String name;

    @Column(name = "PRDVIEW")
    private Boolean visible;
}
```
- DB 접속 정보 등 민감한 값은 `application-local.yaml` 에만 두고 커밋하지 않습니다.
