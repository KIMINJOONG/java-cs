## 캡슐화가 무엇이고, 왜 중요한가요?

1. 핵심정의

- 데이터(상태)와 그 데이터를 조작하는 메서드(행위)를 하나의 객체로 묶고, 외부에는 꼭 필요한 인터페이스만 공개해 내부 구현을 숨기는것

2. 왜 중요한가?
   1. 데이터의 무결성(일관성)유지
      - 외부에서 account.balance = 10000; 처럼 마음대로 값을 바꿀수있으면 비즈니스 규칙 깨짐
      - account.withdraw(10000);처럼 메서드 안에서 검증(잔액부족 체크 등)을 거치게해야 객체가 항상 올바른 상태를 유지함
   2. 결합도(Coupling)감소 & 유지보수성 향상:
      - 외부 코드는 어떻게(how) 구현됐는지 모르고 무엇을(what)하는지만 안다.
      - 나중에 내부 자료구조나 할인 정책 로직이 바뀌어도, 외부호출 코드는 전혀 수정할 필요가 없음
   3. 변경의 파급효과 차단
      - setter가 열려있으면 "이 값이 어디서 바뀌었지?"를 프로젝트 전체에서 검색해야 함
      - 캡슐화가 잘되어있으면 해당 클래스 내부만 보면 됨

## 즉

- **캡슐화는 데이터와 이를 다루는 행위를 하나로 묶고 내부 구현을 숨기는것**단순히 private과 getter/setter를 쓰는게 아니라 **외부에서 무분별하게 상태변경하는것을 막아 데이터 무결성을 지키고, 내부 로직이 바뀌어도 외부 코드에 영향을 주지않도록 결합도를 낮추기 위해**중요함

### 코드 예시 (Bad vs Good)

#### ❌ 나쁜 예 (무늬만 캡슐화 - `setter` 남발)

```java
public class BankAccount {
    private int balance;

    public int getBalance() {
        return balance;
    }

    public void setBalance(int balance) {
        this.balance = balance;
    }
}

// 외부(Service)에서 데이터를 꺼내 직접 검증·계산 후 덮어씀
if (account.getBalance() >= 10000) {
    account.setBalance(account.getBalance() - 10000);
}
```

- **문제점:** 잔액 부족 검증 로직이 사용하는 곳마다 중복으로 흩어지게 되며, 어디선가 `setBalance(-5000)`처럼 잘못된 값을 넣어도 막을 수 없습니다.

#### ✅ 좋은 예 (진짜 캡슐화 - 객체에게 행위를 위임)

```java
public class BankAccount {
    private int balance;

    // 데이터를 직접 꺼내지 않고, '출금한다'는 행위만 외부에 공개
    public void withdraw(int amount) {
        if (this.balance < amount) {
            throw new IllegalStateException("잔액이 부족합니다.");
        }
        this.balance -= amount;
    }
}

// 외부(Service)는 내부 구조나 검증 방식을 몰라도 됨
account.withdraw(10000);
```

- **장점:** 출금 규칙(비즈니스 로직)이 `BankAccount` 내부 한 곳에 모여 있어 **데이터 무결성이 보장**되고, 추후 수수료 차감 같은 정책이 추가되어도 **외부 호출 코드는 전혀 바꿀 필요가 없습니다.**

## getter/setter를 무분별하게 만들면 어떤 문제가 있나요?

1. 객체의 상태 변경 의도와 추적이 어려워짐(setter)
   - setStatus("CANCEL")이나 setBalance(0)처럼 단순 setter만 열어두면, 이코드가 왜 값을 바꾸는지(비즈니스 의도)가 전혀 드러나지 않음
   - 장애가 났을때 "도대체 어디서 이 값을 바꾼거지?"를 찾으려면 프로젝트 전체에서 set호출을 다 찾아야함
   - 반면 order.cancel()이나 account.withdraw(1000) 처럼 의도가 담긴 메서드로 열어두면, 변경지점 명확하고 추적 쉬움

2. 비즈니스 로직이 외부로 흩어지고 무결성 깨짐(getter + setter)
   - 데이터를 꺼내와서(get) 외부 서비스에서 검증, 계산한뒤 다시 덮어쓰면(set) 동일한 검증 로직이 여러서비스에서 중복으로 흩어짐
   - 어느 한곳에서라도 검증을 빼먹거나 실수로 setBalance(-5000)을 호출하면, 객체가 허용하지 않는 잘못된 상태(데이터 무결성 파괴)가 되어버림

