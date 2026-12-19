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
                catchError(buildResult: 'SUCCESS', stageResult: 'SUCCESS' ) {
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
                catchError(buildResult: 'SUCCESS', stageResult:'SUCCESS' ) {
                    sh 'gitleaks detect --source . --no-git -v'
                }
            }
        }
stage('OWASP Dependency Check') {
  options { timeout(time: 30, unit: 'MINUTES') }
  steps {
    dependencyCheck additionalArguments: '--scan ./ --format HTML --format XML --data /var/lib/jenkins/odc-data', odcInstallation: 'dependency-check'
    dependencyCheckPublisher pattern: '**/dependency-check-report.xml'
  }
}
        stage('Docker Image Build') {
            steps {
                dir('debit-service-repo') {
                    sh 'docker build -t debit-service:${BUILD_NUMBER} .'
                }
            }
        }

        stage('Trivy Image Scan') {
            steps {
                sh 'trivy image --severity HIGH,CRITICAL debit-service:${BUILD_NUMBER}'
            }
        }
        stage('Push to ECR') {
    steps {
        dir('debit-service-repo') {
            sh '''
                REGISTRY=787471169473.dkr.ecr.us-east-1.amazonaws.com
                REPO=$REGISTRY/debit-service

                aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin $REGISTRY

                docker tag debit-service:${BUILD_NUMBER} $REPO:${BUILD_NUMBER}
                docker tag debit-service:${BUILD_NUMBER} $REPO:latest
                docker push $REPO:${BUILD_NUMBER}
                docker push $REPO:latest
            '''
        }
    }
}
        stage('Helm Package') {
    steps {
        dir('debit-service-repo') {
            sh 'helm lint ./mychart'
            sh 'helm package ./mychart'
            archiveArtifacts artifacts: '*.tgz'
        }
    }
}

        stage('OWASP ZAP API Scan') {
            steps {
                catchError(buildResult: 'SUCCESS', stageResult: 'SUCCESS') {
                    sh '''
                        docker rm -f debit-test || true
                        docker run -d --name debit-test -p 127.0.0.1:8082:8082 debit-service:${BUILD_NUMBER}
                        for i in $(seq 1 30); do curl -s -o /dev/null http://localhost:8082 && break; sleep 2; done
                        docker logs --tail 30 debit-test
                        mkdir -p zap && chmod 777 zap && rm -f zap/zap.html
                        if curl -sf -o /dev/null http://localhost:8082/v3/api-docs; then
                            SCAN="zap-api-scan.py -t http://localhost:8082/v3/api-docs -f openapi"
                        else
                            SCAN="zap-baseline.py -t http://localhost:8082"
                        fi
                        docker run --rm --network host -v "$WORKSPACE/zap:/zap/wrk:rw" ghcr.io/zaproxy/zaproxy:stable $SCAN -r zap.html
                    '''
                }
            }
        }
    
    stage('Deploy to EKS') {
            steps {
                dir('debit-service-repo') {
                    sh '''
                        REGISTRY=787471169473.dkr.ecr.us-east-1.amazonaws.com
                        REPO=$REGISTRY/debit-service

                        aws eks update-kubeconfig --name devops-cicd-cluster --region us-east-1

                        helm upgrade --install debit-service ./mychart \
                          --namespace debit-service \
                          --set image.repository=$REPO \
                          --set image.tag=${BUILD_NUMBER} \
                          --wait --timeout 10m

                        kubectl get pods -n debit-service
                        kubectl get svc -n debit-service
                    '''
                }
            }
        }
    
    stage('Post Deployment Verification') {
            steps {
                sh '''
                    LB=$(kubectl get svc debit-service-mychart -n debit-service -o jsonpath="{.status.loadBalancer.ingress[0].hostname}")
                    echo "Testing http://$LB/api/debit/transactions"
                    for i in $(seq 1 30); do
                      if curl -sf http://$LB/api/debit/transactions; then
                        echo "Smoke test PASSED"
                        exit 0
                      fi
                      echo "Waiting for app... ($i/30)"
                      sleep 10
                    done
                    echo "Smoke test FAILED"
                    exit 1
                '''
            }
        }
    }
    post {
        always {
            sh 'docker rm -f debit-test || true'
            archiveArtifacts artifacts: 'zap/zap.html, **/*.tgz', allowEmptyArchive: true
        }
    }
}
