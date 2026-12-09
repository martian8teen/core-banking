@echo off
setlocal
cd /d "%~dp0"
where java >nul 2>nul || (echo Java 17 required.& exit /b 1)
where mvn >nul 2>nul || (echo Maven must be installed and on PATH.& exit /b 1)
call mvn clean verify
if errorlevel 1 exit /b 1
start "BTFD Eureka" cmd /k java -jar discovery-server\target\discovery-server-1.0.0.jar
start "BTFD Config" cmd /k java -jar config-server\target\config-server-1.0.0.jar
start "BTFD User" cmd /k java -jar user-service\target\user-service-1.0.0.jar
start "BTFD Customer" cmd /k java -jar customer-service\target\customer-service-1.0.0.jar
start "BTFD Fraud" cmd /k java -jar fraud-service\target\fraud-service-1.0.0.jar
start "BTFD Core" cmd /k java -jar account-service\target\account-service-1.0.0.jar
start "BTFD Settlement" cmd /k java -jar settlement-service\target\settlement-service-1.0.0.jar
start "BTFD Notification" cmd /k java -jar notification-service\target\notification-service-1.0.0.jar
start "BTFD Transaction" cmd /k java -jar transaction-service\target\transaction-service-1.0.0.jar
start "BTFD Deposit" cmd /k java -jar deposit-service\target\deposit-service-1.0.0.jar
start "BTFD KYC" cmd /k java -jar kyc-service\target\kyc-service-1.0.0.jar
start "BTFD Card" cmd /k java -jar card-service\target\card-service-1.0.0.jar
start "BTFD Ledger" cmd /k java -jar ledger-service\target\ledger-service-1.0.0.jar
start "BTFD Payments" cmd /k java -jar payment-integration-service\target\payment-integration-service-1.0.0.jar
start "BTFD Gateway" cmd /k java -jar api-gateway\target\api-gateway-1.0.0.jar
echo Wait until Eureka displays UP for all business services and gateway before testing.
echo Default H2 mode; for MySQL use Eclipse profiles as documented.
