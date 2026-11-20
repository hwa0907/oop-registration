package registration.domain.student;

import registration.domain.Identifiable;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * 학생의 공통 정보와 동작을 정의하는 추상 클래스.
 * - 은닉성: 이수 과목 목록은 생성 시에만 정해지고 외부에는 읽기 전용으로 공개한다.
 * - 추상성/다형성: 학기당 최대 신청 학점은 학적 상태별 하위 클래스가 결정한다.
 */
public abstract class Student implements Identifiable {
    private final String id;
    private final String name;
    private final Department department;
    private final int year;
    private final Set<String> completedCourseCodes;
    private final Cart cart = new Cart();

    protected Student(String id, String name, Department department, int year, Collection<String> completedCourseCodes) {
        if (year < 1 || year > 4) {
            throw new IllegalArgumentException("학년은 1~4 사이여야 합니다.");
        }
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.department = Objects.requireNonNull(department);
        this.year = year;
        this.completedCourseCodes = new LinkedHashSet<>(completedCourseCodes);
    }

    /** 학기당 최대 신청 가능 학점 */
    public abstract int getMaxCredits();

    /** 학적 상태 이름 (일반, 성적우수, 학사경고) */
    public abstract String getStatusName();

    public boolean hasCompleted(String courseCode) {
        return completedCourseCodes.contains(courseCode);
    }

    public Set<String> getCompletedCourseCodes() {
        return Collections.unmodifiableSet(completedCourseCodes);
    }

    @Override
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Department getDepartment() {
        return department;
    }

    public int getYear() {
        return year;
    }

    /** 이 학생의 장바구니. 학생이 생길 때 같이 생기고, 담기·빼기는 Cart 의 메소드로만 한다. */
    public Cart getCart() {
        return cart;
    }

    @Override
    public String toString() {
        return String.format("%s(%s) %s %d학년 · %s", name, id, department.getDisplayName(), year, getStatusName());
    }
}
