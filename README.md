# AgroLoc – Entrega 4 (Locação, relatórios, acabamento e vídeo)

**Nome:** Luiz Felipe Rodrigues Ferreira
**Disciplina:** Programação Orientada a Objetos (ESW448) – Projeto N3
**Vídeo:** LINK_DO_VIDEO_AQUI

## O que está pronto

- **Aba Locações** (`PainelLocacoes`): lista suspensa de clientes, lista suspensa só com as **máquinas disponíveis** (da menor para a maior diária), datas de início e devolução prevista em dd/MM/aaaa, botão **Calcular valor** (mostra o valor previsto e **não grava nada**) e botão **Locar**. A tabela mostra as locações em aberto; ao selecionar uma e informar a data real, **Devolver** mostra os **dias de atraso, a multa e o total**.
- **Aba Relatórios** (`PainelRelatorios`): receita por tipo, receita total, total de multas e máquinas disponíveis da menor para a maior diária. Botão **Exportar CSV...** grava esses números em um arquivo (usa a biblioteca externa abaixo).
- **Dados sempre atualizados:** ao entrar em qualquer aba, a janela chama `recarregar()` (interface `Atualizavel`). O que foi cadastrado em Clientes/Máquinas ou locado/devolvido em Locações aparece na hora nas outras abas.
- **Biblioteca externa de verdade:** Apache Commons CSV (veja a seção abaixo), usada em `ExportadorCsv`.
- **Erros tratados na tela** (o quê, onde e como resolver): data com texto ou inexistente (ex.: 31/02/2026), nenhuma locação selecionada para devolver, cliente ou máquina não escolhidos, máquina indisponível (`MaquinaIndisponivelException`), locação já devolvida, falha de arquivo (`IOException`). Nada é gravado quando o dado é inválido.
- **Refatoração (aula de 02/12):** ver "Decisões desta entrega".
- **Conferência do cenário completo (feita pela tela, com a massa da Entrega 2), todas corretas:**

| Passo | Obtido |
|---|---|
| Calcular valor: Agro Santa Fé, C-01, 03/11 a 08/11 | R$ 14.000,00 |
| Devolver o C-01 em 10/11 | atraso 2 dia(s), multa R$ 1.020,00, total R$ 15.020,00 |
| Devolver a T-01 em 12/11 | multa R$ 0,00, total R$ 8.100,00 |
| Lista de máquinas depois de devolver as três primeiras e locar o T-02 | T-01, P-02, P-01, C-01 |
| Relatórios: receita total / multas | R$ 32.120,00 / R$ 1.020,00 |
| Máquina já locada | nem aparece na lista suspensa |

- As Entregas 1, 2 e 3 continuam funcionando (`TesteEntrega1`: 18 de 18; `TesteEntrega2`: 24 de 24).

## O que não ficou pronto

Nada do código ficou pendente. O **link do vídeo** precisa ser colocado na linha "Vídeo" no topo deste arquivo.

## Biblioteca externa

| | |
|---|---|
| **Nome** | Apache Commons CSV |
| **Versão** | 1.9.0 |
| **Arquivo** | `lib/commons-csv-1.9.0.jar` (licença Apache 2.0) |
| **Para que serve aqui** | `service.ExportadorCsv` grava o relatório (receita por tipo, total, multas e máquinas disponíveis) em um `.csv` com separador `;` e números com vírgula, que abre direto no Excel. É usada pelo botão **Exportar CSV...** da aba Relatórios. |
| **Como rodar com ela no classpath** | Basta incluir o `.jar` no `-cp`, tanto no `javac` quanto no `java` (comandos abaixo). Sem ele a compilação falha em `ExportadorCsv`. |

## Capturas de tela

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

## Decisões desta entrega

- **A tela não calcula nada:** "Calcular valor" chama `LocacaoService.simular`, que monta uma `Locacao` sem gravar; os números (diárias, operador, valor, atraso, multa, total) vêm dos métodos da própria `Locacao`. Para mostrar "diárias + operador" separados, a `Locacao` ganhou `getValorDiarias()`.
- **A lista suspensa só oferece máquinas disponíveis** (`RelatorioService.disponiveisPorDiaria`). Mesmo que a lista estivesse desatualizada, `LocacaoService.locar` confere a situação e lança `MaquinaIndisponivelException`, que a tela mostra como aviso.
- **Menos código repetido na tela:**
  - `Mensagens.tratar(...)` executa uma ação e traduz cada tipo de falha (`RuntimeException`, `AgroLocException`, `IOException`) numa caixa de mensagem. Antes, `PainelCadastro` tinha esses `catch` espalhados; agora todas as abas usam o mesmo método.
  - `TabelaSomenteLeitura` concentra a `JTable` não editável com seleção única, usada nas quatro abas.
  - `Atualizavel` é a interface das abas que se relêem ao serem abertas; o `JanelaPrincipal` não precisa mais de `if` por tipo de aba.
  - `Formato` ganhou `lerData`/`data` (dd/MM/aaaa, estrito: recusa 31/02).
- **Sem `catch` vazio:** o único que existia (escolha do visual do sistema em `AgroLocApp`) agora registra um aviso no log.
- **Receita conta só locações já devolvidas**, porque as em aberto ainda não têm total final (decisão da Entrega 2, mantida).

## Diagrama de classes do modelo (Entrega 1)

![Diagrama de classes do AgroLoc](docs/diagrama-classes.png)

Na Entrega 2, `Locacao` ganhou `id` e `Maquina` ganhou `getAtributoProprio()` (ver decisões acima).

## Diagrama das camadas (Entrega 2)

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

## Diagrama da camada de telas (Entrega 4)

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

## Como compilar e rodar

Requer JDK 17 ou superior (testado com `--release 17` e JDK 21). Rode **a partir da pasta do projeto** (onde estão `src`, `lib` e `dados`): a interface lê e grava os arquivos em `dados/`.

**Linux / macOS**
```
mkdir -p out
javac -encoding UTF-8 -cp lib/commons-csv-1.9.0.jar -d out $(find src -name "*.java")
java -Dfile.encoding=UTF-8 -cp out:lib/commons-csv-1.9.0.jar AgroLocApp
```

**Windows (PowerShell)**
```
mkdir out
javac -encoding UTF-8 -cp lib/commons-csv-1.9.0.jar -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -Dfile.encoding=UTF-8 -cp "out;lib/commons-csv-1.9.0.jar" AgroLocApp
```

Para rodar os testes de console, troque `AgroLocApp` por `TesteEntrega2` (recria os arquivos em `dados/` com a massa da Entrega 2) ou `TesteEntrega1`.
