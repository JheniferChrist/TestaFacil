# TestaFácil

Sistema desktop para gestão de casos de teste e bugs, desenvolvido no Projeto Integrador do curso Técnico em Desenvolvimento de Sistemas (Senac).

## Status do projeto

🚧 **Em desenvolvimento**

| Etapa | Entrega | Situação |
|---|---|---|
| 1 | Documento do projeto, requisitos, diagrama de classes UML e classes Java | Concluída |
| 2 | Projeto de interfaces (UX/UI): wireframes, mockups, guia visual e protótipo no Figma | Concluída |
| 3 | Telas em Java Swing com todas as interações | Concluída |
| 4 | Banco de dados MySQL integrado ao sistema (JDBC + DAO) | Concluída |
| 5 | Versionamento no GitHub | Concluída |

## Objetivo do software

O TestaFácil serve para equipes de qualidade de software (QA) organizarem o trabalho de teste em um só lugar, substituindo planilhas e mensagens soltas. Com ele é possível:

- cadastrar os **casos de teste** de cada sistema (o que testar, como testar e o resultado esperado);
- **executar os testes** e registrar se passaram, falharam ou ficaram bloqueados;
- abrir **bugs automaticamente** quando um teste falha e acompanhar a correção até o reteste;
- ver no **painel** a situação dos testes de cada projeto (aprovação, falhas, bugs em aberto).

O sistema é uma evolução do *Bug Simples*, criado no Projeto Integrador do módulo 1.

## Time de desenvolvedores

| Nome | Papel |
|---|---|
| Jhenifer Christ Souza | Análise, interface (UX/UI), desenvolvimento Java e banco de dados |

## Tecnologias

| Tecnologia | Uso no projeto |
|---|---|
| Java 17 | Linguagem do sistema |
| Java Swing | Interface gráfica desktop |
| NetBeans | IDE e projeto Ant |
| MySQL 8 | Banco de dados |
| MySQL Workbench | Modelagem do banco (`banco/modelo_testafacil.mwb`) e execução dos scripts |
| JDBC (MySQL Connector/J 8.4) | Conexão do Java com o MySQL |
| UML | Diagrama de classes (Etapa 1) |
| Figma | Wireframes, mockups e protótipo navegável (Etapa 2) |
| Git e GitHub | Controle de versão |

Arquitetura **MVC com DAO**: `model` (entidades), `controller` (regras de negócio), `dao` (acesso ao banco) e `view` (telas Swing).

## Funcionalidades (requisitos)

### Requisitos funcionais

| Código | Funcionalidade |
|---|---|
| RF001 | **Login** por e-mail e senha, liberando as telas conforme o perfil (Administrador, Analista de QA ou Desenvolvedor) |
| RF002 | **Cadastro de usuários**: o administrador cadastra, edita e inativa usuários e define o perfil |
| RF003 | **Cadastro de projetos**: o administrador cadastra, edita e inativa os sistemas que serão testados |
| RF004 | Lista de projetos ativos para escolher nas demais telas |
| RF005 | **Cadastro de casos de teste**: título, pré-condição, passos, resultado esperado e prioridade, com código gerado automaticamente (CT-001, CT-002...) |
| RF006 | Lista de casos de teste do projeto com busca, filtros e o resultado da última execução |
| RF007 | **Executar teste**: registrar Passou, Falhou ou Bloqueado, com observação, data/hora e testador |
| RF008 | Histórico de execuções de cada caso de teste |
| RF009 | **Lista de bugs** com filtros por status e prioridade |
| RF010 | Atualização do bug: atribuir responsável e mudar o status (Aberto → Em Correção → Resolvido → Fechado) |
| RF011 | **Painel de resultados**: casos que passaram, falharam, estão bloqueados ou não foram executados, e percentual de aprovação |

### Regras de negócio

| Código | Regra |
|---|---|
| RN01 | O código do caso de teste é gerado automaticamente e é sequencial dentro do projeto |
| RN02 | Só casos e projetos ativos podem ser executados; falha ou bloqueio exigem observação |
| RN03 | Uma falha abre um bug automaticamente; se o caso já tem bug pendente, a falha é ligada a ele |
| RN04 | Reteste: se o caso tem bug resolvido, passar fecha o bug e falhar reabre o mesmo bug |
| RN05 | Fluxo do bug: Aberto → Em Correção → Resolvido → Fechado; um bug resolvido pode ser reaberto |
| RN06 | Só desenvolvedor ativo pode ser responsável por um bug |
| RN07 | Só o responsável leva o bug a "Em Correção" e "Resolvido"; só o Analista de QA fecha ou reabre |
| RN08 | Cadastros com histórico são inativados, nunca excluídos |
| RN09 | E-mail do usuário é único e a senha tem pelo menos 6 caracteres (guardada com hash SHA-256) |

### Requisitos não funcionais

- Aplicação desktop em Java 17 com interface Swing, desenvolvida no NetBeans.
- Dados no MySQL 8, acessado via JDBC por um usuário com permissão só de leitura e gravação de dados.
- Senhas guardadas com hash SHA-256.
- Telas em português, com mensagens de erro que dizem o que corrigir, atalhos de teclado e cores com contraste adequado (WCAG AA).

## Protótipo das telas (Figma)

- Arquivo de design: https://www.figma.com/design/7oiCF6bzysdaDlFfcmWRrt
- Protótipo navegável: https://www.figma.com/proto/7oiCF6bzysdaDlFfcmWRrt?node-id=9-2&starting-point-node-id=9%3A2

## Banco de dados

![Diagrama do banco de dados](banco/diagrama_testafacil.png)

| Tabela | Conteúdo |
|---|---|
| `usuario` | Pessoas que acessam o sistema |
| `projeto` | Sistemas que estão sendo testados |
| `caso_teste` | Casos de teste de cada projeto |
| `execucao` | Cada execução de um caso de teste |
| `bug` | Defeitos encontrados nos testes |
| `evento_bug` | Histórico de mudanças de cada bug |
| `vw_ultima_execucao` | View com a última execução de cada caso |

## Como executar

1. No **MySQL Workbench**, conectado como root, execute nesta ordem:
   - `banco/01_criar_banco.sql` (cria o banco, as tabelas e o usuário da aplicação)
   - `banco/02_dados_iniciais.sql` (dados iniciais para teste)
2. No **NetBeans**, abra a pasta do projeto (*File > Open Project*) e execute com **F6**.
3. Entre com um dos usuários de teste:

| E-mail | Senha | Perfil |
|---|---|---|
| ana@testafacil.com | admin789 | Administrador |
| jhenifer@testafacil.com | qa1234 | Analista de QA |
| luana@testafacil.com | dev456 | Desenvolvedor |

O MySQL deve estar em `localhost:3306`. Mais detalhes no arquivo [LEIA-ME.txt](LEIA-ME.txt).

## Estrutura do projeto

```
TestaFacil/
├── banco/                      scripts SQL, modelo do Workbench e diagrama
├── lib/                        driver JDBC do MySQL
├── nbproject/                  configuração do projeto NetBeans
└── src/testafacil/
    ├── model/                  entidades (Usuario, Projeto, CasoTeste, Execucao, Bug...)
    ├── controller/             regras de negócio e validações
    ├── dao/                    acesso ao banco de dados (um DAO por tabela)
    └── view/                   telas Swing e componentes visuais
```
