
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

        // Stage 1: Checkout source code
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        // Stage 2: Build Java project using Maven
        stage('Maven Build') {
            steps {
                bat 'mvn -B clean package'
            }
        }

        // Stage 3: Verify generated JAR
        stage('Verify JAR') {
            steps {
                bat 'dir target\\*.jar'
            }
        }

        // Stage 4: Build Docker image
        stage('Docker Build') {
            steps {
                bat '''
                    docker build -t %IMAGE_NAME%:%IMAGE_TAG% .
                    if errorlevel 1 exit /b 1
                '''
            }
        }

        // Stage 5: Check Jenkins Docker credentials
        stage('Check Docker Credentials') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials-new1',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_TOKEN'
                    )
                ]) {
                    powershell '''
                        Write-Host "Username received: $env:DOCKER_USER"
                        Write-Host "Token received: $([bool]$env:DOCKER_TOKEN)"
                    '''
                }
            }
        }

        // Stage 6: Login to Docker Hub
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
                        echo Logging in to Docker Hub...
                        echo %DOCKER_TOKEN% | docker login --username %DOCKER_USER% --password-stdin
                        if errorlevel 1 exit /b 1
                        echo Docker Hub login successful!
                    '''
                }
            }
        }

        // Stage 7: Push Docker image to Docker Hub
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
            echo 'SUCCESS: Maven build completed and Docker image pushed successfully!'
        }

        failure {
            echo 'FAILURE: Pipeline failed. Check the Console Output.'
        }

        always {
            bat 'docker logout'
            echo 'Pipeline execution completed.'
        }
    }
}
