package registration.repository;

import registration.domain.Identifiable;
import registration.exception.NotFoundException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * 프로그램이 실행되는 동안 메모리(Map)에 보관하는 저장소.
 * 과목·학생·신청 내역 모두 이 클래스 하나로 저장한다. (제네릭)
 */
public class InMemoryRepository<T extends Identifiable> implements Repository<T> {
    private final Map<String, T> store = new LinkedHashMap<>(); // ID → 객체, 넣은 순서 유지

    @Override
    public T save(T entity) {
        Objects.requireNonNull(entity);
        store.put(entity.getId(), entity);
        return entity;
    }

    @Override
    public Optional<T> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<T> findAll() {
        return List.copyOf(store.values());
    }

    @Override
    public void delete(String id) {
        if (store.remove(id) == null) {
            throw new NotFoundException(id + "을(를) 찾을 수 없습니다.");
        }
    }
}
