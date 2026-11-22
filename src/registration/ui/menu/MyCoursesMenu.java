package registration.ui.menu;

import registration.domain.course.Course;
import registration.domain.course.Waitlistable;
import registration.domain.student.Student;
import registration.service.EnrollmentService;
import registration.ui.ConsoleView;
import registration.ui.InputReader;
import registration.ui.MenuAction;
import registration.ui.StudentSession;

import java.util.List;
import java.util.Objects;

/** 5. 신청 내역·취소: 신청 과목과 대기 현황을 보여 주고, 과목 코드를 입력하면 수강 또는 대기를 취소한다. */
public class MyCoursesMenu implements MenuAction {
    private final InputReader input;
    private final ConsoleView view;
    private final EnrollmentService enrollmentService;
    private final StudentSession session;

    public MyCoursesMenu(InputReader input, ConsoleView view, EnrollmentService enrollmentService,
                         StudentSession session) {
        this.input = Objects.requireNonNull(input);
        this.view = Objects.requireNonNull(view);
        this.enrollmentService = Objects.requireNonNull(enrollmentService);
        this.session = Objects.requireNonNull(session);
    }

    @Override
    public String getTitle() {
        return "신청 내역·취소";
    }

    @Override
    public void execute() {
        Student student = session.getStudent();

        List<Course> enrolled = enrollmentService.getEnrolledCourses(student);
        view.printMessage("신청 과목 (" + enrollmentService.getEnrolledCredits(student)
                + "/" + student.getMaxCredits() + "학점)");
        view.printCourses(enrolled);

        List<Course> waitlisted = enrollmentService.getWaitlistedCourses(student);
        view.printMessage("대기 중인 과목");
        if (waitlisted.isEmpty()) {
            view.printMessage("  (없음)");
        }
        for (Course course : waitlisted) {
            Waitlistable waitlistable = (Waitlistable) course;   // 대기 목록의 과목은 모두 Waitlistable
            view.printMessage("  " + course.getId() + " " + course.getName()
                    + " | 대기 " + waitlistable.getWaitlistPosition(student) + "번");
        }

        if (enrolled.isEmpty() && waitlisted.isEmpty()) {
            return;
        }
        String code = input.readLine("취소할 과목 코드 (엔터: 돌아가기) : ");
        if (!code.isEmpty()) {
            view.printMessage(enrollmentService.cancel(student, code));
        }
    }
}
