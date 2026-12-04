package registration.ui.menu;

import registration.domain.course.Course;
import registration.domain.course.CourseCategory;
import registration.service.CourseService;
import registration.ui.ConsoleView;
import registration.ui.InputReader;
import registration.ui.MenuAction;

import java.util.List;
import java.util.Objects;

/** 2. 개설 과목 조회: 전체 / 이수 구분별 / 검색어(과목명·코드·교수명) */
public class CourseSearchMenu implements MenuAction {
    private final InputReader input;
    private final ConsoleView view;
    private final CourseService courseService;

    public CourseSearchMenu(InputReader input, ConsoleView view, CourseService courseService) {
        this.input = Objects.requireNonNull(input);
        this.view = Objects.requireNonNull(view);
        this.courseService = Objects.requireNonNull(courseService);
    }

    @Override
    public String getTitle() {
        return "개설 과목 조회";
    }

    @Override
    public void execute() {
        view.printMessage("1. 전체  2. 이수 구분별  3. 검색어  0. 돌아가기");
        int choice = input.readInt("선택 : ", 0, 3);
        if (choice == 0) {
            return;   // 다른 화면처럼 0으로 돌아갈 수 있게 한다.
        }

        List<Course> courses;
        if (choice == 1) {
            courses = courseService.getAllCourses();
        } else if (choice == 2) {
            courses = courseService.findByCategory(chooseCategory());
        } else {
            String keyword = input.readLine("검색어 (과목명·코드·교수명) : ");
            courses = courseService.search(keyword);
        }

        view.printMessage(courses.size() + "과목");
        view.printCourses(courses);
    }

    private CourseCategory chooseCategory() {
        CourseCategory[] categories = CourseCategory.values();
        for (int i = 0; i < categories.length; i++) {
            view.printMessage((i + 1) + ". " + categories[i].getDisplayName());
        }
        int choice = input.readInt("이수 구분 : ", 1, categories.length);
        return categories[choice - 1];
    }
}
