
pipeline {
    agent any

    options {
        skipDefaultCheckout(true)
        timestamps()
        disableConcurrentBuilds()
        timeout(time: 60, unit: 'MINUTES')
    }

    parameters {
        booleanParam(
            name: 'DEPLOY_AWS',
            defaultValue: false,
            description: 'Cocher pour deployer sur AWS EKS avec Terraform'
        )

        booleanParam(
            name: 'TEST_AWS_ONLY',
            defaultValue: false,
            description: 'Tester les credentials AWS sans creer le cluster EKS'
        )
    }

    environment {
        IMAGE = 'rouaaissa26/events-project'
        AWS_DEFAULT_REGION = 'us-east-1'
        NOTIF_EMAIL = 'rouaaissa26@gmail.com'
    }

    stages {

        // 1. CHECKOUT GIT
        stage('Checkout Git') {
            steps {
                checkout scm
            }
        }

        // 2. MAVEN CLEAN
        stage('MVN CLEAN') {
            steps {
                sh '''
                    chmod +x mvnw
                    ./mvnw -B clean
                '''
            }
        }

        // 3. ARTIFACT CONSTRUCTION
        stage('Artifact Construction') {
            steps {
                sh '''
                    ./mvnw -B package -DskipTests
                    ls -lh target/*.jar
                '''
            }
        }

        // 4. UNIT TESTS
        stage('Unit Tests') {
            steps {
                sh './mvnw -B test'
            }
            post {
                always {
                    junit(
                        allowEmptyResults: false,
                        testResults: 'target/surefire-reports/*.xml'
                    )
                }
            }
        }

        // 5. SONARQUBE
        stage('MVN SonarQube') {
            steps {
                withCredentials([
                    string(
                        credentialsId: 'sonar-token',
                        variable: 'SONAR_TOKEN'
                    )
                ]) {
                    sh '''
                        ./mvnw -B org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
                        -Dsonar.host.url=http://sonarqube:9000 \
                        -Dsonar.token="$SONAR_TOKEN" \
                        -Dsonar.qualitygate.wait=true
                    '''
                }
            }
        }

        // 6. PUBLISH TO NEXUS
        stage('Publish to Nexus') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'nexus-creds',
                        usernameVariable: 'NEXUS_USER',
                        passwordVariable: 'NEXUS_PASS'
                    )
                ]) {
                    sh '''
                        ./mvnw -B -s settings.xml deploy -DskipTests
                    '''
                }
            }
        }

        // 7. BUILD DOCKER IMAGE
        stage('Building Docker Image') {
            steps {
                sh '''
                    docker build \
                    -t "$IMAGE:$BUILD_NUMBER" \
                    -t "$IMAGE:latest" .
                '''
            }
        }

        // 8. PUSH DOCKER IMAGE
        stage('Deploy Our Image') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-creds',
                        usernameVariable: 'DH_USER',
                        passwordVariable: 'DH_PASS'
                    )
                ]) {
                    sh '''
                        set +x

                        echo "$DH_PASS" | docker login \
                        -u "$DH_USER" \
                        --password-stdin

                        docker push "$IMAGE:$BUILD_NUMBER"
                        docker push "$IMAGE:latest"

                        docker logout
                    '''
                }
            }
        }

        // 9. TEST AWS CREDENTIALS
        stage('Test AWS Credentials') {
            when {
                expression {
                    params.DEPLOY_AWS
                }
            }
            steps {
                withCredentials([
                    file(
                        credentialsId: 'aws-credentials',
                        variable: 'AWS_SHARED_CREDENTIALS_FILE'
                    )
                ]) {
                    sh '''
                        aws sts get-caller-identity
                    '''
                }
            }
        }

        // 10. TERRAFORM EKS
        stage('Setup Terraform') {
            when {
                expression {
                    params.DEPLOY_AWS && !params.TEST_AWS_ONLY
                }
            }
            steps {
                withCredentials([
                    file(
                        credentialsId: 'aws-credentials',
                        variable: 'AWS_SHARED_CREDENTIALS_FILE'
                    )
                ]) {
                    dir('terraform') {
                        sh '''
                            terraform init -input=false
                            terraform validate
                            terraform apply -auto-approve -input=false
                        '''
                    }
                }
            }
        }

        // 11. UPDATE KUBECONFIG
        stage('Update Kubeconfig') {
            when {
                expression {
                    params.DEPLOY_AWS && !params.TEST_AWS_ONLY
                }
            }
            steps {
                withCredentials([
                    file(
                        credentialsId: 'aws-credentials',
                        variable: 'AWS_SHARED_CREDENTIALS_FILE'
                    )
                ]) {
                    sh '''
                        aws eks update-kubeconfig \
                        --name events-cluster \
                        --region "$AWS_DEFAULT_REGION" \
                        --kubeconfig "$WORKSPACE/kubeconfig"

                        export KUBECONFIG="$WORKSPACE/kubeconfig"

                        kubectl cluster-info
                    '''
                }
            }
        }

        // 12. DEPLOY TO AWS KUBERNETES
        stage('Deploy to AWS Kubernetes') {
            when {
                expression {
                    params.DEPLOY_AWS && !params.TEST_AWS_ONLY
                }
            }
            steps {
                withCredentials([
                    file(
                        credentialsId: 'aws-credentials',
                        variable: 'AWS_SHARED_CREDENTIALS_FILE'
                    ),
                    string(
                        credentialsId: 'mysql-password',
                        variable: 'MYSQL_PASSWORD'
                    )
                ]) {
                    sh '''
                        export KUBECONFIG="$WORKSPACE/kubeconfig"

                        kubectl create secret generic mysql-secret \
                        --from-literal=password="$MYSQL_PASSWORD" \
                        --dry-run=client -o yaml | kubectl apply -f -

                        kubectl apply -f k8s-aws/mysql.yaml

                        kubectl apply -f k8s/app.yaml

                        kubectl set image deployment/events-app \
                        events-app="$IMAGE:$BUILD_NUMBER"

                        kubectl rollout status deployment/events-app \
                        --timeout=300s

                        echo "===== KUBERNETES NODES ====="
                        kubectl get nodes -o wide

                        echo "===== KUBERNETES PODS ====="
                        kubectl get pods

                        echo "===== KUBERNETES SERVICES ====="
                        kubectl get services
                    '''
                }
            }
        }
    }

    // EMAIL NOTIFICATIONS
    post {

        success {
            mail(
                to: "${env.NOTIF_EMAIL}",
                subject: "SUCCESS: ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                body: """
Bonjour,

Le pipeline Jenkins a termine avec succes.

Projet : ${env.JOB_NAME}
Build : ${env.BUILD_NUMBER}
Statut : SUCCESS

Details :
${env.BUILD_URL}

Cordialement,
Jenkins
"""
            )
        }

        failure {
            mail(
                to: "${env.NOTIF_EMAIL}",
                subject: "FAILURE: ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                body: """
Bonjour,

Le pipeline Jenkins a echoue.

Projet : ${env.JOB_NAME}
Build : ${env.BUILD_NUMBER}
Statut : FAILURE

Consultez les logs :
${env.BUILD_URL}console

Cordialement,
Jenkins
"""
            )
        }

        unstable {
            mail(
                to: "${env.NOTIF_EMAIL}",
                subject: "UNSTABLE: ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                body: """
Le pipeline est termine avec un statut instable.

Details :
${env.BUILD_URL}
"""
            )
        }

        aborted {
            mail(
                to: "${env.NOTIF_EMAIL}",
                subject: "ABORTED: ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                body: """
Le pipeline a ete interrompu.

Details :
${env.BUILD_URL}
"""
            )
        }

        always {
            echo 'Fin du pipeline Jenkins.'
        }
    }
}
