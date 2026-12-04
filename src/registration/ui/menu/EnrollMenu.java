package registration.ui.menu;

import registration.domain.course.Course;
import registration.domain.course.Waitlistable;
import registration.domain.enrollment.Enrollment;
import registration.domain.student.Student;
import registration.exception.CapacityException;
import registration.service.CourseService;
import registration.service.EnrollmentService;
import registration.ui.ConsoleView;
import registration.ui.InputReader;
import registration.ui.MenuAction;
import registration.ui.StudentSession;

import java.util.Objects;

/** 3. 수강신청: 과목 코드로 신청한다. 정원이 찬 전공필수는 대기 신청을 권한다. */
public class EnrollMenu implements MenuAction {
    private final InputReader input;
    private final ConsoleView view;
    private final EnrollmentService enrollmentService;
    private final CourseService courseService;
    private final StudentSession session;

    public EnrollMenu(InputReader input, ConsoleView view, EnrollmentService enrollmentService,
                      CourseService courseService, StudentSession session) {
        this.input = Objects.requireNonNull(input);
        this.view = Objects.requireNonNull(view);
        this.enrollmentService = Objects.requireNonNull(enrollmentService);
        this.courseService = Objects.requireNonNull(courseService);
        this.session = Objects.requireNonNull(session);
    }

    @Override
    public String getTitle() {
        return "수강신청";
    }

    @Override
    public void execute() {
        Student student = session.getStudent();
        String code = input.readLine("신청할 과목 코드 : ");

        try {
            Enrollment enrollment = enrollmentService.enroll(student, code);
            view.printMessage(enrollment.getCourse().getName() + " 신청 완료 ("
                    + enrollmentService.getEnrolledCredits(student) + "/" + student.getMaxCredits() + "학점)");
        } catch (CapacityException e) {
            view.printError(e.getMessage());
            offerWaitlist(student, code);
        }
    }

    /** 대기를 받는 과목(Waitlistable)이면 대기 신청할지 묻는다. */
    private void offerWaitlist(Student student, String code) {
        Course course = courseService.getCourse(code);
        if (!(course instanceof Waitlistable)) {
            return;
        }
        int current = ((Waitlistable) course).getWaitlistPosition(student);
        if (current > 0) {   // 이미 대기 중이면 다시 묻지 않고 순번만 알려 준다.
            view.printMessage("이미 " + course.getName() + " 대기 " + current + "번입니다.");
            return;
        }
        String answer = input.readLine("대기 신청할까요? (y/n) : ");
        if (answer.equalsIgnoreCase("y")) {
            int position = enrollmentService.joinWaitlist(student, code);
            view.printMessage(course.getName() + " 대기 " + position + "번으로 신청했습니다.");
        }
    }
}
