package registration.graduation;

import registration.domain.course.Course;
import registration.domain.course.GeneralArea;
import registration.domain.course.GeneralEd;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** 지정한 교양 영역마다 한 과목 이상 이수해야 하는 요건 */
public class GeneralAreaRequirement implements Requirement {
    private final Set<GeneralArea> areas;

    public GeneralAreaRequirement(Set<GeneralArea> areas) {
        this.areas = EnumSet.copyOf(areas);
    }

    @Override
    public String getName() {
        return "교양 영역(" + areas.stream().map(GeneralArea::getDisplayName).collect(Collectors.joining("·")) + ")";
    }

    @Override
    public String getUnit() {
        return "영역";
    }

    @Override
    public int getRequired() {
        return areas.size();
    }

    @Override
    public int calculateEarned(List<Course> courses) {
        return (int) courses.stream()
                .filter(course -> course instanceof GeneralEd)
                .map(course -> ((GeneralEd) course).getArea())
                .filter(areas::contains)
                .distinct()
                .count();
    }
}
