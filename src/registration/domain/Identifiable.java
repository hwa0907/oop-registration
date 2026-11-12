package registration.domain;

/**
 * 저장소(Repository)에 보관할 수 있는 객체의 규약.
 * 고유 ID를 가진 도메인 객체는 이 인터페이스를 구현한다.
 */
public interface Identifiable {
    String getId();
}
