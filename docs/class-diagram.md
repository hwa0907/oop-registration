# 클래스 다이어그램

> 11주차에 설계안으로 작성하고, 13주차에 **실제 코드에 맞춰 갱신**했습니다.
>
> | 상태 | 패키지·클래스 | 담당 |
> |---|---|---|
> | ✅ 구현 | `domain.course`(Course, 전필·전선·교양, Waitlistable, EnrollmentContext), `domain.student`(Student, 학적 3종, Cart), `graduation`(Requirement 3종, GraduationAudit), `config`(SampleData), `exception` | 윤경화 |
> | ✅ 구현 | `repository`(Repository\<T\>, InMemoryRepository), `ui`(MenuAction, ConsoleApp, InputReader, ConsoleView), `service`(EnrollmentService), `domain.enrollment`(Enrollment) | 이윤채 |
> | ⬜ 예정 (13주차) | 장바구니 일괄 신청·졸업요건 연결(서비스), 과목 조회, 메뉴 6종(`LoginMenu` 등) | 이윤채 |
>
> GitHub나 IntelliJ의 Markdown 미리보기에서 그림으로 보입니다.

## 표기법

| 표기 | 의미 | 예 |
|---|---|---|
| `<|--` 실선 + 빈 삼각형 | 상속 (extends) | `Course <|-- MajorRequired` |
| `<|..` 점선 + 빈 삼각형 | 인터페이스 구현 (implements) | `Waitlistable <|.. MajorRequired` |
| `*--` 채운 마름모 | 합성: 전체가 부분을 소유, 생명주기를 같이함 | `Student *-- Cart` |
| `o--` 빈 마름모 | 집합: 목록으로 보유하지만 따로 존재 가능 | `ConsoleApp o-- MenuAction` |
| `-->` 실선 화살표 | 연관: 필드로 참조 | `Enrollment --> Course` |
| `..>` 점선 화살표 | 의존: 메소드 안에서 잠깐 사용 | `Course ..> EnrollmentContext` |
| `+` / `-` / `#` | public / private / protected | |
| 메소드 뒤 `*` | 추상 메소드 (하위 클래스가 반드시 구현) | `checkEligibility()*` |
| 밑줄(또는 `$`) | static | `MAX_WAITLIST` |

---

## 1. 전체 구조 (패키지와 계층)

요청은 화면(ui) → 서비스(service) → 도메인(domain)으로 흐르고, 저장은 저장소(repository) 인터페이스를 통해서만 합니다.

```mermaid
flowchart TB
    Main["Main<br/>(진입점)"] --> Config["config<br/>SampleData: 샘플 과목·학생"]
    Main --> UI
    subgraph UI["ui — 화면"]
        ConsoleApp --> Menus["MenuAction 구현 6종<br/>(13주차 예정)"]
    end
    subgraph SVC["service — 흐름 조율"]
        EnrollmentService
    end
    subgraph DOM["domain — 업무 규칙"]
        Course["course<br/>Course · Waitlistable"]
        Student["student<br/>Student · Cart"]
        Enroll["enrollment<br/>Enrollment"]
    end
    Grad["graduation<br/>Requirement · GraduationAudit"]
    Repo["repository<br/>Repository&lt;T&gt;"]
    Exc["exception<br/>RegistrationException"]

    Menus --> SVC
    SVC --> DOM
    SVC -.13주차 연결.-> Grad
    SVC --> Repo
    DOM -.던짐.-> Exc
```

---

## 2. 도메인 — 과목과 학생 (핵심)

