package registration.domain.student;

import java.util.Collection;

/** 일반 학생: 학기당 18학점 */
public class RegularStudent extends Student {

    public RegularStudent(String id, String name, Department department, int year, Collection<String> completed) {
        super(id, name, department, year, completed);
    }

    @Override
    public int getMaxCredits() {
        return 18;
    }

    @Override
    public String getStatusName() {
        return "일반";
    }
}
