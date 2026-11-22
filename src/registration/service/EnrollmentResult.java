package registration.service;

/** 장바구니 일괄 신청에서 과목 하나의 결과 */
public record EnrollmentResult(String courseCode, boolean success, String message) {
}