```mermaid
classDiagram
    direction TB

    class Identifiable {
        <<interface>>
        +getId() String
    }

    class Course {
        <<abstract>>
        -String code
        -String name
        -String professor
        -int credits
        -int capacity
        -int enrolledCount
        +validateEligibility(EnrollmentContext ctx) void
        +validateEnrollment(EnrollmentContext ctx) void
        #checkEligibility(EnrollmentContext ctx)* void
        +category()* CourseCategory
        +getRequirementDescription()* String
        #checkSeat(Student s) void
        +enroll(Student s) void
        #onEnrolled(Student s) void
        +drop() void
        +isFull() boolean
        +getSeatStatus() String
    }

    class MajorRequired {
        +int MAX_WAITLIST$
        -List~String~ prerequisiteCodes
        -List~String~ waitlist
        #checkEligibility(EnrollmentContext ctx) void
        #checkSeat(Student s) void
        #onEnrolled(Student s) void
        +joinWaitlist(Student s) int
        +leaveWaitlist(Student s) void
        +getWaitlistPosition(Student s) int
        +getWaitlistSize() int
        +getSeatStatus() String
    }

    class MajorElective {
        -Department department
        -int minYear
        #checkEligibility(EnrollmentContext ctx) void
    }

    class GeneralEd {
        -GeneralArea area
        #checkEligibility(EnrollmentContext ctx) void
        +getArea() GeneralArea
    }

    class Waitlistable {
        <<interface>>
        +joinWaitlist(Student s) int
        +leaveWaitlist(Student s) void
        +getWaitlistPosition(Student s) int
        +getWaitlistSize() int
    }

    class EnrollmentContext {
        <<record>>
        Student student
        List~Course~ currentCourses
        +currentCredits() int
        +isEnrolled(String code) boolean
    }

    class CourseCategory {
        <<enumeration>>
        MAJOR_REQUIRED
        MAJOR_ELECTIVE
        GENERAL_EDUCATION
    }

    class GeneralArea {
        <<enumeration>>
        HUMANITIES
        SOCIAL
        NATURAL
        LANGUAGE
    }

    class Student {
        <<abstract>>
        -String id
        -String name
        -Department department
        -int year
        -Set~String~ completedCourseCodes
        -Cart cart
        +getMaxCredits()* int
        +getStatusName()* String
        +hasCompleted(String code) boolean
        +getCompletedCourseCodes() Set~String~
        +getCart() Cart
    }

    class RegularStudent {
        +getMaxCredits() int
    }
    class HonorStudent {
        +getMaxCredits() int
    }
    class ProbationStudent {
        +getMaxCredits() int
    }

    class Cart {
        +int MAX_SIZE$
        -Set~String~ courseCodes
        +add(String code) void
        +remove(String code) void
        +contains(String code) boolean
        +getCourseCodes() List~String~
    }

    class Department {
        <<enumeration>>
        COMPUTER
        BUSINESS
    }

    class Enrollment {
        -String id
        -Student student
        -Course course
        +idOf(String studentId, String courseCode)$ String
    }

    Identifiable <|.. Course
    Identifiable <|.. Student
    Identifiable <|.. Enrollment

    Course <|-- MajorRequired
    Course <|-- MajorElective
    Course <|-- GeneralEd
    Waitlistable <|.. MajorRequired

    Student <|-- RegularStudent
    Student <|-- HonorStudent
    Student <|-- ProbationStudent
    Student *-- Cart

    Course ..> EnrollmentContext
    EnrollmentContext --> Student
    Course ..> CourseCategory
    GeneralEd --> GeneralArea
    MajorElective --> Department
    Student --> Department

    Enrollment --> Student
    Enrollment --> Course
```

**읽는 법**
- `Course`와 `Student`는 **추상 클래스**라서 직접 객체를 만들 수 없습니다. 반드시 하위 클래스(전필·전선·교양 / 일반·성적우수·학사경고)로 만듭니다.
- `*`가 붙은 메소드(`checkEligibility`, `category`, `getMaxCredits` 등)는 하위 클래스마다 다르게 구현합니다. 이 부분이 **다형성**이 일어나는 곳입니다.
- `Waitlistable`은 `MajorRequired`만 구현합니다. 대기 기능이 모든 과목에 필요하지 않기 때문입니다.
- 학생과 과목은 서로를 직접 들고 있지 않습니다. 둘을 잇는 것은 `Enrollment`(신청 내역)입니다.

---

## 3. 졸업요건

