package registration.repository;

import registration.domain.course.Course;
import registration.domain.course.CourseCategory;
import registration.domain.course.GeneralArea;
import registration.domain.course.GeneralEd;
import registration.domain.course.MajorRequired;
import registration.domain.student.Department;
import registration.domain.student.RegularStudent;
import registration.domain.student.Student;
import registration.exception.NotFoundException;

import java.util.List;

/**
 * InMemoryRepository 기능 테스트.
 * 외부 라이브러리 없이 main 으로 실행하고, 실패가 있으면 종료 코드 1로 끝난다.
 */
public class InMemoryRepositoryTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        Repository<Course> courses = new InMemoryRepository<>();
        Course oop = new MajorRequired("CS201", "객체지향프로그래밍", "김교수", 3, 40, List.of("CS101"));
        Course writing = new GeneralEd("GE101", "글쓰기", "박교수", 2, 30, GeneralArea.HUMANITIES);
        courses.save(oop);
        courses.save(writing);

        check("저장한 개수", courses.findAll().size() == 2);
        check("ID(과목 코드)로 찾기", courses.findById("CS201").orElseThrow() == oop);
        check("없는 ID는 빈 Optional", courses.findById("XX999").isEmpty());
        check("저장한 순서 유지", courses.findAll().get(0) == oop);
        check("꺼낸 Course가 전공필수로 동작 (다형성)",
                courses.findById("CS201").orElseThrow().category() == CourseCategory.MAJOR_REQUIRED);

        Course newWriting = new GeneralEd("GE101", "비판적 글쓰기", "박교수", 2, 30, GeneralArea.HUMANITIES);
        courses.save(newWriting);
        check("같은 ID로 저장하면 교체", courses.findAll().size() == 2
                && courses.findById("GE101").orElseThrow() == newWriting);

        check("findAll 결과는 수정 불가 (은닉성)",
                throwsException(() -> courses.findAll().clear(), UnsupportedOperationException.class));

        courses.delete("GE101");
        check("삭제", courses.findById("GE101").isEmpty() && courses.findAll().size() == 1);
        check("없는 ID 삭제 시 NotFoundException",
                throwsException(() -> courses.delete("GE101"), NotFoundException.class));

        Repository<Student> students = new InMemoryRepository<>();
        students.save(new RegularStudent("20260001", "홍길동", Department.COMPUTER, 2, List.of("CS101")));
        check("같은 클래스로 학생도 저장 (제네릭)",
                students.findById("20260001").orElseThrow().getMaxCredits() == 18);

        System.out.println();
        System.out.println("통과 " + passed + "개 / 실패 " + failed + "개");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
        } else {
            failed++;
        }
        System.out.println((ok ? "[통과] " : "[실패] ") + name);
    }

    private static boolean throwsException(Runnable action, Class<? extends Exception> expected) {
        try {
            action.run();
            return false;
        } catch (Exception e) {
            return expected.isInstance(e);
        }
    }
}
