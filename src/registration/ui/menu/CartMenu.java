package registration.ui.menu;

import registration.domain.course.Course;
import registration.domain.student.Cart;
import registration.domain.student.Student;
import registration.exception.RegistrationException;
import registration.service.EnrollmentResult;
import registration.service.EnrollmentService;
import registration.ui.ConsoleView;
import registration.ui.InputReader;
import registration.ui.MenuAction;
import registration.ui.StudentSession;

import java.util.List;
import java.util.Objects;

/** 4. 장바구니: 담기·빼기·일괄 신청. 0을 고를 때까지 장바구니 화면에 머문다. */
public class CartMenu implements MenuAction {
    private final InputReader input;
    private final ConsoleView view;
    private final EnrollmentService enrollmentService;
    private final StudentSession session;

    public CartMenu(InputReader input, ConsoleView view, EnrollmentService enrollmentService, StudentSession session) {
        this.input = Objects.requireNonNull(input);
        this.view = Objects.requireNonNull(view);
        this.enrollmentService = Objects.requireNonNull(enrollmentService);
        this.session = Objects.requireNonNull(session);
    }

    @Override
    public String getTitle() {
        return "장바구니";
    }

    @Override
    public void execute() {
        Student student = session.getStudent();
        int choice;
        do {
            List<Course> courses = enrollmentService.getCartCourses(student);
            view.printMessage("장바구니 (" + courses.size() + "/" + Cart.MAX_SIZE + "과목)");
            view.printCourses(courses);
            view.printMessage("1. 담기  2. 빼기  3. 일괄 신청  0. 돌아가기");
            choice = input.readInt("선택 : ", 0, 3);

            try {
                if (choice == 1) {
                    enrollmentService.addToCart(student, input.readLine("담을 과목 코드 : "));
                    view.printMessage("담았습니다.");
                } else if (choice == 2) {
                    enrollmentService.removeFromCart(student, input.readLine("뺄 과목 코드 : "));
                    view.printMessage("뺐습니다.");
                } else if (choice == 3) {
                    printResults(enrollmentService.enrollCart(student));
                }
            } catch (RegistrationException e) {
                view.printError(e.getMessage());   // 장바구니 화면에 머물면서 다시 고를 수 있게 한다.
            }
        } while (choice != 0);
    }

    private void printResults(List<EnrollmentResult> results) {
        for (EnrollmentResult result : results) {
            String mark = result.success() ? "[성공] " : "[실패] ";
            view.printMessage(mark + result.courseCode() + " " + result.message());
        }
    }
}
