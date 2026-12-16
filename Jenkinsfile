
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

        // Stage 2: Maven build
        stage('Maven Build') {
            steps {
                bat 'mvn -B clean package'
            }
        }

        // Stage 3: Verify JAR
        stage('Verify JAR') {
            steps {
                bat 'dir target\\*.jar'
            }
        }

        // Stage 4: Docker build
        stage('Docker Build') {
            steps {
                bat '''
                    docker build -t %IMAGE_NAME%:%IMAGE_TAG% .
                    if errorlevel 1 exit /b 1
                '''
            }
        }

        // Stage 5: Check Jenkins credentials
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
                        Write-Host "Checking Docker credentials..."
                        Write-Host "Username received: $env:DOCKER_USER"
                        Write-Host "Token received: $([bool]$env:DOCKER_TOKEN)"

                        if ($env:DOCKER_USER -ne "rohansharma05") {
                            throw "Incorrect Docker Hub username"
                        }

                        if ([string]::IsNullOrWhiteSpace($env:DOCKER_TOKEN)) {
                            throw "Docker Hub token is empty"
                        }

                        Write-Host "Credential checks passed."
                    '''
                }
            }
        }

        // Stage 6: Check token fingerprint
        stage('Check Token Fingerprint') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials-new1',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_TOKEN'
                    )
                ]) {
                    powershell '''
                        $bytes = [System.Text.Encoding]::UTF8.GetBytes($env:DOCKER_TOKEN)
                        $sha = [System.Security.Cryptography.SHA256]::Create()

                        try {
                            $hash = $sha.ComputeHash($bytes)
                            $fingerprint = [BitConverter]::ToString($hash).Replace("-", "")
                            Write-Host "Jenkins token fingerprint: $fingerprint"
                        }
                        finally {
                            $sha.Dispose()
                        }
                    '''
                }
            }
        }

        // Stage 7: Docker Hub login test
        stage('Docker Hub Login Test') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials-new1',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_TOKEN'
                    )
                ]) {
                    powershell '''
                        $ErrorActionPreference = "Stop"

                        $psi = New-Object System.Diagnostics.ProcessStartInfo
                        $psi.FileName = "docker.exe"
                        $psi.Arguments = "login --username $env:DOCKER_USER --password-stdin"
                        $psi.UseShellExecute = $false
                        $psi.RedirectStandardInput = $true
                        $psi.RedirectStandardOutput = $true
                        $psi.RedirectStandardError = $true
                        $psi.CreateNoWindow = $true

                        $process = New-Object System.Diagnostics.Process
                        $process.StartInfo = $psi

                        [void]$process.Start()

                        $stdoutTask = $process.StandardOutput.ReadToEndAsync()
                        $stderrTask = $process.StandardError.ReadToEndAsync()

                        $process.StandardInput.WriteLine($env:DOCKER_TOKEN)
                        $process.StandardInput.Close()

                        $process.WaitForExit()

                        $stdout = $stdoutTask.Result
                        $stderr = $stderrTask.Result

                        if ($stdout) {
                            Write-Host $stdout
                        }

                        if ($process.ExitCode -ne 0) {
                            if ($stderr) {
                                Write-Host $stderr
                            }

                            throw "Docker Hub authentication failed"
                        }

                        Write-Host "Docker Hub login successful!"
                    '''
                }
            }
        }

        // Stage 8: Push Docker image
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
