# 코드 한 줄씩 해설

> 기준: `main` 브랜치(10~12주차, PR #1 병합 후) + **PR #2(병합 전)**의 `Enrollment`·`EnrollmentService`
> 읽는 순서: **기초 타입 → 예외 → 학생 → 과목 → 저장소 → 서비스 → 화면 → Main**
> 코드 블록 옆 `①②③` 번호가 아래 설명 번호입니다.

## 목차
0. [먼저 알아 둘 Java 문법](#0-먼저-알아-둘-java-문법)
1. [기초 타입: Identifiable, enum 3개](#1-기초-타입)
2. [예외 5개](#2-예외)
3. [학생: Student와 학적 3종](#3-학생)
4. [과목: Course, EnrollmentContext, Waitlistable, 과목 3종](#4-과목)
5. [저장소: Repository, InMemoryRepository](#5-저장소)
6. [신청 내역·서비스: Enrollment, EnrollmentService (PR #2)](#6-신청-내역서비스-pr-2)
7. [화면: MenuAction, InputReader, ConsoleView, ConsoleApp](#7-화면)
8. [Main](#8-main)
9. [테스트 코드 구조](#9-테스트-코드-구조)
10. [전체 흐름 한 번에 따라가기](#10-전체-흐름-한-번에-따라가기)

---

## 0. 먼저 알아 둘 Java 문법

| 문법 | 뜻 | 이 프로젝트 예 |
|---|---|---|
| `package a.b;` | 이 파일이 속한 폴더(패키지). 폴더 구조와 같아야 함 | `package registration.domain.course;` |
| `import x.y.Z;` | 다른 패키지의 클래스를 이름만으로 쓰겠다 | `import java.util.List;` |
| `public` / `private` / `protected` | 누구나 / 이 클래스 안에서만 / 같은 패키지 + 자식 클래스만 | `private int enrolledCount;` |
| `final` (필드) | 한 번 정하면 못 바꿈 | `private final String code;` |
| `final` (메소드) | 자식이 재정의(override) 못 함 | `public final void enroll(...)` |
| `static` | 객체마다가 아니라 클래스에 하나만 있음 | `MAX_WAITLIST` |
| `abstract class` | 객체를 직접 못 만드는 클래스. 자식이 완성 | `Course`, `Student` |
| `abstract` 메소드 | 몸통이 없는 메소드. 자식이 반드시 구현 | `checkEligibility()` |
| `interface` | "이런 메소드를 가진다"는 약속만 있는 타입 | `Waitlistable`, `Repository` |
| `extends` / `implements` | 상속 / 인터페이스 구현 | `MajorRequired extends Course implements Waitlistable` |
| `@Override` | "부모(또는 인터페이스)의 메소드를 재정의한다"는 표시. 철자가 틀리면 컴파일 오류로 알려 줌 | 모든 재정의 메소드 |
| `super(...)` / `super.m()` | 부모 생성자 호출 / 부모 메소드 호출 | `super(code, name, ...)` |
| `enum` | 정해진 값 몇 개만 가지는 타입 | `Department.COMPUTER` |
| `record` | 값만 담는 불변 클래스를 짧게 쓰는 문법(Java 16+). 생성자·getter·equals 자동 생성 | `EnrollmentContext` |
| 제네릭 `<T>` | 타입을 나중에 정하는 클래스. `List<String>`처럼 | `Repository<T>` |
| `Optional<T>` | "값이 있을 수도, 없을 수도" 있음을 나타내는 상자. null 대신 사용 | `findById()` |
| 스트림 `.stream()...` | 목록을 걸러내고(filter) 바꾸고(map) 모으는(toList) 연산 | `prerequisiteCodes.stream().filter(...)` |
| 람다 `x -> ...` | 이름 없는 짧은 함수 | `code -> !student.hasCompleted(code)` |
| `instanceof` | 이 객체가 그 타입인가? | `course instanceof Waitlistable` |
| `Objects.requireNonNull(x)` | x가 null이면 바로 예외. 잘못된 값이 늦게 터지지 않게 막음 | 생성자들 |
| `List.copyOf(x)` | x를 복사한 **수정 불가** 리스트 | 선수과목 목록 |

---

## 1. 기초 타입

### 1-1. `domain/Identifiable.java`
```java
package registration.domain;                 // ①

public interface Identifiable {              // ②
    String getId();                          // ③
}
```
① `registration/domain` 폴더에 있는 파일입니다.
② **인터페이스**입니다. "ID를 가진 객체"라는 약속만 정합니다.
③ 구현하는 클래스는 반드시 `getId()`로 자기 ID를 돌려줘야 합니다. 몸통이 없는 이유는 ID가 무엇인지(과목 코드, 학번, 신청번호)가 클래스마다 다르기 때문입니다.
- **왜 필요한가:** 저장소(`Repository<T extends Identifiable>`)가 "무엇이든 ID로 보관"하려면, 저장할 객체가 `getId()`를 가진다는 보장이 있어야 합니다.
- **구현하는 클래스:** `Course`(과목 코드), `Student`(학번), `Enrollment`(학번:과목코드)

### 1-2. `domain/student/Department.java` (학과)
```java
public enum Department {                     // ①
    COMPUTER("컴퓨터공학과"),                 // ②
    BUSINESS("경영학과");                     // ③ 마지막 값 뒤에는 ; 

    private final String displayName;        // ④

    Department(String displayName) {         // ⑤
        this.displayName = displayName;
    }

    public String getDisplayName() {         // ⑥
        return displayName;
    }
}
```
① `enum`은 **값이 정해진 타입**입니다. 학과는 이 두 개 말고는 존재할 수 없습니다. 문자열 `"컴공"`, `"컴퓨터공학"`처럼 쓰면 오타가 나도 컴파일러가 못 잡지만, enum은 잡아 줍니다.
②③ 각 값을 만들 때 괄호 안의 문자열이 ⑤ 생성자로 전달됩니다.
④ 화면에 보여 줄 한글 이름입니다. `final`이라 바뀌지 않습니다.
⑤ enum 생성자입니다. 자동으로 private이라 밖에서 `new Department(...)`를 할 수 없습니다.
⑥ 한글 이름을 꺼내는 getter입니다.

### 1-3. `domain/course/CourseCategory.java` (이수 구분)
```java
public enum CourseCategory {
    MAJOR_REQUIRED("전공필수", "전필"),
    MAJOR_ELECTIVE("전공선택", "전선"),
    GENERAL_EDUCATION("교양", "교양");

    private final String displayName;   // 긴 이름
    private final String shortName;     // 목록에 쓸 짧은 이름
    // 생성자, getDisplayName(), getShortName() — Department와 같은 구조
}
```
과목마다 `category()` 메소드가 이 중 하나를 돌려줍니다. 이후 졸업요건(전공필수 몇 학점 등)을 계산할 때 이 값으로 과목을 분류합니다.

### 1-4. `domain/course/GeneralArea.java` (교양 영역)
```java
public enum GeneralArea {
    HUMANITIES("인문"), SOCIAL("사회"), NATURAL("자연"), LANGUAGE("외국어");
    // displayName 필드, 생성자, getter — 같은 구조
}
```
교양 과목(`GeneralEd`)만 가지는 값입니다. "한 학기에 같은 영역은 1과목만" 규칙에 씁니다.

---

## 2. 예외

### 2-1. `exception/RegistrationException.java`
```java
package registration.exception;

public class RegistrationException extends RuntimeException {   // ①
    public RegistrationException(String message) {               // ②
        super(message);                                          // ③
    }
}
```
① 수강신청 시스템의 **모든 업무 오류의 부모**입니다. `RuntimeException`을 상속했기 때문에 `throws`를 메소드마다 적지 않아도 됩니다(unchecked 예외).
② 오류 메시지를 받는 생성자입니다.
③ 부모(`RuntimeException`)에게 메시지를 넘깁니다. 나중에 `e.getMessage()`로 꺼냅니다.

### 2-2. 세부 예외 4개
```java
public class EligibilityException extends RegistrationException { ... }   // 자격 없음
public class CapacityException     extends RegistrationException { ... }   // 정원·대기 마감
public class CreditLimitException  extends RegistrationException { ... }   // 학점 초과
public class NotFoundException     extends RegistrationException { ... }   // 없는 과목·내역
```
네 개 모두 생성자 하나(`super(message)`)만 있습니다. 내용은 같은데 **클래스를 나눈 이유**는 다음과 같습니다.
- **종류별로 다르게 처리할 수 있습니다.** 예: 정원 마감(`CapacityException`)일 때만 "대기 신청할까요?"를 물어볼 수 있습니다.
- **한꺼번에 처리할 수도 있습니다.** `catch (RegistrationException e)` 하나로 네 개를 모두 받습니다(`ConsoleApp`이 이렇게 함). 이것도 상속·다형성입니다.

---

## 3. 학생

### 3-1. `domain/student/Student.java`
```java
public abstract class Student implements Identifiable {                         // ①
    private final String id;                                                     // ②
    private final String name;
    private final Department department;
    private final int year;
    private final Set<String> completedCourseCodes;                              // ③

    protected Student(String id, String name, Department department,             // ④
                      int year, Collection<String> completedCourseCodes) {
        if (year < 1 || year > 4) {                                              // ⑤
            throw new IllegalArgumentException("학년은 1~4 사이여야 합니다.");
        }
        this.id = Objects.requireNonNull(id);                                    // ⑥
        this.name = Objects.requireNonNull(name);
        this.department = Objects.requireNonNull(department);
        this.year = year;
        this.completedCourseCodes = new LinkedHashSet<>(completedCourseCodes);   // ⑦
    }

    public abstract int getMaxCredits();                                         // ⑧
    public abstract String getStatusName();                                      // ⑨

    public boolean hasCompleted(String courseCode) {                             // ⑩
        return completedCourseCodes.contains(courseCode);
    }

    public Set<String> getCompletedCourseCodes() {                               // ⑪
        return Collections.unmodifiableSet(completedCourseCodes);
    }

    @Override
    public String getId() { return id; }                                         // ⑫
    public String getName() { return name; }
    public Department getDepartment() { return department; }
    public int getYear() { return year; }

    @Override
    public String toString() {                                                   // ⑬
        return String.format("%s(%s) %s %d학년 · %s",
                name, id, department.getDisplayName(), year, getStatusName());
    }
}
```
① **추상 클래스**입니다. "그냥 학생"은 없고 항상 일반·성적우수·학사경고 중 하나라서 `new Student(...)`를 막습니다. `Identifiable`을 구현해서 저장소에 넣을 수 있습니다.
② 모든 필드가 `private final`입니다. 밖에서 직접 못 보고(은닉성), 한 번 정하면 바뀌지 않습니다.
③ 이수한 과목 **코드** 목록입니다. `Course` 객체가 아니라 `String` 코드로 들고 있습니다. 지난 학기 과목이 이번 학기에 개설되지 않아도 기록할 수 있기 때문입니다. `Set`이라 중복이 없습니다.
④ 생성자가 `protected`입니다. 자식 클래스만 호출할 수 있습니다(추상 클래스라 어차피 직접 생성은 불가).
⑤ 잘못된 학년이면 객체를 만들지 않고 바로 예외를 던집니다. **잘못된 객체가 아예 생기지 않게** 하는 방어 코드입니다.
⑥ null이 들어오면 바로 예외가 나게 합니다.
⑦ 넘겨받은 목록을 **복사**해서 저장합니다(방어적 복사). 밖에서 원본 목록을 나중에 바꿔도 학생의 이수 기록은 영향을 받지 않습니다. `LinkedHashSet`은 넣은 순서를 기억하는 Set입니다.
⑧ **추상 메소드.** 학기당 최대 학점은 학적마다 다르므로 자식이 정합니다. `Course`의 학점 상한 검사가 이 메소드를 부릅니다. → **다형성**
⑨ 학적 이름("일반" 등)도 자식이 정합니다.
⑩ "이 과목을 이수했나?" 질문에 답합니다. 목록 자체를 주지 않고 **질문에 답하는 메소드**를 주는 것이 은닉성입니다.
⑪ 목록이 꼭 필요할 때는 **수정 불가 보기**를 돌려줍니다. 받은 쪽이 `add()`를 하면 예외가 납니다.
⑫ getter들입니다. setter는 없습니다. 학생 정보는 생성 후 바뀌지 않습니다.
⑬ 학생을 문자열로 바꿀 때 형식입니다. 예: `김민준(20231234) 컴퓨터공학과 2학년 · 일반`. 여기서 `getStatusName()`은 실제 자식 클래스의 것이 호출됩니다.

> 장바구니(`Cart`)는 13주차 예정이라 아직 없습니다.

### 3-2. `RegularStudent` / `HonorStudent` / `ProbationStudent`
```java
public class RegularStudent extends Student {                                    // ①
    public RegularStudent(String id, String name, Department department,
                          int year, Collection<String> completed) {
        super(id, name, department, year, completed);                            // ②
    }

    @Override
    public int getMaxCredits() { return 18; }                                    // ③

    @Override
    public String getStatusName() { return "일반"; }                             // ④
}
```
① `Student`를 상속합니다. 학번·이름·이수 기록 등은 전부 물려받습니다.
② 받은 값을 그대로 부모 생성자에 넘깁니다. 검증(⑤⑥)과 복사(⑦)는 부모가 합니다.
③④ 부모의 추상 메소드를 구현합니다. 세 클래스의 차이는 **이 두 메소드뿐**입니다.

| 클래스 | `getMaxCredits()` | `getStatusName()` |
|---|---|---|
| `RegularStudent` | 18 | 일반 |
| `HonorStudent` | 21 | 성적우수 |
| `ProbationStudent` | 12 | 학사경고 |

---

## 4. 과목

### 4-1. `domain/course/EnrollmentContext.java`
```java
public record EnrollmentContext(Student student, List<Course> currentCourses) {  // ①

    public EnrollmentContext {                                                  // ②
        currentCourses = List.copyOf(currentCourses);                           // ③
    }

    public int currentCredits() {                                               // ④
        return currentCourses.stream().mapToInt(Course::getCredits).sum();
    }

    public boolean isEnrolled(String courseCode) {                              // ⑤
        return currentCourses.stream().anyMatch(course -> course.getId().equals(courseCode));
    }
}
```
① **record**입니다. "신청하려는 학생"과 "그 학생이 이번 학기에 이미 신청한 과목들"을 묶어 과목에게 전달하는 상자입니다. `student()`, `currentCourses()` getter가 자동으로 생깁니다.
- **왜 필요한가:** 과목이 신청 자격을 판단하려면 "이번 학기 몇 학점 신청했나", "같은 영역 교양을 이미 신청했나"를 알아야 합니다. 그렇다고 과목이나 학생이 신청 목록을 직접 들고 있으면 양방향 참조가 생깁니다. 그래서 **필요할 때만 이 상자로 건네줍니다.**
② **compact 생성자**입니다. record의 값을 저장하기 직전에 실행됩니다.
③ 목록을 수정 불가 복사본으로 바꿉니다. 검사하는 도중에 목록이 바뀌지 않게 합니다.
④ 이번 학기 신청 학점 합계입니다. `stream()` → 각 과목의 학점(`Course::getCredits`)으로 바꾸고 → `sum()`으로 더합니다. `Course::getCredits`는 `course -> course.getCredits()`를 줄여 쓴 것(메소드 참조)입니다.
⑤ 그 과목 코드를 이미 신청했는지 확인합니다. `anyMatch`는 하나라도 조건을 만족하면 true입니다.

### 4-2. `domain/course/Course.java` ⭐ 가장 중요
```java
public abstract class Course implements Identifiable {                         // ①
    private final String code;                                                  // ②
    private final String name;
    private final String professor;
    private final int credits;
    private final int capacity;
    private int enrolledCount;                                                  // ③

    protected Course(String code, String name, String professor, int credits, int capacity) {
        if (credits < 1 || credits > 4) {                                       // ④
            throw new IllegalArgumentException("학점은 1~4 사이여야 합니다.");
        }
        if (capacity < 1) {
            throw new IllegalArgumentException("정원은 1명 이상이어야 합니다.");
        }
        this.code = Objects.requireNonNull(code);
        this.name = Objects.requireNonNull(name);
        this.professor = Objects.requireNonNull(professor);
        this.credits = credits;
        this.capacity = capacity;
    }
```
① 추상 클래스입니다. 실제 과목은 항상 전공필수·전공선택·교양 중 하나입니다.
② 과목 코드·이름·교수·학점·정원은 `final`이라 생성 후 바뀌지 않습니다.
③ **신청 인원만 `final`이 아닙니다.** 신청·취소할 때 바뀌어야 하기 때문입니다. 대신 `private`이고 setter가 없어서 아래 `enroll()`/`drop()`으로만 바뀝니다. **은닉성의 핵심 예시**입니다.
④ 생성할 때 학점(1~4)과 정원(1 이상)을 검증합니다.

```java
    public final void validateEligibility(EnrollmentContext context) {          // ⑤
        Student student = context.student();
        if (student.hasCompleted(code)) {                                       // ⑥
            throw new EligibilityException(name + "은(는) 이미 이수한 과목입니다.");
        }
        if (context.isEnrolled(code)) {                                         // ⑦
            throw new EligibilityException(name + "은(는) 이미 신청한 과목입니다.");
        }
        int creditsAfter = context.currentCredits() + credits;                  // ⑧
        if (creditsAfter > student.getMaxCredits()) {                           // ⑨
            throw new CreditLimitException(String.format(
                    "신청 가능 학점을 초과합니다. (현재 %d + %d학점 > 최대 %d학점)",
                    context.currentCredits(), credits, student.getMaxCredits()));
        }
        checkEligibility(context);                                              // ⑩
    }

    public final void validateEnrollment(EnrollmentContext context) {           // ⑪
        validateEligibility(context);
        checkSeat(context.student());
    }
```
⑤ **빈자리를 뺀 신청 자격 검사**입니다. `final`이라 자식이 재정의할 수 없습니다. 모든 과목이 이 순서를 그대로 따릅니다. → **템플릿 메소드 패턴**
⑥ 이미 이수한 과목이면 거부합니다(재수강 불가).
⑦ 이번 학기에 이미 신청했으면 거부합니다.
⑧ 이 과목을 더하면 몇 학점이 되는지 계산합니다.
⑨ `student.getMaxCredits()`는 **실제 학생 클래스의 메소드가 실행**됩니다. 일반이면 18, 학사경고면 12입니다. `Course`는 학생 종류를 묻지 않습니다. → **다형성**
⑩ 공통 검사를 통과하면 **과목 유형별 규칙**을 실행합니다. 이 메소드는 추상이라 실제 과목 클래스(전필/전선/교양)의 것이 실행됩니다. → **다형성**
⑪ 자격 + 빈자리까지 전부 검사합니다. 대기 신청은 빈자리가 없어도 해야 하므로 ⑤만, 수강신청은 ⑪을 씁니다. 그래서 둘을 나눴습니다.

```java
    protected abstract void checkEligibility(EnrollmentContext context);        // ⑫
    public abstract CourseCategory category();                                  // ⑬
    public abstract String getRequirementDescription();                         // ⑭

    protected void checkSeat(Student student) {                                 // ⑮
        if (isFull()) {
            throw new CapacityException(name + " 정원이 마감되었습니다. ("
                    + enrolledCount + "/" + capacity + "명)");
        }
    }
```
⑫ **추상 메소드.** 과목 유형마다 다른 신청 자격입니다. `protected`라 밖(서비스 등)에서 직접 부르지 못하고, ⑤의 정해진 순서 안에서만 실행됩니다.
⑬ 이수 구분(전필/전선/교양)도 자식이 정합니다.
⑭ 목록에 보여 줄 신청 조건 설명입니다(예: "선수과목 CS101").
⑮ **hook 메소드**입니다. 추상이 아니라 기본 동작(정원이 찼으면 거부)이 있습니다. 필요한 자식만 재정의합니다. `MajorRequired`가 대기 1순위 규칙을 여기에 덧붙입니다.

```java
    public final void enroll(Student student) {                                 // ⑯
        checkSeat(student);                                                     // ⑰
        enrolledCount++;                                                        // ⑱
        onEnrolled(student);                                                    // ⑲
    }

    protected void onEnrolled(Student student) {                                // ⑳
    }

    public final void drop() {                                                  // ㉑
        if (enrolledCount == 0) {
            throw new IllegalStateException(name + " 신청 인원이 없습니다.");
        }
        enrolledCount--;
    }

    public boolean isFull() {                                                   // ㉒
        return enrolledCount >= capacity;
    }

    public String getSeatStatus() {                                             // ㉓
        return enrolledCount + "/" + capacity + "명";
    }

    @Override
    public String getId() { return code; }                                      // ㉔
    // getName(), getProfessor(), getCredits(), getCapacity(), getEnrolledCount() — 단순 getter

    @Override
    public String toString() { return code + " " + name; }                      // ㉕
}
```
⑯ 실제로 신청 인원을 늘리는 메소드입니다. `final`이라 자식이 순서를 못 바꿉니다.
⑰ 혹시 검사 없이 바로 `enroll()`을 불러도 **정원 초과가 절대 안 되도록** 한 번 더 확인합니다.
⑱ 인원 +1. 이 필드를 바꾸는 곳은 `enroll()`과 `drop()` 두 곳뿐입니다.
⑲ 신청이 끝난 뒤 자식이 추가로 할 일을 실행합니다(hook).
⑳ 기본은 아무것도 안 합니다. `MajorRequired`는 여기서 대기 명단에서 그 학생을 뺍니다.
㉑ 수강 취소. 인원이 0인데 빼려고 하면 프로그램 오류이므로 예외를 던집니다. 음수 인원을 막습니다.
㉒ 정원이 찼는지 확인합니다.
㉓ 인원 현황 문자열입니다. `MajorRequired`가 재정의해서 "(대기 2)"를 붙입니다.
㉔ 과목의 ID는 과목 코드입니다(`Identifiable` 구현).
㉕ 출력 형식입니다. 예: `CS201 객체지향프로그래밍`

### 4-3. `domain/course/Waitlistable.java`
```java
public interface Waitlistable {
    int joinWaitlist(Student student);           // 대기 신청 → 대기 순번(1부터)
    void leaveWaitlist(Student student);         // 대기 취소
    int getWaitlistPosition(Student student);    // 대기 순번, 대기 중이 아니면 0
    int getWaitlistSize();                       // 대기 인원
}
```
- "대기 신청을 받을 수 있는 과목"이라는 약속입니다.
- **왜 `Course`에 안 넣었나:** 대기는 전공필수만 받습니다. `Course`에 넣으면 교양·전공선택도 쓸모없는 대기 메소드를 갖게 됩니다. → **인터페이스 분리 원칙(ISP)**
- **왜 인터페이스인가:** `MajorRequired`는 이미 `Course`를 상속했고, Java는 클래스를 하나만 상속할 수 있습니다. 그래서 기능을 덧붙이려면 인터페이스여야 합니다.

### 4-4. `domain/course/MajorRequired.java` (전공필수)
```java
public class MajorRequired extends Course implements Waitlistable {             // ①
    public static final int MAX_WAITLIST = 5;                                   // ②

    private final List<String> prerequisiteCodes;                               // ③
    private final List<String> waitlist = new ArrayList<>();                    // ④

    public MajorRequired(String code, String name, String professor, int credits,
                         int capacity, List<String> prerequisiteCodes) {
        super(code, name, professor, credits, capacity);                        // ⑤
        this.prerequisiteCodes = List.copyOf(prerequisiteCodes);                // ⑥
    }
```
① `Course`를 상속하고 `Waitlistable`도 구현합니다. 세 과목 중 **유일하게 대기 신청을 받는** 과목입니다.
② 대기 최대 인원입니다. `static final`이라 모든 전공필수가 같은 값을 공유하는 상수입니다.
③ 선수과목 코드 목록입니다.
④ 대기 명단입니다. 학번을 **신청한 순서대로** 저장합니다. `List`라서 순서가 곧 대기 순번입니다.
⑤ 공통 정보는 부모 생성자가 검증하고 저장합니다.
⑥ 선수과목 목록을 수정 불가 복사본으로 저장합니다.

```java
    @Override
    protected void checkEligibility(EnrollmentContext context) {                // ⑦
        List<String> missing = prerequisiteCodes.stream()                        // ⑧
                .filter(code -> !context.student().hasCompleted(code))           // ⑨
                .toList();                                                       // ⑩
        if (!missing.isEmpty()) {                                               // ⑪
            throw new EligibilityException(getName() + " 선수과목을 이수하지 않았습니다: "
                    + String.join(", ", missing));
        }
    }
```
⑦ 부모의 추상 메소드를 구현합니다. 전공필수의 신청 자격은 **선수과목 이수**입니다.
⑧ 선수과목 목록을 스트림으로 꺼냅니다.
⑨ 학생이 **이수하지 않은** 코드만 남깁니다.
⑩ 남은 것을 리스트로 모읍니다.
⑪ 하나라도 남았으면, 무엇이 빠졌는지까지 알려 주며 거부합니다. `getName()`은 부모의 private 필드 `name`을 직접 못 쓰기 때문에 getter로 가져옵니다.

```java
    @Override
    protected void checkSeat(Student student) {                                 // ⑫
        super.checkSeat(student);                                               // ⑬
        if (!waitlist.isEmpty() && !waitlist.get(0).equals(student.getId())) {  // ⑭
            throw new CapacityException(getName() + "은(는) 대기자가 있어 대기 1순위만 신청할 수 있습니다.");
        }
    }

    @Override
    protected void onEnrolled(Student student) {                                // ⑮
        waitlist.remove(student.getId());
    }
```
⑫ 부모의 hook을 재정의합니다(12주차 추가).
⑬ **먼저 부모의 정원 검사를 실행**합니다. 정원 검사를 없애지 않고 조건을 더하기만 합니다. → 리스코프 치환 원칙
⑭ 대기자가 있는데 신청하려는 학생이 1순위(`get(0)`)가 아니면 거부합니다.
⑮ 신청이 성공하면 대기 명단에서 그 학생을 뺍니다. 명단에 없으면 `remove`는 아무 일도 하지 않습니다.
> 대기 규칙을 추가할 때 `Course`는 **한 줄도 고치지 않았습니다.** 이것이 개방-폐쇄 원칙(OCP)의 예입니다.

```java
    @Override
    public int joinWaitlist(Student student) {                                  // ⑯
        if (!isFull() && waitlist.isEmpty()) {                                  // ⑰
            throw new RegistrationException(getName() + "은(는) 자리가 남아 있습니다. 바로 신청하세요.");
        }
        if (waitlist.contains(student.getId())) {                               // ⑱
            throw new RegistrationException("이미 대기 중입니다. (대기 " + getWaitlistPosition(student) + "번)");
        }
        if (waitlist.size() >= MAX_WAITLIST) {                                  // ⑲
            throw new CapacityException(getName() + " 대기 인원(" + MAX_WAITLIST + "명)도 마감되었습니다.");
        }
        waitlist.add(student.getId());                                          // ⑳
        return waitlist.size();                                                 // ㉑
    }

    @Override
    public void leaveWaitlist(Student student) {                                // ㉒
        if (!waitlist.remove(student.getId())) {
            throw new RegistrationException(getName() + " 대기 명단에 없습니다.");
        }
    }

    @Override
    public int getWaitlistPosition(Student student) {                           // ㉓
        return waitlist.indexOf(student.getId()) + 1;
    }

    @Override
    public int getWaitlistSize() { return waitlist.size(); }

    @Override
    public CourseCategory category() { return CourseCategory.MAJOR_REQUIRED; }  // ㉔

    @Override
    public String getRequirementDescription() {                                 // ㉕
        return prerequisiteCodes.isEmpty() ? "선수과목 없음"
                : "선수과목 " + String.join(", ", prerequisiteCodes);
    }

    @Override
    public String getSeatStatus() {                                             // ㉖
        String status = super.getSeatStatus();
        return waitlist.isEmpty() ? status : status + " (대기 " + waitlist.size() + ")";
    }
}
```
⑯ `Waitlistable` 구현: 대기 신청.
⑰ 자리가 있고 대기자도 없으면 대기할 필요가 없으니 거부합니다. 자리가 있어도 **대기자가 있으면** 줄을 서야 하므로 허용합니다(12주차 수정).
⑱ 이미 대기 중이면 거부하고 현재 순번을 알려 줍니다.
⑲ 대기도 5명까지만 받습니다.
⑳ 명단 맨 뒤에 추가합니다.
㉑ 추가한 뒤의 명단 크기가 곧 내 대기 순번입니다.
㉒ 대기 취소. `remove`는 지웠으면 true, 없었으면 false를 돌려줍니다. 없었으면 예외를 던집니다.
㉓ `indexOf`는 0부터 세고 없으면 -1입니다. +1을 해서 **1번부터, 없으면 0**이 되게 했습니다.
㉔ 이수 구분은 전공필수입니다.
㉕ 조건 설명입니다. 삼항 연산자 `조건 ? A : B`로 썼습니다.
㉖ 부모의 현황 문자열(`super.getSeatStatus()`) 뒤에 대기 인원을 붙입니다. 예: `2/2명 (대기 1)`

### 4-5. `domain/course/MajorElective.java` (전공선택)
```java
public class MajorElective extends Course {
    private final Department department;                                        // ①
    private final int minYear;                                                  // ②

    public MajorElective(String code, String name, String professor, int credits,
                         int capacity, Department department, int minYear) {
        super(code, name, professor, credits, capacity);
        this.department = Objects.requireNonNull(department);
        this.minYear = minYear;
    }

    @Override
    protected void checkEligibility(EnrollmentContext context) {                // ③
        Student student = context.student();
        if (student.getDepartment() != department) {                            // ④
            throw new EligibilityException(getName() + "은(는) "
                    + department.getDisplayName() + " 학생만 신청할 수 있습니다.");
        }
        if (student.getYear() < minYear) {                                      // ⑤
            throw new EligibilityException(getName() + "은(는) " + minYear + "학년 이상만 신청할 수 있습니다.");
        }
    }

    @Override
    public CourseCategory category() { return CourseCategory.MAJOR_ELECTIVE; }

    @Override
    public String getRequirementDescription() {
        return department.getDisplayName() + " " + minYear + "학년 이상";        // 예: "컴퓨터공학과 2학년 이상"
    }

    public Department getDepartment() { return department; }
}
```
① 개설 학과입니다.
② 신청 가능한 최소 학년입니다.
③ 전공선택의 신청 자격은 **학과 + 학년**입니다.
④ enum은 `!=`로 비교해도 안전합니다. 값마다 객체가 하나뿐이기 때문입니다. 문자열이었다면 `equals`를 써야 합니다.
⑤ 학년이 부족하면 거부합니다.
- 대기 신청은 받지 않으므로 `Waitlistable`을 구현하지 않습니다.

### 4-6. `domain/course/GeneralEd.java` (교양)
```java
public class GeneralEd extends Course {
    private final GeneralArea area;                                             // ①

    public GeneralEd(String code, String name, String professor, int credits,
                     int capacity, GeneralArea area) {
        super(code, name, professor, credits, capacity);
        this.area = Objects.requireNonNull(area);
    }

    @Override
    protected void checkEligibility(EnrollmentContext context) {                // ②
        boolean sameAreaTaken = context.currentCourses().stream()
                .anyMatch(course -> course instanceof GeneralEd other           // ③
                        && other.area == area);                                 // ④
        if (sameAreaTaken) {
            throw new EligibilityException("이번 학기에 이미 " + area.getDisplayName()
                    + " 영역 교양을 신청했습니다.");
        }
    }

    @Override
    public CourseCategory category() { return CourseCategory.GENERAL_EDUCATION; }

    @Override
    public String getRequirementDescription() { return area.getDisplayName() + " 영역"; }

    public GeneralArea getArea() { return area; }
}
```
① 교양 영역(인문·사회·자연·외국어)입니다.
② 교양의 신청 자격은 **이번 학기에 같은 영역을 신청하지 않았을 것**입니다.
③ `course instanceof GeneralEd other`는 Java 16의 **패턴 매칭**입니다. "교양 과목이면 `other`라는 이름의 GeneralEd 변수로 쓰겠다"는 뜻입니다. 이번 학기 신청 과목 중 교양만 골라냅니다.
④ 같은 클래스 안이라 다른 객체의 private 필드 `other.area`에도 접근할 수 있습니다. 같은 영역이 하나라도 있으면 true입니다.

---

## 5. 저장소

### 5-1. `repository/Repository.java` (이윤채)
```java
public interface Repository<T extends Identifiable> {                           // ①
    T save(T entity);                                                           // ②
    Optional<T> findById(String id);                                            // ③
    List<T> findAll();                                                          // ④
    void delete(String id);                                                     // ⑤
}
```
① **제네릭 인터페이스**입니다. `T`는 저장할 타입이고, `extends Identifiable`은 "T는 반드시 `getId()`를 가진 타입이어야 한다"는 제한입니다. 그래서 `Repository<Course>`, `Repository<Student>`는 되지만 `Repository<String>`은 컴파일 오류가 납니다.
② 저장합니다. 같은 ID가 있으면 새 객체로 바꿉니다. 저장한 객체를 그대로 돌려줘서 `return repo.save(x);`처럼 쓸 수 있습니다.
③ ID로 찾습니다. 없을 수 있으므로 `Optional`로 돌려줍니다. 받는 쪽은 `.orElseThrow(...)`, `.isPresent()` 등으로 처리합니다. null을 돌려주면 확인을 깜빡해 `NullPointerException`이 나기 쉽습니다.
④ 전부 돌려줍니다(저장한 순서, 수정 불가 목록).
⑤ ID로 삭제합니다. 없으면 `NotFoundException`을 던집니다.
- **왜 인터페이스인가:** 서비스는 "저장할 수 있는 무언가"만 알면 됩니다. 메모리에 저장하든 파일에 저장하든 서비스 코드는 그대로입니다. → **의존성 역전 원칙(DIP)**

### 5-2. `repository/InMemoryRepository.java` (이윤채)
```java
public class InMemoryRepository<T extends Identifiable> implements Repository<T> {   // ①
    private final Map<String, T> store = new LinkedHashMap<>();                      // ②

    @Override
    public T save(T entity) {
        Objects.requireNonNull(entity);                                              // ③
        store.put(entity.getId(), entity);                                           // ④
        return entity;
    }

    @Override
    public Optional<T> findById(String id) {
        return Optional.ofNullable(store.get(id));                                   // ⑤
    }

    @Override
    public List<T> findAll() {
        return List.copyOf(store.values());                                          // ⑥
    }

    @Override
    public void delete(String id) {
        if (store.remove(id) == null) {                                              // ⑦
            throw new NotFoundException(id + "을(를) 찾을 수 없습니다.");
        }
    }
}
```
① `Repository<T>`의 구현입니다. 제네릭 클래스 하나로 과목·학생·신청 내역을 **모두** 저장합니다.
② ID → 객체로 저장하는 Map입니다. `LinkedHashMap`은 넣은 순서를 기억하므로 `findAll()`이 저장한 순서대로 나옵니다.
③ null은 저장하지 않습니다.
④ `entity.getId()`를 쓸 수 있는 것은 `T extends Identifiable` 덕분입니다. 같은 키가 있으면 덮어씁니다.
⑤ `store.get(id)`는 없으면 null입니다. `Optional.ofNullable`이 null이면 빈 Optional로 바꿔 줍니다.
⑥ 내부 Map을 그대로 주지 않고 **수정 불가 복사본**을 줍니다. 밖에서 목록을 바꿔도 저장소는 안전합니다.
⑦ `remove`는 지운 객체를 돌려주고, 없었으면 null입니다. null이면 예외를 던집니다.
> ⚠️ 검토 메모: ID를 대소문자 그대로 비교합니다. `ge201`로는 `GE201`을 못 찾습니다(서비스에서 대문자로 바꾸는 수정 예정).

---

## 6. 신청 내역·서비스 (PR #2)

> 아직 `main`에 병합되지 않은 PR #2의 코드입니다.

### 6-1. `domain/enrollment/Enrollment.java` (이윤채)
```java
public class Enrollment implements Identifiable {
    private final String id;
    private final Student student;                                              // ①
    private final Course course;

    public Enrollment(Student student, Course course) {
        this.student = Objects.requireNonNull(student);
        this.course = Objects.requireNonNull(course);
        this.id = idOf(student.getId(), course.getId());                        // ②
    }

    public static String idOf(String studentId, String courseCode) {            // ③
        return studentId + ":" + courseCode;
    }

    @Override public String getId() { return id; }
    public Student getStudent() { return student; }
    public Course getCourse() { return course; }

    @Override
    public String toString() { return student.getName() + " - " + course; }
}
```
① **학생과 과목을 잇는 객체**입니다. 학생도 과목도 서로를 목록으로 들고 있지 않고, "누가 무엇을 신청했다"는 사실은 이 객체 하나가 표현합니다. 양방향 참조가 없으니 한쪽만 갱신되는 불일치가 생기지 않습니다.
② ID를 `학번:과목코드`로 만듭니다. 예: `20231234:CS201`
③ `static` 메소드라 객체가 없어도 ID를 계산할 수 있습니다. 취소할 때 `Enrollment.idOf(학번, 코드)`로 ID를 만들어 저장소에서 바로 찾습니다.

### 6-2. `service/EnrollmentService.java` (이윤채)
```java
public class EnrollmentService {
    private final Repository<Course> courseRepository;                          // ①
    private final Repository<Enrollment> enrollmentRepository;

    public EnrollmentService(Repository<Course> courseRepository,
                             Repository<Enrollment> enrollmentRepository) {     // ②
        this.courseRepository = Objects.requireNonNull(courseRepository);
        this.enrollmentRepository = Objects.requireNonNull(enrollmentRepository);
    }
```
① 필드 타입이 `InMemoryRepository`가 아니라 **`Repository` 인터페이스**입니다. → DIP
② 저장소를 직접 `new` 하지 않고 **밖에서 받습니다(생성자 주입).** 테스트에서는 테스트용 저장소를, 실제 프로그램에서는 실제 저장소를 넣을 수 있습니다.

```java
    public Enrollment enroll(Student student, String courseCode) {
        Course course = findCourse(courseCode);                                 // ③
        EnrollmentContext context = new EnrollmentContext(student, getEnrolledCourses(student));  // ④

        course.validateEnrollment(context);                                     // ⑤
        course.enroll(student);                                                 // ⑥

        return enrollmentRepository.save(new Enrollment(student, course));      // ⑦
    }
```
③ 과목 코드로 과목을 찾습니다. 없으면 `NotFoundException`이 납니다(아래 ⑱).
④ 이 학생의 이번 학기 신청 과목을 모아 검사 상자를 만듭니다.
⑤ **검사는 과목에게 맡깁니다.** `course`의 실제 타입(전필/전선/교양)에 따라 다른 규칙이 실행됩니다. 서비스에는 `if (전필)` 같은 분기가 없습니다. → 다형성, 단일 책임
⑥ 검사를 통과하면 인원을 +1 합니다. 전공필수는 대기 명단에서도 빠집니다(hook).
⑦ 신청 내역을 저장하고 돌려줍니다.
- 검사에서 예외가 나면 ⑥⑦은 실행되지 않습니다. 인원도 안 늘고 저장도 안 됩니다.

```java
    public int joinWaitlist(Student student, String courseCode) {
        Course course = findCourse(courseCode);
        if (!(course instanceof Waitlistable)) {                                // ⑧
            throw new RegistrationException(course.getName() + "은(는) 대기 신청을 받지 않는 과목입니다.");
        }
        Waitlistable waitlistable = (Waitlistable) course;                      // ⑨

        course.validateEligibility(new EnrollmentContext(student, getEnrolledCourses(student)));  // ⑩
        return waitlistable.joinWaitlist(student);                              // ⑪
    }
```
⑧ 대기를 받는 과목인지 확인합니다. 지금은 전공필수만 `Waitlistable`입니다.
⑨ **다운캐스팅**입니다. `Course` 타입 변수를 `Waitlistable`로 바꿔야 `joinWaitlist()`를 부를 수 있습니다. ⑧에서 확인했으므로 안전합니다.
⑩ 대기에도 신청 자격이 필요합니다. 선수과목 없는 학생이 대기 1순위가 되면 안 되기 때문입니다. 빈자리 검사는 빼야 하므로 `validateEligibility`(자격만)를 씁니다.
⑪ 대기 순번을 돌려줍니다.

```java
    public String cancel(Student student, String courseCode) {
        Course course = findCourse(courseCode);
        String enrollmentId = Enrollment.idOf(student.getId(), course.getId()); // ⑫

        if (enrollmentRepository.findById(enrollmentId).isPresent()) {          // ⑬
            enrollmentRepository.delete(enrollmentId);
            course.drop();
            String message = course.getName() + " 수강 신청을 취소했습니다.";
            if (course instanceof Waitlistable && ((Waitlistable) course).getWaitlistSize() > 0) {  // ⑭
                message += " (빈자리는 대기 1순위 학생이 신청할 수 있습니다.)";
            }
            return message;
        }

        if (course instanceof Waitlistable) {                                   // ⑮
            Waitlistable waitlistable = (Waitlistable) course;
            if (waitlistable.getWaitlistPosition(student) > 0) {
                waitlistable.leaveWaitlist(student);
                return course.getName() + " 대기 신청을 취소했습니다.";
            }
        }

        throw new NotFoundException(course.getName() + "은(는) 신청하거나 대기 중인 과목이 아닙니다.");  // ⑯
    }
```
⑫ 학번과 과목 코드로 신청 내역 ID를 만듭니다.
⑬ 신청한 과목이면 → 내역 삭제 + 인원 -1 → 취소 메시지를 돌려줍니다.
⑭ 대기자가 있으면, 빈자리는 대기 1순위가 신청할 수 있다고 덧붙입니다.
⑮ 신청은 안 했지만 대기 중이면 → 대기 취소.
⑯ 둘 다 아니면 취소할 게 없으므로 예외를 던집니다.

```java
    public List<Course> getEnrolledCourses(Student student) {                   // ⑰
        List<Course> result = new ArrayList<>();
        for (Enrollment enrollment : enrollmentRepository.findAll()) {
            if (enrollment.getStudent().getId().equals(student.getId())) {
                result.add(enrollment.getCourse());
            }
        }
        return result;
    }

    public List<Course> getWaitlistedCourses(Student student) { ... }           // 같은 방식으로 대기 중인 과목 모음

    private Course findCourse(String courseCode) {                              // ⑱
        return courseRepository.findById(courseCode)
                .orElseThrow(() -> new NotFoundException("과목 코드 " + courseCode + "을(를) 찾을 수 없습니다."));
    }
}
```
⑰ 모든 신청 내역 중 이 학생 것만 골라 과목 목록으로 만듭니다. 학번을 `equals`로 비교합니다(문자열은 `==` 대신 `equals`).
⑱ `Optional`에 값이 있으면 꺼내고, 없으면 람다가 만든 예외를 던집니다. `private`이라 서비스 안에서만 씁니다.
> ⚠️ 검토 메모: 여기서 `courseCode.trim().toUpperCase()`로 바꿔서 찾으면 소문자 입력도 처리됩니다.

---

## 7. 화면

### 7-1. `ui/MenuAction.java` (이윤채)
```java
public interface MenuAction {
    String getTitle();   // 메뉴 목록에 표시할 이름
    void execute();      // 메뉴를 골랐을 때 할 일
}
```
메뉴 하나의 약속입니다. `ConsoleApp`은 어떤 메뉴인지 모르고 이 두 메소드만 부릅니다. 메뉴를 추가해도 `ConsoleApp`은 고치지 않습니다. → OCP, 다형성

### 7-2. `ui/InputReader.java` (이윤채)
```java
public class InputReader {
    private final Scanner scanner;                                              // ①

    public InputReader() { this(new Scanner(System.in)); }                      // ②
    public InputReader(Scanner scanner) { this.scanner = Objects.requireNonNull(scanner); }  // ③

    public String readLine(String prompt) {
        System.out.print(prompt);                                               // ④
        return scanner.nextLine().trim();                                       // ⑤
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {                                                          // ⑥
            String line = readLine(prompt);
            try {
                int number = Integer.parseInt(line);                            // ⑦
                if (number >= min && number <= max) {
                    return number;                                              // ⑧
                }
            } catch (NumberFormatException e) {                                 // ⑨
            }
            System.out.println(min + "~" + max + " 사이의 숫자를 입력하세요.");  // ⑩
        }
    }
}
```
① 키보드 입력을 읽는 `Scanner`입니다. 콘솔 **입력만** 이 클래스가 담당합니다.
② 기본 생성자입니다. `this(...)`로 아래 생성자를 호출해 키보드(`System.in`)를 씁니다.
③ Scanner를 밖에서 받는 생성자입니다. 테스트에서 가짜 입력을 넣을 수 있습니다.
④ 안내 문구를 줄바꿈 없이 출력합니다.
⑤ 한 줄을 읽고 앞뒤 공백을 지웁니다.
⑥ 올바른 값이 나올 때까지 계속 묻습니다.
⑦ 문자열을 정수로 바꿉니다. 숫자가 아니면 `NumberFormatException`이 납니다.
⑧ 범위 안이면 돌려주고 반복을 끝냅니다.
⑨ 숫자가 아니어도 프로그램을 멈추지 않고 넘어갑니다.
⑩ 범위 밖이거나 숫자가 아니면 안내하고 다시 묻습니다.
> ⚠️ 검토 메모: 입력이 끝나면(Ctrl+D) ⑤의 `nextLine()`이 `NoSuchElementException`을 냅니다. `hasNextLine()`으로 먼저 확인해야 합니다.

### 7-3. `ui/ConsoleView.java` (이윤채)
```java
public class ConsoleView {
    public void printTitle(String title)     { System.out.println(); System.out.println("===== " + title + " ====="); }
    public void printSection(String name)    { System.out.println(); System.out.println("[ " + name + " ]"); }
    public void printMessage(String message) { System.out.println(message); }
    public void printError(String message)   { System.out.println("[오류] " + message); }

    public void printMenu(List<MenuAction> menus) {                             // ①
        for (int i = 0; i < menus.size(); i++) {
            System.out.println((i + 1) + ". " + menus.get(i).getTitle());
        }
        System.out.println("0. 종료");
    }

    public void printList(List<?> items) {                                      // ②
        if (items.isEmpty()) { System.out.println("(없음)"); return; }
        for (int i = 0; i < items.size(); i++) {
            System.out.println((i + 1) + ". " + items.get(i));                  // ③
        }
    }
}
```
- 콘솔 **출력만** 담당합니다. 화면 모양을 바꾸려면 이 클래스만 고치면 됩니다. → 단일 책임
① 메뉴 목록을 1번부터 번호를 붙여 출력하고, 마지막에 `0. 종료`를 붙입니다. `getTitle()`은 실제 메뉴 객체의 것이 호출됩니다(다형성).
② `List<?>`는 "어떤 타입의 리스트든"이라는 뜻(와일드카드)입니다. 과목 목록, 신청 내역 등 무엇이든 출력합니다.
③ 문자열과 객체를 `+`로 이으면 그 객체의 `toString()`이 자동 호출됩니다. 그래서 `Course`의 `toString()`(코드 + 이름)이 출력됩니다.

### 7-4. `ui/ConsoleApp.java` (이윤채)
```java
public class ConsoleApp {
    private final InputReader input;
    private final ConsoleView view;
    private final MenuAction login;                                             // ①
    private final List<MenuAction> menus = new ArrayList<>();                   // ②

    public ConsoleApp(InputReader input, ConsoleView view, MenuAction login) { ... }

    public void addMenu(MenuAction menu) {                                      // ③
        menus.add(Objects.requireNonNull(menu));
    }

    public void run() {
        view.printTitle("대학교 수강신청 시스템");
        while (!runSafely(login)) {                                             // ④
        }

        int choice;
        do {                                                                    // ⑤
            view.printTitle("메인 메뉴");
            view.printMenu(menus);
            choice = input.readInt("선택 : ", 0, menus.size());                 // ⑥
            if (choice > 0) {
                runSafely(menus.get(choice - 1));                               // ⑦
            }
        } while (choice != 0);

        view.printMessage("프로그램을 종료합니다.");
    }

    private boolean runSafely(MenuAction menu) {                                // ⑧
        view.printSection(menu.getTitle());
        try {
            menu.execute();                                                     // ⑨
            return true;
        } catch (RegistrationException e) {                                     // ⑩
            view.printError(e.getMessage());
        } catch (RuntimeException e) {                                          // ⑪
            view.printError("예상하지 못한 오류가 발생했습니다: " + e.getMessage());
        }
        return false;
    }
}
```
① 로그인도 `MenuAction` 하나로 받습니다. 시작할 때 한 번 실행합니다.
② 메인 메뉴 목록입니다. `MenuAction` 타입이라 어떤 메뉴든 넣을 수 있습니다.
③ 메뉴를 등록합니다. 메뉴를 늘려도 이 클래스는 수정하지 않습니다.
④ 로그인에 성공(true)할 때까지 반복합니다. 반복문 몸통이 비어 있는 이유는 `runSafely` 안에서 이미 다 처리하기 때문입니다.
⑤ `do-while`은 **최소 한 번은 실행**합니다. 메뉴를 먼저 보여 주고, 0을 고르면 끝냅니다.
⑥ 0~메뉴 개수 사이 숫자만 받습니다.
⑦ 사용자는 1번부터 고르지만 리스트는 0번부터라 `-1`을 합니다. 고른 메뉴의 `execute()`를 안전하게 실행합니다.
⑧ 메뉴 하나를 실행하는 공통 처리입니다. 오류가 나도 프로그램이 멈추지 않게 합니다.
⑨ 실제 메뉴의 `execute()`가 호출됩니다(다형성). `ConsoleApp`은 `switch`문이 없습니다.
⑩ 업무 오류(자격 없음, 정원 마감 등)는 메시지만 보여 줍니다. 부모 예외 하나로 자식 예외 4개를 모두 받습니다.
⑪ 그 밖의 예상 못 한 오류도 프로그램이 죽지 않게 잡습니다.

---

## 8. Main

### `Main.java` (이윤채)
```java
public class Main {
    public static void main(String[] args) {                                    // ①
        InputReader input = new InputReader();                                  // ②
        ConsoleView view = new ConsoleView();

        // TODO 13주차: LoginMenu 와 저장소·서비스를 만들고 메뉴 6종을 addMenu()로 등록한다.
        MenuAction login = new MenuAction() {                                   // ③
            @Override
            public String getTitle() { return "로그인"; }

            @Override
            public void execute() { view.printMessage("로그인 메뉴는 13주차에 연결합니다."); }
        };

        ConsoleApp app = new ConsoleApp(input, view, login);                    // ④
        app.run();                                                              // ⑤
    }
}
```
① 프로그램 시작점입니다. Java는 `public static void main(String[] args)`부터 실행합니다.
② 입력·출력 객체를 만듭니다.
③ **익명 클래스**입니다. 이름 없는 `MenuAction` 구현을 그 자리에서 만들었습니다. 로그인 메뉴가 아직 없어서 임시로 넣은 것입니다. 9주차 실습 6번에서 배운 문법입니다.
④ 만든 객체들을 `ConsoleApp`에 넘겨 연결합니다. 객체를 밖에서 만들어 넣는 방식이라, 나중에 메뉴를 바꿀 때 `ConsoleApp`은 그대로입니다.
⑤ 프로그램을 실행합니다.
- 지금 실행하면 로그인 안내 → 빈 메인 메뉴(`0. 종료`만 표시)가 나옵니다. 메뉴는 13주차에 연결합니다.

---

## 9. 테스트 코드 구조

JUnit 같은 외부 라이브러리 없이 `main`으로 실행합니다.

| 파일 | 테스트 수 | 확인하는 것 |
|---|---|---|
| `test/.../repository/InMemoryRepositoryTest.java` | 10 | 저장·조회·덮어쓰기·삭제, 없는 ID 삭제 시 예외, 과목·학생을 같은 클래스로 저장(제네릭) |
| `test/.../service/EnrollmentServiceTest.java` (PR #2) | 27 | 신청 성공, 선수과목·학과·학년·교양 영역 규칙, 학점 상한, 정원·대기·1순위, 취소 |

공통 구조는 이렇습니다.
```java
private static int passed = 0, failed = 0;        // 통과·실패 개수를 셈

public static void main(String[] args) {
    enrollSuccess();                              // 시나리오별 메소드 실행
    ...
    System.out.println("통과 " + passed + "개 / 실패 " + failed + "개");
    if (failed > 0) System.exit(1);               // 실패가 있으면 종료 코드 1
}

private static void setUp() { ... }               // 시나리오마다 새 저장소·과목으로 시작
```
- 시나리오마다 `setUp()`으로 새로 시작해서, 앞 테스트 결과가 뒤 테스트에 영향을 주지 않습니다.

---

## 10. 전체 흐름 한 번에 따라가기

**상황:** 학생 박지훈(경영학과 2학년, 학사경고)이 `CS201`(전공필수, 선수과목 CS101)을 신청합니다.

```
EnrollmentService.enroll(박지훈, "CS201")
 ├─ findCourse("CS201")                         → courseRepository.findById → MajorRequired 객체
 ├─ getEnrolledCourses(박지훈)                   → 이번 학기 신청 과목 목록
 ├─ new EnrollmentContext(박지훈, 신청 과목들)
 ├─ course.validateEnrollment(ctx)              ← Course(final)
 │    ├─ validateEligibility(ctx)               ← Course(final)
 │    │    ├─ 이미 이수했나?        student.hasCompleted("CS201")     → 아니오
 │    │    ├─ 이미 신청했나?        ctx.isEnrolled("CS201")            → 아니오
 │    │    ├─ 학점 상한?            현재 + 3 > student.getMaxCredits()  ← ProbationStudent: 12
 │    │    └─ checkEligibility(ctx)              ← MajorRequired가 구현 (다형성)
 │    │         └─ 선수과목 CS101 이수? → 아니오 → ❌ EligibilityException
 │    └─ (여기까지 오지 못함) checkSeat()
 └─ (실행 안 됨) course.enroll(), 저장
```

**결과:** "객체지향프로그래밍 선수과목을 이수하지 않았습니다: CS101". 인원은 그대로이고 저장도 안 됩니다.

**같은 코드, 다른 과목:** 같은 학생이 `CS310`(전공선택, 컴공 2학년 이상)을 신청하면, 같은 순서로 가다가 `MajorElective.checkEligibility()`가 실행되어 **학과 제한**으로 거부됩니다. `GE201`(교양)이면 `GeneralEd.checkEligibility()`가 실행되어 통과합니다.
→ 서비스 코드는 하나인데 **과목 객체에 따라 다른 규칙이 실행되는 것**이 이 프로젝트의 핵심 다형성입니다.
