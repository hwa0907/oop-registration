package registration;

import registration.config.SampleData;
import registration.domain.course.Course;
import registration.domain.course.CourseCategory;
import registration.domain.course.GeneralArea;
import registration.domain.enrollment.Enrollment;
import registration.domain.student.Student;
import registration.graduation.CategoryCreditRequirement;
import registration.graduation.GeneralAreaRequirement;
import registration.graduation.GraduationAudit;
import registration.graduation.TotalCreditRequirement;
import registration.repository.InMemoryRepository;
import registration.repository.Repository;
import registration.service.CourseService;
import registration.service.EnrollmentService;
import registration.service.GraduationService;
import registration.service.StudentService;
import registration.ui.ConsoleApp;
import registration.ui.ConsoleView;
import registration.ui.InputReader;
import registration.ui.StudentSession;
import registration.ui.menu.CartMenu;
import registration.ui.menu.CourseSearchMenu;
import registration.ui.menu.EnrollMenu;
import registration.ui.menu.GraduationMenu;
import registration.ui.menu.LoginMenu;
import registration.ui.menu.MyCoursesMenu;

import java.util.EnumSet;
import java.util.List;

/** 프로그램 진입점: 필요한 객체를 만들어 연결하고 ConsoleApp 을 실행한다. */
public class Main {

    public static void main(String[] args) {
        createApp(new InputReader()).run();
    }

    /**
     * 객체를 만들고 서로 연결한다.
     * 어떤 구현(InMemoryRepository 등)을 쓸지는 여기 한 곳에서만 정하고, 서비스와 메뉴는 인터페이스만 안다. (의존성 역전 원칙)
     */
    public static ConsoleApp createApp(InputReader input) {
        // 저장소
        Repository<Course> courseRepository = new InMemoryRepository<>();
        Repository<Student> studentRepository = new InMemoryRepository<>();
        Repository<Enrollment> enrollmentRepository = new InMemoryRepository<>();
        for (Course course : SampleData.courses()) {
            courseRepository.save(course);
        }
        for (Student student : SampleData.students()) {
            studentRepository.save(student);
        }

        // 졸업요건 (학점 기준은 필요하면 여기서만 바꾸면 된다)
        GraduationAudit audit = new GraduationAudit(List.of(
                new TotalCreditRequirement(130),
                new CategoryCreditRequirement(CourseCategory.MAJOR_REQUIRED, 12),
                new CategoryCreditRequirement(CourseCategory.MAJOR_ELECTIVE, 9),
                new GeneralAreaRequirement(EnumSet.allOf(GeneralArea.class))));

        // 서비스
        CourseService courseService = new CourseService(courseRepository);
        StudentService studentService = new StudentService(studentRepository);
        EnrollmentService enrollmentService = new EnrollmentService(courseRepository, enrollmentRepository);
        GraduationService graduationService = new GraduationService(courseRepository, enrollmentService, audit);

        // 화면
        ConsoleView view = new ConsoleView();
        StudentSession session = new StudentSession();
        LoginMenu login = new LoginMenu(input, view, studentService, session);

        ConsoleApp app = new ConsoleApp(input, view, login);
        app.addMenu(login);   // 메인 메뉴에서 다른 학생으로 바꿀 때
        app.addMenu(new CourseSearchMenu(input, view, courseService));
        app.addMenu(new EnrollMenu(input, view, enrollmentService, courseService, session));
        app.addMenu(new CartMenu(input, view, enrollmentService, session));
        app.addMenu(new MyCoursesMenu(input, view, enrollmentService, session));
        app.addMenu(new GraduationMenu(view, graduationService, session));
        return app;
    }
}
