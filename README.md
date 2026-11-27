# TechLab Inventory & Service Desk

Sistema de gerenciamento de ativos de TI e abertura de chamados de suporte técnico desenvolvido em **Java** com persistência em banco de dados relacional **SQLite (JDBC)**.

## Arquitetura e Conceitos Aplicados

- **Abstração e Herança:** A classe abstrata `AtivoTI` define os atributos e comportamentos base dos equipamentos, sendo estendida pelas classes concretas `Servidor`, `EstacaoTrabalho` e `DispositivoRede`.
- **Polimorfismo:** Cada tipo de ativo sobrescreve o método `calcularCustoManutencaoMensal()` com sua própria regra de cálculo e dispara alertas de revisão orçamentária quando o custo mensal ultrapassa R$ 500,00.
- **Associação ("Tem-Um") e Interfaces:** A classe `ChamadoSuporte` associa-se diretamente a um `AtivoTI` e implementa o contrato `INotificavel` para emissão de alertas.
- **Resiliência (Exceções Personalizadas):** Tratamento de falhas de negócio e de banco de dados por meio das exceções `EquipamentoNaoEncontradoException` e `FalhaConexaoBDException`.
- **Persistência (DAO + SQLite):** Implementação do padrão Data Access Object (`AtivoDAO` e `ChamadoDAO`) seguindo o contrato genérico `IPersistencia<T>`, com uso de `PreparedStatement` e `try-with-resources`.

## Estrutura do Projeto

- `lib/sqlite-jdbc.jar`: Driver JDBC do SQLite
- `negocio/AtivoTI.java`: Classe abstrata base (com sobrecarga, `toString`, `equals` e `hashCode`)
- `negocio/Servidor.java`: Subclasse de `AtivoTI`
- `negocio/EstacaoTrabalho.java`: Subclasse de `AtivoTI`
- `negocio/DispositivoRede.java`: Subclasse de `AtivoTI`
- `negocio/ChamadoSuporte.java`: Entidade de chamados (implementa `INotificavel`)
- `negocio/INotificavel.java`: Contrato de notificações
- `negocio/IConexaoBD.java`: Contrato de conexão com o banco
- `negocio/IPersistencia.java`: Contrato genérico CRUD
- `negocio/ConexaoBD.java`: Conexão SQLite e criação automática das tabelas
- `negocio/AtivoDAO.java`: Persistência de ativos de TI
- `negocio/ChamadoDAO.java`: Persistência de chamados de suporte
- `negocio/EquipamentoNaoEncontradoException.java`: Exceção para ativos ou chamados não localizados
- `negocio/FalhaConexaoBDException.java`: Exceção para falhas na operação com o banco de dados
- `Main.java`: Interface de Linha de Comando (CLI)
- `README.md`: Documentação do projeto

## Como Compilar e Executar

### Pré-requisitos
- Java JDK 17 ou superior
- Driver `sqlite-jdbc.jar` na pasta `lib/`

### 1. Baixar o driver JDBC (caso ainda não esteja na pasta `lib/`)
    mkdir -p lib
    curl -L -o lib/sqlite-jdbc.jar https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.46.1.3/sqlite-jdbc-3.46.1.3.jar

### 2. Compilar o projeto
No terminal, dentro da pasta raiz `POO`, execute:

    javac -cp ".:lib/*" negocio/*.java Main.java

### 3. Executar a aplicação

    java -cp ".:lib/*" Main

## Funcionalidades Disponíveis no Menu (CLI)

1. **Cadastrar Ativo de TI:** Registra Servidores, Estações de Trabalho ou Dispositivos de Rede no banco SQLite.
2. **Listar Todos os Ativos:** Exibe os equipamentos cadastrados, calcula o custo mensal e emite alertas para custos acima de R$ 500,00.
3. **Abrir Chamado de Suporte:** Vincula um chamado a um ativo existente e altera automaticamente seu status para `EmManutencao`.
4. **Listar Todos os Chamados:** Exibe todos os chamados registrados e seus respectivos equipamentos.
5. **Fechar Chamado e Liberar Ativo:** Encerra o atendimento e retorna o equipamento ao status `Ativo`.
6. **Deletar Ativo por ID:** Remove um registro do banco de dados.