pipeline {
    agent any

    tools {
        jdk 'jdk21'
        maven 'Maven3'
    }

    environment {
        SONAR_PROJECT_KEY = 'debit-service'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                dir('debit-service-repo') {
                    sh 'mvn clean package -DskipTests'
                }
            }
        }

        stage('Test') {
            steps {
                dir('debit-service-repo') {
                    sh 'mvn test'
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                dir('debit-service-repo') {
                    withSonarQubeEnv('SonarQube') {
                        sh "mvn org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -Dsonar.projectKey=${SONAR_PROJECT_KEY}"
                    }
                }
            }
        }

        stage('SonarQube Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }
stage('FOSSA License Scan') {
            steps {
                catchError(buildResult: 'SUCCESS', stageResult: 'UNSTABLE') {
                    dir('debit-service-repo') {
                        withCredentials([string(credentialsId: 'FOSSA_API_KEY', variable: 'FOSSA_API_KEY')]) {
                            sh 'fossa analyze'
                            sh 'fossa test'
                        }
                    }
                }
            }
        }

        stage('Gitleaks Secrets Scan') {
            steps {
                catchError(buildResult: 'SUCCESS', stageResult: 'UNSTABLE') {
                    sh 'gitleaks detect --source . --no-git -v'
                }
            }
        }
        }   // stages close
}       // pipeline close
