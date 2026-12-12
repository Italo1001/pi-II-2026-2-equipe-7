FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw

COPY src/ src/
RUN ./mvnw -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app

RUN groupadd --system app && useradd --system --gid app --no-create-home app
COPY --from=build /app/target/*.jar /tmp/app.jar

# Inicialização mais rápida: extrai o jar e grava um arquivo com as classes carregadas na subida (CDS).
# A memória da gravação imita a do Render (512 MB); com outra memória o Java pode ignorar o arquivo sem avisar.
# A gravação sobe a aplicação até o contexto ficar pronto e encerra, sem conectar ao banco
# (por isso o dialeto é informado e o Hibernate não lê metadados do banco) e com um JWT_SECRET descartável.
RUN java -Djarmode=tools -jar /tmp/app.jar extract --destination /app/aplicacao \
    && rm /tmp/app.jar \
    && JWT_SECRET="$(head -c 48 /dev/urandom | base64 -w0)" \
       java -XX:ArchiveClassesAtExit=/app/aplicacao/app.jsa -XX:MaxRAM=512m -XX:MaxRAMPercentage=70 -XX:+UseSerialGC -XX:TieredStopAtLevel=1 \
            -Dspring.context.exit=onRefresh \
            -Dspring.jpa.properties.hibernate.boot.allow_jdbc_metadata_access=false \
            -Dspring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect \
            -jar /app/aplicacao/app.jar \
    && test -s /app/aplicacao/app.jsa \
    && chown -R app:app /app
USER app

EXPOSE 8080
# TieredStopAtLevel=1: menos compilação na subida, que é o que pesa no plano com pouca CPU.
ENTRYPOINT ["java", "-XX:SharedArchiveFile=/app/aplicacao/app.jsa", "-XX:TieredStopAtLevel=1", "-jar", "/app/aplicacao/app.jar"]
