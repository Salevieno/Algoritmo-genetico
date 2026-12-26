# 🧬 Algoritmo Genético

Uma aplicação gráfica em Java que usa um algoritmo genético para aproximar uma rota de menor distância entre um conjunto de pontos no plano. Explore como a evolução artificial pode encontrar bons caminhos ao longo de várias gerações!

O programa cria uma população de percursos possíveis, calcula a distância total de cada rota e aplica seleção, reprodução e mutação ao longo de várias gerações. Ao final de cada rodada, a interface mostra o melhor caminho encontrado e a evolução da adaptabilidade da população.

## ✨ Funcionalidades

- 🗺️ Otimização do problema do caixeiro viajante em uma interface gráfica
- 📍 Representação visual dos pontos e da melhor rota encontrada
- 🧪 População com 300 indivíduos por geração
- 🔄 Até 4.000 gerações por execução
- 📊 Gráfico da adaptabilidade da população
- 📝 Dados de entrada editáveis em arquivo CSV
- 🎚️ Ajuste interativo dos parâmetros do algoritmo na faixa inferior da janela
- 📂 Seleção do arquivo de pontos pela interface
- 🖱️ Adição de pontos clicando na área do melhor caminho, com coordenadas em metros
- ⏸️ Execução pausável pela tecla **Pause**
- ▶️ Botão alternável para iniciar/retomar e pausar; a análise começa pausada
- 🔄 Controles para reiniciar e encerrar a análise

## 🔍 Como funciona

Cada cromossomo representa uma permutação das coordenadas fornecidas em `Input.txt`. A adaptabilidade é calculada pela soma das distâncias Euclidianas entre pontos consecutivos, incluindo o retorno do último ponto ao primeiro.

O ciclo principal realiza:

1. 📏 Avaliação da distância de cada percurso.
2. 🏆 Ordenação dos indivíduos pela adaptabilidade.
3. ✅ Seleção dos melhores indivíduos.
4. 🧬 Reprodução de novos percursos.
5. 🔀 Mutação por troca de duas posições do cromossomo.
6. 🖥️ Atualização dos gráficos exibidos na janela.

## 📋 Pré-requisitos

- ☕ Java JDK 25
- 🌱 Eclipse IDE para Java (opcional, mas recomendado) ou outro ambiente compatível

## 🚀 Executando o projeto

### 🌿 Eclipse

1. Importe a pasta do repositório como projeto Java existente.
2. Confirme que o JRE configurado é o Java 25.
3. Execute `src/main/Main.java` como **Java Application**.

### 💻 Linha de comando

Na raiz do projeto, execute:

```powershell
javac -encoding windows-1252 --release 25 -d bin src\main\*.java src\graphics\*.java src\ui\*.java
java -cp bin main.Main
```

💡 Mantenha o terminal na raiz do repositório: a aplicação procura `input.txt` no diretório de trabalho atual. No Windows, `Input.txt` e `input.txt` são resolvidos pelo mesmo nome.

## 📁 Dados de entrada

As coordenadas ficam em `Input.txt`. Cada linha deve conter um ponto no formato:

```text
x,y
```

Exemplo:

```text
10.0,20.0
30.0,40.0
50.0,10.0
```

⚠️ A leitura termina ao encontrar uma linha iniciada pelo caractere `_`. Linhas vazias, duplicadas ou com coordenadas inválidas podem alterar ou interromper a execução.

## ⚙️ Configuração

Os parâmetros principais estão em `application.properties`. As variáveis de ambiente sobrescrevem os valores do arquivo:

| Propriedade | Variavel de ambiente | Valor padrao |
|---|---|---:|
| `algorithm.populationSize` | `ALG_GEN_POPULATION_SIZE` | 300 |
| `algorithm.maxGenerations` | `ALG_GEN_MAX_GENERATIONS` | 4000 |
| `algorithm.selectionRate` | `ALG_GEN_SELECTION_RATE` | 0.5 |
| `algorithm.mutationChance` | `ALG_GEN_MUTATION_CHANCE` | 0.9 |
| `input.file` | `ALG_GEN_INPUT_FILE` | Input.txt |
| `ui.windowWidth` | `ALG_GEN_WINDOW_WIDTH` | 715 |
| `ui.windowHeight` | `ALG_GEN_WINDOW_HEIGHT` | 1020 |
| `ui.windowTitle` | `ALG_GEN_WINDOW_TITLE` | Star |
| `ui.showGraphs` | `ALG_GEN_SHOW_GRAPHS` | true |

Exemplo no PowerShell:

```powershell
$env:ALG_GEN_POPULATION_SIZE="500"
$env:ALG_GEN_MAX_GENERATIONS="6000"
$env:ALG_GEN_MUTATION_CHANCE="0.75"
$env:ALG_GEN_INPUT_FILE="Input.txt"
java -cp bin Main.MainAlgGen
```

Durante a execução, os sliders na faixa inferior ajustam população, limite de gerações e taxas de seleção e mutação. As alterações são aplicadas na geração seguinte; o novo tamanho da população passa a valer ao criar essa geração.

A janela respeita o tamanho configurado até o limite da área de trabalho disponível, mantendo a faixa de controles visível em telas menores.

O programa inicia sem um arquivo carregado. Use **Selecionar arquivo** para carregar pelo menos três pontos antes de iniciar ou reiniciar a análise.

A área retangular do melhor caminho representa 200 × 200 m, com origem (0,00; 0,00) no canto inferior esquerdo e escala de 1 px por metro. Mova o cursor sobre a área para ver as coordenadas com duas casas decimais e clique para adicionar um ponto. Carregar outro arquivo substitui a lista atual; os pontos adicionados depois do carregamento são mantidos junto dela.

## 🗂️ Estrutura do projeto

```text
src/
├── main/
│   ├── GeneticAlgorithm.java # Lógica evolutiva e estado do problema
│   ├── Main.java            # Ponto de entrada
│   ├── AppConfig.java       # Configuração da aplicação
│   └── Utg.java             # Utilitários genéricos
├── ui/
│   ├── CentralPanel.java    # Desenho e interação com o usuário
│   ├── FooterPanel.java     # Controles da evolução
│   ├── HeaderPanel.java
│   └── MainFrame.java       # Composição da janela
└── graphics/
    └── DrawFunctions.java   # Desenho de pontos, linhas e gráficos
```

Os arquivos compilados são gerados localmente em `bin/` e não são versionados.

## 🤝 Contribuição

Contribuições são bem-vindas! Para propor uma mudança:

1. Faça um fork do repositório.
2. Crie uma branch a partir da alteração desejada.
3. Compile e execute o projeto antes de enviar.
4. Abra um pull request descrevendo o problema e a solução.

Consulte `docs/PLAN.md` para conhecer o estado atual do projeto e o roteiro de melhorias planejadas.

## 📄 Licença

Distribuído sob a licença MIT. Consulte o arquivo [LICENSE](LICENSE) para mais detalhes.
 
