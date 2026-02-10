# Klang VSCode Extension

Klang 파일(`.kl`)을 VSCode에서 편하게 보기 위한 언어 지원 확장입니다.

## 포함 기능

- 문법 하이라이팅 (키워드/함수/클래스/숫자/문자열/주석)
- 주석/괄호/자동 닫기/들여쓰기 규칙
- 기본 코드 스니펫

## 로컬 설치 방법

### 1) 확장 폴더 열기

```bash
cd /Users/gchoi/Development/Demos/Klang/vs-code-extension
```

### 2) VSIX로 패키징

`vsce`가 없다면 1회 설치:

```bash
npm install -g @vscode/vsce
```

패키징:

```bash
vsce package
```

생성된 `*.vsix` 파일을 VSCode에서 설치:

- Command Palette -> `Extensions: Install from VSIX...`

## 개발 테스트 방법

1. VSCode에서 `/Users/gchoi/Development/Demos/Klang/vs-code-extension` 폴더를 연다.
2. `F5`로 Extension Development Host 실행.
3. 새 창에서 `.kl` 파일을 열어 하이라이팅/스니펫 동작 확인.

## 주요 파일

- `package.json`: 확장 메타/기여 포인트
- `language-configuration.json`: 주석, 괄호, 들여쓰기 규칙
- `syntaxes/klang.tmLanguage.json`: TextMate 문법
- `snippets/klang.json`: 스니펫
