## GC에서 사용하는 알고리즘을 설명해주세요. Java는 어떤 알고리즘을 사용하나요

- GC알고리즘에는 **Reference Counting**과 **Mark and Sweep**이 있고, Java는 **Mark and Sweep**을 사용함

1. **Reference Counting**은 각 객체가 몇번 참조되는지 **참조 카운트**를 유지하고, 이 값이 0이되면며 즉시 해제하는 방식 그러나 서로를 참조하는 **순환 참조**가 있으면 카운트가 0이 되지않아 **메모리 누수**가 발생할수있음

2. **Mark and Sweep**은 **Root Space**부터 **그래프 순회**로 도달 가능한 객체를 마킹하고, 마킹되지 않은 객체를 해제함. 이 방식은 즉시 해제 대신 특정시점에 GC를 수행하므로 **STW**(Stop-The-World)가 발생함

## Java의 Heap 구조를 설명하고, GC는 언제 실행되나요

1. JVM의 Heap은 **Young Generation**과 **Old Generation**으로 나뉨. Young Generation은 다시 **Eden**, **Survivor 0**, **Survivor 1** Generation으로 구성
2. Eden Generation이 꽉 차면 **Minor GC**가 실행됨 이때 **Mark and Sweep**알고리즘을 통해 참조가 되고있는 객체만 **Survivor 0** 또는 **Survivor 1**Generation으로 옮긴다
3. 여러번 **Minor GC**를 실행하고도 살아남은 객체는 **Old Generation**으로 **승격**됩니다. 시간이 지나 Old Generation이 꽉 차면 **Major GC**가 실행되며, 역시 **Mark and Sweep**알고리즘을 통해 필요없는 메모리를 해제함

## Root Space가 무엇인가

- **Root Space**는 GC가 Mark and Sweep알고리즘을 수행할때 **그래프 순회**를 시작하는 출발점 구체적으로는 **Stack**영역의 로컬변수와 **메서드 영역**의 **static변수**처럼 Heap영역의 객체를 **참조**하는 변수들을 의미. GC는 이 **Root Space**부터 시작하여 **도달 가능한** 모든 객체를 마킹하고, 도달할수없는 객체는 사용되지않는 객체로 판단하여 메모리에서 해제함

## 오늘 정리한 내용 — 실무 핵심 요약

> 서버가 느리거나 죽었을 때 **"일단 재시작"**이 아니라, 원인이 **JIT(초기/캐시)**인지, **GC 멈춤(STW)**인지, **Root Space 누수**인지 바로 짚어낼 수 있게 됩니다.

### 실무 핵심 4가지

- **배포 직후 느림 → `JVM Warm-up`**
  - 서버 부팅 직후엔 코드 캐시가 비어 있어 느리므로, 실제 트래픽 전에 주요 API를 미리 호출해 컴파일(C1→C2)해 두거나 트래픽을 서서히 늘립니다.
- **가끔 1~2초씩 멈춤 → `GC STW` 확인**
  - DB나 네트워크만 보지 않고 GC 로그(`-Xlog:gc*`)로 Pause Time을 확인합니다.
- **메모리 계속 증가(OOM) → `Root Space` 추적**
  - Java는 순환 참조가 아니라 `static` 변수, 전역 캐시, `ThreadLocal` 등 **출발점(Root)에서 안 끊긴 참조** 때문에 누수가 생깁니다.
- **가벼운 코드 작성 → `짧게 쓰고 버리기`**
  - 메서드 안 지역 변수는 금방 사라져 Minor GC(Eden)에서 싸게 치워지지만, 전역에 오래 담아두면 Old Generation으로 넘어가 무거운 Major GC를 부릅니다.

![GC알고리즘 비교이미지](image.png)
![순환 참조는 왜 Root Space에서 끊길까? 이미지](image2.png)

## 왜 Heap을 Young과 Old로 나누었나요?

- **통계적으로** 대부분의 객체는 **수명이 짧음** 즉, 대부분의 객체는 생성되자마자 금방 사용되지 않게 된다.
  따라서 Heap을 **Young/Old 분리**(**Young Generation**과 **Old Generation**)로 나누면 수명이 짧은 객체가 많이모여있는 Young영역만 **특정 영역 탐색**위주로 GC를 수행할수있음. 전체 Heap을 매번 탐색하는것보다 효율적이기때문에 **GC성능 향상**을 크게 얻을수있음
