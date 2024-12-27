pipeline {
    agent any
    environment {
        GCP_PROJECT = 'code-infra'
        BITBUCKET_CREDENTIALS_ID = 'bitbucket-ssh-key'
        BRANCH_NAME = 'develop' // Default branch is set to 'develop'
        SENTRY_AUTH_TOKEN = credentials('sentry-auth-token')
    }

    stages {
        stage('Fetch Repo Information') {
            steps {
                script {
                    // The webhook will pass the repository URL
                    def repoName = env.GIT_URL.split("/").last().replace(".git", "") // Extract repo name from URL

                    echo "Repository: ${repoName}"
                }
            }
        }

        stage('Checkout') {
            steps {
                script {
                    // Ensure BRANCH_NAME defaults to 'develop' if not set dynamically
                    env.BRANCH_NAME = env.BRANCH_NAME ?: 'develop'

                    // Debugging: Print the Git URL and branch being used
                    echo "Checking out branch: ${env.BRANCH_NAME} from URL: ${env.GIT_URL}"

                    // Perform the checkout operation
                    checkout([
                        $class: 'GitSCM',
                        userRemoteConfigs: [[url: env.GIT_URL, credentialsId: BITBUCKET_CREDENTIALS_ID]],
                        branches: [[name: "*/${env.BRANCH_NAME}"]]
                    ])
                }
            }
        }

        stage('Determine Project Type') {
            steps {
                script {
                    // Check for the presence of Java or Node.js files to determine the project type
                    def isSpringBoot = fileExists('pom.xml') || fileExists('src/main/java')
                    def isNodeJS = fileExists('package.json') || fileExists('src')

                    if (isSpringBoot) {
                        env.PROJECT_TYPE = 'springboot'
                    } else if (isNodeJS) {
                        env.PROJECT_TYPE = 'node'
                    } else {
                        error "Unsupported project type: No recognizable Java or Node.js files found."
                    }

                    echo "Project Type: ${env.PROJECT_TYPE}" // Outputs the determined project type
                }
            }
        }

        stage('Build Project') {
            steps {
                script {
                    if (env.PROJECT_TYPE == 'springboot') {
                        // Spring Boot Maven Build
                        echo "Building Spring Boot project with Maven"
                        sh 'mvn clean install'
                    } else if (env.PROJECT_TYPE == 'node') {
                        // Node.js NPM Build
                        echo "Building Node.js project with NPM"
                        sh 'npm install'
                    }
                }
            }
        }
    }
}