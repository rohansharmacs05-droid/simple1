
pipeline {
    agent any

    tools {
        jdk 'JDK25'
        maven 'Maven3'
    }

    environment {
        IMAGE_NAME = 'rohansharma05/dockerhub-java-app2'
        IMAGE_TAG = 'latest'
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Maven Build') {
            steps {
                bat 'mvn -B clean package'
            }
        }

        stage('Verify JAR') {
            steps {
                bat 'dir target\\*.jar'
            }
        }

        stage('Docker Build') {
            steps {
                bat 'docker build --no-cache -t %IMAGE_NAME%:%IMAGE_TAG% .'
            }
        }

        stage('Docker Hub Login') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials-new1',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_TOKEN'
                    )
                ]) {
                    bat '''
                        @echo off
                        echo %DOCKER_TOKEN% | docker login -u %DOCKER_USER% --password-stdin
                        if errorlevel 1 exit /b 1
                    '''
                }
            }
        }

        stage('Docker Hub Push') {
            steps {
                bat '''
                    docker push %IMAGE_NAME%:%IMAGE_TAG%
                    if errorlevel 1 exit /b 1
                '''
            }
        }

    }

    post {
        success {
            echo 'SUCCESS: Maven build completed and Docker image pushed to Docker Hub!'
        }

        failure {
            echo 'FAILURE: Pipeline failed. Check the Console Output.'
        }

        always {
            bat 'docker logout'
            echo 'Pipeline execution finished.'
        }
    }
}
