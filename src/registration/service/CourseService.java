package registration.service;

import registration.domain.course.Course;
import registration.domain.course.CourseCategory;
import registration.exception.NotFoundException;
import registration.exception.RegistrationException;
import registration.repository.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** 개설 과목 조회·검색을 맡는다. */
public class CourseService {
    private final Repository<Course> courseRepository;

    public CourseService(Repository<Course> courseRepository) {
        this.courseRepository = Objects.requireNonNull(courseRepository);
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    /** 이수 구분(전공필수·전공선택·교양)별 과목 */
    public List<Course> findByCategory(CourseCategory category) {
        List<Course> result = new ArrayList<>();
        for (Course course : courseRepository.findAll()) {
            if (course.category() == category) {
                result.add(course);
            }
        }
        return result;
    }

    /** 과목명·과목 코드·교수명에 검색어가 들어간 과목. 대소문자는 구분하지 않고, 빈 검색어면 전체를 돌려준다. */
    public List<Course> search(String keyword) {
        String word = keyword.trim().toLowerCase();
        List<Course> result = new ArrayList<>();
        for (Course course : courseRepository.findAll()) {
            if (course.getName().toLowerCase().contains(word)
                    || course.getId().toLowerCase().contains(word)
                    || course.getProfessor().toLowerCase().contains(word)) {
                result.add(course);
            }
        }
        return result;
    }

    /** 과목 코드로 찾는다. 소문자나 앞뒤 공백이 섞여 있어도 찾는다. */
    public Course getCourse(String courseCode) {
        String code = courseCode.trim().toUpperCase();
        if (code.isEmpty()) {
            throw new RegistrationException("과목 코드를 입력하세요.");
        }
        return courseRepository.findById(code)
                .orElseThrow(() -> new NotFoundException("과목 코드 " + code + "을(를) 찾을 수 없습니다."));
    }
}
