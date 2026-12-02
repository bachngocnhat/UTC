#!/bin/sh
# Biên dịch và chạy chương trình (cần JDK 17 trở lên)
cd "$(dirname "$0")"
rm -rf out
javac -encoding UTF-8 -d out $(find src -name "*.java") && java -cp out main.Main
