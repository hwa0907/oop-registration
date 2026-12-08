# OOP 대학교 수강신청 시스템

> 2026 객체지향프로그래밍 팀 프로젝트 (주제 5: 팀별 자유 주제)
> ✅ 기능 구현 완료 (13주차), 테스트·오류 수정 완료 (14주차). 15주차에 최종 발표를 합니다.
> GitHub: https://github.com/hwa0907/oop-registration

## 1. 프로젝트 개요

| 항목 | 내용 |
|---|---|
| 프로젝트명 | OOP 대학교 수강신청 시스템 |
| 개발 목적 | 과목 조회 → 신청 자격 검증 → 정원·대기 관리 → 졸업요건 집계까지의 수강신청 업무를 객체지향 원리(은닉성·상속성·다형성·추상성)로 설계·구현 |
| 구현 형태 | Java 콘솔 애플리케이션 |

### 주요 기능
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

| 이름 | 역할 | 담당 패키지 | 실제 담당 기능 (PR) |
|---|---|---|---|
| 윤경화 | 팀장 · 도메인 설계 | `domain.course`, `domain.student`, `graduation`, `config` | 과목 3종·학생 3종 추상 클래스와 상속, 대기 인터페이스·대기 1순위 규칙(11·12주차), 졸업요건 계산·장바구니 도메인·샘플 데이터(#3), 대기 1순위 학점 막힘 수정·화면 사용법 통일(#6), 클래스 다이어그램·README·수동 테스트 체크리스트 |
| 이윤채 | 서비스 · 화면 · 테스트 | `service`, `repository`, `ui`, `test` | 저장소(Repository·InMemoryRepository)·메뉴 루프(#1), 수강신청·취소 서비스와 Enrollment(#2), 메뉴 6종·과목 조회·로그인·졸업요건 서비스·장바구니 일괄 신청·자동 테스트(#4), 수동 테스트 발견 문제 수정(#5) |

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
| 13주차 | 졸업요건, 장바구니, 메뉴 연결, 중간 점검 | ✅ |
| 14주차 | 기능 테스트, 오류 수정, 발표 준비 | ✅ |
| 15주차 | 최종 발표, 시연 | ⬜ |

## 5. 프로젝트 폴더 구조

```
src/registration
├── Main.java                 # 진입점: 저장소·서비스·메뉴를 만들어 연결 (구현 선택은 여기 한 곳)
├── config/SampleData.java    # 시연용 과목 12개·학생 4명
├── domain
│   ├── Identifiable.java     # ID를 가진 도메인 객체 규약
│   ├── course/               # Course(추상) ← 전공필수·전공선택·교양, Waitlistable, EnrollmentContext
│   ├── student/              # Student(추상) ← 일반·성적우수·학사경고, Cart, Department
│   └── enrollment/           # Enrollment: 학생과 과목을 잇는 신청 내역
├── graduation                # Requirement(인터페이스) ← 총 학점·이수 구분별·교양 영역, GraduationAudit
├── repository                # Repository<T>(제네릭 인터페이스) ← InMemoryRepository
├── service                   # CourseService(조회·검색), StudentService(로그인),
│                             # EnrollmentService(신청·대기·취소·장바구니 일괄 신청), GraduationService(졸업요건)
├── ui                        # MenuAction(인터페이스), ConsoleApp, InputReader, ConsoleView, StudentSession
│   └── menu/                 # 메뉴 6종: 학생 선택, 과목 조회, 수강신청, 장바구니, 신청 내역·취소, 졸업요건
└── exception                 # RegistrationException ← 세부 예외 4종
test/registration             # 기능 테스트 10개 (외부 라이브러리 없이 main으로 실행)
docs                          # 클래스 다이어그램, SOLID 검토, 수동 테스트 체크리스트
Team01_최종발표자료.pdf         # 최종 발표자료
```

## 6. 실행 방법

**IntelliJ IDEA**
1. File → Open으로 저장소 폴더를 엽니다.
2. `src` 폴더 우클릭 → Mark Directory as → Sources Root, `test` 폴더는 Test Sources Root로 지정합니다.
3. `src/registration/Main.java`를 열고 `main` 옆 ▶ 버튼으로 실행합니다.

**터미널**
```bash
javac -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out registration.Main
```

**사용 흐름**: 학번 입력(예: `20230007` 최유나) → 메인 메뉴에서 번호 선택 → `0` 종료.
샘플 학생 4명과 시연 순서는 [docs/manual-test-checklist.md](docs/manual-test-checklist.md)에 있습니다.

| 메뉴 | 하는 일 |
|---|---|
| 1. 학생 선택(로그인) | 다른 학생으로 바꾸기 |
| 2. 개설 과목 조회 | 전체 / 이수 구분별 / 검색어(과목명·코드·교수명) |
| 3. 수강신청 | 과목 코드로 신청, 정원이 찬 전공필수는 대기 신청 |
| 4. 장바구니 | 담기·빼기·일괄 신청 (실패한 과목은 이유와 함께 남음) |
| 5. 신청 내역·취소 | 신청 과목·대기 순번 확인, 과목 코드로 취소 |
| 6. 졸업요건 확인 | 요건별 이수 학점 → 이번 학기 포함 예상치 |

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
- 서비스는 저장소를 `Repository` 인터페이스로만 받고, 어떤 구현을 쓸지는 `Main` 한 곳에서 정합니다(의존성 역전 원칙).
- 졸업요건 계산은 `GraduationAudit`, 과목 코드 → 과목 변환은 `GraduationService`가 나눠 맡습니다(단일 책임 원칙).
- 대기 중인 과목의 학점은 미리 잡아 둡니다. 대기 1순위가 그사이 학점을 다 채워 빈자리를 막는 일이 없게 하기 위해서입니다.
- 졸업 기준은 실제 학칙처럼 총 130학점 · 전공필수 12 · 전공선택 9 · 교양 4영역입니다. 샘플 학생은 2~3학년이라 "부족"으로 나오는 것이 정상입니다.
- 시간표 충돌 검사와 대기 자동 배정은 범위에서 뺐습니다. 자리가 나면 대기 1순위 학생이 직접 신청합니다.

## 8. 생성형 AI 활용
| 항목 | 내용 |
|---|---|
| 사용 도구 | Claude Code (Anthropic Claude) |
| 활용 수준 | **3단계** (주요 기능과 클래스 구조 생성에 적극 활용). 코드·테스트·문서 초안의 대부분을 Claude Code로 생성했습니다. 팀은 주제·규칙·설계 방향을 정하고, 서로의 PR을 검토하고, 직접 실행·테스트로 확인한 뒤 병합했습니다. |
| 주요 프롬프트 (요지) | 설계: 과목 종류마다 신청 규칙이, 학적마다 최대 학점이 다른 수강신청 시스템을 상속·다형성으로 설계 / 검토: "팀원 PR 검토해 줘", "오류가 뭐 있는지도 찾아줘" / 테스트: "수동 테스트 체크리스트 만들어 줘", "체크리스트 직접 돌려 줘" / 수정: "졸업 기준은 130학점 유지하고 찾은 문제 고쳐 줘" |
| 주요 활용 내용 | 과제 안내문 분석, 주제·기능 정의, 클래스 설계와 다이어그램, 도메인·서비스·화면 코드와 테스트·문서 초안 생성, PR 코드 검토, 수동 테스트 체크리스트 작성 |
| 팀이 결정한 부분 | 주제 변경(영화관 → 수강신청), 개발 환경(Java + IntelliJ), 역할 분담, 과목 유형별 신청 규칙, 대기 1순위 규칙, 졸업 기준(130학점 유지), 범위에서 뺄 기능(시간표 충돌, 대기 자동 배정) |
| 팀이 검토·수정한 부분 | PR 검토와 수동 테스트로 찾아 고친 문제: 입력이 끝나면 로그인 화면이 무한 반복, 소문자 과목 코드를 못 찾음, 빈 과목 코드의 어색한 오류 문구, 신청 내역에서 `0`으로 못 돌아감, 대기 1순위가 학점을 다 채우면 빈자리가 계속 막힘, 이미 대기 중일 때 오류가 두 번 나옴, 과목 조회에 돌아가기가 없음. AI가 만든 코드는 모두 자동 테스트와 직접 실행으로 확인했습니다. |

## 9. 기능 테스트 결과

`test/registration` 아래 테스트 클래스를 각각 실행합니다(IntelliJ에서 `main` 옆 ▶). 실패가 있으면 종료 코드 1로 끝납니다.
터미널에서 한 번에 돌리려면:

```bash
javac -encoding UTF-8 -d out $(find src test -name '*.java')
for t in $(cd test && find . -name '*Test.java' | sed 's|^\./||;s|\.java$||;s|/|.|g'); do echo "$t: $(java -cp out $t | tail -1)"; done
```

| 테스트 | 확인 내용 | 결과 (14주차) |
|---|---|---|
| `repository/InMemoryRepositoryTest` | 저장·조회·교체·삭제, 제네릭 | 10 / 10 통과 |
| `service/EnrollmentServiceTest` | 신청 규칙, 학점 상한, 대기·1순위, 대기 학점 미리 잡기, 취소, 소문자·빈 코드 | 35 / 35 통과 |
| `service/CourseServiceTest` | 전체·이수 구분별·검색어 조회, 빈 코드 안내 | 11 / 11 통과 |
| `service/CartEnrollmentTest` | 장바구니 담기·빼기, 일괄 신청 (실패 과목만 남김) | 19 / 19 통과 |
| `service/GraduationServiceTest` | 이수 과목 + 이번 학기 신청 과목으로 졸업요건 계산 | 8 / 8 통과 |
| `graduation/GraduationAuditTest` | 요건 3종 계산, 이수/예상치 분리 | 12 / 12 통과 |
| `domain/student/CartTest` | 담기·빼기·중복·최대 10과목·수정 불가 | 10 / 10 통과 |
| `config/SampleDataTest` | 샘플 데이터 개수·중복·시연 조건 | 10 / 10 통과 |
| `ui/ConsoleAppTest` | 입력이 끝나면(Ctrl+D) 어느 화면에서든 정상 종료 | 5 / 5 통과 |
| `AppFlowTest` | 로그인부터 신청·대기·장바구니·졸업요건까지 전체 흐름, 0으로 돌아가기 | 17 / 17 통과 |
| **합계** | | **137 / 137 통과** |

**주요 기능별 실행 결과** (수동 테스트, 2026-12-08 최종 코드 기준)

| 기능 | 입력 예 | 예상 결과 | 실제 결과 |
|---|---|---|---|
| 로그인 | `20230007` / 없는 학번 `99999999` | 환영 메시지 / "학번 … 학생이 없습니다." 후 다시 입력 | 예상과 같음 ✅ |
| 과목 조회 | 전체 / 전공선택 / 검색어 `cs2` | 12과목 / 3과목 / CS201·CS202 | 예상과 같음 ✅ |
| 수강신청 | 최유나 `CS201` | "객체지향프로그래밍 신청 완료 (3/18학점)" | 예상과 같음 ✅ |
| 신청 자격 | 김민준 `CS301` / 박지훈 `CS310` | 선수과목 미이수 / 학과 제한 오류 | 예상과 같음 ✅ |
| 학점 상한 | 박지훈(12학점) 11학점 상태에서 3학점 신청 | "(현재 11 + 3학점 > 최대 12학점)" | 예상과 같음 ✅ |
| 정원 마감·대기 | 정원 2/2인 `CS201` → `y` | 정원 마감 안내 → "대기 1번으로 신청했습니다." | 예상과 같음 ✅ |
| 대기 1순위 | 취소 후 1순위가 아닌 학생 신청 | "대기 1순위만 신청할 수 있습니다." | 예상과 같음 ✅ |
| 장바구니 | GE102(이수함)·GE401 일괄 신청 | GE102 실패(이유 표시)·GE401 성공, GE102만 남음 | 예상과 같음 ✅ |
| 신청 내역·취소 | `CS201` 취소 | 취소 + 대기 1순위 안내 | 예상과 같음 ✅ |
| 졸업요건 | `6` | 요건 4줄, 이수 → 이번 학기 포함 / 기준 | 예상과 같음 ✅ |
| 잘못된 입력 | `abc`, `9`, 빈 엔터, Ctrl+D | 다시 입력 요청 / 정상 종료 | 예상과 같음 ✅ |

실제 실행으로 확인하는 수동 테스트는 [docs/manual-test-checklist.md](docs/manual-test-checklist.md)에 정리했습니다. 시나리오 A~F(기대 문구 59개)와 14주차 수정 확인 G를 실행해 모두 확인했고, 발견한 문제 6건은 14주차에 모두 고쳤습니다.

## 10. 객체지향 설계 개선 내용

SOLID 검토 전체 내용은 [docs/week12-solid-review.md](docs/week12-solid-review.md)를 보세요.

| 주차 | 변경 전 | 변경 후 | 이유 |
|---|---|---|---|
| 12 | 전공필수는 대기 명단만 있고, 자리가 나면 누구나 신청 가능 | `MajorRequired`가 `checkSeat()`·`onEnrolled()`를 재정의해 대기 1순위만 신청 가능, 신청 시 대기 명단에서 제거 | 대기 순서를 지키기 위해. `Course`는 수정하지 않고 hook 재정의로만 추가 (OCP) |
| 12 | 정원이 차 있을 때만 대기 신청 가능 | 빈자리가 있어도 대기자가 남아 있으면 대기 신청 가능 | 1순위 규칙과 함께 쓰면, 대기자가 있을 때 다른 학생이 신청도 대기도 못 하는 문제가 생김 |
| 13 | 설계안에서는 `GraduationService` 하나가 저장소 조회와 요건 계산을 모두 맡음 | 계산은 `graduation.GraduationAudit`(저장소 모름), 코드 → 과목 변환은 `service.GraduationService`로 분리 | 단일 책임. 졸업요건 계산을 저장소 없이 단독 테스트할 수 있음 |
| 13 | 입력이 끝나면(Ctrl+D) `NoSuchElementException`으로 멈추거나 로그인 화면이 무한 반복 | `InputReader`가 `EndOfInputException`을 던지고 `ConsoleApp`이 받아 정상 종료 | 입력 종료는 업무 오류(`RegistrationException`)가 아니라 종료 신호라서 따로 구분 |
| 13 | 과목 코드를 대소문자 그대로 비교해 `cs201`은 못 찾음 | 서비스에서 `trim().toUpperCase()` 후 조회 | 사용자 입력 실수에도 동작하도록 |
| 14 | 대기 신청할 때만 학점을 검사해서, 대기 1순위가 그 뒤 학점을 다 채우면 자리가 나도 신청 못 하고 다른 학생도 막힘 | 신청·대기 검사 때 대기 중인 다른 과목 학점도 더함 (`EnrollmentService.contextFor`). 초과 메시지에 "대기 중인 과목 n학점 포함" 표시 | 1순위 규칙(12주차)과 학점 상한이 부딪히는 경우를 막기 위해. `Course`의 검사 코드는 그대로 두고 서비스가 넘기는 정보만 바꿈 |
| 14 | 빈 과목 코드에 "과목 코드 을(를) 찾을 수 없습니다.", 화면마다 돌아가는 방법이 다름 | "과목 코드를 입력하세요." 안내, 신청 내역·과목 조회에서도 `0`으로 돌아가기, 이미 대기 중이면 다시 묻지 않음 | 수동 테스트에서 발견. 화면 사용법을 통일 |
