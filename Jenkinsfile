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
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Detect Changes') {
            steps {
                script {
                    def files = getChangedFiles()

                    env.DEPLOY_EMS = shouldDeployModule(files, env.EMS_MODULE_DIR).toString()
                    env.DEPLOY_ONLINE = shouldDeployModule(files, env.ONLINE_MODULE_DIR).toString()

                    echo "DEPLOY_EMS=${env.DEPLOY_EMS}"
                    echo "DEPLOY_ONLINE=${env.DEPLOY_ONLINE}"
                }
            }
        }

        stage('Deploy EMS') {
            when {
                expression { env.DEPLOY_EMS == 'true' }
            }
            steps {
                script {
                    buildModule(env.EMS_MODULE_DIR)
                    restartServerWithWar(env.EMS_MODULE_DIR, env.EMS_SERVER_NAME, env.EMS_REMOTE_WAR)
                }
            }
        }

        stage('Deploy Online') {
            when {
                expression { env.DEPLOY_ONLINE == 'true' }
            }
            steps {
                script {
                    buildModule(env.ONLINE_MODULE_DIR)
                    restartServerWithWar(env.ONLINE_MODULE_DIR, env.ONLINE_SERVER_NAME, env.ONLINE_REMOTE_WAR)
                }
            }
        }

        stage('Skip Deploy') {
            when {
                expression { env.DEPLOY_EMS != 'true' && env.DEPLOY_ONLINE != 'true' }
            }
            steps {
                echo 'No deployable changes.'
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

def getChangedFiles() {
    def baseCommit = sh(
        script: '''
            if [ -n "$GIT_PREVIOUS_SUCCESSFUL_COMMIT" ]; then
              echo "$GIT_PREVIOUS_SUCCESSFUL_COMMIT"
            elif git rev-parse HEAD~1 >/dev/null 2>&1; then
              git rev-parse HEAD~1
            fi
        ''',
        returnStdout: true
    ).trim()

    if (!baseCommit) {
        return []
    }

    def changed = sh(
        script: "git diff --name-only ${baseCommit} HEAD",
        returnStdout: true
    ).trim()

    return changed ? changed.split("\\n") as List<String> : []
}

def shouldDeployModule(List<String> files, String moduleDir) {
    if (files.isEmpty()) {
        return true
    }

    return files.any { file ->
        file.startsWith("${moduleDir}/") || isSharedDeployFile(file)
    }
}

def isSharedDeployFile(String file) {
    return file == 'build.gradle' ||
        file == 'settings.gradle' ||
        file == 'gradle.properties' ||
        file.startsWith('gradle/') ||
        file.startsWith('common/') ||
        file.startsWith('elink-common/') ||
        file.startsWith('core/') ||
        file.startsWith('lib/')
}

def buildModule(String moduleDir) {
    withEnv([
        "MODULE_DIR=${moduleDir}",
        "JAVA_HOME=${env.JDK17_HOME}",
        "PATH=${env.JDK17_HOME}/bin:${env.PATH}",
        "GRADLE_OPTS=-Dorg.gradle.java.home=${env.JDK17_HOME}"
    ]) {
        sh '''
            set -e

            [ -x "${JAVA_HOME}/bin/java" ] || { echo "Missing ${JAVA_HOME}/bin/java"; exit 1; }
            [ -x "${JAVA_HOME}/bin/javac" ] || { echo "Missing ${JAVA_HOME}/bin/javac"; exit 1; }

            if [ -f ./gradlew ]; then
              sed -i 's/\r$//' ./gradlew
              chmod +x ./gradlew
              GRADLE_BIN=./gradlew
            else
              command -v gradle >/dev/null 2>&1 || { echo "gradle not found"; exit 1; }
              GRADLE_BIN=gradle
            fi

            if "${GRADLE_BIN}" projects --quiet | grep -q ":${MODULE_DIR}"; then
              "${GRADLE_BIN}" --no-daemon ":${MODULE_DIR}:clean" ":${MODULE_DIR}:build" -x test
            else
              "${GRADLE_BIN}" --no-daemon -p "${MODULE_DIR}" clean build -x test
            fi
        '''
    }
}

def findWar(String moduleDir) {
    def war = sh(
        script: """
            WAR_FILE=\$(find "${moduleDir}/build/libs" -type f -name "*.war" ! -name "*plain*" | sort | head -n 1)
            if [ -z "\${WAR_FILE}" ]; then
              WAR_FILE=\$(find "${moduleDir}/build/libs" -type f -name "*.war" | sort | head -n 1)
            fi
            echo "\${WAR_FILE}"
        """,
        returnStdout: true
    ).trim()

    if (!war) {
        error "WAR file was not found: ${moduleDir}/build/libs/*.war"
    }

    return war
}

def restartServerWithWar(String moduleDir, String serverName, String remoteWar) {
    def warSource = findWar(moduleDir)
    def remoteFile = remoteWar.tokenize('/').last()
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
            "WAR_SOURCE=${warSource}",
            "JEUS_SERVER_NAME=${serverName}",
            "REMOTE_WAR=${remoteWar}",
            "REMOTE_TEMP_WAR=${remoteTempWar}"
        ]) {
            sh '''
                set -e

                run_jeus_command() {
                  JEUS_COMMAND="$1"
                  LOCAL_CMD_FILE="$(mktemp)"
                  OUTPUT_FILE="$(mktemp)"
                  REMOTE_CMD_FILE="/tmp/jeus_cmd_${BUILD_NUMBER}_$$.cmd"

                  printf '%s\n' "${JEUS_COMMAND}" 'exit' > "${LOCAL_CMD_FILE}"

                  sshpass -p "${SSH_PASS}" scp -o StrictHostKeyChecking=no "${LOCAL_CMD_FILE}" "${SSH_USER}@${SERVER_IP}:${REMOTE_CMD_FILE}" >/dev/null
                  rm -f "${LOCAL_CMD_FILE}"

                  set +e
                  sshpass -p "${SSH_PASS}" ssh -o StrictHostKeyChecking=no "${SSH_USER}@${SERVER_IP}" "
                    set -e
                    JEUSADMIN_PATH=\$(command -v jeusadmin || true)
                    if [ -z \"\\${JEUSADMIN_PATH}\" ]; then
                      JEUSADMIN_PATH=\$(find /home/jeus /opt /sw /app -type f -path '*/bin/jeusadmin' 2>/dev/null | head -n 1)
                    fi
                    [ -n \"\\${JEUSADMIN_PATH}\" ] || { echo 'jeusadmin executable was not found.'; exit 1; }
                    echo \"jeusadmin path: \\${JEUSADMIN_PATH}\"
                    \"\\${JEUSADMIN_PATH}\" -u '${JEUS_ADMIN_USER}' -p '${JEUS_ADMIN_PASSWORD}' < '${REMOTE_CMD_FILE}'
                    rm -f '${REMOTE_CMD_FILE}'
                  " > "${OUTPUT_FILE}" 2>&1
                  JEUS_STATUS=$?
                  set -e

                  cat "${OUTPUT_FILE}"

                  if [ "${JEUS_STATUS}" -ne 0 ]; then
                    rm -f "${OUTPUT_FILE}"
                    exit "${JEUS_STATUS}"
                  fi

                  if grep -Eq 'failed\\. :|An exception has occured:|WaitTimeoutException' "${OUTPUT_FILE}"; then
                    rm -f "${OUTPUT_FILE}"
                    exit 1
                  fi

                  rm -f "${OUTPUT_FILE}"
                }

                [ -f "${WAR_SOURCE}" ] || { echo "WAR file is missing: ${WAR_SOURCE}"; exit 1; }

                run_jeus_command "stop-server ${JEUS_SERVER_NAME} -f"
                sleep 5

                sshpass -p "${SSH_PASS}" scp -o StrictHostKeyChecking=no "${WAR_SOURCE}" "${SSH_USER}@${SERVER_IP}:${REMOTE_TEMP_WAR}"
                sshpass -p "${SSH_PASS}" ssh -o StrictHostKeyChecking=no "${SSH_USER}@${SERVER_IP}" "
                  set -e
                  mv '${REMOTE_TEMP_WAR}' '${REMOTE_WAR}'
                  chmod 644 '${REMOTE_WAR}'
                  ls -lh '${REMOTE_WAR}'
                "

                run_jeus_command "start-server ${JEUS_SERVER_NAME} -f"
                sleep 10
            '''
        }
    }
}
