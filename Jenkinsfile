pipeline {
    agent any

    options {
        skipDefaultCheckout()
    }

    tools {
        jdk 'NOM_OUTIL_JDK'
        maven 'NOM_OUTIL_MAVEN'
    }

    triggers {
        pollSCM('* * * * *')
    }

    environment {
        SONAR_HOST_URL = 'http://localhost:9000'
        SONAR_PROJECT_KEY = 'TA_CLE_PROJET'
        DOCKER_IMAGE = 'TON_COMPTE_DOCKERHUB/gestion-projets-back'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Tests') {
            steps {
                dir('backend') {
                    sh 'mvn -B clean test'
                }
            }
            post {
                always {
                    junit testResults: 'backend/target/surefire-reports/TEST-*.xml',
                          allowEmptyResults: true
                }
            }
        }

        stage('Package') {
            steps {
                dir('backend') {
                    sh 'mvn -B package -DskipTests'
                }
                archiveArtifacts artifacts: 'backend/target/*.jar', fingerprint: true
            }
        }

        stage('SonarQube') {
            steps {
                dir('backend') {
                    withCredentials([string(
                        credentialsId: 'sonarqube-token',
                        variable: 'SONAR_TOKEN'
                    )]) {
                        sh '''
                            mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
                                -Dsonar.host.url="$SONAR_HOST_URL" \
                                -Dsonar.projectKey="$SONAR_PROJECT_KEY"
                        '''
                    }
                }
            }
        }

        stage('Docker Build') {
            steps {
                dir('backend') {
                    sh 'docker build -t "$DOCKER_IMAGE:$BUILD_NUMBER" .'
                }
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'dockerhub-credentials',
                    usernameVariable: 'DOCKERHUB_USER',
                    passwordVariable: 'DOCKERHUB_TOKEN'
                )]) {
                    sh '''
                        set +x
                        docker_config="$(mktemp -d)"
                        trap 'rm -rf -- "$docker_config"' EXIT
                        export DOCKER_CONFIG="$docker_config"

                        printf '%s' "$DOCKERHUB_TOKEN" |
                            docker login --username "$DOCKERHUB_USER" --password-stdin

                        docker push "$DOCKER_IMAGE:$BUILD_NUMBER"
                    '''
                }
            }
        }
    }
}
