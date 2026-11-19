# 12주차 — SOLID 설계 검토

> 수업 주제: SOLID 원칙을 활용한 객체지향 설계 검토 및 코드 개선
> 검토 대상: 11주차까지 구현한 `domain.course`, `domain.student`, `exception`
> 아직 구현 전인 `service`·`repository`·`ui`(이윤채 담당)는 **설계안 기준**으로 검토하고, 구현할 때 지킬 점을 적었습니다.

## 요약

| 원칙 | 판정 | 근거 / 조치 |
|---|---|---|
| S 단일 책임 | ✅ | 과목은 신청 자격·인원, 학생은 학적·이수 기록만 담당 |
| O 개방-폐쇄 | ✅ (이번 주 확인) | 대기 1순위 규칙을 `Course` 수정 없이 `MajorRequired`의 hook 재정의로 추가 |
| L 리스코프 치환 | ✅ | 하위 클래스가 부모의 공통 검사 순서를 바꿀 수 없음 (`final`) |
| I 인터페이스 분리 | ✅ | 대기 기능을 `Waitlistable`로 분리, 교양·전공선택은 구현하지 않음 |
| D 의존성 역전 | ⬜ 서비스 구현 시 적용 | 서비스가 `Repository<T>` 인터페이스에만 의존하도록 설계 (이윤채) |

---

## S — 단일 책임 원칙 (Single Responsibility)

> 클래스는 바뀌어야 할 이유가 하나뿐이어야 한다.

| 클래스 | 책임 | 바뀌는 이유 |
|---|---|---|
| `Course` (와 하위 클래스) | 신청 자격 검사, 정원·신청 인원 관리 | 수강신청 규칙이 바뀔 때 |
| `Student` (와 하위 클래스) | 학적별 최대 학점, 이수 기록 조회 | 학적 제도가 바뀔 때 |
| `EnrollmentContext` | 검사에 필요한 정보(학생 + 이번 학기 신청 과목) 전달 | 검사에 필요한 정보가 늘어날 때 |
| 예외 클래스들 | 오류 종류 구분 | 오류 분류가 바뀔 때 |

**검토 의견**
- 과목이 "이번 학기 신청 목록"을 직접 들고 있지 않습니다. 필요한 정보는 `EnrollmentContext`로 받습니다. 그래서 과목은 **규칙 판단**만, 신청 목록 관리는 이후 서비스가 맡습니다.
- 학생도 신청 목록을 들고 있지 않습니다. 학생↔과목 양방향 참조가 없어서 한쪽만 갱신되는 문제가 생기지 않습니다.

**구현할 때 지킬 점 (서비스·UI)**
- `EnrollmentService`는 흐름(찾기 → 검사 → 등록 → 저장)만 맡고, 자격 판단은 `Course`에 맡깁니다.
- 화면 출력은 `ConsoleView`로 모으고, 서비스 안에서 `System.out`을 쓰지 않습니다.

---

## O — 개방-폐쇄 원칙 (Open-Closed)

> 확장에는 열려 있고, 수정에는 닫혀 있어야 한다.

**이번 주 실제 사례 — 대기 1순위 규칙 추가**

요구사항: "빈자리가 생겨도 대기자가 있으면 대기 1순위만 신청할 수 있다."

| 변경한 곳 | 변경하지 않은 곳 |
|---|---|
| `MajorRequired`에 `checkSeat()`·`onEnrolled()` 재정의 추가 | `Course`, `MajorElective`, `GeneralEd`, `Student` |

`Course`는 11주차에 이미 확장 지점(hook 메소드)을 열어 두었습니다.
```java
// Course — 기본 동작
protected void checkSeat(Student student) { 정원 확인 }
protected void onEnrolled(Student student) { }   // 아무것도 안 함

// MajorRequired — 이번 주에 추가
@Override protected void checkSeat(Student s) { super.checkSeat(s); 대기 1순위인지 확인 }
@Override protected void onEnrolled(Student s) { 대기 명단에서 제거 }
```

**새 과목 유형을 추가할 때**
- `Course`를 상속하고 `checkEligibility()`, `category()`, `getRequirementDescription()`만 구현하면 됩니다.
- 기존 과목 클래스와 공통 검사 코드는 그대로 둡니다.

---

## L — 리스코프 치환 원칙 (Liskov Substitution)

> 부모 타입 자리에 자식 객체를 넣어도 프로그램이 올바르게 동작해야 한다.

- `Course` 변수에 전공필수·전공선택·교양 중 무엇을 넣어도 `validateEnrollment()` → `enroll()` 순서가 똑같이 동작합니다.
- 공통 검사(`validateEligibility`, `validateEnrollment`, `enroll`, `drop`)는 `final`입니다. 자식이 이수 여부·중복 신청·학점 상한 검사를 **빼먹거나 바꿀 수 없습니다.**
- `MajorRequired.checkSeat()`는 `super.checkSeat()`를 먼저 호출하고 조건을 **더할 뿐**입니다. 부모의 정원 검사를 약하게 만들지 않습니다.
- `Student` 하위 클래스는 최대 학점 숫자만 다르고, 부모가 약속한 동작(이수 여부 조회 등)은 그대로입니다.

---

## I — 인터페이스 분리 원칙 (Interface Segregation)

> 쓰지 않는 메소드에 의존하도록 강요하지 않는다.

- 대기 신청은 전공필수만 필요합니다.
  - `Course`에 `joinWaitlist()`를 넣으면 교양·전공선택도 쓸모없는 메소드를 갖게 됩니다.
  - 그래서 `Waitlistable` 인터페이스로 분리하고 `MajorRequired`만 구현했습니다.
- `Waitlistable`의 메소드는 4개(대기 신청·취소·순번·인원)로 대기에 필요한 것만 있습니다.
- 앞으로 만들 `Requirement`(졸업요건), `MenuAction`(메뉴)도 메소드 2~4개짜리 작은 인터페이스로 설계했습니다.

---

## D — 의존성 역전 원칙 (Dependency Inversion)

> 구체 클래스가 아니라 추상(인터페이스)에 의존한다.

**현재 도메인**
- `Course`는 구체 학생 클래스(`RegularStudent` 등)를 모르고, `Student` 추상 타입의 `getMaxCredits()`만 호출합니다.

**구현할 때 지킬 점 (이윤채 담당)**
- `EnrollmentService`·`CourseService`는 `InMemoryRepository`가 아니라 `Repository<T>` 인터페이스 타입으로 저장소를 받습니다(생성자 주입).
- 어떤 구현을 쓸지는 한 곳(`AppConfig` 또는 `Main`)에서 정합니다.
- 이렇게 해 두면 나중에 파일·DB 저장소로 바꾸거나 테스트용 저장소를 넣을 때 서비스 코드를 고치지 않아도 됩니다.

---

## 이번 주 결과

| 항목 | 상태 |
|---|---|
| 대기 1순위 규칙 구현 (`MajorRequired.checkSeat`·`onEnrolled`) | ✅ 윤경화 |
| 대기 신청 조건 수정: 빈자리가 있어도 대기자가 있으면 대기 신청 가능 | ✅ 윤경화 |
| SOLID 검토 문서 | ✅ 윤경화 초안 → 이윤채 검토 |
| `EnrollmentService` 수강신청·취소 (DIP 적용) | ⬜ 이윤채 |
| 11주차 `Repository<T>`, `MenuAction`, `ConsoleApp` | ⬜ 이윤채 |
