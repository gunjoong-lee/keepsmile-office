# Keep Smile Office

Keep Smile 사무용 관리자 웹 애플리케이션입니다. 구급차 예약, 구급차 업체·차량·리뷰, 회원(사용자) 관리를 제공합니다.

## 프로젝트 요약

- **목적**: 구급차 이용 예약 및 업체 관리를 위한 백오피스(관리자) 시스템
- **주요 기능**
  - **예약 관리**: 출발/도착지, 환자 정보, 구급차 업체 배정, 요금·거리·소요시간 예측
  - **구급차 업체 관리**: 업체 등록/수정/목록, 차량 번호 관리, 업체별 리뷰
  - **회원(사용자) 관리**: 사용자 CRUD 및 목록/페이징
  - **Slack 연동**: 알림 발송 (Slack Bot Token 설정)
- **구성**: Spring Boot 기반 WAR 배포, Thymeleaf 뷰, MyBatis, MariaDB

## 기술 스택

| 구분 | 기술 |
|------|------|
| 언어 | Java 17 |
| 프레임워크 | Spring Boot 3.4.4 |
| 뷰 | Thymeleaf |
| DB 접근 | MyBatis, Spring Data JPA |
| DB | MariaDB |
| 빌드 | Maven |
| 패키징 | WAR (Tomcat provided) |
| 기타 | Lombok, Slack API Client, JSON |

## 프로젝트 구조

```
keepsmileoffice/
├── src/main/java/life/keepsmile/office/
│   ├── bean/          # 도메인·DTO (Reservations, AmbulanceCompany, Users 등)
│   ├── config/        # 페이징(Criteria, PaginationInfo), WebMvc 설정
│   ├── controller/    # Admin(홈/로그인/예약/업체/회원), API(예약/회원)
│   ├── interceptor/   # 세션 인터셉터
│   ├── mapper/        # MyBatis 매퍼
│   ├── service/       # 비즈니스 로직
│   ├── serviceImpl/   # 서비스 구현 (예약, 업체, 차량, 리뷰, Slack, 사용자)
│   └── utils/         # 유틸
├── src/main/resources/
│   ├── application*.yml   # 프로파일: local, dev, prod
│   ├── sql/               # MyBatis XML (reservations, users, ambulance_company 등)
│   ├── static/css/        # admin 스타일
│   └── templates/         # Thymeleaf (home, login, reservations, users, ambulance-company)
└── pom.xml
```

## 실행 방법

### 요구 사항

- JDK 17
- Maven 3.6+
- MariaDB (설정은 `application-local.yml` 등 프로파일별 yml 참고)

### 로컬 실행

1. DB 설정 후 프로파일 지정하여 실행:
   ```bash
   ./mvnw spring-boot:run -Dspring-boot.run.profiles=local
   ```
2. 브라우저에서 접속 (기본 context-path):
   - `http://localhost:8080/keepsmileoffice/`

### WAR 빌드

```bash
./mvnw clean package
```

생성된 WAR는 `target/keepsmileoffice-0.0.1-SNAPSHOT.war` 이며, Tomcat 등 서블릿 컨테이너에 배포할 수 있습니다.

## 설정

- **프로파일**: `local`, `dev`, `prod` (각각 `application-{profile}.yml` 사용)
- **Context path**: `/keepsmileoffice` (application.yml)
- **Slack**: `application-*.yml`의 `slack.bot.token` 등 설정 후 Slack 알림 사용 가능  
  (토큰은 저장소에 올리지 않고 환경 변수/시크릿으로 관리 권장)

## 라이선스

프로젝트별 라이선스 정책에 따릅니다.
