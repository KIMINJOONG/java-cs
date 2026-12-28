## Stop-The-World가 무엇이고, 왜 발생하나요?

- **Stop-the-World**는 GC를 수행하는동안 애플리케이션의 모든 스레드가 **일시 정지**되는 현상.애플리케이션의 **모든 스레드 정지**가 수반됨
- STW가 발생하는 이유는 **안전한 메모리 관리**를 위해서임 애플리케이션이 계속 실행되면 객체가 계속 생성되고 **객체 참조 변경**이 일어나기때문에, GC가 사용되지 않는 객체를 정확히 판별하고 해제하기 어려움
- 또한 메모리 파편화를 방지하기위한 compaction 작업을 수행할때도 객체의 메모리 주소가 변경되므로 애플리케이션을 멈춰야 안전하게 작업할수있음 이는 **메모리 파편화**를 줄이고 안정적인 실행을 보장함

## JVM에서 제공하는 Garbage Collector에는 어떤 것들이 있고, 각각의 특징을 아는 대로 설명

- JVM의 주요 Garbage Collector는 **Serial GC**, **Parallel GC**, **CMS GC**, **G1 GC**가 있음

1. **Serial GC**는 하나의 스레드로 GC를 실행하므로 **Stop-the-World**시간이 길다. 다만 **Compaction**을 지원하여 메모리 파편화를 방지함
2. **Parallel GC**는 Serial GC를 **멀티 스레드**로 개선한 버전 여러 스레드를 사용하여 GC를 병렬처리하므로 **STW**시간이 Serial GC보다 짧음
3. **CMS GC**는 대부분의 GC작업을 애플리케이션 스레드와 동시에 수행하여 STW 시간을 최소화함 하지만 메모리와 CPU를 많이 사용하고,**Compaction**이 기본적으로 제공되지않아 메모리 파편화 문제가 발생할수있음
4. **G1 GC**는 Heap을 **Region**이라는 논리적 단위로 나누어 관리. CMS GC보다 나은 방식으로 애플리케이션과 GC를 동시에 실행할수있고, **Compaction**까지 지원함

## Java 8과 Java 11의 디폴트 Garbage Collector는 무엇이고, 왜 달라졌을까요?

- Java8은 **Parallel GC**를 디폴트로 사용하고 Java11은 **G1 GC**를 디폴트로 사용
- G1 GC는 Heap을 고정된 크기의 **Region**으로 나누고 각 Region을 **독립적 수집**함 이를 통해 특정 Region만 선택적으로 수집할수 있어 전체 Heap을 멈추고 GC할 필요를 줄임
- 이 방식은 특히 Heap메모리가 클수록 효율적으로 관리할수있는데, 많은 기업들이 **대규모 Heap**메모리를 사용하는 애플리케이션을 운영하면서 G1 GC의 사용이 더욱 적합해짐
- 특히 짧고 **예측 가능한 STW**시간이 중요한 **금융 거래시스템**이나 실시간 데이터 처리 애플리케이션에서는 G1 GC의 장점이 더욱 부각됨.(-XX:MaxGCPauseMillis 파라미터 활용)

## G1 GC의 Heap 구조와 동작 방식을 설명

### [Heap 구조]

- G1 GC는 고정크기 **Region**으로 Heap을 나누며, 각 Region은 Young(Eden/Survivor) 또는 Old로 **동적 역할**을 가질수있고 물리적으로 연속될 필요가 없음. 매우 큰 객체는 **Humongous**Region에 저장됨

### [동작 방식]

- 초기에는 **Young-Only**수집을 반복하다가 Old비율이 임계치를 넘으면 **Young GC**와 병행하여 **Concurrent Marking**을 시작해 각 Region의 살아있는 객체 양(liveness)을 측정. 이후 **Space Reclamation**단계에서 **Mixed GC**로 Young과 Garbage가 많은 Old Region을 우선 수집해 "Garbage First"전략으로 지연을 줄임 Concurrent Marking은 애플리케이션 스레드와 동시에 실행되어 STW를 최소화하지만, Young GC와 Mixed GC 자체는 STW가 발생함

## GC 모니터링이 왜 필요하고, OOM 에러가 발생하면 어떻게 대처하나요

