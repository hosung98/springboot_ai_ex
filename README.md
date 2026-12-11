Spring Boot + Ollama 로컬 AI 연동 실습

Spring AI를 활용해 로컬에서 실행 중인 Ollama 런타임과 Qwen LLM 모델을 연동하고, 기본 채팅 및 파일 요약 REST API를 구현한 실습 프로젝트입니다.

아키텍처 흐름

클라이언트 (요청) ↔ Spring Boot (8080) ↔ Ollama 런타임 (11434) ↔ Qwen LLM (qwen2.5:3b)


기술 스택

Language & Framework: Java, Spring Boot, Spring AI (spring-ai-ollama)

LLM Runtime: Ollama (127.0.0.1:11434)

Model: qwen2.5:3b (경량화 및 빠른 응답 속도를 위해 선택)

사전 준비 및 실행 방법

1. Ollama 설치 및 모델 다운로드

로컬 환경에 Ollama가 설치되어 있어야 합니다. 터미널에서 사용할 경량 모델을 내려받고 서버를 실행합니다.

# Ollama 서버 실행
ollama serve

# 새 터미널에서 qwen2.5:3b 모델 다운로드
ollama pull qwen2.5:3b


2. Spring Boot 설정 (src/main/resources/application.yml)

로컬 하드웨어 환경에서 응답 지연을 줄이기 위해 컨텍스트 크기(num-ctx)와 최대 생성 토큰 수(num-predict)를 제한하여 구성했습니다.

server:
  address: 0.0.0.0
  port: 8080

spring:
  ai:
    ollama:
      base-url: http://127.0.0.1:11434
      chat:
        options:
          model: qwen2.5:3b
          temperature: 0.2
          num-ctx: 2048
          num-predict: 200


3. 애플리케이션 실행

./gradlew bootRun


API 명세 및 테스트

1. 단건 텍스트 채팅 (POST /api/ai/chat)

사용자의 프롬프트를 전달받아 모델의 답변을 JSON 형태로 반환합니다.

요청 예시 (curl)

curl -i -s -X POST "http://127.0.0.1:8080/api/ai/chat" \
  -H "Content-Type: application/json" \
  -d '{"prompt":"대한민국의 수도는 어디인지 한 단어로 답해줘."}'


응답 예시 (200 OK)

{
  "model": "qwen2.5:3b",
  "answer": "서울"
}


2. 파일 업로드 및 요약 (POST /api/ai/upload)

UTF-8 텍스트 기반 파일을 업로드하면 파일 내용과 프롬프트를 결합하여 요약 및 분석 결과를 반환합니다.

요청 예시 (curl)

# 테스트용 샘플 파일 생성
echo "Spring Boot와 Ollama qwen2.5:3b 연동 파일 요약 테스트입니다." > /tmp/sample.txt

# 멀티파트 폼 데이터 전송
curl -i -s -X POST "http://127.0.0.1:8080/api/ai/upload" \
  -F "file=@/tmp/sample.txt" \
  -F "prompt=이 파일 내용을 한 줄로 요약해줘"


응답 예시 (200 OK)

{
  "fileName": "sample.txt",
  "size": 75,
  "model": "qwen2.5:3b",
  "answer": "Spring Boot와 Ollama 기반의 qwen2.5:3b 모델을 연동하여 파일 요약을 테스트하는 문서입니다."
}


트러블슈팅 및 최적화 노트

모델 경량화 (qwen3:8b → qwen2.5:3b): 초기 테스트 시 8B 모델은 용량과 내부 추론(thinking) 과정으로 인해 응답 대기 시간이 길었으나, 비추론 경량 모델인 qwen2.5:3b로 전환하여 체감 응답 속도를 크게 개선했습니다.

생성 토큰 제한: 불필요하게 길어지는 답변으로 인한 지연을 방지하기 위해 num-predict: 200, num-ctx: 2048로 옵션을 최적화했습니다.
