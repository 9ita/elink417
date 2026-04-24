pipeline {
    agent any

    options {
        disableConcurrentBuilds()
    }

    environment {
        /*
         * Jenkins 자체는 Java 21로 구동되어도,
         * Gradle WAR 빌드는 Java 17로 강제 수행한다.
         */
        JDK17_HOME = '/usr/lib/jvm/java-17-openjdk-17.0.18.0.8-1.el8.x86_64'

        /*
         * JEUS 서버
         */
        SERVER_IP = '192.168.10.117'

        /*
         * Jenkins Credentials
         *
         * jeus-117-ssh:
         *   - Linux SSH 접속용
         *   - username: jeus
         *
         * jeus-admin:
         *   - JEUS 콘솔 접속용
         *   - username: administrator
         */
        SSH_CREDENTIAL_ID = 'jeus-117-ssh'
        JEUS_ADMIN_CREDENTIAL_ID = 'jeus-admin'

        /*
         * Git 프로젝트 모듈 디렉터리
         */
        EMS_MODULE_DIR = 'elink-ems'
        ONLINE_MODULE_DIR = 'elink-online-multi'

        /*
         * JEUS Application ID
         *
         * WebAdmin > Applications > Deployed Applications 화면의
         * Application ID와 정확히 같아야 한다.
         */
        EMS_APP_IDS = 'ems-dev'
        ONLINE_APP_IDS = 'online-dev'
        /*ONLINE_APP_IDS = 'online-dev,online-dev2'*/

        /*
         * 서버에서 실제 구동 WAR 경로
         */
        EMS_REMOTE_WAR = '/home/jeus/elink/ems/elink-ems-4.17.war'
        ONLINE_REMOTE_WAR = '/home/jeus/elink/online/elink-online-4.17.war'

        /*
         * JEUS redeploy graceful timeout seconds
         */
        REDEPLOY_TIMEOUT_SECONDS = '60'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm

                sh '''
                    set -e

                    echo "===================================="
                    echo "Git information"
                    echo "===================================="
                    git rev-parse HEAD
                    git branch --show-current || true
                    git log -1 --oneline
                '''
            }
        }

        stage('Verify Java 17') {
            steps {
                sh '''
                    set -e

                    echo "===================================="
                    echo "Verify Java 17 for build"
                    echo "===================================="

                    if [ ! -x "${JDK17_HOME}/bin/java" ]; then
                      echo "Java 17 java 실행 파일이 없습니다: ${JDK17_HOME}/bin/java"
                      exit 1
                    fi

                    if [ ! -x "${JDK17_HOME}/bin/javac" ]; then
                      echo "Java 17 javac 실행 파일이 없습니다: ${JDK17_HOME}/bin/javac"
                      echo "java-17-openjdk-devel 설치 여부를 확인하세요."
                      exit 1
                    fi

                    "${JDK17_HOME}/bin/java" -version
                    "${JDK17_HOME}/bin/javac" -version
                '''
            }
        }

        stage('Detect Changed Modules') {
            steps {
                script {
                    def baseCommit = sh(
                        script: '''
                            set +e

                            if [ -n "$GIT_PREVIOUS_SUCCESSFUL_COMMIT" ]; then
                              echo "$GIT_PREVIOUS_SUCCESSFUL_COMMIT"
                            elif git rev-parse HEAD~1 >/dev/null 2>&1; then
                              git rev-parse HEAD~1
                            else
                              echo ""
                            fi
                        ''',
                        returnStdout: true
                    ).trim()

                    def changedFiles = ""

                    if (baseCommit) {
                        changedFiles = sh(
                            script: "git diff --name-only ${baseCommit} HEAD",
                            returnStdout: true
                        ).trim()
                    } else {
                        changedFiles = sh(
                            script: "git ls-files",
                            returnStdout: true
                        ).trim()
                    }

                    echo "===================================="
                    echo "Changed files"
                    echo "===================================="
                    echo changedFiles ?: "No changed files detected"

                    def deployEms = false
                    def deployOnline = false

                    def files = changedFiles ? changedFiles.split("\\n") : []

                    for (String file : files) {
                        if (file.startsWith("${env.EMS_MODULE_DIR}/")) {
                            deployEms = true
                        }

                        if (file.startsWith("${env.ONLINE_MODULE_DIR}/")) {
                            deployOnline = true
                        }

                        /*
                         * 루트 Gradle 설정 또는 공통 모듈 변경 시 전체 배포.
                         * 실제 공통 모듈명이 있으면 여기에 추가한다.
                         */
                        if (
                            file == "build.gradle" ||
                            file == "settings.gradle" ||
                            file == "gradle.properties" ||
                            file.startsWith("gradle/") ||
                            file.startsWith("common/") ||
                            file.startsWith("elink-common/") ||
                            file.startsWith("core/") ||
                            file.startsWith("lib/")
                        ) {
                            deployEms = true
                            deployOnline = true
                        }
                    }

                    /*
                     * 최초 빌드 또는 변경 파일 계산 실패 시 안전하게 전체 배포.
                     */
                    if (!changedFiles) {
                        deployEms = true
                        deployOnline = true
                    }

                    env.DEPLOY_EMS = deployEms.toString()
                    env.DEPLOY_ONLINE = deployOnline.toString()

                    echo "===================================="
                    echo "Deploy decision"
                    echo "===================================="
                    echo "DEPLOY_EMS = ${env.DEPLOY_EMS}"
                    echo "DEPLOY_ONLINE = ${env.DEPLOY_ONLINE}"
                }
            }
        }

        stage('Build EMS') {
            when {
                expression {
                    return env.DEPLOY_EMS == 'true'
                }
            }

            steps {
                script {
                    buildGradleWarWithJava17(env.EMS_MODULE_DIR)
                }
            }
        }

        stage('Build Online') {
            when {
                expression {
                    return env.DEPLOY_ONLINE == 'true'
                }
            }

            steps {
                script {
                    buildGradleWarWithJava17(env.ONLINE_MODULE_DIR)
                }
            }
        }

        stage('Redeploy EMS by JEUS Console') {
            when {
                expression {
                    return env.DEPLOY_EMS == 'true'
                }
            }

            steps {
                script {
                    def warSource = findBuiltWar(env.EMS_MODULE_DIR)

                    redeployByJeusAdmin(
                        env.EMS_APP_IDS,
                        warSource,
                        env.EMS_REMOTE_WAR
                    )
                }
            }
        }

        stage('Redeploy Online by JEUS Console') {
            when {
                expression {
                    return env.DEPLOY_ONLINE == 'true'
                }
            }

            steps {
                script {
                    def warSource = findBuiltWar(env.ONLINE_MODULE_DIR)

                    redeployByJeusAdmin(
                        env.ONLINE_APP_IDS,
                        warSource,
                        env.ONLINE_REMOTE_WAR
                    )
                }
            }
        }

        stage('Skip Deploy') {
            when {
                expression {
                    return env.DEPLOY_EMS != 'true' && env.DEPLOY_ONLINE != 'true'
                }
            }

            steps {
                echo 'elink-ems / elink-online-multi 관련 변경이 없어 빌드 및 재배포를 생략합니다.'
            }
        }
    }

    post {
        success {
            echo 'Pipeline completed successfully.'
        }

        failure {
            echo 'Pipeline failed.'
        }
    }
}

