# 작업 목표

현재 repository의 git log, commit diff, 변경 파일, 설정 파일, 빌드 파일, 실행 스크립트, 문서 파일을 분석하여  
`eLink v4.17 JDK17 + Jakarta EE 10 / Tomcat 10.1.x Migration Guide` 초안을 Markdown 형식으로 작성한다.

이 문서는 Word에 복사하여 고객/프로젝트팀 공유용 문서로 사용할 예정이므로, Markdown은 Word 붙여넣기에 적합한 구조로 작성한다.

# 문서 작성 범위

본 문서는 eLink v4.17의 JDK 17 + Jakarta EE 10 + Tomcat 10.1.x 환경 기동 및 환경구성 작업로그를 기반으로 한 Migration Guide이다.

다음 범위를 포함한다.

1. 마이그레이션 목적
2. 적용 대상 및 전제 조건
3. 기준 환경
4. 주요 변경 사항 요약
5. git log 기반 변경 이력 분석
6. 빌드/런타임 환경 변경
7. Java EE javax 패키지에서 Jakarta jakarta 패키지 전환 내용
8. Spring / Hibernate / Servlet / JSP / 외부 라이브러리 영향 사항
9. Tomcat 10.1.x 적용 기준 및 사유
10. 환경 구성 절차
11. 빌드 절차
12. 배포 절차
13. 기동 확인 절차
14. 주요 점검 항목
15. 알려진 제약사항 및 주의사항
16. 프로젝트 적용 시 고려사항
17. 오픈 전 반영이 어려운 경우 후속 대응 방안
18. 부록: 주요 git commit 목록, 변경 파일 목록, 설정 예시, 명령어 예시

# 문서 작성 시 중요한 방향

- “정식 Migration Guide가 아니다”라는 표현은 사용하지 않는다.
- 대신 “v4.17 기동 및 환경구성 작업로그 기반 Migration Guide”라고 표현한다.
- Tomcat 10.0.x는 EOL이므로 신규 적용 기준으로 삼지 않는다.
- Tomcat 10.x 대응 기준은 Tomcat 10.1.x로 한다.
- Tomcat 10.1.x는 Jakarta EE 10 / Servlet 6.0 계열임을 명시한다.
- JDK 17 + Jakarta EE 10 + Tomcat 10.1.x 기준으로 작성한다.
- 현재 확인된 범위는 eLink 핵심 대표 케이스의 단건 거래 정상 확인 수준임을 명시한다.
- 성능 테스트 및 솔루션 안정성 테스트는 별도 결과서에서 제공 예정임을 명시한다.
- 2026년 5월 22일에는 Migration Guide와 현재까지의 테스트 중간 결과를 제공하는 것으로 작성한다.
- 2026년 6월 5일에는 거래유형 테스트, 성능 테스트, 솔루션 안정성 테스트 결과서를 제공 예정인 것으로 작성한다.
- 프로젝트 소스 베이스가 연구소 검증 소스 베이스와 다를 수 있으므로, 예상치 못한 이슈 발생 가능성과 지원 방안을 포함한다.

# 분석해야 할 자료

repository 기준으로 다음을 분석한다.

1. git log
   - 전체 commit history
   - migration 관련 commit
   - JDK17 관련 commit
   - Jakarta 관련 commit
   - Tomcat 관련 commit
   - Spring/Hibernate/Servlet 관련 commit
   - build/dependency 관련 commit
   - config/script 관련 commit

2. git diff
   - migration 전후 주요 변경 파일
   - package import 변경
   - javax → jakarta 변경
   - pom.xml / build.gradle 변경
   - web.xml / context.xml / server.xml / logging 설정 변경
   - shell script / bat script 변경
   - properties / yaml / xml 설정 변경

3. dependency
   - JDK 버전 변경
   - Spring 버전 변경
   - Hibernate 버전 변경
   - Jakarta API 관련 dependency 변경
   - Servlet/JSP/EL/WebSocket 관련 dependency 변경
   - validation, transaction, annotation API 변경
   - 제거된 dependency
   - 신규 추가 dependency

4. 실행 환경
   - Java version
   - Tomcat version
   - VM option
   - system property
   - environment variable
   - classpath/lib 구성
   - logging 설정
   - encoding/timezone 설정

# Codex가 수행할 명령 예시

필요 시 다음 명령을 사용하여 근거 자료를 수집한다.

```bash
git log --oneline --decorate --all

git log --oneline --all --grep="jakarta"
git log --oneline --all --grep="JDK"
git log --oneline --all --grep="java17"
git log --oneline --all --grep="tomcat"
git log --oneline --all --grep="migration"
git log --oneline --all --grep="hibernate"
git log --oneline --all --grep="spring"

git diff --name-only <migration-start-commit>..<migration-end-commit>

git diff <migration-start-commit>..<migration-end-commit> -- pom.xml
git diff <migration-start-commit>..<migration-end-commit> -- build.gradle
git diff <migration-start-commit>..<migration-end-commit> -- '*.java'
git diff <migration-start-commit>..<migration-end-commit> -- '*.xml'
git diff <migration-start-commit>..<migration-end-commit> -- '*.properties'
git diff <migration-start-commit>..<migration-end-commit> -- '*.yml'
git diff <migration-start-commit>..<migration-end-commit> -- '*.yaml'
git diff <migration-start-commit>..<migration-end-commit> -- '*.sh'
git diff <migration-start-commit>..<migration-end-commit> -- '*.bat'

grep -R "javax\." .
grep -R "jakarta\." .
grep -R "javax.servlet\|javax.persistence\|javax.transaction\|javax.validation\|javax.annotation" .
grep -R "jakarta.servlet\|jakarta.persistence\|jakarta.transaction\|jakarta.validation\|jakarta.annotation" .
```