public class Example {
    public static void main(String[] args) {
        System.out.println("=== 1. main 시작 (아직 User 로딩 전) ===");

        // 여기서 처음으로 User 클래스를 만남 -> 이 순간 ClassLoader가 동적 로딩!
        System.out.println("=== 2. 이제 new User() 호출 ===");
        User u = new User();

        System.out.println("=== 3. User 생성 완료 ===");

        // 실행되지 않는 분기 -> Unused 클래스는 끝까지 로딩되지 않음
        if (false) {
            Unused unused = new Unused();
        }

        System.out.println("=== 4. 프로그램 종료 ===");
    }
}

class User {
    // static 블록은 클래스가 Method Area에 로딩·초기화될 때 딱 1번 실행됨
    static {
        System.out.println(">>> [User] 클래스가 메모리에 로딩 & 초기화됨!");
    }

    public User() {
        System.out.println(">>> [User] 객체가 Heap에 생성됨!");
    }
}

class Unused {
    static {
        System.out.println(">>> [Unused] 이 문장은 절대 출력되지 않습니다!");
    }
}