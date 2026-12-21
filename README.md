# API Spring Boot com Docker — Módulo 66

Exercício da EBAC para demonstrar a containerização de uma API REST Spring Boot. A aplicação possui um endpoint GET com resposta JSON fixa, é empacotada como JAR pelo Maven e executada em um contêiner Docker com mapeamento de portas.

## Tecnologias

- Java 25.
- Spring Boot 4.x, conforme a versão declarada no `pom.xml`.
- Spring Web.
- Maven e Maven Wrapper.
- Docker Desktop com engine Linux.
- Eclipse Temurin 25 JRE como imagem base.
- Postman para validação HTTP.

Não são necessários banco de dados, Kafka ou Docker Compose. Os outros contêineres utilizados em exercícios anteriores são independentes desta aplicação.

## Estrutura

```text
ebac-docker-modulo-66/
    Dockerfile
    .dockerignore
    .gitignore
    README.md
    pom.xml
    mvnw
    mvnw.cmd
    .mvn/
    docs/
        evidencias.pdf
    src/
        main/
            java/br/com/ebac/docker/
                api/
                    MensagemController.java
                    MensagemResponse.java
            resources/
                application.properties
        test/
    target/  (gerado pelo Maven; não versionado)
```

A classe principal Spring Boot está no pacote `br.com.ebac.docker`. O controller e o DTO de resposta estão no subpacote `api`.

## Endpoint

```text
GET /mensagem
```

Resposta esperada: **HTTP 200 OK**, com conteúdo JSON:

```json
{
  "mensagem": "API Spring Boot do modulo 66 funcionando.",
  "aplicacao": "ebac-docker-modulo-66"
}
```

O endpoint não recebe corpo de requisição. `MensagemResponse` define os dados devolvidos pela API.

## Configuração

O arquivo `src/main/resources/application.properties` contém:

```properties
spring.application.name=ebac-docker-modulo-66
server.port=8080
```

A aplicação utiliza a porta 8080 dentro do contêiner. A porta publicada no computador é 8100.

| Ambiente | Endereço |
|---|---|
| Execução direta pelo IntelliJ, para validação inicial | `http://localhost:8080/mensagem` |
| Execução pelo contêiner, para a entrega | `http://localhost:8100/mensagem` |

## Pré-requisitos

Para compilar a aplicação, utilize JDK 25. O Maven Wrapper está incluído no projeto e baixa a distribuição Maven configurada quando necessário. Para construir e executar a imagem, mantenha o Docker Desktop aberto com o engine Linux disponível.

Os comandos seguintes devem ser executados na **raiz do projeto**, ao lado do `pom.xml` e do Dockerfile. Os comandos `./mvnw` e `ls -lh` são para Git Bash. Os comandos Docker também podem ser executados no PowerShell.

## Compilar, testar e gerar o JAR

No Git Bash:

```bash
./mvnw clean verify
ls -lh target/*.jar
```

Alternativa no PowerShell:

```powershell
.\mvnw.cmd clean verify
Get-ChildItem .\target\*.jar
```

O arquivo esperado é:

```text
target/ebac-docker-modulo-66-0.0.1-SNAPSHOT.jar
```

A construção da imagem depende desse JAR previamente gerado. Não é necessário manter o Maven nem o código-fonte na imagem final. Se o nome ou a versão do artefato mudar no POM, ajuste também os caminhos no Dockerfile e no `.dockerignore`.

## Dockerfile

O Dockerfile está na raiz e utiliza:

```dockerfile
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY target/ebac-docker-modulo-66-0.0.1-SNAPSHOT.jar app.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

A JRE 25 executa o JAR compilado para Java 25. O processo é iniciado com usuário numérico sem privilégios de root. `EXPOSE 8080` documenta a porta; a publicação no computador é feita pelo parâmetro `-p` do comando de execução.

O `.dockerignore` limita o contexto aos arquivos necessários:

```dockerignore
**
!Dockerfile
!target/
!target/ebac-docker-modulo-66-0.0.1-SNAPSHOT.jar
```

Esse arquivo é independente do `.gitignore`: o JAR deve entrar no contexto da construção Docker, mas não precisa ser versionado no Git.

## Construir a imagem

Após gerar o JAR:

```bash
docker build -t ebac-docker-modulo-66:1.0 .
docker image ls ebac-docker-modulo-66
```

O ponto final indica o contexto da construção. Na primeira execução, o Docker poderá baixar a imagem base do Java. A imagem resultante tem nome `ebac-docker-modulo-66` e tag `1.0`.

## Executar o contêiner

```bash
docker run -d --name api-ebac66 -p 127.0.0.1:8100:8080 ebac-docker-modulo-66:1.0
```

| Parâmetro | Significado |
|---|---|
| `-d` | Executa em segundo plano |
| `--name api-ebac66` | Define o nome do contêiner |
| `127.0.0.1:8100:8080` | Publica a porta interna 8080 na porta local 8100 do computador |
| `ebac-docker-modulo-66:1.0` | Seleciona a imagem construída |

Confira a execução e aguarde a aplicação concluir a inicialização:

```bash
docker ps --filter "name=api-ebac66"
docker logs --tail 50 api-ebac66
```

O resultado de `docker ps` deve indicar estado Up e mapeamento `127.0.0.1:8100->8080/tcp`.

## Testar pelo Postman

Com a aplicação do IntelliJ parada e o contêiner em execução, faça:

```text
GET http://localhost:8100/mensagem
```

Selecione Body → none. Confira HTTP 200 e o JSON apresentado na seção Endpoint. O navegador também pode acessar essa URL, mas a evidência da entrega foi registrada no Postman.

## Parar, iniciar novamente e atualizar

Para parar sem remover o contêiner:

```bash
docker stop api-ebac66
```

Para iniciar novamente o mesmo contêiner:

```bash
docker start api-ebac66
```

Use `docker run` para criar o contêiner na primeira vez. Se ele já existir, utilize `docker start` para executá-lo novamente.

Após uma alteração no código, gere outro JAR e reconstrua a imagem. Para substituir o contêiner desta API pela imagem reconstruída:

```bash
docker stop api-ebac66
docker rm api-ebac66
docker run -d --name api-ebac66 -p 127.0.0.1:8100:8080 ebac-docker-modulo-66:1.0
```

Esses comandos atuam somente no contêiner `api-ebac66`. A aplicação deste exercício não mantém dados persistentes.

## Evidências e validação

As três capturas foram reunidas em um único [PDF de evidências](docs/evidencias.pdf):

1. Imagem Docker `ebac-docker-modulo-66:1.0` criada.
2. Contêiner `api-ebac66` em execução, com mapeamento de portas.
3. Postman mostrando GET na porta 8100, resposta HTTP 200 e o JSON esperado.

Foram validados o endpoint em execução direta, os testes e o empacotamento Maven, a construção da imagem e a resposta da aplicação executada no contêiner. O PDF foi organizado e conferido antes da publicação.

## Entrega

O repositório deve conter código-fonte, POM, Maven Wrapper, Dockerfile, `.dockerignore`, README e PDF de evidências. O diretório `target/` e os arquivos locais da IDE não devem ser versionados.

A entrega à EBAC consiste somente no link do repositório público. Não é necessário publicar a imagem no Docker Hub para atender a este exercício.
