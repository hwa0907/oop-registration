package registration.domain.course;

/** 이수 구분 */
public enum CourseCategory {
    MAJOR_REQUIRED("전공필수", "전필"),
    MAJOR_ELECTIVE("전공선택", "전선"),
    GENERAL_EDUCATION("교양", "교양");

    private final String displayName;
    private final String shortName;

    CourseCategory(String displayName, String shortName) {
        this.displayName = displayName;
        this.shortName = shortName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getShortName() {
        return shortName;
    }
}