def buildGradleWarWithJava17(String moduleDir) {
    withEnv([
        "MODULE_DIR=${moduleDir}",
        "JAVA_HOME=${env.JDK17_HOME}",
        "PATH=${env.JDK17_HOME}/bin:${env.PATH}",
        "GRADLE_OPTS=-Dorg.gradle.java.home=${env.JDK17_HOME}"
    ]) {
        sh '''
            set -e

            echo "===================================="
            echo "Build module with Java 17: ${MODULE_DIR}"
            echo "===================================="
            echo "JAVA_HOME=${JAVA_HOME}"
            java -version
            javac -version

            if [ -f ./gradlew ]; then
              sed -i 's/\r$//' ./gradlew
              chmod +x ./gradlew
              GRADLE_BIN="./gradlew"
            else
              if ! command -v gradle >/dev/null 2>&1; then
                echo "gradlew is missing and gradle is not installed on the Jenkins agent."
                exit 1
              fi
              GRADLE_BIN="gradle"
            fi

            "${GRADLE_BIN}" --version

            echo "===================================="
            echo "Gradle build start: ${MODULE_DIR}"
            echo "===================================="

            if "${GRADLE_BIN}" projects --quiet | grep -q ":${MODULE_DIR}"; then
              "${GRADLE_BIN}" --no-daemon ":${MODULE_DIR}:clean" ":${MODULE_DIR}:build" -x test
            else
              "${GRADLE_BIN}" --no-daemon -p "${MODULE_DIR}" clean build -x test
            fi

            echo "===================================="
            echo "WAR files: ${MODULE_DIR}"
            echo "===================================="
            find "${MODULE_DIR}/build/libs" -type f -name "*.war" -print
        '''
    }
}

