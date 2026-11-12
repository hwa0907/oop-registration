package registration.domain.student;

/** 학과 */
public enum Department {
    COMPUTER("컴퓨터공학과"),
    BUSINESS("경영학과");

    private final String displayName;

    Department(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
