#!/bin/sh
# 리눅스 서버용 실행 파일 (cron 에 등록)
cd "$(dirname "$0")" || exit 1
python3 collector.py >> collector.log 2>&1
