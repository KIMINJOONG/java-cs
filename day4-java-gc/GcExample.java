class Node {
    String name;
    Node ref; // 다른 객체를 참조할 필드

    Node(String name) {
        this.name = name;
    }
}

public class GcExample {
    public static void main(String[] args) {
        createCycle(); // 메서드 호출

        // 이 시점에 Stack의 지역 변수(a, b)는 모두 사라졌음!
        // Heap에는 A ↔ B가 서로 참조한 채로 남아 있지만,
        // Root Space(Stack, static)에서 닿을 수 있는 경로가 없음.
        
        System.gc(); // (참고: 실제 GC 실행을 요청할 뿐, 즉시 실행을 보장하진 않음)
    }

    static void createCycle() {
        Node a = new Node("A"); // Stack의 a -> Heap의 A
        Node b = new Node("B"); // Stack의 b -> Heap의 B

        // 서로를 참조 (순환 참조 발생!)
        a.ref = b; // A -> B
        b.ref = a; // B -> A

        // createCycle() 메서드가 끝나는 순간 Stack의 a, b가 제거됨!
    }
}