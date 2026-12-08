pipeline {
    agent any

    stages {
        stage('Checkout SCM') {
            steps {
                git branch: 'main',
                    url: 'https://github.com/karthikeyan373/devops-cicd-project.git'
            }
        }
        stage('Test') {
            steps {
                sh 'echo Pipeline working'
            }
        }
    }
}