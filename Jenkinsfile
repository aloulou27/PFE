pipeline {
    agent any

    stages {

        stage('Checkout') {
            steps {
                git branch: 'main', credentialsId: 'jenkins_access_token', url: 'https://github.com/bigda2024/bigda-website.git'
            }
        }
        stage('Configure Docker Compose') {
            steps {
                dir('./backend/projet_microservice') {
                    script {
                        withCredentials([
                            usernamePassword(credentialsId: 'keycloak-uat-db', usernameVariable: 'KC_DB_USER', passwordVariable: 'KC_DB_PASS'),
                            usernamePassword(credentialsId: 'equipe-uat-db', usernameVariable: 'EQ_DB_USER', passwordVariable: 'EQ_DB_PASS')
                        ]) {
                            def compose = readYaml file: 'docker-compose.yml'
        
                            def kcHostname = '4.212.8.238'
        
                            // Mise à jour des variables Keycloak
                            compose.services.keycloak.environment.KC_DB_URL = 'jdbc:postgresql://172.21.0.1:5432/siq_auth_db_uat'
                            compose.services.keycloak.environment.KC_DB_USERNAME = env.KC_DB_USER
                            compose.services.keycloak.environment.KC_DB_PASSWORD = env.KC_DB_PASS
                            compose.services.keycloak.environment.KEYCLOAK_FRONTEND_URL = "http://${kcHostname}:9082"
                            compose.services.keycloak.environment.KC_HOSTNAME = kcHostname
                            compose.services.keycloak.environment.KC_HOSTNAME_PORT = '9082'
                            compose.services.keycloak.environment.KC_FEATURES = 'token-exchange,admin-fine-grained-authz,hostname'
        
                            // Services supplémentaires
                            compose.services['equipe-service'].environment.DB_URL = 'jdbc:postgresql://172.21.0.1:5432/siq_team_management_db_uat'
                            compose.services['equipe-service'].environment.DB_USERNAME = env.EQ_DB_USER
                            compose.services['equipe-service'].environment.DB_PASSWORD = env.EQ_DB_PASS
        
                            compose.services['gateway'].environment.FRONTEND_URL = 'https://thankful-ocean-0473c8c03-preview.westeurope.6.azurestaticapps.net'
        
                            compose.services['auth-service'].environment.APP_KEYCLOAK_ADMIN_CLIENTSECRET = 'DMHfGAtidYdNzDxDklFnG9158TNuEahg'
        
                            // Écriture du docker-compose modifié
                            writeYaml file: 'docker-compose.yml', data: compose, overwrite: true
        
                            // (Optionnel) commenter la ligne KC_HOSTNAME: localhost s’il existe encore en dur
                            sh '''
                                sed -i '/KC_HOSTNAME: localhost/s/^/      #/' docker-compose.yml || true
                            '''
                        }
                    }
                }
            }
        }

        stage('Update SMTP credentials in configs') {
            steps {
                script {
                    // Store email and password in variables
                    def smtpEmail = 'contact@bigda.fr'
                    def smtpPassword = 'bdxu nrgz gzaf ikju'
        
                    // Update spring-realm-export.json
                    dir('./backend/projet_microservice/keycloak/realms') {
                        sh """
                            sed -i 's|"password": *".*"|"password": "${smtpPassword}"|' spring-realm-export.json
                            sed -i 's|"from": *".*"|"from": "${smtpEmail}"|' spring-realm-export.json
                            sed -i 's|"user": *".*"|"user": "${smtpEmail}"|' spring-realm-export.json
                            sed -i 's|"fromDisplayName": *".*"|"fromDisplayName": "SportIQ"|' spring-realm-export.json
                        """
                        echo 'Updated spring-realm-export.json:'
                        sh 'cat spring-realm-export.json'
                    }
        
                    // Update docker-compose.yml (contact-service -> app_email and app_email_pwd)
                    dir('./backend/projet_microservice') {
                        sh """
                            sed -i 's|app_email=.*|app_email=${smtpEmail}|' docker-compose.yml
                            sed -i 's|app_email_pwd=.*|app_email_pwd=${smtpPassword}|' docker-compose.yml
                        """
                        echo 'Updated docker-compose.yml SMTP credentials:'
                        sh "grep 'app_email' docker-compose.yml"
                    }
                }
            }
        }

        stage('Build Backend Docker Images') {
            steps {
                dir('./backend/projet_microservice') {
                    sh 'docker compose -f docker-compose.yml build --no-cache'
                }
            }
        }

        stage('launch Backend') {
            steps {
                dir('./backend/projet_microservice') {
                    sh 'docker compose -f docker-compose.yml down'
                    sh 'docker compose -f docker-compose.yml up -d'
                    sh 'docker rmi $(docker images -f dangling=true -q)'
                }
            }
        }

        stage('Import Keycloak Realm') {
            environment {
                PYTHONUNBUFFERED = '1'
            }
            steps {
                withCredentials([
                    usernamePassword(credentialsId: 'keycloak-admin', usernameVariable: 'KEYCLOAK_USER', passwordVariable: 'KEYCLOAK_PASS')
                ]) {
                    dir('backend/projet_microservice') {
                        script {
                            def networkName = sh(
                                script: "docker network ls --format '{{.Name}}' | grep projet_microservice || true",
                                returnStdout: true
                            ).trim()

                            if (!networkName) {
                                error("Docker Compose network not found.")
                            }

                            sleep(time: 180, unit: 'SECONDS')

                            sh """
                                docker run --rm \\
                                  --network ${networkName} \\
                                  -e KEYCLOAK_URL=http://keycloak:8080 \\
                                  -e ADMIN_USER=${env.KEYCLOAK_USER} \\
                                  -e ADMIN_PASS=${env.KEYCLOAK_PASS} \\
                                  -v "\$(pwd)/keycloak:/app" -w /app \\
                                  python:3.10-slim /bin/sh -c "pip install requests && python scripts/import-realms.py realms/master-realm-export.json realms/spring-realm-export.json"
                            """
                        }
                    }
                }
            }
        }

        stage('Run ngrok Tunnel in Docker') {
            steps {
                script {
                    sh 'docker rm -f ngrok-proxy || true'

                    withCredentials([string(credentialsId: 'NGROK_TOKEN', variable: 'NGROK_TOKEN')]) {
                        sh '''
                        docker run -d --name ngrok-proxy \
                          --network projet_microservice_local \
                          -e NGROK_AUTHTOKEN=$NGROK_TOKEN \
                          -e NGROK_REGION=eu \
                          -p 4040:4040 \
                          ngrok/ngrok:3 http gateway:8222
                        '''
                    }

                    sleep(10)
                }

                script {
                    def ngrokUrl = sh(
                        script: '''
                        docker run --rm --network host alpine:3.22.0 sh -c '
                            apk add --no-cache curl jq >/dev/null 2>&1 &&
                            curl -s http://localhost:4040/api/tunnels | jq -r ".tunnels[0].public_url"
                        '
                        ''',
                        returnStdout: true
                    ).trim()

                    echo "Ngrok public URL: ${ngrokUrl}"

                    if (!ngrokUrl?.startsWith('http')) {
                        error("Ngrok URL non valide : ${ngrokUrl}")
                    }

                    sh """
                        sed -i 's|apiBaseUrl: .*|apiBaseUrl: "${ngrokUrl}"|g' frontend/bigda/src/environments/environment.ts
                    """

                    sh 'cat frontend/bigda/src/environments/environment.ts'
                }
            }
        }

        stage('Stash Angular Source') {
            steps {
                stash name: 'angular-source', includes: 'frontend/**'
            }
        }

        stage('Build Angular App') {
            agent {
                docker {
                    image 'node:18-alpine'
                }
            }
            environment {
                NG_CLI_ANALYTICS = 'false'
                NPM_CONFIG_CACHE = '/tmp/.npm'
            }
            steps {
                unstash 'angular-source'
                dir('frontend/bigda') {
                    sh '''
                      npm install @angular/cli
                      npm install
                      npx ng build --configuration=development
                    '''
                }
                stash name: 'angular-dist', includes: 'frontend/bigda/dist/**'
            }
        }

        stage('Deploy to Azure Static Web Apps') {
            agent {
                docker {
                    image 'swacli/static-web-apps-cli:latest'
                    args '--network host --user root'
                }
            }
            environment {
                DEPLOYMENT_TOKEN = credentials('swa-creds')
                NPM_CONFIG_CACHE = '/tmp/.npm'
            }
            steps {
                unstash 'angular-dist'
                dir('frontend/bigda/dist') {
                    sh '''
                        swa deploy --app-name bigda-website --resource-group bigda_ss_resource_group --deployment-token $DEPLOYMENT_TOKEN --output-location bigda
                    '''
                }
            }
        }
    }
}
