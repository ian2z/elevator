# Central de Comando de Elevador (Multi-Pattern)

Projeto desenvolvido para a disciplina de **Padrões de Projeto de Software**, implementando o controle e a simulação de um elevador configurável utilizando múltiplos padrões de projeto GoF em Java puro.

## Informações da Entrega
* **Disciplina:** Padrões de Projeto de Software
* **Período:** 2026.2
* **Professor(a):** Alex Sandro da Cunha Rêgo
* **Equipe:**
  * Arthur Felipe
  * Davi Holanda
  * Josef Ian

---

## Descrição da Solução e Requisito 16

O sistema modela a central de comando de um único elevador parametrizável em quantidade de pavimentos (`0` a `n`), capaz de alternar algoritmos de escalonamento (`FCFS`, `SSTF` e `SCAN`) em tempo de execução sem alterar o núcleo de controle. Toda a saída visual (painel, porta e auditoria) é desacoplada da lógica de domínio, eliminando chamadas diretas de `System.out.println()` dentro das regras de negócio.

### Especificação do Requisito 16 (Validação e Auditoria de Panes)
> **RF16:** *O sistema deve validar todas as requisições por meio de uma cadeia de responsabilidade — rejeitando pavimentos fora dos limites do edifício, chamadas redundantes ou para o próprio pavimento onde o elevador já se encontra parado com portas abertas. Sempre que algum elo da cadeia detectar uma falha ou pane operacional, o sistema deve capturar um snapshot imutável (Memento) do estado exato do elevador no momento da ocorrência para diagnóstico e recuperação segura.*

---

## Padrões de Projeto Aplicados (7 Padrões)

| Padrão | Pacote / Classes Principais | Papel na Arquitetura | Requisitos Atendidos |
| :--- | :--- | :--- | :--- |
| **Factory** | `factory.SimulacaoFactory` | Instancia e configura o `Elevador`, a `Strategy` inicial e a cadeia de validação a partir dos dados do CSV. | RF01, RF14, E1 |
| **Command** | `command.BotaoCommand`, `ChamarAndarCommand`, `AbrirPortaCommand`, `FecharPortaCommand` | Encapsula os acionamentos dos botões internos da cabina e externos dos pavimentos como objetos executáveis. | RF02, RF03, RF11 |
| **Chain of Responsibility** | `chain.ValidadorHandler`, `LimiteAndarHandler`, `MesmoAndarHandler`, `DuplicidadeHandler` | Encadeia regras de validação das requisições antes do enfileiramento, isolando exceções de entrada inválida. | RF01, RF03, RF05, RF16 |
| **Strategy** | `strategy.EscalonamentoStrategy`, `FCFSStrategy`, `SSTFStrategy`, `SCANStrategy` | Permite trocar dinamicamente o algoritmo de priorização de paradas sem modificar a classe `Elevador`. | RF12, RF13, RF14 |
| **State** | `state.ElevadorState`, `ParadoState`, `SubindoState`, `DescendoState` | Gerencia o ciclo de vida do deslocamento e as regras de abertura/fechamento automático das portas. | RF04, RF05, RF06, RF07, RF08, RF15 |
| **Observer** | `observer.ElevadorObserver`, `PainelDisplayObserver`, `PortaObserver` | Notifica reativamente o painel e a porta a cada movimentação ou mudança de fila no fluxo normal (sem `System.out` no domínio). | RF08, RF09, RF10, RNF |
| **Memento** | `memento.ElevadorMemento`, `HistoricoAuditoria` | Captura snapshots imutáveis do estado do elevador exclusivamente quando uma pane/erro é interceptado pela cadeia de validação, permitindo inspeção e restauração segura. | RF16, E3 |

---

## Diagrama de Classes

![Diagrama de Classes](./docs/diagrama-elevator-v2.svg)

---

## Estrutura de Pacotes e Classes

```text
central-comando-elevador/
├── dados/
│   └── cenario_base.csv
├── docs/
│   └── diagrama-elevator.svg
├── src/
│   ├── chain/      # ValidadorHandler, LimiteAndarHandler, MesmoAndarHandler, DuplicidadeHandler
│   ├── command/    # BotaoCommand, ChamarAndarCommand, AbrirPortaCommand, FecharPortaCommand
│   ├── exception/  # RequisicaoInvalidaException
│   ├── factory/    # SimulacaoFactory
│   ├── io/         # LeitorSimulacaoCSV
│   ├── memento/    # ElevadorMemento, HistoricoAuditoria
│   ├── model/      # Elevador, Requisicao, Direcao, TipoRequisicao
│   ├── observer/   # ElevadorObserver, PainelDisplayObserver, PortaObserver
│   ├── state/      # ElevadorState, ParadoState, SubindoState, DescendoState
│   ├── strategy/   # EscalonamentoStrategy, FCFSStrategy, SSTFStrategy, SCANStrategy
│   └── Main.java   # Ponto de entrada e única camada com saída em console
└── README.md
```

