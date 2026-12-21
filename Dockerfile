# Ambiente Java 25 necessário para executar a aplicação.
FROM eclipse-temurin:25-jre

# Define o diretorio de trabalho dentro do container.
WORKDIR /app

# Copia o JAR previamente gerado pelo Maven.
COPY target/ebac-docker-modulo-66-0.0.1-SNAPSHOT.jar app.jar

# Executa a aplicacao sem privilegios de root.
USER 10001:10001

# Documenta a porta utilizada pela aplicacao.
EXPOSE 8080

# Inicia a API quando o container for executado.
ENTRYPOINT ["java", "-jar", "app.jar"]