### [GC모니터링 필요성]

- **Minor GC**는 Young Generation만 대상으로 하므로 수밀리초 ~ 수십밀리초로 빠르게 처리되어 애플리케이션에 큰 영향을 주지않음 하지만 **Major GC**는 Old Generation전체를 대상으로하므로 **STW**시간이 수백밀리초 ~ 수초까지 길어질수있어 애플리케이션 응답지연, 타임아웃, 최악의 경우 서비스장애로 이어질수있다.
  따라서 GC로그 모니터링 툴(VisualVM, Prometheus + Grafana 등)을 통해 GC빈도, 수행시간, Heap사용률을 주기적으로 확인하여 Major GC발생을 사전에 예방하고 최적화하는것이 중요함.

### [OOM 발생시 대처법]

1. JVM옵션에 -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/path/to/dump를 설정하여 OOM발생시 자동으로 Heap Dump파일을 생성하도록 함
2. 생성된 Heap Dump파일을 **MAT(Memory Analyzer Tool)**또는 VisualVM으로 분석하여 메모리를 가장많이 차지하는 객체와 참조 체인을 파악. Leak Suspects Report를 통해 **메모리 누수**의심 지점을 찾아낸다
3. 분석 결과를 바탕으로 **근본 원인**해결하기 예를 들어 컬렉션에 무한정 데이터가 쌓이는 코드 수정, 메모리 효율이 낮은 레거시 라이브러리를 최신버전으로 교체, 또는 캐시 정책 조정 등의 방법을 적용
4. 근본원인 해결이 어려운 경우, 임시방편으로 Heap크기를 늘리되(-Xmx), 이는 단기 조치이므로 반드시 근본 원인분석을 병행해야함

## GC & 메모리 관리를 알았을 때의 실무적 장점

### 1. 간헐적 응답 지연 및 타임아웃 원인 진단 (STW)

- **상황:** DB 쿼리도 빠르고 CPU도 정상인데, API 응답이 가끔 몇 초씩 튀거나 타임아웃이 발생
- **해결:** GC 로그(`-Xlog:gc*`)를 확인해 거대한 **STW(Major/Full GC)**가 발생했는지 즉시 판별 가능
- **효과:** DB나 비즈니스 로직만 밤새 디버깅하는 시행착오 방지

### 2. OOM(OutOfMemoryError) 장애 시 근본 원인 해결

- **흔한 실수:** `-Xmx`로 힙 크기만 임시로 늘리고 서버 재시작 → 메모리 누수라면 시간 지나면 재발
- **해결:** 미리 설정한 `-XX:+HeapDumpOnOutOfMemoryError`로 생성된 덤프를 **MAT / VisualVM**으로 분석해 어떤 컬렉션·캐시·`static` 변수가 객체를 붙잡고 있는지(참조 체인) 추적
- **효과:** 임시방편이 아닌 코드 레벨의 **근본 원인(메모리 누수)** 제거

### 3. 합리적인 인프라 사이징 및 GC 튜닝

- **컨테이너 환경:** Docker/K8s 메모리 한도를 고려해 적절한 JVM 힙(`-Xmx`) 크기 산정
- **서비스 특성별 선택:** 응답 지연에 민감한 서비스에서 **G1 GC**를 채택하고 `-XX:MaxGCPauseMillis`로 목표 STW 시간을 조율하는 등 근거 있는 운영 가능

### 4. 메모리를 아끼는 코드 작성 습관 (사전 예방)

- **Humongous 방지:** 대용량 파일·엑셀을 한 번에 메모리에 올리면 Region 크기의 50% 이상인 `Humongous` 객체가 쌓여 파편화 및 조기 Full GC를 유발함
- **설계 개선:** 개발 단계부터 **스트리밍 처리, 페이징 조회, 캐시 만료 정책(TTL/LRU)**을 자연스럽게 적용

![01. Stop-The-World](./images/gc-01-stw.png)
![02. 주요 GC 4가지 비교](./images/gc-02-compare.png)
![03. G1 GC 구조 및 동작](./images/gc-03-g1.png)
![04. OOM 대처 프로세스](./images/gc-04-oom.png)
