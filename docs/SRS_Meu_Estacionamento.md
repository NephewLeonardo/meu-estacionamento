# SOFTWARE REQUIREMENTS SPECIFICATION (SRS)

**Sistema:** Meu Estacionamento  
**Organização:** YBY STUDIOS GROUP  
**Versão:** 1.0 (MVP)  
**Tipo:** Desktop Offline  
**Tecnologia-alvo:** Java 17 + Spring Boot + JavaFX

## 1. Visão Geral do Produto
### 1.1 Propósito
Este documento define os requisitos funcionais e não funcionais do sistema Meu Estacionamento, destinado ao controle local de vagas de estacionamento com operação simples, interface intuitiva e geração de relatórios diários.

### 1.2 Escopo do Sistema
O sistema permitirá:
- Gerenciar até 50 vagas de estacionamento
- Registrar entrada e saída de veículos
- Visualizar ocupação em tempo real
- Gerar relatório diário em PDF
- Operar 100% offline
- Ser distribuído como executável instalável

### 1.3 Definição de MVP
**Contempla:**
- Controle básico de vagas
- Registro de veículos
- Interface funcional minimalista
- Exportação de histórico diário

**Não contempla:**
- Login
- Banco remoto
- Integrações externas
- Cobrança automática

## 2. Arquitetura do Sistema
### 2.1 Padrão Arquitetural
- MVC (Model-View-Controller)
- Separação em camadas:
  - Presentation (JavaFX)
  - Application/Service
  - Domain
  - Infrastructure (persistência local)

### 2.2 Estrutura de Pacotes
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

### 2.3 Persistência
- Tipo: Local
- Estratégia: JSON em disco
- Alternativa futura: H2 Embedded

## 3. Modelo de Domínio
### 3.1 Entidade Veiculo
```java
class Veiculo {
    String placa;
    String cor;
    String modelo;
    LocalDateTime dataHoraEntrada;
    LocalDateTime dataHoraSaida;
}
```

### 3.2 Entidade Vaga
```java
class Vaga {
    int numero;
    boolean ocupada;
    Veiculo veiculoAtual;
}
```

### 3.3 Entidade RegistroHistorico
```java
class RegistroHistorico {
    String placa;
    String modelo;
    String cor;
    LocalDateTime entrada;
    LocalDateTime saida;
}
```

### 3.4 Agregado Estacionamento
```java
class Estacionamento {
    List<Vaga> vagas;
}
```

## 4. Requisitos Funcionais
- **RF-01:** Inicialização com número configurável de vagas (máx. 50)
- **RF-02:** Exibição de todas as vagas com número e status
- **RF-03:** Registro de entrada com validação de placa única e alocação da primeira vaga livre
- **RF-04:** Registro de saída com liberação da vaga e envio ao histórico
- **RF-05:** Exibição de contadores de total, ocupadas e livres
- **RF-06:** Armazenamento de histórico diário e exportação manual/automática
- **RF-07:** Geração de PDF com nome `historico_YYYY-MM-DD.pdf`
- **RF-08:** Encerramento do dia com geração automática de PDF, limpeza do estado e reinicialização das vagas

## 5. Requisitos Não Funcionais
- **RNF-01:** Interface minimalista
- **RNF-02:** Operação instantânea (< 200ms por ação)
- **RNF-03:** Funcionamento totalmente offline
- **RNF-04:** Portabilidade em `.jar` ou `.exe`
- **RNF-05:** Código modular e de fácil manutenção

## 6. Interface do Usuário
- Fundo claro (#FFFFFF / #F5F5F5)
- Texto preto (#000000)
- Grid de vagas
- Ações principais: Adicionar, Remover, Relatório

## 7. Fluxos Principais
### 7.1 Entrada de Veículo
1. Usuário clica em **Adicionar**
2. Preenche dados
3. Sistema valida
4. Sistema aloca vaga
5. Interface é atualizada

### 7.2 Saída de Veículo
1. Usuário seleciona vaga ocupada
2. Clica em **Remover**
3. Sistema registra saída
4. Atualiza histórico
5. Libera vaga

### 7.3 Geração de Relatório
1. Usuário clica em **Relatório**
2. Sistema compila dados
3. Gera PDF
4. Salva localmente

## 8. Regras de Negócio
- Máximo de 50 vagas
- Placa não pode se repetir em veículos ativos
- Não remover vaga vazia
- Entrada e saída com timestamp automático

## 9. Tecnologias e Dependências
- Java 17+
- Spring Boot
- JavaFX
- Maven
- OpenPDF

## 10. Distribuição
- `.jar` executável
- `.exe` via `jpackage` ou `Launch4j`

## 11. Critérios de Aceitação
- Sistema inicia corretamente
- Interface clara e funcional
- Vagas controladas corretamente
- Histórico persistido
- PDF gerado sem erro
- Executável funcional offline
