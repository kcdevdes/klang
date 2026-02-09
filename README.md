# Klang (v0.1)

Klang은 한국어 어순 기반 postfix 호출 문법을 사용하는 인터프리터 언어입니다.
이 저장소에는 Java 17 + ANTLR4로 구현된 레퍼런스 인터프리터가 포함되어 있습니다.

## 요구사항

- Java 17+
- macOS/Linux/Windows (Gradle Wrapper 포함)

## 빠른 시작

```bash
# 테스트 실행
./gradlew test

# 예제 실행
./gradlew run --args='run example/01-hello.kl'
```

CLI 사용법:

```bash
./gradlew run --args='run <file.kl>'
```

- 성공 종료 코드: `0`
- 컴파일(LEX/PARSE/SEMA) 오류: `1`
- 런타임 오류: `2`

## 언어 핵심 문법

### 1) Postfix 호출

```klang
(3, 4) 더하기
(값) 출력
```

### 2) 함수 정의

```klang
더하기 정의(가, 나): 가 + 나 반환
```

### 3) 조건/반복

```klang
만약 조건:
  ...
그밖에 다른조건:
  ...
아니면:
  ...

조건 동안:
  ...

(10) 범위 안 i 반복:
  (i) 출력
```

### 4) 클래스/메서드

```klang
자동차 설계:
  속도 = 0

  가속 정의(자신, 값):
    자신.속도 = 자신.속도 + 값

차 = 자동차()
(차, 10) 가속
```

## 예제 파일

`/example` 폴더에 기초 예제가 들어 있습니다.

- `example/01-hello.kl`: 출력/문자열
- `example/02-function-postfix.kl`: 함수 + postfix 호출
- `example/03-loop-range.kl`: for/while + 범위
- `example/04-condition.kl`: if/elif/else
- `example/05-class.kl`: 클래스/속성/메서드
- `example/06-module-main.kl`, `example/도우미.kl`: 모듈 불러오기

실행 예:

```bash
./gradlew run --args='run example/05-class.kl'
./gradlew run --args='run example/06-module-main.kl'
```

## 구현 구조

- Lexer/Parser: `src/main/antlr/`
- AST/Parser Facade: `src/main/java/klang/ast`, `src/main/java/klang/parse`
- 의미 분석: `src/main/java/klang/sema`
- 런타임/인터프리터: `src/main/java/klang/runtime`
- 모듈 로더: `src/main/java/klang/module`
- CLI: `src/main/java/klang/cli/Main.java`

## 참고

- 공식 명세: `klang-spec.md`
- 표준 라이브러리 탐색 경로: 현재 파일 디렉터리 -> `./stdlib`
