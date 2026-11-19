package registration.repository;

import registration.domain.Identifiable;

import java.util.List;
import java.util.Optional;

/**
 * 도메인 객체를 저장하고 꺼내는 저장소의 규약.
 * 서비스는 이 인터페이스에만 의존하고, 실제 저장 방식(메모리, 파일 등)은 구현 클래스가 정한다. (의존성 역전 원칙)
 *
 * @param <T> 저장할 타입. ID로 찾아야 하므로 Identifiable 을 구현한 타입만 받는다.
 */
public interface Repository<T extends Identifiable> {

    /** 저장한다. 같은 ID가 이미 있으면 새 객체로 바꾼다. */
    T save(T entity);

    /** ID로 찾는다. 없으면 빈 Optional 을 돌려준다. */
    Optional<T> findById(String id);

    /** 저장한 순서대로 전부 돌려준다. 돌려받은 목록은 수정할 수 없다. */
    List<T> findAll();

    /** ID로 삭제한다. 없는 ID면 NotFoundException 을 던진다. */
    void delete(String id);
}
