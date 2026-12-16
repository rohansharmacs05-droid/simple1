
pipeline {
    agent any

    tools {
        jdk 'JDK25'
        maven 'Maven3'
    }

    environment {
        IMAGE_NAME = 'rohansharma05/dockerhub-java-app2'
        IMAGE_TAG = 'latest'
        DOCKER_CREDENTIALS = 'dockerhub-credentials-new1'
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
                bat '''
                    docker build -t %IMAGE_NAME%:%IMAGE_TAG% .
                    if errorlevel 1 exit /b 1
                '''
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
                        docker logout

                        echo %DOCKER_TOKEN% | docker login -u %DOCKER_USER% --password-stdin

                        if errorlevel 1 (
                            echo Docker Hub Login Failed
                            exit /b 1
                        )
                    '''
                }
            }
        }

        stage('Docker Hub Push') {
            steps {
                bat '''
                    docker push %IMAGE_NAME%:%IMAGE_TAG%

                    if errorlevel 1 (
                        echo Docker Hub Push Failed
                        exit /b 1
                    )
                '''
            }
        }
    }

    post {
        success {
            echo 'SUCCESS: Application built and Docker image pushed!'
        }

        failure {
            echo 'FAILURE: Pipeline failed. Check Console Output.'
        }

        always {
            bat 'docker logout'
            echo 'Pipeline execution finished.'
        }
    }
}
