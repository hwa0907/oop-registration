package registration.domain.student;

import registration.exception.RegistrationException;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 수강 장바구니. 담은 순서대로 과목 코드를 보관한다.
 * 목록은 외부에 읽기 전용으로만 공개하고, add()/remove()로만 바꿀 수 있다.
 */
public class Cart {
    public static final int MAX_SIZE = 10;

    private final Set<String> courseCodes = new LinkedHashSet<>();

    public void add(String courseCode) {
        if (courseCodes.contains(courseCode)) {
            throw new RegistrationException(courseCode + " 과목은 이미 장바구니에 있습니다.");
        }
        if (courseCodes.size() >= MAX_SIZE) {
            throw new RegistrationException("장바구니에는 최대 " + MAX_SIZE + "과목까지 담을 수 있습니다.");
        }
        courseCodes.add(courseCode);
    }

    public void remove(String courseCode) {
        if (!courseCodes.remove(courseCode)) {
            throw new RegistrationException(courseCode + " 과목은 장바구니에 없습니다.");
        }
    }

    public boolean contains(String courseCode) {
        return courseCodes.contains(courseCode);
    }

    public List<String> getCourseCodes() {
        return List.copyOf(courseCodes);
    }

    public boolean isEmpty() {
        return courseCodes.isEmpty();
    }
}
