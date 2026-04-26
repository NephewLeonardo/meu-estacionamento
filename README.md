# Meu Estacionamento

Sistema desktop offline para controle local de vagas de estacionamento, desenvolvido em **Java 17**, **Spring Boot** e **JavaFX**, com persistência local em JSON e geração de relatório diário em PDF.

## Organização
YBY STUDIOS GROUP

## Funcionalidades
- Controle de até 50 vagas configuráveis
- Registro de entrada de veículos (placa, modelo, cor)
- Registro de saída com atualização do histórico diário
- Visualização de vagas em tempo real
- Contadores de vagas totais, ocupadas e livres
- Persistência local em JSON
- Exportação manual de histórico diário em PDF
- Encerramento automático do dia ao detectar troca de data

## Requisitos
- Java 17+
- Maven 3.9+

## Execução em desenvolvimento
```bash
mvn clean javafx:run
```

## Build
```bash
mvn clean package
```

## Execução do JAR
```bash
java -jar target/meu-estacionamento-1.0.0.jar
```

## Estrutura do projeto
```text
com.yby.estacionamento
 ├── controller
 ├── service
 ├── model
 ├── repository
 ├── config
 ├── util
 └── ui
```

## Persistência local
Os arquivos são gravados em:
- Linux/Mac/Windows: pasta do usuário em `.meu-estacionamento`
- `estado.json`: estado atual do estacionamento
- `historico-json/`: snapshots diários em JSON
- `relatorios/`: PDFs exportados

## Configuração de vagas
Edite o arquivo `src/main/resources/application.properties`:
```properties
parking.capacity=20
```
Valor permitido: **1 a 50**.

## Distribuição
Você pode distribuir como:
- `.jar` executável
- `.exe` com `jpackage` ou `Launch4j`

### Exemplo com jpackage
```bash
jpackage \
  --name "Meu Estacionamento" \
  --input target \
  --main-jar meu-estacionamento-1.0.0.jar \
  --main-class com.yby.estacionamento.Launcher \
  --type exe
```
