# OOP 대학교 수강신청 시스템

> 2026 객체지향프로그래밍 팀 프로젝트 (주제 5: 팀별 자유 주제)
> 🚧 개발 중입니다. 진행 상황은 아래 "개발 일정"을 보세요.

## 1. 프로젝트 개요

| 항목 | 내용 |
|---|---|
| 프로젝트명 | OOP 대학교 수강신청 시스템 |
| 개발 목적 | 과목 조회 → 신청 자격 검증 → 정원·대기 관리 → 졸업요건 집계까지의 수강신청 업무를 객체지향 원리(은닉성·상속성·다형성·추상성)로 설계·구현 |
| 구현 형태 | Java 콘솔 애플리케이션 |

### 구현할 주요 기능
1. 학생 선택(로그인): 학적(일반·성적우수·학사경고)별 최대 신청 학점 18 / 21 / 12
2. 개설 과목 조회: 전체 / 이수 구분별 / 검색어
3. 수강신청: 과목 유형별 신청 자격 검사
4. 대기 신청: 정원이 찬 전공필수 과목, 대기 1순위 우선
5. 장바구니: 담아 두었다가 일괄 신청
6. 신청 내역·취소
7. 졸업요건 확인

### 과목 유형별 신청 규칙
| 과목 유형 | 신청 자격 | 대기 신청 |
|---|---|---|
| 전공필수 | 선수과목을 모두 이수 | 가능 |
| 전공선택 | 개설 학과 학생 + 지정 학년 이상 | 불가 |
| 교양 | 한 학기에 같은 영역은 1과목만 | 불가 |

## 2. 팀 구성

| 이름 | 역할 | 담당 패키지 |
|---|---|---|
| 윤경화 | 팀장 · 도메인 설계 | `domain.course`, `domain.student`, `graduation` |
| 이윤채 | 서비스 · 화면 · 테스트 | `service`, `repository`, `ui`, `test` |

## 3. 개발 환경

| 항목 | 내용 |
|---|---|
| 언어 | Java 17 이상 (JDK 21 권장) |
| 개발 도구 | IntelliJ IDEA |
| 외부 라이브러리 | 없음 |
| 파일 인코딩 | UTF-8 |

## 4. 개발 일정

| 주차 | 할 일 | 상태 |
|---|---|---|
| 9주차 | 팀 구성, 주제 선정, 핵심 기능 정의 | ✅ |
| 10주차 | 개발 환경 결정, 기본 클래스 | ✅ |
| 11주차 | 클래스 다이어그램, 상속·추상 클래스·인터페이스 적용 | ✅ |
| 12주차 | SOLID 설계 검토·개선, 수강신청·취소·대기 구현 | ✅ |
| 13주차 | 졸업요건, 장바구니, 메뉴 연결, 중간 점검 | 🔨 졸업요건·장바구니 도메인·샘플 데이터 완료 / 서비스 연결·메뉴 남음 |
| 14주차 | 기능 테스트, 오류 수정, 발표 준비 | ⬜ |
| 15주차 | 최종 발표, 시연 | ⬜ |

## 5. 프로젝트 폴더 구조 (현재)

```
src/registration
├── Main.java                 # 진입점 (메뉴 연결은 13주차)
├── config/SampleData.java    # 시연용 과목 12개·학생 4명
├── domain
│   ├── Identifiable.java     # ID를 가진 도메인 객체 규약
│   ├── course/               # Course(추상) ← 전공필수·전공선택·교양, Waitlistable, EnrollmentContext
│   ├── student/              # Student(추상) ← 일반·성적우수·학사경고, Cart, Department
│   └── enrollment/           # Enrollment: 학생과 과목을 잇는 신청 내역
├── graduation                # Requirement(인터페이스) ← 총 학점·이수 구분별·교양 영역, GraduationAudit
├── repository                # Repository<T>(제네릭 인터페이스) ← InMemoryRepository
├── service                   # EnrollmentService: 수강신청·대기·취소
├── ui                        # MenuAction(인터페이스), ConsoleApp, InputReader, ConsoleView
└── exception                 # RegistrationException ← 세부 예외 4종
test/registration             # 기능 테스트 (외부 라이브러리 없이 main으로 실행)
docs                          # 클래스 다이어그램, SOLID 검토
```

## 6. 실행 방법
TODO: 메인 메뉴 구현 후 작성 (이윤채 담당)

## 7. OOP 적용 내용

클래스 다이어그램: [docs/class-diagram.md](docs/class-diagram.md) · SOLID 검토: [docs/week12-solid-review.md](docs/week12-solid-review.md)