3. 내부 구조 변경시 외부코드가 함께 깨짐(결합도 증가)
   - 외부가 getItems().add(...) 나 getPrice()를 직접 믿고 로직을 짜두면 나중에 클래스 내부의 자료구조나 필드 타입(int -> BigDecimal 등)을 바꿀때 호출하는 모든 코드를 다 고쳐야함
   - 즉, 내부구현을 숨겨야할 캡슐화가 무너져 **변경에 취약한**코드가 됨

4. 컬렉션이나 가변 객체를 반환할때 내부 상태가 무단 변경됨(getter)
   - getter라고해서 무조건 안전한것은 아님. public List<Item> getItems()로 내부 리스트를 그대로 반환하면서, 외부에서 order.getItem().clear()처럼 몰래 내부데이터를 지우거나 수정할수있음(방어적 복사나 Collections.unmodifiableList()가 필요한 이유)

**핵심 한 줄 답변:** `private` 필드에 `getter`/`setter`를 무분별하게 여는 것은 사실상 `public` 필드와 다를 바가 없어 **캡슐화가 깨지며**, 대신 **비즈니스 의도가 담긴 메서드(예: `withdraw()`, `cancel()`)를 제공**하는 것이 바람직합니다.

## 상속이 무엇이고, 언제 사용하나요?

- 기존 클래스(부모)의 속성과 기능을 새로운 클래스(자식)가 물려받아 **재사용 및 확장**하는 객체지향의 특징입니다.
- 단순 코드 재사용뿐만 아니라, **상위 타입을 통한 다형성(Polymorphism) 구현**이 핵심 목적입니다.

1. 언제사용하나?
   - 명확한 IS-A 관계가 성립할때: ~은 ~이다 라는 문장이 자연스러울때만 상속을 씀 ex) Dog는 Animal이다
   - 공통속성과 규약을 묶어 '다형성'을 활용하고싶을때: 여러 클래스가 공통된 인터페이스(메서드 시그니처)를 공유하게만들어, 상위 타입 하나로 다양한 하위 객체를 일관되게 다룰때 사용

2. 실무에서 상속 조심해서 사용해야하는 이유
   - 강한 결합도(캡슐화 약화): 자식 클래스가 부모의 내부 구현에 강하게 묶여서, 부모 클래스를 조금만 수정해도 수많은 자식 클래스가 예상치 못하게 깨질수있음
   - 유연성 저하: Java는 단일 상속만 지원하고, 상속관계는 컴파일 시점에 고정되므로 런타임에 동작을 바꾸기 어려움
   - 불필요한 기능까지 물려받음: 부모의 메서드가 특정 자식에게는 맞지않아 예외를 던지거나 빈 메서드로 오버라이딩해야하는 어색한 구조 생길수있음
   - **계층 구조 복잡도 증가:** 상속 깊이가 깊어질수록 코드 흐름을 파악하기 어렵고 클래스 수가 폭발적으로 늘어남.
   - **권장 방식:** 단순한 코드 재사용이 목적이라면 상속(`extends`) 대신 **`HAS-A` 관계의 조합(Composition)**을 사용하는 것이 유지보수에 훨씬 유리합니다.

## 프로그램 실행중(런타임)에 동적으로 동작 바꿀일 있나?

1. 사용자 선택에 따라 결제, 할인 방식이 바뀔때 (전략 패턴)
   - 쇼핑몰에서 주문시 어떤 손님은 신용카드, 다음손님은 네이버페이를 고름
   - 상속으로 짜면 주문 객체 자체를 CardOrder, NaverpayOrder로 고정해야하지만, 조합(Order가 Payment 인터페이스를 멤버 변수로 들고있음)으로 짜면 **요청이 들어올때마다 런타임**에 CardPayment나 NaverPayment **객체를 끼워넣어**동작을 바꿀수있음
2. 외부 API장애시 즉시 예비 수단으로 전환(Fallback)
   - 평소에는 A문자 발송업체로 인증번호를 보내다가, A업체 서버가 죽으면 **서버를 재시작하지않고도 런타임에 B 문자 발송업체로 즉시 전환**해 메시지 보낼수있음

