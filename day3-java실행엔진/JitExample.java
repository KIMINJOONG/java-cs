public class JitExample {
    public static void main(String[] args) {
        long sum = 0;

        // 20,000번 호출 -> C1(약 2,000회), C2(약 15,000회) 임계값을 넘기며 JIT 컴파일 유도
        for (int i = 0; i < 20_000; i++) {
            sum += hotMethod(i);
        }

        // 죽은 코드 제거(Dead Code Elimination) 방지용 출력
        System.out.println("결과: " + sum);
    }

    // JIT 컴파일러가 프로파일링 후 기계어로 변환할 타겟 메서드
    public static long hotMethod(int x) {
        return (long) x * x + x;
    }
}