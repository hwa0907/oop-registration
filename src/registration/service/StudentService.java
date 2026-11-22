package registration.service;

import registration.domain.student.Student;
import registration.exception.NotFoundException;
import registration.repository.Repository;

import java.util.List;
import java.util.Objects;

/** 학생 목록 조회와 학번으로 학생 찾기를 맡는다. (로그인 화면에서 사용) */
public class StudentService {
    private final Repository<Student> studentRepository;

    public StudentService(Repository<Student> studentRepository) {
        this.studentRepository = Objects.requireNonNull(studentRepository);
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Student getStudent(String studentId) {
        String id = studentId.trim();
        return studentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("학번 " + id + "인 학생이 없습니다."));
    }
}
