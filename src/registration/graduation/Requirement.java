package registration.graduation;

import registration.domain.course.Course;

import java.util.List;

/**
 * 졸업요건 한 항목의 규약.
 * 새 요건(예: 영어강의 2과목)을 추가할 때는 이 인터페이스를 구현한 클래스만 추가하면 된다.
 */
public interface Requirement {

    String getName();

    /** 단위 (학점, 영역 등) */
    String getUnit();

    int getRequired();

    /** 주어진 과목 목록으로 채운 양 */
    int calculateEarned(List<Course> courses);
}