| 원리 | 적용 위치 | 설계 이유 |
|---|---|---|
| 은닉성 | `Course.enrolledCount`(신청 인원), `MajorRequired.waitlist`(대기 명단), `Student.completedCourseCodes`(이수 기록), `Cart`(장바구니)는 `private`이고 `enroll()`·`drop()`·`joinWaitlist()`·`add()` 같은 메소드로만 바뀜. 목록은 수정 불가 복사본으로만 공개 | 정원 초과, 대기 순서 꼬임, 이수 기록 변조를 객체 스스로 막기 위해 |
| 상속성 | `Course` → `MajorRequired`·`MajorElective`·`GeneralEd` / `Student` → `RegularStudent`·`HonorStudent`·`ProbationStudent` / `RegistrationException` → 세부 예외 4종 | 공통 상태와 검사 순서는 부모 한 곳에, 유형별 차이만 자식에 |
| 다형성 | `Course.validateEligibility()`가 `checkEligibility()`(과목별 규칙)와 `student.getMaxCredits()`(학적별 학점)를 호출 / `GraduationAudit`이 `Requirement` 목록을 돌며 `calculateEarned()` / `ConsoleApp`이 `MenuAction.execute()` | 서비스·메뉴 코드에 `if (전필) … else if (교양)` 분기가 없도록 |
| 추상성 | 추상 클래스 `Course`·`Student`(템플릿 메소드 `validateEligibility()`는 `final`), 인터페이스 `Waitlistable`·`Requirement`·`Repository<T>`·`MenuAction`·`Identifiable` | 필드·공통 코드를 물려줘야 하면 추상 클래스, 기능 약속만 필요하면 인터페이스 |

**설계 결정**
- 학생과 과목이 서로를 목록으로 들고 있지 않고, 연결은 `Enrollment`가 담당합니다(양방향 불일치 방지).
- 대기 기능은 전공필수에만 필요해서 `Waitlistable`로 분리했습니다(인터페이스 분리 원칙).
- 서비스는 저장소를 `Repository` 인터페이스로만 받습니다(의존성 역전 원칙).
- 시간표 충돌 검사와 대기 자동 배정은 범위에서 뺐습니다.

## 8. 생성형 AI 활용
| 항목 | 내용 |
|---|---|
| 사용 도구 | Claude Code (Anthropic Claude) |
| 활용 수준 | TODO (팀이 정해서 기입) |
| 주요 활용 내용 | 과제 안내문 분석, 주제·기능 정의, 클래스 설계와 다이어그램, 도메인 코드·테스트·문서 초안 생성, 팀원 PR 코드 검토 |
| 팀이 검토·수정한 부분 | TODO |

## 9. 기능 테스트 결과

`test/registration` 아래 테스트 클래스를 각각 실행합니다(IntelliJ에서 `main` 옆 ▶). 최종 결과는 14주차에 다시 정리합니다.

| 테스트 | 확인 내용 | 결과 (13주차 중간) |
|---|---|---|
| `repository/InMemoryRepositoryTest` | 저장·조회·교체·삭제, 제네릭 | 10 / 10 통과 |
| `service/EnrollmentServiceTest` (PR #2) | 신청 규칙, 학점 상한, 대기·1순위, 취소 | 27 / 27 통과 |
| `graduation/GraduationAuditTest` | 요건 3종 계산, 이수/예상치 분리 | 12 / 12 통과 |
| `domain/student/CartTest` | 담기·빼기·중복·최대 10과목·수정 불가 | 10 / 10 통과 |
| `config/SampleDataTest` | 샘플 데이터 개수·중복·시연 조건 | 10 / 10 통과 |

## 10. 객체지향 설계 개선 내용

SOLID 검토 전체 내용은 [docs/week12-solid-review.md](docs/week12-solid-review.md)를 보세요.

| 주차 | 변경 전 | 변경 후 | 이유 |
|---|---|---|---|
| 12 | 전공필수는 대기 명단만 있고, 자리가 나면 누구나 신청 가능 | `MajorRequired`가 `checkSeat()`·`onEnrolled()`를 재정의해 대기 1순위만 신청 가능, 신청 시 대기 명단에서 제거 | 대기 순서를 지키기 위해. `Course`는 수정하지 않고 hook 재정의로만 추가 (OCP) |
| 12 | 정원이 차 있을 때만 대기 신청 가능 | 빈자리가 있어도 대기자가 남아 있으면 대기 신청 가능 | 1순위 규칙과 함께 쓰면, 대기자가 있을 때 다른 학생이 신청도 대기도 못 하는 문제가 생김 |
