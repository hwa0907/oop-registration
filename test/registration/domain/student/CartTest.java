package registration.domain.student;

import registration.exception.RegistrationException;

import java.util.List;

/**
 * Cart(장바구니) 기능 테스트.
 * 외부 라이브러리 없이 main 으로 실행하고, 실패가 있으면 종료 코드 1로 끝난다.
 */
public class CartTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        Student student = new RegularStudent("20260001", "홍길동", Department.COMPUTER, 2, List.of());
        Cart cart = student.getCart();

        check("새 학생의 장바구니는 비어 있음", cart.isEmpty());
        check("학생마다 같은 장바구니를 계속 돌려줌", student.getCart() == cart);

        cart.add("CS201");
        cart.add("GE101");
        check("담은 순서대로 보관", cart.getCourseCodes().equals(List.of("CS201", "GE101")));
        check("contains", cart.contains("GE101") && !cart.contains("CS999"));
        check("같은 과목 두 번 담기 거부", throwsException(() -> cart.add("CS201"), RegistrationException.class));

        cart.remove("CS201");
        check("빼기", cart.getCourseCodes().equals(List.of("GE101")));
        check("없는 과목 빼기 거부", throwsException(() -> cart.remove("CS201"), RegistrationException.class));

        check("목록은 수정 불가 (은닉성)",
                throwsException(() -> cart.getCourseCodes().add("XX"), UnsupportedOperationException.class));

        Cart full = new Cart();
        for (int i = 1; i <= Cart.MAX_SIZE; i++) {
            full.add("C" + i);
        }
        check("최대 " + Cart.MAX_SIZE + "과목 초과 거부", throwsException(() -> full.add("OVER"), RegistrationException.class));

        Student other = new RegularStudent("20260002", "김철수", Department.COMPUTER, 2, List.of());
        check("다른 학생의 장바구니와 섞이지 않음", other.getCart().isEmpty());

        System.out.println();
        System.out.println("통과 " + passed + "개 / 실패 " + failed + "개");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
        } else {
            failed++;
        }
        System.out.println((ok ? "[통과] " : "[실패] ") + name);
    }

    private static boolean throwsException(Runnable action, Class<? extends Exception> expected) {
        try {
            action.run();
            return false;
        } catch (Exception e) {
            return expected.isInstance(e);
        }
    }
}
