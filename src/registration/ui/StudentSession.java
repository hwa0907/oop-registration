package registration.ui;

import registration.domain.student.Student;
import registration.exception.RegistrationException;

import java.util.Objects;

/** 지금 로그인한 학생을 기억한다. 메뉴들은 이 객체에서 현재 학생을 꺼내 쓴다. */
public class StudentSession {
    private Student current;

    public void login(Student student) {
        current = Objects.requireNonNull(student);
    }

    public Student getStudent() {
        if (current == null) {
            throw new RegistrationException("먼저 학생을 선택하세요.");
        }
        return current;
    }

    public boolean isLoggedIn() {
        return current != null;
    }
}
