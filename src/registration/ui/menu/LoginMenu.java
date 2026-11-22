package registration.ui.menu;

import registration.domain.student.Student;
import registration.service.StudentService;
import registration.ui.ConsoleView;
import registration.ui.InputReader;
import registration.ui.MenuAction;
import registration.ui.StudentSession;

import java.util.Objects;

/** 1. 학생 선택(로그인): 학번을 입력받아 현재 학생으로 정한다. 메인 메뉴에서 다시 고르면 다른 학생으로 바꾼다. */
public class LoginMenu implements MenuAction {
    private final InputReader input;
    private final ConsoleView view;
    private final StudentService studentService;
    private final StudentSession session;

    public LoginMenu(InputReader input, ConsoleView view, StudentService studentService, StudentSession session) {
        this.input = Objects.requireNonNull(input);
        this.view = Objects.requireNonNull(view);
        this.studentService = Objects.requireNonNull(studentService);
        this.session = Objects.requireNonNull(session);
    }

    @Override
    public String getTitle() {
        return "학생 선택(로그인)";
    }

    @Override
    public void execute() {
        view.printMessage("학생 목록");
        for (Student student : studentService.getAllStudents()) {
            view.printMessage("  " + student + " · 최대 " + student.getMaxCredits() + "학점");
        }
        String id = input.readLine("학번 : ");
        Student student = studentService.getStudent(id);   // 없는 학번이면 NotFoundException
        session.login(student);
        view.printMessage(student.getName() + "님, 환영합니다.");
    }
}
