pipeline {
    agent any

    tools {
        maven 'Maven-3.9.x'
        jdk 'JDK-11'
    }

    environment {
        ALLURE_RESULTS = 'target/allure-results'
    }

    parameters {
        choice(
            name: 'TEST_SUITE',
            choices: ['smoke', 'regression', 'parallel'],
            description: 'Select the TestNG suite to execute'
        )
        choice(
            name: 'BROWSER',
            choices: ['chrome', 'firefox', 'edge'],
            description: 'Browser for local execution'
        )
        booleanParam(
            name: 'USE_GRID',
            defaultValue: false,
            description: 'Run tests on Selenium Grid'
        )
        string(
            name: 'GRID_HUB_URL',
            defaultValue: 'http://localhost:4444/wd/hub',
            description: 'Selenium Grid hub URL'
        )
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build & Test') {
            steps {
                script {
                    def gridParam = params.USE_GRID ? "-DgridHubUrl=${params.GRID_HUB_URL}" : ""
                    bat "mvn clean test -P ${params.TEST_SUITE} -Dbrowser=${params.BROWSER} ${gridParam}"
                }
            }
        }
    }

    post {
        always {
            publishTestResults testResultsPattern: 'target/surefire-reports/*.xml'
            allure([
                includeProperties: false,
                jdk: '',
                properties: [],
                reportBuildPolicy: 'ALWAYS',
                results: [[path: 'target/allure-results']]
            ])
            archiveArtifacts artifacts: 'reports/screenshots/*.png, logs/automation.log', allowEmptyArchive: true
        }
        failure {
            mail to: "${env.BUILD_USER_EMAIL ?: 'team@example.com'}",
                 subject: "Failed: ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                 body: "Build failed. Check console at ${env.BUILD_URL}"
        }
    }
}
