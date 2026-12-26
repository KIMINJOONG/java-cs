public class JitTest {
    public static void main(String[] args) {
        for (int i = 1; i <= 20000; i++) {
            long start = System.nanoTime();
            getUser(i); // 테스트할 메서드
            long end = System.nanoTime();

            // 주요 구간에서만 시간 출력 (단위: 나노초)
            if (i == 1 || i == 100 || i == 2000 || i == 15000 || i == 20000) {
                System.out.printf("%5d번째 호출: %d ns%n", i, (end - start));
            }
        }
    }

    static String getUser(int id) {
        return "user-" + id + "-" + (id * 2);
    }
}