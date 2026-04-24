pipeline {
    agent any

    options {
        disableConcurrentBuilds()
    }

    environment {
        JDK17_HOME = '/usr/lib/jvm/java-17-openjdk-17.0.18.0.8-1.el8.x86_64'

        SERVER_IP = '192.168.10.117'

        SSH_CREDENTIAL_ID = 'jeus-117-ssh'
        JEUS_ADMIN_CREDENTIAL_ID = 'jeus-admin'

        EMS_MODULE_DIR = 'elink-ems'
        ONLINE_MODULE_DIR = 'elink-online-multi'

        EMS_SERVER_NAME = 'ElinkDevServer'
        ONLINE_SERVER_NAME = 'OnlineDevServer'

        EMS_REMOTE_WAR = '/home/jeus/elink/ems/elink-ems-4.17.war'
        ONLINE_REMOTE_WAR = '/home/jeus/elink/online/elink-online-4.17.war'

        SERVER_WAIT_TIMEOUT_SECONDS = '600'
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
                      echo "Java 17 java executable is missing: ${JDK17_HOME}/bin/java"
                      exit 1
                    fi

                    if [ ! -x "${JDK17_HOME}/bin/javac" ]; then
                      echo "Java 17 javac executable is missing: ${JDK17_HOME}/bin/javac"
                      echo "Check whether java-17-openjdk-devel is installed."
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

        stage('Restart EMS Server by JEUS Console') {
            when {
                expression {
                    return env.DEPLOY_EMS == 'true'
                }
            }

            steps {
                script {
                    def warSource = findBuiltWar(env.EMS_MODULE_DIR)

                    restartJeusServerWithWar(
                        env.EMS_SERVER_NAME,
                        warSource,
                        env.EMS_REMOTE_WAR
                    )
                }
            }
        }

        stage('Restart Online Server by JEUS Console') {
            when {
                expression {
                    return env.DEPLOY_ONLINE == 'true'
                }
            }

            steps {
                script {
                    def warSource = findBuiltWar(env.ONLINE_MODULE_DIR)

                    restartJeusServerWithWar(
                        env.ONLINE_SERVER_NAME,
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
                echo 'No deployable changes were detected in elink-ems or elink-online-multi.'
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
        error "WAR file was not found: ${moduleDir}/build/libs/*.war"
    }

    echo "Selected WAR for ${moduleDir}: ${warSource}"

    return warSource
}

def restartJeusServerWithWar(String serverName, String warSource, String remoteWar) {
    def remoteDir = remoteWar.substring(0, remoteWar.lastIndexOf('/'))
    def remoteFile = remoteWar.substring(remoteWar.lastIndexOf('/') + 1)
    def remoteTempWar = "/tmp/${remoteFile}.${env.BUILD_NUMBER}"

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
            "JEUS_SERVER_NAME=${serverName}",
            "WAR_SOURCE=${warSource}",
            "REMOTE_WAR=${remoteWar}",
            "REMOTE_DIR=${remoteDir}",
            "REMOTE_FILE=${remoteFile}",
            "REMOTE_TEMP_WAR=${remoteTempWar}"
        ]) {
            sh '''
                set -e

                JEUSADMIN_OUTPUT_FILE=""
                JEUSADMIN_STATUS=0

                cleanup() {
                  if [ -n "${JEUSADMIN_OUTPUT_FILE}" ]; then
                    rm -f "${JEUSADMIN_OUTPUT_FILE}"
                  fi
                }

                trap cleanup EXIT

                run_jeusadmin_command() {
                  JEUS_COMMAND="$1"
                  JEUSADMIN_OUTPUT_FILE="$(mktemp)"

                  set +e
                  sshpass -p "${SSH_PASS}" ssh \
                    -o StrictHostKeyChecking=no \
                    "${SSH_USER}@${SERVER_IP}" \
                    "
                      set -e
                      REMOTE_JEUS_CMD_FILE=\\$(mktemp /tmp/jeusadmin_cmd.XXXXXX)

                      cleanup_remote() {
                        rm -f \"\\${REMOTE_JEUS_CMD_FILE}\"
                      }

                      trap cleanup_remote EXIT

                      if command -v jeusadmin >/dev/null 2>&1; then
                        JEUSADMIN_PATH=\\$(command -v jeusadmin)
                      else
                        JEUSADMIN_PATH=\\$(find /home/jeus /opt /sw /app -type f -path '*/bin/jeusadmin' 2>/dev/null | head -n 1)
                      fi

                      if [ -z \"\\${JEUSADMIN_PATH}\" ]; then
                        echo 'jeusadmin executable was not found.'
                        exit 1
                      fi

                      echo \"jeusadmin path: \\${JEUSADMIN_PATH}\"

                      printf '%s\n' \"${JEUS_COMMAND}\" 'exit' > \"\\${REMOTE_JEUS_CMD_FILE}\"

                      \"\\${JEUSADMIN_PATH}\" \
                        -u '${JEUS_ADMIN_USER}' \
                        -p '${JEUS_ADMIN_PASSWORD}' \
                        < \"\\${REMOTE_JEUS_CMD_FILE}\"
                    " > "${JEUSADMIN_OUTPUT_FILE}" 2>&1
                  JEUSADMIN_STATUS=$?
                  set -e

                  cat "${JEUSADMIN_OUTPUT_FILE}"

                  if [ "${JEUSADMIN_STATUS}" -ne 0 ]; then
                    echo "jeusadmin command failed with exit code ${JEUSADMIN_STATUS}."
                    exit "${JEUSADMIN_STATUS}"
                  fi

                  if grep -Fq 'failed. :' "${JEUSADMIN_OUTPUT_FILE}"; then
                    echo "JEUS command reported failure."
                    exit 1
                  fi

                  if grep -Fq 'An exception has occured:' "${JEUSADMIN_OUTPUT_FILE}"; then
                    echo "JEUS command reported an exception."
                    exit 1
                  fi

                  if grep -Fq 'WaitTimeoutException' "${JEUSADMIN_OUTPUT_FILE}"; then
                    echo "JEUS command timed out."
                    exit 1
                  fi

                  rm -f "${JEUSADMIN_OUTPUT_FILE}"
                  JEUSADMIN_OUTPUT_FILE=""
                }

                wait_for_server_state() {
                  EXPECTED_PATTERN="$1"
                  START_TIME=$(date +%s)

                  while true; do
                    JEUSADMIN_OUTPUT_FILE="$(mktemp)"

                    set +e
                    sshpass -p "${SSH_PASS}" ssh \
                      -o StrictHostKeyChecking=no \
                      "${SSH_USER}@${SERVER_IP}" \
                      "
                        set -e
                        REMOTE_JEUS_CMD_FILE=\\$(mktemp /tmp/jeusadmin_cmd.XXXXXX)

                        cleanup_remote() {
                          rm -f \"\\${REMOTE_JEUS_CMD_FILE}\"
                        }

                        trap cleanup_remote EXIT

                        if command -v jeusadmin >/dev/null 2>&1; then
                          JEUSADMIN_PATH=\\$(command -v jeusadmin)
                        else
                          JEUSADMIN_PATH=\\$(find /home/jeus /opt /sw /app -type f -path '*/bin/jeusadmin' 2>/dev/null | head -n 1)
                        fi

                        if [ -z \"\\${JEUSADMIN_PATH}\" ]; then
                          echo 'jeusadmin executable was not found.'
                          exit 1
                        fi

                        echo \"jeusadmin path: \\${JEUSADMIN_PATH}\"

                        printf '%s\n' \"server-info -server ${JEUS_SERVER_NAME} -state\" 'exit' > \"\\${REMOTE_JEUS_CMD_FILE}\"

                        \"\\${JEUSADMIN_PATH}\" \
                          -u '${JEUS_ADMIN_USER}' \
                          -p '${JEUS_ADMIN_PASSWORD}' \
                          < \"\\${REMOTE_JEUS_CMD_FILE}\"
                      " > "${JEUSADMIN_OUTPUT_FILE}" 2>&1
                    JEUSADMIN_STATUS=$?
                    set -e

                    cat "${JEUSADMIN_OUTPUT_FILE}"

                    if [ "${JEUSADMIN_STATUS}" -eq 0 ] && grep -Eq "${EXPECTED_PATTERN}" "${JEUSADMIN_OUTPUT_FILE}"; then
                      rm -f "${JEUSADMIN_OUTPUT_FILE}"
                      JEUSADMIN_OUTPUT_FILE=""
                      return 0
                    fi

                    rm -f "${JEUSADMIN_OUTPUT_FILE}"
                    JEUSADMIN_OUTPUT_FILE=""

                    CURRENT_TIME=$(date +%s)
                    if [ $((CURRENT_TIME - START_TIME)) -ge "${SERVER_WAIT_TIMEOUT_SECONDS}" ]; then
                      echo "Timed out waiting for server ${JEUS_SERVER_NAME} state: ${EXPECTED_PATTERN}"
                      return 1
                    fi

                    sleep 5
                  done
                }

                echo "===================================="
                echo "JEUS server restart"
                echo "Server Name: ${JEUS_SERVER_NAME}"
                echo "Local WAR: ${WAR_SOURCE}"
                echo "Remote WAR: ${REMOTE_WAR}"
                echo "===================================="

                if [ ! -f "${WAR_SOURCE}" ]; then
                  echo "WAR file is missing: ${WAR_SOURCE}"
                  exit 1
                fi

                echo "===================================="
                echo "Stop server"
                echo "===================================="

                run_jeusadmin_command "stop-server ${JEUS_SERVER_NAME} -f"
                wait_for_server_state "SHUTDOWN|STANDBY"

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
                      echo \"Existing WAR backup completed: \\${BACKUP_FILE}\"
                    else
                      echo 'Skipping backup because the current WAR does not exist: ${REMOTE_WAR}'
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
                echo "Start server"
                echo "===================================="

                run_jeusadmin_command "start-server ${JEUS_SERVER_NAME} -f"
                wait_for_server_state "RUNNING|ALIVE"
            '''
        }
    }
}
