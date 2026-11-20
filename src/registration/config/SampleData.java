package registration.config;

import registration.domain.course.Course;
import registration.domain.course.GeneralArea;
import registration.domain.course.GeneralEd;
import registration.domain.course.MajorElective;
import registration.domain.course.MajorRequired;
import registration.domain.student.Department;
import registration.domain.student.HonorStudent;
import registration.domain.student.ProbationStudent;
import registration.domain.student.RegularStudent;
import registration.domain.student.Student;

import java.util.List;

/**
 * 시연용 샘플 데이터: 개설 과목 12개와 학생 4명.
 * Main 에서 저장소에 넣어 사용한다. 호출할 때마다 새 객체를 만들어서 실행마다 처음 상태로 시작한다.
 *
 * 시연 포인트
 * - CS201(정원 2명): 두 명이 신청하면 마감 → 대기 신청 시연
 * - 박지훈(경영학과, 학사경고 12학점): 컴공 전공선택 학과 제한, 학점 상한 시연
 * - 이서연(성적우수 21학점, GE102 이수): 장바구니에 GE102를 담으면 "이미 이수" 실패 시연
 */
public final class SampleData {

    private SampleData() {
        // 객체를 만들지 않고 static 메소드로만 사용한다.
    }

    public static List<Course> courses() {
        return List.of(
                new MajorRequired("CS101", "프로그래밍기초", "정다은", 3, 40, List.of()),
                new MajorRequired("CS201", "객체지향프로그래밍", "한지수", 3, 2, List.of("CS101")),
                new MajorRequired("CS202", "자료구조", "오세훈", 3, 30, List.of("CS101")),
                new MajorRequired("CS301", "알고리즘", "오세훈", 3, 30, List.of("CS202")),
                new MajorElective("CS310", "데이터베이스", "문가영", 3, 30, Department.COMPUTER, 2),
                new MajorElective("CS320", "모바일프로그래밍", "백승우", 3, 25, Department.COMPUTER, 3),
                new MajorElective("BA210", "마케팅원론", "윤서진", 3, 40, Department.BUSINESS, 2),
                new GeneralEd("GE101", "글쓰기와 소통", "임하늘", 2, 50, GeneralArea.HUMANITIES),
                new GeneralEd("GE102", "철학의 이해", "강도윤", 3, 50, GeneralArea.HUMANITIES),
                new GeneralEd("GE201", "경제학의 이해", "서유진", 3, 50, GeneralArea.SOCIAL),
                new GeneralEd("GE301", "생명과학과 사회", "남궁현", 3, 50, GeneralArea.NATURAL),
                new GeneralEd("GE401", "영어회화", "Emily Park", 2, 30, GeneralArea.LANGUAGE)
        );
    }

    public static List<Student> students() {
        return List.of(
                new RegularStudent("20231234", "김민준", Department.COMPUTER, 2, List.of("CS101", "GE101")),
                new HonorStudent("20221111", "이서연", Department.COMPUTER, 3, List.of("CS101", "CS202", "GE102", "GE201")),
                new ProbationStudent("20235678", "박지훈", Department.BUSINESS, 2, List.of("GE101")),
                new RegularStudent("20230007", "최유나", Department.COMPUTER, 2, List.of("CS101"))
        );
    }
}
