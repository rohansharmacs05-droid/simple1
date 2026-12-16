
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
                bat '''
                    docker build -t %IMAGE_NAME%:%IMAGE_TAG% .
                    if errorlevel 1 exit /b 1
                '''
            }
        }

        // Check credentials stored in Jenkins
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
                        Write-Host "Checking Jenkins Docker credentials..."
                        Write-Host "Username received: $env:DOCKER_USER"
                        Write-Host "Token received: $([bool]$env:DOCKER_TOKEN)"

                        if ($env:DOCKER_USER -ne "rohansharma05") {
                            throw "Incorrect Docker Hub username in Jenkins credentials"
                        }

                        if ([string]::IsNullOrWhiteSpace($env:DOCKER_TOKEN)) {
                            throw "Docker Hub token is empty"
                        }

                        Write-Host "Credential checks passed."
                    '''
                }
            }
        }

        // Test Docker Hub authentication
        stage('Docker Hub Login Test') {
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
                        echo Testing Docker Hub authentication...

                        echo %DOCKER_TOKEN% | docker login -u %DOCKER_USER% --password-stdin

                        if errorlevel 1 (
                            echo Docker Hub authentication failed.
                            exit /b 1
                        )

                        echo Docker Hub authentication successful.
                    '''
                }
            }
        }

        // Push image only after successful login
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
            echo 'SUCCESS: Docker image pushed successfully to Docker Hub!'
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
