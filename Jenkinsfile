pipeline {
    agent any

    triggers {
        githubPush()
    }

    environment {
        JAVA_HOME = tool name: 'JDK21', type: 'jdk'
        PATH = "${JAVA_HOME}/bin:${env.PATH}"
        MAVEN_OPTS = '-Xmx1024m'
        IMAGE_TAG = "${env.BUILD_NUMBER}"
    }

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    stages {
        stage('Checkout') {
            steps {
                git branch: 'main',
                    url: 'https://github.com/your-username/CatsAndDawgs_Backend_Mcs.git'
            }
        }

        stage('Verify Toolchain') {
            steps {
                sh '''
                    echo "Java version:"
                    java -version
                    echo "Maven version:"
                    mvn -version
                '''
            }
        }

        stage('Build & Test Microservices') {
            parallel {
                stage('EurekaServiceRegistry') {
                    steps {
                        sh 'mvn -B -f EurekaServiceRegistry/pom.xml clean test package'
                    }
                }

                stage('AuthMicroservice') {
                    steps {
                        sh 'mvn -B -f AuthMicroservice/pom.xml clean test package'
                    }
                }

                stage('AiMicroservice') {
                    steps {
                        sh 'mvn -B -f AiMicroservice/pom.xml clean test package'
                    }
                }

                stage('User Service') {
                    steps {
                        sh 'mvn -B -f user/pom.xml clean test package'
                    }
                }

                stage('Product Service') {
                    steps {
                        sh 'mvn -B -f product/pom.xml clean test package'
                    }
                }

                stage('Order Service') {
                    steps {
                        sh 'mvn -B -f order/pom.xml clean test package'
                    }
                }
            }
        }

        stage('Archive Artifacts') {
            steps {
                sh '''
                    echo "Listing built artifacts..."
                    find . -path "*/target/*.jar" -type f
                '''
                archiveArtifacts artifacts: '**/target/*.jar', fingerprint: true
            }
        }

        stage('Build Docker Images') {
            steps {
                script {
                    def services = [
                        'EurekaServiceRegistry',
                        'AuthMicroservice',
                        'AiMicroservice',
                        'user',
                        'product',
                        'order'
                    ]

                    for (service in services) {
                        if (fileExists("${service}/Dockerfile")) {
                            sh "docker build -t catsanddawgs/${service}:${IMAGE_TAG} ./${service}"
                        } else {
                            echo "Skipping ${service}: Dockerfile not found"
                        }
                    }
                }
            }
        }

        stage('Deploy with Docker Compose') {
            steps {
                sh 'docker compose -f docker-compose.yml up -d --build'
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: '**/target/surefire-reports/*.xml'
        }

        success {
            echo 'Pipeline completed successfully.'
        }

        failure {
            echo 'Pipeline failed. Check the Jenkins console output.'
        }
    }
}
