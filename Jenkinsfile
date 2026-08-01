pipeline {
    agent any

    tools {
        jdk 'JDK21'
        maven 'Maven3'
    }

    options {
        timestamps()
        disableConcurrentBuilds()
        timeout(time: 30, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    environment {
        AWS_REGION = 'us-east-1'

        ECR_REGISTRY =
            '248847837354.dkr.ecr.us-east-1.amazonaws.com'

        IMAGE_REPOSITORY =
            '248847837354.dkr.ecr.us-east-1.amazonaws.com/java-cicd-app'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm

                script {
                    env.GIT_COMMIT_SHORT = sh(
                        script: 'git rev-parse --short=8 HEAD',
                        returnStdout: true
                    ).trim()

                    env.IMAGE_TAG =
                        "${env.GIT_COMMIT_SHORT}-${env.BUILD_NUMBER}"

                    env.FULL_IMAGE =
                        "${env.IMAGE_REPOSITORY}:${env.IMAGE_TAG}"

                    currentBuild.displayName =
                        "#${env.BUILD_NUMBER} ${env.IMAGE_TAG}"
                }

                echo "Git commit : ${env.GIT_COMMIT_SHORT}"
                echo "Image tag  : ${env.IMAGE_TAG}"
                echo "Full image : ${env.FULL_IMAGE}"
            }
        }

        stage('Build, Test and Analyze') {
            steps {
                withSonarQubeEnv('SonarQube-Server') {
                    sh '''
                        java -version
                        mvn -version

                        mvn -B clean verify \
                          org.sonarsource.scanner.maven:sonar-maven-plugin:5.7.0.6970:sonar
                    '''
                }
            }

            post {
                always {
                    junit(
                        testResults: 'target/surefire-reports/*.xml',
                        allowEmptyResults: false
                    )
                }

                success {
                    archiveArtifacts(
                        artifacts: 'target/java-cicd-app.jar',
                        fingerprint: true
                    )
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Build Docker Image') {
            steps {
                sh '''
                    docker build \
                      --pull \
                      --build-arg APP_VERSION="${IMAGE_TAG}" \
                      --tag "${FULL_IMAGE}" \
                      .
                '''
            }
        }

        stage('Push Image to ECR') {
            steps {
                sh '''
                    aws ecr get-login-password \
                      --region "${AWS_REGION}" |
                    docker login \
                      --username AWS \
                      --password-stdin \
                      "${ECR_REGISTRY}"

                    docker push "${FULL_IMAGE}"
                '''
            }
        }

        stage('Publish Details') {
            steps {
                echo """
                CI pipeline completed.

                Image:
                ${env.FULL_IMAGE}

                Git commit:
                ${env.GIT_COMMIT_SHORT}
                """
            }
        }
    }

    post {
        success {
            echo 'Application build, analysis and ECR push succeeded.'
        }

        failure {
            echo 'Pipeline failed. Review the failed stage.'
        }

        always {
            script {
                if (env.FULL_IMAGE?.trim()) {
                    sh """
                        docker image rm \
                          '${env.FULL_IMAGE}' \
                          2>/dev/null || true
                    """
                }
            }

            deleteDir()
        }
    }
}
