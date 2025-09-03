@echo off
:: Batch script to add, commit, and push changes to GitHub with a user-provided commit message

:: Prompt the user for a commit message
set /p commitMessage=Enter your commit message: 

:: Check if the commit message is empty
if "%commitMessage%"=="" (
    echo Error: Commit message cannot be empty.
    pause
    exit /b 1
)

:: Git commands
git add .
git commit -m "%commitMessage%"
git push

:: Notify the user
echo Changes have been pushed to GitHub with the message: "%commitMessage%"
pause