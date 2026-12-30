## synchronized의 문제점은 무엇인가요?

- synchronized의 가장 큰 문제점은 **blocking방식**으로 동작한다는 것입니다. 한 스레드가 **lock**을 획득하여 **임계 영역**에 접근하면 해당영역에 접근하려는 다른 모든 스레드는 **대기상태(blocked)**가 되어 아무작업도 하지못함. 이 과정에서 스레드의 상태를 runnable -> blocked -> runnable로 변경하는 **컨텍스트 스위칭** 비용이 발생하고, 대기중인 스레드는 CPU를 전혀 사용하지 못해 **자원 활용도**가 떨어짐. 특히 임계영역이 길거나 경쟁이 심한경우 성능저하가 심각해짐

## synchronized는 어떻게 구현되어 있나요?

- Java에서 synchronized는 **모니터(Monitor)**를 사용하여 구현. 모든 객체는 **암묵적으로 모니터**를 가지고 있으며, synchronized는 해당 객체의 모니터를 잠그는 역할을 함
- 모니터는 스레드간 **상호배제(mutual exclusion)**와 **조건 동기화(condition synchronization)**를 제공하는 고수준의 동기화 메커니즘. 한번에 하나의 스레드만 모니터를 소유할수있어 임계구역에 대한 원자적 접근을 보장하고, **wait/notify**를 통해 조건에 따른 스레드간 협력도 가능함

## 스레드 풀이 무엇이고, 왜 사용하나요?

- 스레드풀은 작업 처리에 사용되는 스레드를 **제한된 개수**만큼 정해놓고, **작업 큐**에 들어오는 작업들을 하나씩 스레드가 맡아 처리하는 기법
- 스레드 풀을 사용하는 이유는 두가지

1. 매번, 스레드를 생성하고 삭제하는 비용을 절약할수있음 스레드 생성은 **OS레벨의 시스템 콜**작업이 필요하므로 **재사용**을 통해 성능을 크게 개선할수있음
2. 작업 처리 요청이 급격히 증가하더라도 애플리케이션 성능이 **안정적**으로 유지됨. 작업들이 큐에 대기하다가 여유있는 스레드가 순차적으로 처리하므로 스레드 개수가 폭증하지않고 시스템 자원을 **안정적**으로 사용할수있음.

## Spring MVC의 경우 Context Switching 비용을 감수하고 스레드를 수백 개 운영하는데 이유가 뭘까?

- Spring MVC와 같은 웹 애플리케이션에서는 네트워크 요청, 데이터베이스 조회, 파일 입출력 등 **Blocking I/O**작업이 빈번하게 발생.
- **Blocking I/O**는 작업이 완료될때까지 스레드가 **대기 상태**로 전환되어 CPU를 전혀 사용하지 못함 만약 스레드 개수가 적다면 일부 스레드가 I/O를 기다리는 동안 **CPU코어들이 놀게**되어 자원이 낭비됨. 따라서 스레드를 수백개로 늘려 일부 스레드가 I/O로 block되어도 다른 스레드들이 CPU를 계속 사용할수있도록 함
- **Context Switching**비용보다 **CPU 가동률**을 높이는 이득이 더 크기때문. 쉽게 말해, 비싼 돈주고 산 CPU가 놀지않도록 스레드를 늘려서 일을 계속 시키는것.

## Context Switching / 스레드 풀 / Blocking I/O 실무 장점

1. **합리적인 스레드 풀 튜닝:** 트래픽 폭주 시 스레드를 무작정 늘렸다가 발생하는 메모리 고갈·Context Switching 지옥 방지
2. **스레드 풀 고갈(Thread Pool Exhaustion) 진단:** CPU는 여유로운데 서버가 멈출 때 느린 Blocking I/O(DB·외부 API)가 스레드를 묶어둔 상황을 즉시 파악
3. **락(Lock) 병목 최적화:** `synchronized`의 Blocking/스위칭 비용을 고려해 임계 영역을 최소화하고 `Atomic`, `ConcurrentHashMap` 등으로 대체
4. **기술 선택의 근거 확보:** I/O Bound 서비스인지 CPU Bound 서비스인지 구분해 비동기(WebFlux)나 Java 21 가상 스레드 도입 여부를 정확히 판단

![01. Context Switching](thread-01-context-switching.png)
![02. synchronized & 모니터](thread-02-monitor.png)
![03. 스레드 풀 동작](thread-03-pool.png)
![04. Blocking I/O와 CPU 가동률](thread-04-blocking-io.png)
