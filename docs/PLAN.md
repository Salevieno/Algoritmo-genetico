# Estado atual e plano de evolução

Este documento registra a implementação existente e organiza as próximas melhorias do projeto. Ele complementa o [README](../README.md), que apresenta o propósito geral e as instruções de uso.

## Visão geral da implementação atual

O projeto é uma aplicação Java Swing para resolver uma instância do problema do caixeiro viajante por meio de um algoritmo genético.

- `MainAlgGen` cria uma janela de 715 x 1020 pixels por padrão, limitada à área de trabalho disponível, e reserva a faixa inferior para controles da evolução.
- `GeneticAlgorithm` cria a população, avalia as rotas e realiza seleção, cruzamento e mutação.
- `CentralPanel` cuida do desenho e das interações visuais; `FooterPanel` controla o algoritmo sem depender do painel central.
- Cada cromossomo é uma permutação dos índices dos pontos carregados.
- A adaptabilidade corresponde à distância circular total da rota.
- 50% da população é selecionada como conjunto de pais.
- Os descendentes são gerados por combinação dos pais e podem sofrer mutação por troca de genes.
- O painel é redesenhado por um `Timer` Swing com intervalo de 0 ms.
- A interface mostra a rodada atual, a melhor adaptabilidade registrada, a média da população, um gráfico de barras, os pontos e a melhor rota.
- A análise inicia pausada; um botão alterna entre iniciar/retomar e pausar.
- A tecla `Pause` pausa ou retoma o timer.

Os dados são lidos pelo método `Utg.ReadcsvFile` a partir de `Input.txt`. O projeto é configurado como aplicação Java 25 no Eclipse e gera localmente as classes em `bin/`, sem versioná-las.

## Limitações conhecidas

- Não há testes automatizados.
- População, taxas e limite de gerações podem ser ajustados pelos controles durante a execução.
- O nome do arquivo é sensível a diferenças de caixa em sistemas baseados em Linux.
- O algoritmo usa 90% de chance de mutação em cada descendente.
- `mutation()` e `mutation2()` não são usados pelo fluxo principal, que utiliza `mutation3()`.
- `Rank` pode tratar indivíduos empatados de forma ambígua ao procurar fitness duplicados.
- `Breed` pode depender de parâmetros suficientemente grandes para evitar casos sem gene disponível.
- Não há validação robusta do conteúdo de `Input.txt`.
- Não há build reprodutível com Maven ou Gradle.
- Não há persistência dos melhores resultados entre execuções.
- Não há registro estruturado de métricas por geração.
- Não há validação independente da distância calculada da rota.

## Objetivos futuros

Os objetivos estão organizados por prioridade. Cada etapa deve preservar o comportamento visual e evolutivo existente até que uma mudança seja explicitamente definida.

### Prioridade 1: confiança e execução

1. Padronizar o arquivo de entrada como `input.txt` ou torná-lo configurável por argumento.
2. Validar coordenadas, linhas vazias e formatos incorretos com mensagens claras.
3. Adicionar testes unitários para:
   - cálculo da distância;
   - criação de cromossomos válidos;
   - ausência de genes duplicados;
   - reprodução;
   - mutação;
   - seleção e ranking.
4. Introduzir Maven ou Gradle para compilar, testar e empacotar o projeto.
5. Excluir artefatos gerados do controle de versão e definir claramente o diretório de build. (Concluído: `bin/` e arquivos `.class` são ignorados pelo Git.)

### Prioridade 2: experiência da aplicação

1. Adicionar controles visíveis para iniciar, pausar, reiniciar e encerrar. (Concluído.)
2. Permitir configurar população, taxa de seleção, taxa de mutação e número de gerações pela interface. (Concluído.)
3. Permitir selecionar o arquivo de pontos pela interface. (Concluído.)
4. Permitir adicionar pontos pela área do melhor caminho e exibir coordenadas em metros. (Concluído.)
5. Exibir melhor fitness, fitness médio e progresso percentual por geração.
6. Permitir exportar ou capturar o melhor percurso.
7. Melhorar o layout para suportar diferentes resoluções.

### Prioridade 3: qualidade do algoritmo

1. Separar as regras evolutivas da apresentação gráfica. (Concluído: `GeneticAlgorithm` concentra o estado e as operações evolutivas.)
2. Substituir a implementação duplicada de vetores por coleções Java adequadas. (Concluído: os vetores não são mais redimensionados por `Utg.AddElem`.)
3. Criar uma API interna com população, fitness, seleção, cruzamento e mutação. (Concluído em `GeneticAlgorithm`.)
4. Tornar o gerador aleatório configurável para permitir testes determinísticos.
5. Implementar ranking sem ambiguidade para fitness repetidos.
6. Comparar operadores de cruzamento e mutação de forma reproduzível.
7. Registrar sementes aleatórias e métricas por execução.

### Prioridade 4: extensibilidade

1. Suportar mais de uma instância ou conjunto de pontos por sessão.
2. Permitir trocar o problema otimizado por outra representação compatível.
3. Adicionar modelos de relatório para exportação em CSV ou JSON.
4. Adicionar uma opção de modo terminal para executar a otimização sem interface gráfica.
5. Configurar integração contínua para compilação e testes.

## Critérios gerais de conclusão

Uma melhoria só deve ser considerada concluída quando:

- a mudança está coberta por testes adequados;
- o comportamento antigo esperado continua preservado;
- o projeto pode ser compilado por um comando documentado;
- erros de entrada são tratados ou informados sem travar a interface;
- a documentação relacionada foi atualizada;
- os artefatos gerados não são incluídos no código-fonte desnecessariamente.