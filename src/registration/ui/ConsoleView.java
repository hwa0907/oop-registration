package registration.ui;

import registration.domain.course.Course;

import java.util.List;

/** 콘솔 출력만 담당한다. 화면에 어떻게 보일지는 이 클래스에서만 정한다. */
public class ConsoleView {

    public void printTitle(String title) {
        System.out.println();
        System.out.println("===== " + title + " =====");
    }

    public void printSection(String name) {
        System.out.println();
        System.out.println("[ " + name + " ]");
    }

    public void printMessage(String message) {
        System.out.println(message);
    }

    public void printError(String message) {
        System.out.println("[오류] " + message);
    }

    /** 메뉴 목록을 번호와 함께 출력하고, 마지막에 0번 종료를 붙인다. */
    public void printMenu(List<MenuAction> menus) {
        for (int i = 0; i < menus.size(); i++) {
            System.out.println((i + 1) + ". " + menus.get(i).getTitle());
        }
        System.out.println("0. 종료");
    }

    /** 과목 목록, 신청 내역 등을 번호와 함께 출력한다. */
    public void printList(List<?> items) {
        if (items.isEmpty()) {
            System.out.println("(없음)");
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            System.out.println((i + 1) + ". " + items.get(i));
        }
    }

    /** 과목 목록을 한 줄씩 출력한다: 코드 이름 | 구분 학점 | 교수 | 인원 | 신청 조건 */
    public void printCourses(List<Course> courses) {
        if (courses.isEmpty()) {
            System.out.println("  (없음)");
            return;
        }
        for (Course course : courses) {
            System.out.println("  " + formatCourse(course));
        }
    }

    public String formatCourse(Course course) {
        return course.getId() + " " + course.getName()
                + " | " + course.category().getShortName() + " " + course.getCredits() + "학점"
                + " | " + course.getProfessor()
                + " | " + course.getSeatStatus()
                + " | " + course.getRequirementDescription();
    }
}
