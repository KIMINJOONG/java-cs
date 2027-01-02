## 다형성(Polymorphism)이 무엇이고, 왜 필요한가요?

- **다형성(Polymorphism)**은 **하나의 타입(인터페이스·부모 클래스)으로 여러 구현체(자식 클래스)를 다룰 수 있게 하여, 동일한 메서드 호출이라도 실제 객체에 따라 각기 다르게 동작하는 성질**입니다.
- 자바에서는 주로 **상속/인터페이스**와 **메서드 오버라이딩(Overriding)**을 통해 구현합니다.

### 2. 왜 필요한가요? (실무적 이유 3가지)

1. **역할과 구현의 분리 (결합도 감소):**
   - 사용하는 쪽(클라이언트)은 내부 구현체(`CardPayment`, `KakaoPayment`)를 알 필요 없이 **역할(인터페이스, `Payment`)에만 의존**합니다.
   - 구현체를 갈아 끼워도 클라이언트 코드는 영향을 받지 않습니다.
2. **확장성과 유지보수성 향상 (OCP: 개방-폐쇄 원칙):**
   - 새로운 기능(예: `NaverPayment`)이 추가되어도 **기존 호출 코드는 수정하지 않고(Closed)**, 인터페이스를 구현한 **새 클래스만 추가(Open)**하면 됩니다.
3. **조건문(`if-else`, `switch`) 제거 및 코드 간결화:**
   - 타입별로 분기 처리하던 중복 코드를 없애고, `payment.pay()`라는 단일 호출로 일관되게 처리할 수 있습니다.

### 3. 자바 코드 예시 (Before vs After)

#### ❌ 다형성이 없을 때 (새 결제 수단마다 기존 코드 수정 필요)

```java
public void processOrder(String type) {
    if (type.equals("CARD")) {
        // 카드 결제 로직
    } else if (type.equals("KAKAO")) {
        // 카카오페이 결제 로직
    }
    // 네이버페이가 추가되면 else if를 계속 늘려야 함
}
```

#### ✅ 다형성을 적용했을 때 (기존 코드 수정 없이 확장 가능)

```java
public interface Payment {
    void pay();
}

public class CardPayment implements Payment {
    @Override
    public void pay() {
        System.out.println("카드로 결제합니다.");
    }
}

public class KakaoPayment implements Payment {
    @Override
    public void pay() {
        System.out.println("카카오페이로 결제합니다.");
    }
}

// 클라이언트(주문 서비스)는 인터페이스(역할)에만 의존
public class OrderService {
    public void processOrder(Payment payment) {
        payment.pay(); // 실제 들어온 구현체에 따라 다르게 동작
    }
}
```

## instanceof 키워드를 사용하면 어떤 문제가 있나요?

1. **OCP(개방-폐쇄 원칙) 위반:** 새로운 구현체가 추가될 때마다 `if (x instanceof NewType)` 분기문을 기존 코드에 계속 추가(수정)해야 함.
2. **다형성 및 캡슐화 훼손:** 클라이언트가 인터페이스(역할)뿐만 아니라 구체적인 하위 클래스 타입에 모두 의존하게 되어 결합도가 높아짐.
3. **코드 중복 및 런타임 오류 위험:** 동일한 타입 검사 로직이 여러 곳에 흩어지기 쉽고, 분기 누락이나 잘못된 다운캐스팅 시 런타임 버그로 이어질 수 있음.

### 2. 코드 예시 (Bad vs Good)

#### ❌ 나쁜 예 (`instanceof` 남용 - 다형성 포기)

```java
public void processOrder(Payment payment) {
    if (payment instanceof CardPayment) {
        ((CardPayment) payment).payByCard();
    } else if (payment instanceof KakaoPayment) {
        ((KakaoPayment) payment).payByKakao();
    }
    // 네이버페이가 추가되면 이 메서드를 또 수정해야 함!
}
```

#### ✅ 좋은 예 (다형성 + 메서드 오버라이딩으로 해결)

```java
public void processOrder(Payment payment) {
    payment.pay(); // 타입을 물어보지 않고 객체에게 바로 위임
}
```

> **참고 (예외적으로 써도 되는 경우):**
>
> - `equals()` 메서드 재정의 시 타입을 비교할 때
> - 외부 라이브러리나 `Object` 타입 등 **내가 수정할 수 없는 클래스**를 다룰 때 (이때도 가능하면 Java 16+ 패턴 매칭 `if (obj instanceof String s)` 사용 권장)

