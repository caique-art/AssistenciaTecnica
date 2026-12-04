# Assistência Técnica

Sistema desktop para gerenciamento de uma Assistência Técnica, desenvolvido em **Java** com interface gráfica em **Java Swing** e persistência de dados em **MySQL** via **JDBC**.

## Visão Geral

O projeto oferece uma aplicação desktop para controle de clientes, funcionários, equipamentos e ordens de serviço (OS) em uma assistência técnica. A interface permite o acesso de clientes e funcionários, facilitando o cadastro de usuários e equipamentos, a abertura de ordens de serviço e o acompanhamento do status dos atendimentos.

## Funcionalidades

- **Autenticação e Acesso**: Tela de login (`TelaLogin`) para entrada no sistema, iniciada a partir da classe `TelaPrincipal`.
- **Gestão de Clientes e Funcionários**: Cadastro e listagem de clientes (`DialogCadastroCliente`) e funcionários (`DialogCadastroFuncionario`).
- **Gestão de Equipamentos e Ordens de Serviço**: Cadastro de equipamentos (`DialogCadastroEquipamento`) e abertura de ordens de serviço (`DialogAbrirOS`) com seleção de serviço (como limpeza, manutenção preventiva ou conserto) e acompanhamento de status.
- **Painéis Específicos**:
  - **Painel do Cliente (`PainelCliente`)**: Visualização e acompanhamento das informações e ordens de serviço do cliente.
  - **Painel do Funcionário (`PainelFuncionario`)**: Listagem de clientes com busca/filtro em tabela, além da visualização de equipamentos e ordens de serviço do cliente selecionado.
- **Persistência em Banco de Dados**: Operações CRUD organizadas no padrão DAO em pacotes específicos (`clienteDao`, `funcionarioDao` e `ordemServicoDao`).

## Tecnologias Utilizadas

- **Java** (JDK)
- **Java Swing** (Interface gráfica desktop)
- **MySQL** (Banco de dados relacional)
- **JDBC** (`java.sql` / MySQL Connector/J para conexão com o banco)

## Estrutura do Projeto

```text
AssistenciaTecnica/
├── .gitignore
├── database/
│   └── schema.sql                # Script SQL de criação do banco e tabelas
└── src/
    ├── Main/
    │   └── Main.java             # Ponto de entrada da aplicação
    ├── OrdemServico/
    │   ├── OrdemServico.java     # Modelo de Ordem de Serviço
    │   ├── Produto.java          # Modelo de Produto/Equipamento
    │   └── Status.java           # Enumeração/definição de status da OS
    ├── login/
    │   ├── Pessoa.java           # Classe base de pessoa
    │   ├── Clientes.java         # Modelo de cliente
    │   └── Funcionario.java      # Modelo de funcionário
    ├── sql/
    │   └── Conection.java        # Configuração de conexão JDBC com o MySQL
    ├── clienteDao/
    │   ├── ClienteDAO.java       # Fachada de acesso a dados de clientes
    │   ├── Inserir.java
    │   ├── BuscarPorCpf.java
    │   ├── ListarTodos.java
    │   └── Excluir.java
    ├── funcionarioDao/
    │   ├── FuncionarioDAO.java   # Fachada de acesso a dados de funcionários
    │   ├── Inserir.java
    │   ├── BuscarPorCpf.java
    │   └── ListarTodos.java
    ├── ordemServicoDao/
    │   ├── OrdemServicoDAO.java  # Fachada de acesso a dados de ordens de serviço
    │   ├── Inserir.java
    │   ├── ListarPorCpf.java
    │   ├── Atualizar.java
    │   ├── Excluir.java
    │   └── ExcluirPorCpf.java
    └── front/
        ├── TelaPrincipal.java    # Inicialização da janela principal
        ├── TelaLogin.java        # Tela de login
        ├── PainelCliente.java    # Painel de visualização do cliente
        ├── PainelFuncionario.java# Painel de gestão do funcionário
        ├── DialogAbrirOS.java    # Diálogo para abertura de OS
        ├── DialogBase.java       # Base para caixas de diálogo
        ├── DialogCadastroCliente.java
        ├── DialogCadastroEquipamento.java
        ├── DialogCadastroFuncionario.java
        ├── ModeloTabelaClientes.java
        ├── ModeloTabelaOS.java
        ├── RenderizadorStatus.java
        ├── BotaoFlat.java
        ├── Estilo.java
        ├── Formulario.java
        └── Mensagens.java
```

## Como Configurar e Executar

### Pré-requisitos

- **Java JDK** instalado (compatível com Java Swing).
- **MySQL Server** em execução.
- **MySQL Connector/J** (driver JDBC do MySQL) adicionado ao classpath do projeto.

### 1. Configurar o Banco de Dados

Execute o script `database/schema.sql` no seu servidor MySQL para criar o banco de dados `assistencia_tecnica` (com charset `utf8mb4`) e as tabelas `clientes`, `funcionarios` e `ordens_servico`.

### 2. Configurar a Conexão JDBC

Abra o arquivo `src/sql/Conection.java` e ajuste as credenciais conforme o seu ambiente MySQL local:

- `URL`: `jdbc:mysql://localhost:3306/assistencia_tecnica`
- `USER`: usuário do MySQL (padrão no arquivo: `root`)
- `PASS`: senha do seu servidor MySQL

### 3. Compilar e Executar

Você pode abrir o projeto em uma IDE Java (como IntelliJ IDEA, Eclipse ou NetBeans), adicionar o JAR do **MySQL Connector/J** às dependências e executar a classe `src/Main/Main.java`.

Ou, via terminal, na raiz do projeto (ajustando o caminho do conector `.jar`):

```bash
mkdir -p out
javac -cp ".:mysql-connector-j.jar" -d out $(find src -name "*.java")
java -cp "out:mysql-connector-j.jar" Main.Main
```

*(No Windows, substitua `:` por `;` no parâmetro `-cp`.)*
