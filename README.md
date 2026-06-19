# 국가생명윤리정책원 교육시스템 (nibp-edu)

공공기관 교육 신청 / 수강 / 이수증 발급 시스템 백엔드.

---

## 기술 스택

- **Backend**: Spring Boot 2.7.18, eGovFramework 4.3.0, MyBatis
- **DB**: MariaDB
- **Auth**: Spring Security, JWT, Redis
- **기타**: Jasper Reports, Apache POI, JXLS, Thymeleaf
- **Infra**: Docker, Jenkins

---

## 프로젝트 개요

| 항목 | 내용 |
|------|------|
| 기간 | 2025.10 ~ 2026.02 (약 4개월) |
| 팀 구성 | 3인 |
| 도메인 | 교육 신청 / 이수증 발급 / 게시판 / 설문 |

**교육 프로세스**
강의 목록 조회 → 수강 신청 → 수강 → 관리자 출석부 업로드 → 출석 100% 자동 이수증 발급

---

## 요구사항

- Java 11 이상
- Gradle (또는 내장된 gradlew 사용)
- MariaDB
- Redis

---

## 실행 방법

```bash
git clone https://github.com/OhGwonSik/nibp-edu.git
cd nibp-edu

# application.yml.example을 참고하여 application.yml 생성 후 값 입력

./gradlew bootRun
```

---

## 주요 기능

### 게시판 공통 모듈
- 동적 게시판 타입/옵션을 관리자가 코드 수정 없이 생성/관리
- 비회원 비밀글 (세션 5분 유효), 회원/비회원 권한 분리
- 대용량 파일 청크 업로드 (Resumable.js)
- nibp-portal에 그대로 재활용

### 설문 시스템
- 문항 타입별 처리 (객관식/주관식/파일첨부)
- 설문 미리보기, QR코드 생성, IP 기반 중복 참여 방지
- 응답 결과 통계, 응답자별 삭제

### 엑셀 공통 모듈
- JXLS 동적 헤더 생성 (설정 파일 기반 헤더/필드 관리)
- 출석부 엑셀 동적 컬럼 생성/파싱 (강의마다 교육일 수가 달라 동적 처리)

### 강의/이수증
- 강의 신청 / 중복 확인 / 취소
- 출석 100% 자동 이수증 PDF 발급 (Jasper Report)

---

## 트러블슈팅

### 출석부 엑셀 동적 컬럼 처리
- **문제**: 강의마다 교육일 수가 달라 고정 헤더로 처리 불가
- **해결**: eduDate1~N 동적 키로 컬럼 수 파악 후 Apache POI로 동적 생성/파싱

### 설문 중복 참여 IP 암호화 오류
- **문제**: 암호화된 IP 비교 시 불일치 발생
- **해결**: 암호화 방식 통일 후 재수정

### 비회원 QNA 접근 권한 분기
- **문제**: 비회원글/회원글/관리자 권한 처리 복잡
- **해결**: verifyAccessBoardPost에서 단계별 권한 분기 처리

---

## 환경 설정

민감 정보는 `application.yml`에 관리되며 별도 제공되지 않습니다.

`application.yml.example` 파일을 참고하여 환경에 맞게 설정하세요.

```yaml
spring:
  datasource:
    url: jdbc:mariadb://localhost:3306/nibp_edu
    username:
    password:
  redis:
    host: localhost
    port: 6379
  mail:
    host:
    username:
    password:

jwt:
  secret:
```