```mermaid
classDiagram
    direction LR
    class Requirement {
        <<interface>>
        +getName() String
        +getUnit() String
        +getRequired() int
        +calculateEarned(List~Course~ courses) int
    }
    class TotalCreditRequirement {
        -int required
    }
    class CategoryCreditRequirement {
        -CourseCategory category
        -int required
    }
    class GeneralAreaRequirement {
        -Set~GeneralArea~ areas
    }
    class RequirementStatus {
        <<record>>
        String name
        int required
        int earned
        int expected
        +isSatisfied() boolean
        +isExpectedToSatisfy() boolean
    }
    class GraduationAudit {
        -List~Requirement~ requirements
        +audit(List~Course~ completed, List~Course~ current) List~RequirementStatus~
    }

    Requirement <|.. TotalCreditRequirement
    Requirement <|.. CategoryCreditRequirement
    Requirement <|.. GeneralAreaRequirement
    GraduationAudit o-- Requirement
    GraduationAudit ..> RequirementStatus
```

- 설계안의 `GraduationService`를 **`GraduationAudit`(graduation 패키지)**으로 바꿨습니다. 과목 코드 → `Course` 변환처럼 저장소가 필요한 일은 서비스가 맡고, `GraduationAudit`은 **계산만** 합니다(단일 책임). 서비스에서 `audit(이수 과목, 이번 학기 신청 과목)`을 호출합니다.

---

## 4. 서비스와 저장소

```mermaid
classDiagram
    direction LR
    class Repository~T~ {
        <<interface>>
        +save(T entity) T
        +findById(String id) Optional~T~
        +findAll() List~T~
        +delete(String id) void
    }
    class InMemoryRepository~T~ {
        -Map~String,T~ store
    }
    class EnrollmentService {
        -Repository~Course~ courseRepository
        -Repository~Enrollment~ enrollmentRepository
        +enroll(Student s, String code) Enrollment
        +joinWaitlist(Student s, String code) int
        +cancel(Student s, String code) String
        +getEnrolledCourses(Student s) List~Course~
        +getWaitlistedCourses(Student s) List~Course~
    }

    Repository <|.. InMemoryRepository
    EnrollmentService --> Repository
    EnrollmentService ..> Course : validateEnrollment / enroll
    EnrollmentService ..> Enrollment
```

- `InMemoryRepository.delete()`는 없는 ID면 `NotFoundException`, `findAll()`은 수정 불가 목록을 돌려줍니다.
- 13주차 예정: 장바구니 일괄 신청(`Cart`를 돌며 `enroll()`), 졸업요건 조회(`GraduationAudit` 호출), 과목 조회·검색

---

## 5. 화면(UI)

```mermaid
classDiagram
    direction LR
    class MenuAction {
        <<interface>>
        +getTitle() String
        +execute() void
    }
    class ConsoleApp {
        -InputReader input
        -ConsoleView view
        -MenuAction login
        -List~MenuAction~ menus
        +addMenu(MenuAction menu) void
        +run() void
        -runSafely(MenuAction menu) boolean
    }
    class InputReader {
        +readLine(String prompt) String
        +readInt(String prompt, int min, int max) int
    }
    class ConsoleView {
        +printTitle(String title) void
        +printMenu(List~MenuAction~ menus) void
        +printList(List items) void
        +printError(String message) void
    }
    ConsoleApp o-- MenuAction
    ConsoleApp --> ConsoleView
    ConsoleApp --> InputReader
```

- 13주차 예정: `MenuAction` 구현 6종(로그인, 과목 조회, 수강신청, 장바구니, 신청 내역·취소, 졸업요건)을 만들어 `addMenu()`로 등록

---

## 6. 예외

```mermaid
classDiagram
    direction LR
    RuntimeException <|-- RegistrationException
    RegistrationException <|-- EligibilityException
    RegistrationException <|-- CapacityException
    RegistrationException <|-- CreditLimitException
    RegistrationException <|-- NotFoundException
    class EligibilityException { 선수과목·학과·학년·이수·중복 }
    class CapacityException { 정원·대기 마감, 대기 순번 }
    class CreditLimitException { 학기당 최대 학점 초과 }
    class NotFoundException { 없는 과목·신청 내역 }
```
