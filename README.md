# Central de Comando de Elevador (Multi-Pattern)

Projeto desenvolvido para a disciplina de **Padrões de Projeto de Software**, implementando o controle e a simulação de um elevador configurável utilizando múltiplos padrões de projeto GoF em Java puro.

## Informações da Entrega
* **Disciplina:** Padrões de Projeto de Software
* **Período:** 2026.2
* **Professor(a):** [Nome do Professor]
* **Equipe:**
  * Ian [Sobrenome]
  * [Integrante 2]
  * [Integrante 3]

---

## Descrição da Solução e Requisito 16

O sistema modela a central de comando de um único elevador parametrizável em quantidade de pavimentos (`0` a `n`), capaz de alternar algoritmos de escalonamento (`FCFS`, `SSTF` e `SCAN`) em tempo de execução sem alterar o núcleo de controle. Toda a saída visual (painel, porta e auditoria) é desacoplada da lógica de domínio, eliminando chamadas diretas de `System.out.println()` dentro das regras de negócio.

### Especificação do Requisito 16 (Validação e Auditoria)
> **RF16:** *O sistema deve validar toda requisição antes de incorporá-la à fila de atendimento — rejeitando pavimentos fora dos limites do edifício, chamadas redundantes ou para o próprio pavimento onde o elevador já se encontra parado com portas abertas — e deve manter um histórico imutável de snapshots de cada transição de estado e movimentação para auditoria completa da simulação.*

---

## Padrões de Projeto Aplicados (7 Padrões)

| Padrão | Pacote / Classes Principais | Papel na Arquitetura | Requisitos Atendidos |
| :--- | :--- | :--- | :--- |
| **Factory** | `factory.SimulacaoFactory` | Instancia e configura o `Elevador`, a `Strategy` inicial e a cadeia de validação a partir dos dados do CSV. | RF01, RF14, E1 |
| **Command** | `command.BotaoCommand`, `ChamarAndarCommand`, `AbrirPortaCommand`, `FecharPortaCommand` | Encapsula os acionamentos dos botões internos da cabina e externos dos pavimentos como objetos executáveis. | RF02, RF03, RF11 |
| **Chain of Responsibility** | `chain.ValidadorHandler`, `LimiteAndarHandler`, `MesmoAndarHandler`, `DuplicidadeHandler` | Encadeia regras de validação das requisições antes do enfileiramento, isolando exceções de entrada inválida. | RF01, RF03, RF05, RF16 |
| **Strategy** | `strategy.EscalonamentoStrategy`, `FCFSStrategy`, `SSTFStrategy`, `SCANStrategy` | Permite trocar dinamicamente o algoritmo de priorização de paradas sem modificar a classe `Elevador`. | RF12, RF13, RF14 |
| **State** | `state.ElevadorState`, `ParadoState`, `SubindoState`, `DescendoState` | Gerencia o ciclo de vida do deslocamento e as regras de abertura/fechamento automático das portas. | RF04, RF05, RF06, RF07, RF08, RF15 |
| **Observer** | `observer.ElevadorObserver`, `PainelDisplayObserver`, `PortaObserver`, `AuditoriaObserver` | Notifica reativamente o painel, a porta e o registrador de auditoria a cada mudança no elevador (sem `System.out` no domínio). | RF08, RF09, RF10, RNF |
| **Memento** | `memento.ElevadorMemento`, `HistoricoAuditoria` | Captura e armazena snapshots imutáveis do estado do elevador a cada passo para rastreabilidade e relatório final. | RF16, E3 |

---

## Diagrama de Classes

*(Inserir aqui a imagem exportada do PlantUML após a conclusão do código)*

![Diagrama de Classes](docs/diagrama-classes.png)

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