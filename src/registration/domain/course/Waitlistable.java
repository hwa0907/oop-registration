package registration.domain.course;

import registration.domain.student.Student;

/**
 * 대기 신청을 받을 수 있는 과목의 규약.
 * 모든 과목이 대기열을 갖는 것은 아니므로 Course 와 분리된 인터페이스로 둔다. (인터페이스 분리 원칙)
 */
public interface Waitlistable {

    /** 대기열에 추가하고 대기 순번(1부터)을 돌려준다. */
    int joinWaitlist(Student student);

    void leaveWaitlist(Student student);

    /** 대기 순번. 대기 중이 아니면 0 */
    int getWaitlistPosition(Student student);

    int getWaitlistSize();
}
