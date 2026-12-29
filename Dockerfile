
FROM eclipse-temurin:21-jdk

WORKDIR /app

COPY QuizServer.java .
COPY public ./public

RUN javac --add-modules jdk.httpserver QuizServer.java

CMD ["java", "--add-modules", "jdk.httpserver", "QuizServer"]
