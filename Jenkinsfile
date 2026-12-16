pipeline {
    agent any

    tools {
        jdk 'JDK25'
        maven 'Maven3'
    }

    stages {
        stage('Git Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                echo 'Building Java project'
                bat 'mvn clean compile'
            }
        }

        stage('Test') {
            steps {
                echo 'Executing test cases'
                bat 'mvn test'
            }
        }

        stage('Package') {
            steps {
                echo 'Creating application package'
                bat 'mvn package'
            }
        }

        stage('SonarQube Analysis') {
            steps {
                echo 'Analyzing source code'
                withSonarQubeEnv('SonarQube') {
                    bat 'mvn sonar:sonar -Dsonar.projectKey=Jenkins-Calculator'
                }
            }
        }
    }

    post {
        success {
            echo 'Pipeline executed successfully'
        }
        failure {
            echo 'Pipeline execution failed'
        }
    }
}
