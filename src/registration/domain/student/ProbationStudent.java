package registration.domain.student;

import java.util.Collection;

/** 학사경고 학생: 학기당 12학점으로 제한 */
public class ProbationStudent extends Student {

    public ProbationStudent(String id, String name, Department department, int year, Collection<String> completed) {
        super(id, name, department, year, completed);
    }

    @Override
    public int getMaxCredits() {
        return 12;
    }

    @Override
    public String getStatusName() {
        return "학사경고";
    }
}
