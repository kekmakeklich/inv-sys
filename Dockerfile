# Используем официальный образ OpenJDK
FROM openjdk:17-jdk-slim

# Устанавливаем рабочую директорию
WORKDIR /app

# Копируем собранный JAR файл
COPY target/inventory-system-1.0-SNAPSHOT.jar app.jar

# Создаем директорию для базы данных
RUN mkdir -p /app/data

# Открываем порт (если будет веб-интерфейс)
EXPOSE 8080

# Запускаем приложение
ENTRYPOINT ["java", "-jar", "app.jar"]