## 인터페이스(Interface)와 추상 클래스(Abstract Class)의 차이는 무엇인가요?

### 1. 핵심 요약

- **문법적 차이**는 이제 Java 8+의 `default`/`static` 메서드 도입으로 많이 흐려졌습니다.
- 실무에서 둘을 나누는 진짜 기준은 **"상태(인스턴스 필드)와 생성자가 필요한가?"** 그리고 **"서로 다른 계층에 '역할(계약)'을 부여할 것인가(Interface), 같은 계층의 '공통 뼈대와 상태'를 공유할 것인가(Abstract Class)"**입니다.

### 2. 핵심 비교표

| 구분           | 인터페이스 (`interface`)                                     | 추상 클래스 (`abstract class`)             |
| :------------- | :----------------------------------------------------------- | :----------------------------------------- |
| **설계 목적**  | **행위(역할/계약) 정의** (`Can-Do`)                          | **공통 상태 + 뼈대(템플릿) 공유** (`Is-A`) |
| **상태(필드)** | 인스턴스 필드 불가 (`public static final` 상수만 가능)       | 인스턴스 필드 및 다양한 접근 제어자 가능   |
| **생성자**     | 없음 (상태 초기화 불필요)                                    | 있음 (공통 필드 초기화용)                  |
| **상속/구현**  | **다중 구현** 가능 (유연함, 결합도 낮음)                     | **단일 상속**만 가능 (부모에 강하게 묶임)  |
| **변경 영향**  | 규약 변경 시 모든 구현체 수정 필요 (Java 8 `default`로 완화) | 공통 로직 수정 시 하위 클래스에 일괄 반영  |

### 3. 실무에서는 언제 무엇을 선택하나요?

#### ① 인터페이스를 우선 선택할 때 (대부분의 실무 기본값)

- **역할과 구현의 분리:** `PaymentService`, `MemberRepository`처럼 외부와의 통신 규약(계약)만 정의하고, 구현체는 언제든 교체 가능하게 만들고 싶을 때.
- **서로 관련 없는 클래스에 공통 기능 부여:** `Flyable`, `Serializable`, `Comparable`처럼 상속 계층이 전혀 다른 클래스들에 특정 능력을 부여할 때.
- **다형성과 DI(의존성 주입) 극대화:** Spring Bean 주입이나 전략 패턴 적용 시, 테스트 대역(Mock/Fake) 교체와 확장을 유연하게 가져가고 싶을 때.

#### ② 추상 클래스를 선택할 때

- **공통 상태(필드)와 생성자 초기화가 필요할 때:** 하위 클래스들이 공통으로 가져야 할 상태값(예: `createdAt`, `status`, 공통 `RestTemplate`/클라이언트 필드 등)이 있는 경우.
- **템플릿 메서드 패턴(Template Method Pattern):** 전체적인 알고리즘의 흐름(뼈대)은 상위에서 고정(`final` 메서드 등)하고, 세부 단계만 하위 클래스가 구현하게 강제할 때.
  - _예: 스프링의 `AbstractQueuedSynchronizer`, `HttpServlet`, 배치 Job 공통 처리기 등_
- **공통 로직이 많고 명확한 `IS-A` 계층일 때:** 코드 중복을 줄이면서 `protected` 메서드로 내부 구현을 하위 클래스에 제한적으로 공유할 때.

### 4. 포인트 (Java 8+ `default` 메서드와 골격 구현)

- **Java 8 이후의 변화:** 인터페이스에도 `default` 메서드가 생기면서 "구현 코드 제공 여부"는 더 이상 결정적인 차이가 아닙니다. 하지만 여전히 **인터페이스는 인스턴스 상태를 가질 수 없기 때문에**, 상태가 필요하면 추상 클래스를 써야 합니다.
- **실무 베스트 프랙티스 (Skeletal Implementation / 골격 구현):**
  - **인터페이스로 타입(계약)을 먼저 정의**하고,
  - 공통 로직과 기본 구현이 많다면 **추상 클래스(`AbstractXxx`)가 그 인터페이스를 구현**하도록 두는 조합을 자주 씁니다. _(예: Java 컬렉션 프레임워크의 `List` 인터페이스 ↔ `AbstractList` 추상 클래스)_
