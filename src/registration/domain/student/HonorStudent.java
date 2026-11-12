package registration.domain.student;

import java.util.Collection;

/** 직전 학기 성적우수 학생: 학기당 21학점까지 신청 가능 */
public class HonorStudent extends Student {

    public HonorStudent(String id, String name, Department department, int year, Collection<String> completed) {
        super(id, name, department, year, completed);
    }

    @Override
    public int getMaxCredits() {
        return 21;
    }

    @Override
    public String getStatusName() {
        return "성적우수";
    }
}
