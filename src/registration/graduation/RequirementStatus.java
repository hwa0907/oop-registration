package registration.graduation;

/** 졸업요건 한 항목의 진행 상황: 이수 완료분과 이번 학기 신청분을 포함한 예상치 */
public record RequirementStatus(String name, String unit, int required, int earned, int expected) {

    public boolean isSatisfied() {
        return earned >= required;
    }

    public boolean isExpectedToSatisfy() {
        return expected >= required;
    }
}
