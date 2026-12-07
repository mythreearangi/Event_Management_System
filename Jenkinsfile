pipeline {
  agent any
  tools { maven 'Maven' }   // name configured in Manage Jenkins > Tools
  environment {
    APP_NAME = 'event-management'
    VERSION  = '1.0.0'
    JAR_FILE = "target/${APP_NAME}-${VERSION}-shaded.jar"
  }
  stages {
    stage('Checkout') { steps { echo 'Checking out source...'; checkout scm } }
    stage('Build')    { steps { bat 'mvn compile -DskipTests' } }       // use sh on Linux
    stage('Test') {
      steps { bat 'mvn test' }
      post { always { junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml' } }
    }
    stage('Package') { steps { bat 'mvn package -DskipTests' } }
    stage('Archive Artifacts') { steps { archiveArtifacts artifacts: 'target/*.jar', fingerprint: true } }
    stage('Deploy') {
      steps {
        echo "Artifact: ${JAR_FILE}"
        echo 'Run: java -jar ' + env.JAR_FILE + '  -> http://localhost:8081 (Jenkins keeps 8080)'
      }
    }
  }
  post {
    success { echo 'Pipeline completed successfully!' }
    failure { echo 'Pipeline failed. Check console logs.' }
  }
}