def findBuiltWar(String moduleDir) {
    def warSource = sh(
        script: """
            set -e

            WAR_FILE=\$(find "${moduleDir}/build/libs" -type f -name "*.war" ! -name "*plain*" | sort | head -n 1)

            if [ -z "\${WAR_FILE}" ]; then
              WAR_FILE=\$(find "${moduleDir}/build/libs" -type f -name "*.war" | sort | head -n 1)
            fi

            if [ -z "\${WAR_FILE}" ]; then
              echo ""
              exit 0
            fi

            echo "\${WAR_FILE}"
        """,
        returnStdout: true
    ).trim()

    if (!warSource) {
        error "WAR 파일을 찾을 수 없습니다: ${moduleDir}/build/libs/*.war"
    }

    echo "Selected WAR for ${moduleDir}: ${warSource}"

    return warSource
}

def redeployByJeusAdmin(String appIdsCsv, String warSource, String remoteWar) {
    def appIds = appIdsCsv
        .split(',')
        .collect { it.trim() }
        .findAll { it }

    if (appIds.isEmpty()) {
        error "JEUS Application ID가 비어 있습니다."
    }

    def remoteDir = remoteWar.substring(0, remoteWar.lastIndexOf('/'))
    def remoteFile = remoteWar.substring(remoteWar.lastIndexOf('/') + 1)
    def remoteTempWar = "/tmp/${remoteFile}.${env.BUILD_NUMBER}"
    def safeAppName = appIds.join('_').replaceAll('[^A-Za-z0-9_-]', '_')
    def jeusCmdFile = "jeus_redeploy_${safeAppName}_${env.BUILD_NUMBER}.cmd"
    def remoteJeusCmdFile = "/tmp/${jeusCmdFile}"

    def commandText = appIds.collect { appId ->
        "redeploy ${appId}"
    }.join("\n") + "\nexit\n"

    writeFile file: jeusCmdFile, text: commandText

    withCredentials([
        usernamePassword(
            credentialsId: env.SSH_CREDENTIAL_ID,
            usernameVariable: 'SSH_USER',
            passwordVariable: 'SSH_PASS'
        ),
        usernamePassword(
            credentialsId: env.JEUS_ADMIN_CREDENTIAL_ID,
            usernameVariable: 'JEUS_ADMIN_USER',
            passwordVariable: 'JEUS_ADMIN_PASSWORD'
        )
    ]) {
        withEnv([
            "APP_IDS=${appIds.join(',')}",
            "WAR_SOURCE=${warSource}",
            "REMOTE_WAR=${remoteWar}",
            "REMOTE_DIR=${remoteDir}",
            "REMOTE_FILE=${remoteFile}",
            "REMOTE_TEMP_WAR=${remoteTempWar}",
            "JEUS_CMD_FILE=${jeusCmdFile}",
            "REMOTE_JEUS_CMD_FILE=${remoteJeusCmdFile}"
        ]) {
            sh '''
                set -e

                JEUSADMIN_OUTPUT_FILE=""

                cleanup() {
                  rm -f "${JEUS_CMD_FILE}"
                  if [ -n "${JEUSADMIN_OUTPUT_FILE}" ]; then
                    rm -f "${JEUSADMIN_OUTPUT_FILE}"
                  fi
                }

                trap cleanup EXIT

                echo "===================================="
                echo "JEUS console redeploy"
                echo "Application IDs: ${APP_IDS}"
                echo "Local WAR: ${WAR_SOURCE}"
                echo "Remote WAR: ${REMOTE_WAR}"
                echo "===================================="

                if [ ! -f "${WAR_SOURCE}" ]; then
                  echo "WAR 파일이 없습니다: ${WAR_SOURCE}"
                  exit 1
                fi

                echo "===================================="
                echo "JEUS command file"
                echo "===================================="
                cat "${JEUS_CMD_FILE}"

                echo "===================================="
                echo "Backup existing WAR on remote server"
                echo "===================================="

                sshpass -p "${SSH_PASS}" ssh \
                  -o StrictHostKeyChecking=no \
                  "${SSH_USER}@${SERVER_IP}" \
                  "
                    set -e

                    mkdir -p '${REMOTE_DIR}/backup'

                    if [ -f '${REMOTE_WAR}' ]; then
                      BACKUP_FILE='${REMOTE_DIR}/backup/${REMOTE_FILE}.'\\$(date +%Y%m%d%H%M%S)
                      cp -p '${REMOTE_WAR}' \\${BACKUP_FILE}
                      echo \"기존 WAR 백업 완료: \\${BACKUP_FILE}\"
                    else
                      echo '기존 WAR 파일이 없어 백업을 생략합니다: ${REMOTE_WAR}'
                    fi
                  "

                echo "===================================="
                echo "Upload new WAR"
                echo "===================================="

                sshpass -p "${SSH_PASS}" scp \
                  -o StrictHostKeyChecking=no \
                  "${WAR_SOURCE}" \
                  "${SSH_USER}@${SERVER_IP}:${REMOTE_TEMP_WAR}"

                sshpass -p "${SSH_PASS}" ssh \
                  -o StrictHostKeyChecking=no \
                  "${SSH_USER}@${SERVER_IP}" \
                  "
                    set -e

                    mv '${REMOTE_TEMP_WAR}' '${REMOTE_WAR}'
                    chmod 644 '${REMOTE_WAR}'
                    ls -lh '${REMOTE_WAR}'
                  "

                echo "===================================="
                echo "Upload JEUS command file"
                echo "===================================="

                sshpass -p "${SSH_PASS}" scp \
                  -o StrictHostKeyChecking=no \
                  "${JEUS_CMD_FILE}" \
                  "${SSH_USER}@${SERVER_IP}:${REMOTE_JEUS_CMD_FILE}"

                echo "===================================="
                echo "Run jeusadmin console"
                echo "===================================="

                JEUSADMIN_OUTPUT_FILE="$(mktemp)"
                set +e
                sshpass -p "${SSH_PASS}" ssh \
                  -o StrictHostKeyChecking=no \
                  "${SSH_USER}@${SERVER_IP}" \
                  "
                    set -e

                    if command -v jeusadmin >/dev/null 2>&1; then
                      JEUSADMIN_PATH=\\$(command -v jeusadmin)
                    else
                      JEUSADMIN_PATH=\\$(find /home/jeus /opt /sw /app -type f -path '*/bin/jeusadmin' 2>/dev/null | head -n 1)
                    fi

                    if [ -z \"\\${JEUSADMIN_PATH}\" ]; then
                      echo 'jeusadmin 실행 파일을 찾을 수 없습니다.'
                      echo '확인 명령: find /home/jeus /opt /sw /app -type f -path \"*/bin/jeusadmin\" 2>/dev/null'
                      exit 1
                    fi

                    echo \"jeusadmin path: \\${JEUSADMIN_PATH}\"

                    \"\\${JEUSADMIN_PATH}\" \
                      -u '${JEUS_ADMIN_USER}' \
                      -p '${JEUS_ADMIN_PASSWORD}' \
                      < '${REMOTE_JEUS_CMD_FILE}'

                    rm -f '${REMOTE_JEUS_CMD_FILE}'
                  " > "${JEUSADMIN_OUTPUT_FILE}" 2>&1
                JEUSADMIN_STATUS=$?
                set -e

                cat "${JEUSADMIN_OUTPUT_FILE}"

                if [ "${JEUSADMIN_STATUS}" -ne 0 ]; then
                  echo "jeusadmin command failed with exit code ${JEUSADMIN_STATUS}."
                  exit "${JEUSADMIN_STATUS}"
                fi

                if grep -Eq 'redeploy application .* failed\.' "${JEUSADMIN_OUTPUT_FILE}"; then
                  echo "JEUS redeploy reported failure."
                  exit 1
                fi
            '''
        }
    }
}
