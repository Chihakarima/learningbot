@echo off
rem Lance LearningBot : backend (port 8080) et frontend (port 4200) dans deux fenetres separees.
cd /d "%~dp0"

if "%GROQ_API_KEY%"=="" (
  echo ATTENTION : la variable d'environnement GROQ_API_KEY n'est pas definie.
  echo Definissez-la puis relancez ce fichier. Voir README.md.
  pause
  exit /b 1
)

if not exist "frontend\node_modules" (
  echo Premiere utilisation : installation des dependances du frontend...
  pushd frontend
  call npm install
  popd
)

start "LearningBot - BACKEND (ne pas fermer)" cmd /k "cd /d "%~dp0APICHATBOT" && .\mvnw.cmd spring-boot:run"
start "LearningBot - FRONTEND (ne pas fermer)" cmd /k "cd /d "%~dp0frontend" && npm start"

echo.
echo Deux fenetres viennent de s'ouvrir : BACKEND et FRONTEND. Ne les fermez pas.
echo Le navigateur s'ouvrira sur http://localhost:4200 dans 30 secondes.
echo Pour tout arreter : fermez les deux fenetres.
timeout /t 30 /nobreak >nul
start "" http://localhost:4200
