@echo off
rem 윈도우 서버용 실행 파일 (작업 스케줄러에 등록)
cd /d "%~dp0"
python collector.py >> collector.log 2>&1
