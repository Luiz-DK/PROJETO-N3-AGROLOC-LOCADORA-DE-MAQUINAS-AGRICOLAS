#  AgroLoc — Sistema de Locação de Máquinas Agrícolas (Projeto N3)

[![UniRV](https://img.shields.io/badge/UniRV-Universidade%20de%20Rio%20Verde-red?style=for-the-badge)](#)
[![Disciplina](https://img.shields.io/badge/Disciplina-Programação%20Orientada%20a%20Objetos-blue?style=for-the-badge)](#)
[![Curso](https://img.shields.io/badge/Curso-Engenharia%20de%20Software-orange?style=for-the-badge)](#)
[![Atividade](https://img.shields.io/badge/Atividade-Projeto%20N3-brightgreen?style=for-the-badge)](#)
[![Tema](https://img.shields.io/badge/Tema-Locação%20de%20Máquinas-lightgrey?style=for-the-badge)](#)
[![Status](https://img.shields.io/badge/Status-Concluído-brightgreen?style=for-the-badge)](#)

Este repositório contém o código do **AgroLoc**, uma aplicação desktop em Java para gerenciar a **locação de máquinas agrícolas**: cadastro de clientes e máquinas, locação, devolução com cálculo de atraso e multa, e relatórios com exportação para CSV. Foi desenvolvido como Projeto N3 da disciplina de **Programação Orientada a Objetos** da **Universidade de Rio Verde (UniRV)**.

O sistema possui uma **Interface Gráfica (GUI)** em Swing, organizada em quatro abas (Clientes, Máquinas, Locações e Relatórios), além de **testes de console** que validam as regras de negócio.

---

##  Contexto Acadêmico

- **Instituição:** Universidade de Rio Verde (UniRV) — Campus Rio Verde
- **Curso:** Engenharia de Software
- **Disciplina:** Programação Orientada a Objetos (ESW448)
- **Professor:** _(preencher)_
- **Conteúdo:** Orientação a objetos (herança, polimorfismo, interfaces, classes abstratas, generics), persistência em arquivos (DAO), tratamento de exceções, interface gráfica e uso de biblioteca externa
- **Atividade:** Projeto N3, entregue em quatro etapas (Entregas 1 a 4)
- **Vídeo de apresentação:** [LINK_DO_VIDEO_AQUI](LINK_DO_VIDEO_AQUI)
- **Objetivo da Atividade:** Desenvolver um sistema orientado a objetos completo, com modelo de domínio, camadas de persistência e serviços, interface gráfica, tratamento de erros, uma biblioteca externa de verdade e documentação.

---

##  Autor

| Integrante | GitHub |
| ---------- | ------ |
| Luiz Felipe Rodrigues Ferreira | [@Luiz-DK](https://github.com/Luiz-DK) |

---

##  Solução Proposta: AgroLoc

Um sistema de locadora de máquinas agrícolas que controla quais máquinas estão disponíveis, registra as locações de cada cliente, calcula o valor previsto (diárias + operador), processa devoluções com **dias de atraso, multa e total** e consolida a receita em relatórios.

### Problemas que o programa resolve:

- **Simulação sem compromisso:** O botão **Calcular valor** mostra o valor previsto da locação sem gravar nada.
- **Controle de disponibilidade:** A lista de locação só oferece máquinas disponíveis (da menor para a maior diária). Mesmo se a lista estiver desatualizada, o serviço confere a situação e recusa a locação com `MaquinaIndisponivelException`.
- **Devolução com multa:** Ao devolver, o sistema mostra os dias de atraso, a multa e o total a pagar.
- **Dados sempre atualizados:** O que é cadastrado ou locado em uma aba aparece na hora nas outras.
- **Relatórios e exportação:** Receita por tipo, receita total, total de multas e máquinas disponíveis, com exportação para um `.csv` que abre direto no Excel.
- **Erros explicados na tela:** Cada falha informa o quê, onde e como resolver, e nada é gravado quando o dado é inválido.

---

##  Como o Sistema Funciona

O sistema é dividido em camadas, cada uma com uma responsabilidade:

```text
Telas (Swing)  →  Serviços  →  Repositórios (DAO)  →  Arquivos em dados/
```

- **Modelo:** `Cliente`, `Maquina` e `Locacao`. Os valores (diárias, operador, valor, atraso, multa e total) são calculados pelos métodos da própria `Locacao`; a tela não calcula nada.
- **Persistência:** A interface genérica `Repositorio<T, K>` é implementada pela classe abstrata `RepositorioArquivo<T, K>`, da qual herdam `ClienteDAO`, `MaquinaDAO` e `LocacaoDAO`.
- **Serviços:** `CadastroService`, `LocacaoService` e `RelatorioService` concentram as regras de negócio.
- **Telas:** `JanelaPrincipal` agrupa as abas. As abas que precisam se reler ao serem abertas implementam a interface `Atualizavel` (`recarregar()`), então a janela não precisa de `if` por tipo de aba.
- **Exceções:** Hierarquia própria a partir de `AgroLocException` (checked), com `RegistroNaoEncontradoException`, `RegistroDuplicadoException`, `MaquinaIndisponivelException`, `ExclusaoNaoPermitidaException` e `LocacaoJaEncerradaException`.

---

##  Critérios da Atividade Atendidos

| Critério | Implementação | Status |
| -------- | ------------- | ------ |
| Modelo orientado a objetos | Classes `Cliente`, `Maquina` e `Locacao` (ver diagrama de classes) | ✅ |
| Persistência em arquivos | `Repositorio`, `RepositorioArquivo` e DAOs (`ClienteDAO`, `MaquinaDAO`, `LocacaoDAO`) | ✅ |
| Camada de serviços | `CadastroService`, `LocacaoService` e `RelatorioService` | ✅ |
| Interface gráfica | `JanelaPrincipal` com `PainelClientes`, `PainelMaquinas`, `PainelLocacoes` e `PainelRelatorios` | ✅ |
| Tratamento de exceções | Hierarquia `AgroLocException` e `Mensagens.tratar(...)` na tela | ✅ |
| Biblioteca externa | Apache Commons CSV 1.9.0, usada em `ExportadorCsv` | ✅ |
| Refatoração | `Mensagens`, `TabelaSomenteLeitura`, `Atualizavel` e `Formato` (aula de 02/12) | ✅ |
| Testes de console | `TesteEntrega1` (18 de 18) e `TesteEntrega2` (24 de 24) | ✅ |
| Documentação completa | `README.md` com RF, RNF, diagramas, capturas de tela e Manual do Usuário | ✅ |
| Vídeo de apresentação | Link no topo deste arquivo | ✅ |

> Legenda: 🔄 em desenvolvimento · ✅ concluído.

---

##  Tecnologias Utilizadas

- Linguagem: Java (JDK 17 ou superior; testado com `--release 17` e JDK 21)
- Interface Gráfica: Java Swing / AWT (`javax.swing`, `java.awt`)
- Biblioteca externa: Apache Commons CSV 1.9.0
- Persistência: arquivos de texto na pasta `dados/`
- Controle de Versão: Git & GitHub

---

##  Biblioteca Externa

| | |
| --- | --- |
| **Nome** | Apache Commons CSV |
| **Versão** | 1.9.0 |
| **Arquivo** | `lib/commons-csv-1.9.0.jar` (licença Apache 2.0) |
| **Para que serve aqui** | `service.ExportadorCsv` grava o relatório (receita por tipo, total, multas e máquinas disponíveis) em um `.csv` com separador `;` e números com vírgula, que abre direto no Excel. É usada pelo botão **Exportar CSV...** da aba Relatórios. |
| **Como usar** | Incluir o `.jar` no `-cp`, tanto no `javac` quanto no `java` (comandos no Manual do Usuário). Sem ele, a compilação falha em `ExportadorCsv`. |

---

##  Como o Código Está Organizado

| Classe | Responsabilidade |
| ------ | ---------------- |
| `AgroLocApp` | Ponto de entrada da aplicação; abre a janela principal. |
| `Cliente` / `Maquina` / `Locacao` | Modelo de domínio. `Locacao` calcula diárias, operador, valor, atraso, multa e total. |
| `Repositorio<T, K>` | Interface genérica de persistência (`listar`, `buscar`, `salvar`, `atualizar`, `remover`). |
| `RepositorioArquivo<T, K>` | Classe abstrata que lê e grava arquivos; as subclasses definem `paraLinha`, `deLinha` e `chaveDe`. |
| `ClienteDAO` / `MaquinaDAO` / `LocacaoDAO` | Persistência de cada entidade em arquivo. |
| `CadastroService` | Cadastro e exclusão de clientes e máquinas. |
| `LocacaoService` | Simular, locar e devolver; lista as locações em aberto. |
| `RelatorioService` | Receita por tipo, receita total, total de multas e máquinas disponíveis por diária. |
| `ExportadorCsv` | Exporta o relatório para CSV usando Apache Commons CSV. |
| `AgroLocException` e subclasses | Exceções de domínio para regras de negócio e validações. |
| `JanelaPrincipal` | Janela principal com as abas; recarrega a aba ao ser aberta. |
| `Atualizavel` | Interface das abas que se relêem ao serem abertas (`recarregar()`). |
| `PainelCadastro<T>` | Classe abstrata com a base dos cadastros; `PainelClientes` e `PainelMaquinas` herdam dela. |
| `PainelLocacoes` | Aba para simular, locar e devolver. |
| `PainelRelatorios` | Aba de relatórios e exportação para CSV. |
| `TabelaSomenteLeitura` | `JTable` não editável com seleção única, usada nas quatro abas. |
| `Mensagens` | `tratar(...)` executa uma ação e traduz cada tipo de falha em uma caixa de mensagem. |
| `Formato` | Formatação e leitura de valores; `lerData`/`data` usam dd/MM/aaaa de forma estrita (recusa 31/02). |
| `TesteEntrega1` / `TesteEntrega2` | Testes de console das Entregas 1 e 2. |

---

##  Requisitos Funcionais (RF)

| Código | Requisito |
| ------ | --------- |
| **RF01** | Permitir cadastrar, listar e excluir clientes. |
| **RF02** | Permitir cadastrar, listar e excluir máquinas. |
| **RF03** | Permitir escolher, na aba Locações, um cliente e uma máquina disponível, informando as datas de início e de devolução prevista (dd/MM/aaaa). |
| **RF04** | Permitir calcular o valor previsto da locação sem gravar nada (**Calcular valor**). |
| **RF05** | Permitir registrar a locação (**Locar**), recusando máquinas indisponíveis. |
| **RF06** | Exibir as locações em aberto em uma tabela. |
| **RF07** | Permitir devolver uma locação informando a data real, exibindo dias de atraso, multa e total. |
| **RF08** | Exibir a lista de máquinas disponíveis da menor para a maior diária. |
| **RF09** | Exibir relatórios de receita por tipo, receita total e total de multas. |
| **RF10** | Permitir exportar o relatório para um arquivo CSV (**Exportar CSV...**). |
| **RF11** | Atualizar os dados de todas as abas ao entrar nelas. |

---

##  Requisitos Não Funcionais (RNF)

| Código | Requisito |
| ------ | --------- |
| **RNF01** | O sistema deve ser implementado em Java 17 ou superior. |
| **RNF02** | Os dados devem ser persistidos em arquivos na pasta `dados/`, por meio de DAOs que seguem a interface `Repositorio`. |
| **RNF03** | A exportação de CSV deve usar uma biblioteca externa (Apache Commons CSV 1.9.0). |
| **RNF04** | Erros devem ser tratados na tela com mensagens que dizem o quê, onde e como resolver, sem encerrar o programa e sem gravar dados inválidos. |
| **RNF05** | As datas devem ser lidas em dd/MM/aaaa de forma estrita, recusando datas inexistentes (ex.: 31/02/2026). |
| **RNF06** | A tela não deve calcular valores; os cálculos ficam nas classes de modelo e serviços. |
| **RNF07** | O código deve ser organizado em camadas (telas, serviços, persistência e modelo) e sem `catch` vazio. |
| **RNF08** | O projeto deve possuir testes de console cobrindo as regras das Entregas 1 e 2. |
| **RNF09** | O arquivo `.csv` gerado deve abrir direto no Excel (separador `;` e números com vírgula). |

---

##  Conferência do Cenário Completo

Feita pela tela, com a massa de dados da Entrega 2. Todos os resultados estão corretos:

| Passo | Obtido |
| ----- | ------ |
| Calcular valor: Agro Santa Fé, C-01, 03/11 a 08/11 | R$ 14.000,00 |
| Devolver o C-01 em 10/11 | atraso 2 dia(s), multa R$ 1.020,00, total R$ 15.020,00 |
| Devolver a T-01 em 12/11 | multa R$ 0,00, total R$ 8.100,00 |
| Lista de máquinas depois de devolver as três primeiras e locar o T-02 | T-01, P-02, P-01, C-01 |
| Relatórios: receita total / multas | R$ 32.120,00 / R$ 1.020,00 |
| Máquina já locada | nem aparece na lista suspensa |

As Entregas 1, 2 e 3 continuam funcionando (`TesteEntrega1`: 18 de 18; `TesteEntrega2`: 24 de 24).

---

##  Decisões de Projeto

- **A tela não calcula nada:** "Calcular valor" chama `LocacaoService.simular`, que monta uma `Locacao` sem gravar. Para mostrar "diárias + operador" separados, a `Locacao` ganhou `getValorDiarias()`.
- **A lista só oferece máquinas disponíveis** (`RelatorioService.disponiveisPorDiaria`). `LocacaoService.locar` confere a situação mesmo assim e lança `MaquinaIndisponivelException`, mostrada como aviso.
- **Menos código repetido na tela:** `Mensagens.tratar(...)` centraliza os `catch` (`RuntimeException`, `AgroLocException` e `IOException`), `TabelaSomenteLeitura` concentra a tabela das quatro abas e `Atualizavel` evita `if` por tipo de aba.
- **Sem `catch` vazio:** o único que existia (escolha do visual do sistema em `AgroLocApp`) agora registra um aviso no log.
- **Receita conta só locações já devolvidas**, porque as em aberto ainda não têm total final (decisão da Entrega 2, mantida).
- **Alterações em entregas anteriores:** na Entrega 2, `Locacao` ganhou `id` e `Maquina` ganhou `getAtributoProprio()`.

---

##  Diagramas

### Diagrama de classes do modelo (Entrega 1)

![Diagrama de classes do AgroLoc](docs/diagrama-classes.png)

### Diagrama das camadas (Entrega 2)

```mermaid
classDiagram
    class Repositorio~T,K~ {
        <<interface>>
        +listar() List~T~
        +buscar(K) T
        +salvar(T)
        +atualizar(T)
        +remover(K)
    }
    class RepositorioArquivo~T,K~ {
        <<abstract>>
        #paraLinha(T) String
        #deLinha(String) T
        #chaveDe(T) K
    }
    class ClienteDAO
    class MaquinaDAO
    class LocacaoDAO
    class LocacaoService {
        +locar(...) Locacao
        +devolver(id, data) Locacao
        +locacoesEmAberto() List
    }
    class CadastroService {
        +cadastrarCliente(Cliente)
        +cadastrarMaquina(Maquina)
        +excluirCliente(String)
        +excluirMaquina(String)
    }
    class RelatorioService {
        +receitaPorTipo() Map
        +receitaTotal() double
        +totalMultas() double
        +disponiveisPorDiaria() List
    }
    class AgroLocException {
        <<checked>>
    }

    Repositorio <|.. RepositorioArquivo
    RepositorioArquivo <|-- ClienteDAO
    RepositorioArquivo <|-- MaquinaDAO
    RepositorioArquivo <|-- LocacaoDAO
    LocacaoService ..> Repositorio
    CadastroService ..> Repositorio
    RelatorioService ..> Repositorio
    AgroLocException <|-- RegistroNaoEncontradoException
    AgroLocException <|-- RegistroDuplicadoException
    AgroLocException <|-- MaquinaIndisponivelException
    AgroLocException <|-- ExclusaoNaoPermitidaException
    AgroLocException <|-- LocacaoJaEncerradaException
```

### Diagrama da camada de telas (Entrega 4)

```mermaid
classDiagram
    class JanelaPrincipal
    class Atualizavel {
        <<interface>>
        +recarregar()
    }
    class PainelCadastro~T~ {
        <<abstract>>
    }
    class PainelClientes
    class PainelMaquinas
    class PainelLocacoes
    class PainelRelatorios
    class TabelaSomenteLeitura
    class Mensagens {
        +tratar(...) boolean
    }
    class CadastroService
    class LocacaoService
    class RelatorioService
    class ExportadorCsv

    Atualizavel <|.. PainelCadastro
    Atualizavel <|.. PainelLocacoes
    Atualizavel <|.. PainelRelatorios
    PainelCadastro <|-- PainelClientes
    PainelCadastro <|-- PainelMaquinas
    JanelaPrincipal o-- Atualizavel
    PainelLocacoes ..> LocacaoService
    PainelLocacoes ..> CadastroService
    PainelLocacoes ..> RelatorioService
    PainelRelatorios ..> RelatorioService
    PainelRelatorios ..> ExportadorCsv
    ExportadorCsv ..> RelatorioService
    PainelLocacoes ..> TabelaSomenteLeitura
    PainelRelatorios ..> TabelaSomenteLeitura
    PainelCadastro ..> Mensagens
    PainelLocacoes ..> Mensagens
```

---

##  Capturas de Tela

**Aba Locações**

![Aba Locações](docs/tela-locacoes.png)

**Devolução com atraso (dias de atraso, multa e total)**

![Devolução](docs/tela-devolucao.png)

**Aba Relatórios**

![Aba Relatórios](docs/tela-relatorios.png)

**Aba Clientes, aba Máquinas e mensagem de erro (Entrega 3)**

![Aba Clientes](docs/tela-clientes.png)
![Aba Máquinas](docs/tela-maquinas.png)
![Mensagem de erro](docs/tela-erro.png)

---

##  Estrutura do Projeto

```text
AgroLoc/
├── README.md
├── dados/                      # arquivos de dados lidos e gravados pela interface
├── docs/                       # capturas de tela e diagrama de classes
├── lib/
│   └── commons-csv-1.9.0.jar   # biblioteca externa (Apache 2.0)
└── src/                        # código-fonte Java
```

---

##  Manual do Usuário

### 1. Pré-requisitos

- **Java Development Kit (JDK)** versão 17 ou superior instalado e configurado no `PATH` do sistema.
- Rodar os comandos **a partir da pasta do projeto** (onde estão `src`, `lib` e `dados`), pois a interface lê e grava os arquivos em `dados/`.

### 2. Compilação do Projeto

**Linux / macOS**
```bash
mkdir -p out
javac -encoding UTF-8 -cp lib/commons-csv-1.9.0.jar -d out $(find src -name "*.java")
```

**Windows (PowerShell)**
```powershell
mkdir out
javac -encoding UTF-8 -cp lib/commons-csv-1.9.0.jar -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
```

### 3. Execução da Aplicação

#### Interface Gráfica

**Linux / macOS**
```bash
java -Dfile.encoding=UTF-8 -cp out:lib/commons-csv-1.9.0.jar AgroLocApp
```

**Windows (PowerShell)**
```powershell
java -Dfile.encoding=UTF-8 -cp "out;lib/commons-csv-1.9.0.jar" AgroLocApp
```

#### Execução dos Testes de Console
Troque `AgroLocApp` por `TesteEntrega2` (recria os arquivos em `dados/` com a massa da Entrega 2) ou por `TesteEntrega1`.

### 4. Guia de Uso

1. **Clientes e Máquinas:** Use essas abas para cadastrar e excluir registros. Os dados aparecem na hora nas outras abas.
2. **Simular uma locação:** Na aba **Locações**, escolha o cliente e uma máquina disponível, informe as datas de início e devolução prevista (dd/MM/aaaa) e clique em **Calcular valor**. Nada é gravado.
3. **Locar:** Com os dados conferidos, clique em **Locar**. A máquina deixa de aparecer na lista de disponíveis.
4. **Devolver:** Selecione a locação na tabela de locações em aberto, informe a data real e clique em **Devolver** para ver os dias de atraso, a multa e o total.
5. **Relatórios:** Na aba **Relatórios**, consulte a receita por tipo, a receita total, o total de multas e as máquinas disponíveis. Clique em **Exportar CSV...** para gravar esses números em um arquivo.
6. **Mensagens de erro:** Datas inválidas, locação não selecionada, cliente ou máquina não escolhidos, máquina indisponível e locação já devolvida geram uma mensagem explicando o que fazer, sem gravar nada.
