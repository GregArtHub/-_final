#!/bin/bash

echo "Сборка проекта URL Shortener..."
lein clean
lein uberjar

if [ $? -eq 0 ]; then
    echo "Сборка завершена успешно!"
    echo "JAR файл создан в target/url-shortener-0.1.0-SNAPSHOT-standalone.jar"
else
    echo "Ошибка при сборке проекта!"
    exit 1
fi