---

## Estrutura do Arquivo CSV de Entrada (Requisito E1)

Para evitar digitação manual e garantir reprodutibilidade dos testes, a simulação é alimentada por arquivos `.csv` localizados na pasta `dados/`.

### Formato do CSV
* **Linha 1 (Configuração inicial):** `CONFIG;<totalPavimentos>;<andarInicial>;<estrategiaInicial>`
* **Demais linhas (Eventos/Comandos):**
  * Chamada interna: `INTERNA;<andarDestino>`
  * Chamada externa: `EXTERNA;<andarDestino>;<SUBINDO|DESCENDO>`
  * Controle de porta: `PORTA;<ABRIR|FECHAR>`
  * Troca de algoritmo em tempo de execução: `ESTRATEGIA;<FCFS|SSTF|SCAN>`

### Exemplo (`dados/cenario_base.csv` — Cenário da Documentação)
```csv
CONFIG;10;5;SCAN
INTERNA;1
INTERNA;8
EXTERNA;3;SUBINDO
EXTERNA;7;DESCENDO
INTERNA;15
INTERNA;8
```
> *Nota:* Por padrão (RF01), o elevador inicia parado no térreo (`0`). O parâmetro `<andarInicial>` na linha `CONFIG` permite reproduzir o cenário base da documentação (que parte do pavimento `5` no RF13). As linhas `INTERNA;15` e `INTERNA;8` (duplicada) demonstram a interceptação de panes pela *Chain of Responsibility* e a captura de *snapshots* pelo *Memento* (RF16).

---

## Como Compilar e Executar (Requisito E2)

**Pré-requisito:** Java JDK 17 ou superior instalado (projeto em Java puro, sem dependências externas).

1. **Clonar o repositório:**
   ```bash
   #comando já adiantado abaixo, caso seja em https:
   git clone https://github.com/ian2z/elevator
   cd central-comando-elevador
   ```

2. **Compilar o projeto:**
   ```bash
   mkdir -p bin
   javac -d bin -sourcepath src src/Main.java
   ```

3. **Executar a simulação:**
   ```bash
   java -cp bin Main dados/cenario_base.csv
   ```
   *(Caso nenhum argumento seja informado, o sistema carrega automaticamente `dados/cenario_base.csv`.)*

---

## Rastreabilidade dos Requisitos

| ID | Requisito | Como foi Resolvido |
| :--- | :--- | :--- |
| **RF01** | Elevador único, pavimentos parametrizáveis (`0` a `n`), inicia parado no térreo. | Construtor de `Elevador` (com `totalPavimentos` imutável) + `SimulacaoFactory` + `ParadoState`. |
| **RF02 - RF03** | Botões internos de andares e de abrir/fechar porta. | `ChamarAndarCommand`, `AbrirPortaCommand` e `FecharPortaCommand`. |
| **RF04 - RF08** | Parado com porta aberta; fecha ao mover; abre automaticamente ao chegar. | Regras de transição encapsuladas em `ParadoState`, `SubindoState` e `DescendoState`. |
| **RF09 - RF10** | Atualização do painel com status, andar atual e fila de requisições. | `PainelDisplayObserver` e `PortaObserver` notificados via `ElevadorObserver`. |
| **RF11** | Requisições externas nos pavimentos (subir/descer). | `Requisicao` com `TipoRequisicao.EXTERNA_PAVIMENTO` e enum `Direcao`. |
| **RF12 - RF14** | Algoritmos FCFS, SSTF e SCAN intercambiáveis em tempo de execução. | Interface `EscalonamentoStrategy` (`FCFSStrategy`, `SSTFStrategy`, `SCANStrategy`) e `elevador.setEstrategia(...)`. |
| **RF15** | Permanece parado no último andar atendido quando a fila esvazia. | Transição automática para `ParadoState` em `SubindoState` e `DescendoState` ao esvaziar a fila. |
| **RF16** | Validação encadeada de chamadas e snapshot em caso de pane. | `ValidadorHandler` (Chain of Responsibility) dispara `ElevadorMemento` (Memento) sob demanda nas falhas. |
| **RNF** | Sem `System.out.println()` nos métodos de domínio; SOLID e exceções. | Saída isolada em `Main.java` consumindo os registros dos `Observers` e do `HistoricoAuditoria`; exceções via `RequisicaoInvalidaException`. |
| **E1 - E3** | Povoamento automático via CSV, execução simples e simulação organizada. | `LeitorSimulacaoCSV` com caminho relativo (`dados/cenario_base.csv`) e relatório estruturado ao final da execução. |6