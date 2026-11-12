package registration.exception;

/** 선수과목 미이수, 학과·학년 제한, 이미 이수·신청한 과목 등 신청 자격이 없을 때 */
public class EligibilityException extends RegistrationException {
    public EligibilityException(String message) {
        super(message);
    }
}
