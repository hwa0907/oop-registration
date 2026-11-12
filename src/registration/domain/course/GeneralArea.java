package registration.domain.course;

/** 교양 영역 */
public enum GeneralArea {
    HUMANITIES("인문"),
    SOCIAL("사회"),
    NATURAL("자연"),
    LANGUAGE("외국어");

    private final String displayName;

    GeneralArea(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
