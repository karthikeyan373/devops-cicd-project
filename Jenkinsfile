pipeline {
    agent any

    tools {
        jdk 'jdk21'
        maven 'Maven3'
    }

    stages {
        stage('Tool Install') {
            steps {
                sh '''
                    java -version
                    mvn -version
                    git --version
                '''
            }
        }

        stage('Maven Build') {
            steps {
                dir('debit-service-repo') {
                    sh 'mvn clean package'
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
    }

    post {
        always {
            echo 'Pipeline execution completed'
        }
    }
}