3. 등급, 권한 기능 토글 변경
   - 일반회원이 결제해서 VIP회원이 됐을때, 객체 자체를 새로 갈아엎는게 아니라 내부의 DiscountPolicy부품만 NormalPolicy → VipPolicy로 교체 하면 즉시 할인율 바뀜

```java
public class OrderService {
    // 상속 대신 인터페이스를 부품처럼 들고 있음 (조합)
    private Payment payment;

    // 런타임(실행 중)에 원하는 부품으로 언제든 교체 가능!
    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public void pay() {
        this.payment.pay();
    }
}
```

## 상속과 조합(컴포지션)의 차이를 설명해주세요.

- **상속 (IS-A) 관계 :** 부모 클래스의 기능을 직접 물려받는 방식. 코드 재사용은 쉽지만 부모-자식 간 **결합도가 높고 캡슐화가 약화**되며, 컴파일 시점에 관계가 고정되어 런타임에 동작을 바꾸기 어려움
- **조합 (HAS-A) 관계 :** 필요한 기능을 가진 객체를 **멤버 변수(필드)로 포함**해 기능을 위임하는 방식 **결합도가 낮고 캡슐화가 유지**되며, **런타임에 부품을 교체**할 수 있어 유연함.

### 자바 코드 예제 (`자동차`와 `엔진`)

#### ❌ 잘못된 예: 상속 (`extends`)

- "자동차는 엔진이다(`Car IS-A Engine`)"는 어색한 관계입니다.
- 엔진의 불필요한 메서드까지 외부에 노출되고, 나중에 전기차로 바꾸려면 클래스 구조 자체를 수정해야 합니다.

```java
public class Engine {
    public void start() {
        System.out.println("가솔린 엔진 시동!");
    }

    public void checkOil() {
        System.out.println("엔진 오일 점검");
    }
}

public class Car extends Engine {
    public void drive() {
        start(); // 부모(Engine)의 구현에 강하게 묶임
        System.out.println("자동차 주행 시작");
    }
}
```

#### ✅ 좋은 예: 조합 (`Composition` + 인터페이스)

- "자동차는 엔진을 가지고 있다(`Car HAS-A Engine`)"는 자연스러운 관계입니다.
- 인터페이스를 필드로 들고 있으면, **실행 중(런타임)에도 가솔린 엔진 → 전기 모터로 부품만 쉽게 교체**할 수 있습니다.

```java
// 1. 엔진 역할 (인터페이스)
public interface Engine {
    void start();
}

// 2. 구현체들
public class GasolineEngine implements Engine {
    @Override
    public void start() {
        System.out.println("가솔린 엔진 시동!");
    }
}

public class ElectricMotor implements Engine {
    @Override
    public void start() {
        System.out.println("전기 모터 구동!");
    }
}

// 3. 조합(Composition)을 사용한 Car 클래스
public class Car {
    // 상속 대신 인터페이스(부품)를 멤버 변수로 가짐
    private Engine engine;

    public Car(Engine engine) {
        this.engine = engine;
    }

    // 런타임에 엔진 부품 교체 가능
    public void changeEngine(Engine engine) {
        this.engine = engine;
    }

    public void drive() {
        engine.start(); // 실제 동작은 엔진 객체에게 위임
        System.out.println("자동차 주행 시작");
    }
}

// 4. 실행 예시
public class Main {
    public static void main(String[] args) {
        Car car = new Car(new GasolineEngine());
        car.drive(); // 가솔린 엔진 시동! -> 자동차 주행 시작

        // 실행 중에 전기 모터로 부품 교체
        car.changeEngine(new ElectricMotor());
        car.drive(); // 전기 모터 구동! -> 자동차 주행 시작
    }
}
```

## 다형성이란?

- 다형성은 하나의 타입(인터페이스/부모클래스)으로 여러 구현체(자식 클래스)를 다룰수 있게 해, 호출코드는 고정 한 채 실행결과만 유연하게 바꾸는 성질(자바에서는 주로 메서드 오버라이딩과 인터페이스/상속으로 주로 구현)

## 실무에서 다형성이 좋은이유

- 새 기능이 추가되어도 기존 코드를 안건드려도 됨(OCP: 개방-폐쇄 원칙)
- Spring Framework자체가 인터페이스(MemberRepository)에 의존하고 구현체(JpaMemberRepository, MemoryMemberRepository)를 갈아끼우는 다형성을 극대화해 만든 구조
