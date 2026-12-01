pipeline {
    agent any

    tools {
        jdk 'JAVA_HOME'
        maven 'M2_HOME'
    }

    triggers {
        pollSCM('* * * * *')
    }

    options {
        skipDefaultCheckout(true)
    }

    stages {
        stage('Recuperer le projet') {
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
                    junit 'backend/target/surefire-reports/*.xml'
                }
            }
        }

        stage('Analyse SonarQube') {
            steps {
                dir('backend') {
                    withSonarQubeEnv(
                        installationName: 'SonarQube',
                        credentialsId: 'sonarqube-token'
                    ) {
                        sh '''
                            set +x
                            mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
                              -Dsonar.projectKey=gestion-projets-backend \
                              -Dsonar.token="$SONAR_AUTH_TOKEN"
                        '''
                    }
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    script {
                        def resultat = waitForQualityGate()

                        if (resultat.status != 'OK') {
                            error "Quality Gate refuse : ${resultat.status}"
                        }
                    }
                }
            }
        }

        stage('Creer le livrable') {
            steps {
                dir('backend') {
                    sh 'mvn -B package -DskipTests'
                }

                archiveArtifacts artifacts: 'backend/target/*.jar',
                                 fingerprint: true
            }
        }

        stage('Build Docker Image') {
            steps {
                sh 'docker build -t "gestion-projets-back:$BUILD_NUMBER" backend'
            }
        }

        stage('Push Docker Hub') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'dockerhub-credentials',
                    usernameVariable: 'DOCKERHUB_USER',
                    passwordVariable: 'DOCKERHUB_TOKEN'
                )]) {
                    sh '''
                        set +x
                        set -eu

                        export DOCKER_CONFIG="$(mktemp -d)"
                        trap 'rm -rf "$DOCKER_CONFIG"' EXIT

                        printf '%s\\n' "$DOCKERHUB_TOKEN" |
                            docker login -u "$DOCKERHUB_USER" --password-stdin

                        image="$DOCKERHUB_USER/gestion-projets-back:$BUILD_NUMBER"
                        docker tag "gestion-projets-back:$BUILD_NUMBER" "$image"
                        docker push "$image"
                    '''
                }
            }
        }
    }
}
