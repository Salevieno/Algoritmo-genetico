# Instrucoes para agentes de IA

Este arquivo orienta todas as implementacoes neste repositorio. Leia-o antes de modificar qualquer arquivo e mantenha estas instrucoes atualizadas quando o projeto evoluir.

## 1. Objetivo do projeto

Este projeto implementa uma aplicacao Java Swing que usa um algoritmo genetico para aproximar solucoes do problema do caixeiro viajante. A interface grafica exibe os pontos, a melhor rota encontrada e indicadores da evolucao da populacao.

Antes de implementar uma funcionalidade, entenda como ela se relaciona com os objetivos descritos em `README.md` e consulte `docs/PLAN.md` para evitar contradicoes com o estado atual e o plano de evolucao.

## 2. Estrutura e responsabilidades

- `src/main/Main.java`: ponto de entrada da aplicacao.
- `src/main/GeneticAlgorithm.java`: cromossomos, fitness, selecao, reproducao, mutacao e estado da evolucao.
- `src/main/AppConfig.java`: configuracao da aplicacao.
- `src/main/Utg.java`: utilitarios genericos para arquivos, colecoes, matrizes, estatisticas e operacoes numericas.
- `src/ui/CentralPanel.java`: desenho e interacoes visuais da area central.
- `src/ui/FooterPanel.java`: controles da evolucao, integrados diretamente com `GeneticAlgorithm`.
- `src/ui/MainFrame.java`: composicao da janela principal.
- `src/graphics/DrawFunctions.java`: desenho de texto, pontos, linhas, retangulos e graficos.
- `Input.txt`: coordenadas dos pontos, no formato `x,y`.
- `bin/`: artefatos gerados; nao editar ou adicionar codigo-fonte nesse diretorio.
- `docs/PLAN.md`: estado atual, limitacoes conhecidas e backlog planejado.

Preserve a separacao entre a logica evolutiva e a apresentacao grafica sempre que viavel. Evite adicionar novas responsabilidades aos metodos ja grandes e nao misture regras de negocio diretamente em metodos de desenho.

## 3. Tecnologias e compatibilidade

- Linguagem: Java.
- Versao configurada no projeto Eclipse: Java 25.
- Interface: Java Swing e AWT.
- Build atual: compilacao direta do JDK; nao existe Maven ou Gradle no estado atual.
- Nao introduza frameworks ou dependencias externas sem necessidade clara e aprovacao de uma tarefa especifica.

Mantenha a compatibilidade Java 25 e prefira recursos que sejam suportados por essa versao.

## 4. Fluxo de trabalho obrigatorio

1. Leia o contexto solicitado e identifique o estado atual do projeto.
2. Consulte `README.md`, `docs/PLAN.md` e os arquivos relevantes antes de propor ou implementar uma alteracao.
3. Verifique o estado do repositorio e preserve alteracoes existentes que nao estejam relacionadas a tarefa.
4. Para tarefas nao triviais, planeje uma solucao pequena, completa e verificavel antes de editar.
5. Faca mudancas cirurgicas, sem refatoracoes amplas sem relacao com o objetivo.
6. Nao atualize arquivos gerados em `bin/` manualmente.
7. Execute a menor verificacao relevante ao concluir.
8. Atualize `README.md` e `docs/PLAN.md` somente quando a implementacao afetar diretamente o que eles documentam. Nao faca alteracoes oportunistas ou nao relacionadas ao escopo.

## 5. Convencoes de codigo

- Use nomes claros em Java, seguindo o estilo existente: classes em PascalCase, metodos em camelCase e constantes em UPPER_SNAKE_CASE quando forem adicionadas.
- Prefira responsabilidades claras e coesas. Cada classe ou metodo deve ter um proposito compreensivel e concentrar apenas a logica necessaria para ele.
- Escreva metodos curtos e com baixo acoplamento. Extraia trechos que tenham uma responsabilidade independente ou que dificultem a leitura e os testes.
- Evite duplicacao, efeitos colaterais inesperados, parametros excessivos e estado mutavel desnecessario.
- Programe com base em interfaces e abstracoes quando elas representarem uma extensao real do projeto, sem criar camadas apenas por antecipacao.
- Use nomes que expliquem a intencao do codigo. Substitua codigos magicos por constantes ou metodos nomeados.
- Elimine codigo morto, variaveis temporarias desnecessarias e estruturas excessivamente complexas durante refatoracoes relacionadas a tarefa.
- Mantenha uma unica responsabilidade por modificacao e preserve o comportamento existente salvo quando a mudanca solicitar uma alteracao de comportamento.
- Adicione comentarios apenas para explicar regras nao evidentes ou restricoes importantes; nao repita em palavras o que o codigo ja expressa.
- Prefira metodos pequenos e tipos adequados a dados mutaveis.
- Evite nomes genericos, abreviacoes desnecessarias e classes utilitarias estaticas excessivamente grandes.
- Mantenha tipos primitivos ou objetos Java existentes onde ja forem usados, sem ampliar a mudanca para uma modernizacao desnecessaria.
- Nao use comentarios para explicar codigo obvio. Use comentarios apenas para regras evolutivas ou restricoes nao evidentes.
- Trate erros de entrada no limite da aplicacao: informe ao usuario ou registre uma falha clara, sem silenciosamente substituir dados invalidos.
- Nao use bibliotecas de terceiros para tarefas que podem ser resolvidas pela biblioteca padrao Java.

## 6. Implementacoes evolutivas

Ao alterar o algoritmo, preserve a semantica do problema:

- Um cromossomo representa uma permutacao dos indices dos pontos.
- Um cromossomo nao pode conter indices duplicados dentro da populacao valida.
- A fitness atual mede a distancia circular total: entre pontos consecutivos e do ultimo ponto de volta ao primeiro.
- Menores valores de fitness representam melhores rotas.
- A selecao e o ranking devem corresponder a esse criterio.
- Uma mutacao deve continuar produzindo permutacoes validas.
- Um cruzamento nao pode inserir indices inexistentes nem remover indices da rota.
- Mudancas em parametros, operadores ou visualizacao devem ser configuraveis ou claramente documentadas.

Se uma alteracao exigir troca de semantica, documente-a explicitamente e adicione cobertura de testes que comprove o novo comportamento.

## 7. Entrada e interface

- `Input.txt` deve ser acessado pelo diretorio de trabalho da aplicacao, conforme a implementacao atual.
- Mantem o formato CSV simples de duas coordenadas por linha.
- A leitura deve parar no marcador `_`.
- Melhorias de entrada devem validar quantidade de campos e valores numericos antes de converter para `double`.
- Falhas de arquivo nao devem resultar em `NullPointerException` ou fechamento abrupto sem contexto.
- Mudancas na interface Swing devem preservar o encerramento pela janela e a atualizacao pelo `Timer`.
- A tecla `Pause` controla o timer de execucao. Nao introduza controles conflitantes sem justificar o comportamento.

A compatibilidade entre letras maiusculas e minusculas do nome do arquivo depende do sistema operacional. Qualquer padronizacao deve ser tratada como mudanca planejada e documentada.

## 8. Testes e validacao

Nao existe suite automatizada no estado atual. Antes de criar um framework de testes, avalie se a tarefa exige testes unitarios ou apenas verificacao de compilacao e comportamento.

Priorize testes para regras que tenham maior risco:

- distancia entre pontos e distancia circular;
- validade e unicidade dos cromossomos;
- reproducao e mutacao;
- selecao e ranking;
- leitura e validacao de `Input.txt`;
- inicializacao da interface e ponto de entrada.

Qualquer teste novo deve ser pequeno, deterministico e coerente com o JDK utilizado. Evite depender de numeros aleatorios nao controlados.

Comandos atuais, a partir da raiz do repositorio:

```powershell
javac -encoding windows-1252 --release 25 -d bin src\main\*.java src\graphics\*.java src\ui\*.java
java -cp bin main.Main
```

Esses comandos sao uteis para validar compilacao e inicializacao. Ao introduzir Maven ou Gradle, substitua as instrucoes por comandos de build do novo sistema e atualize esta documentacao.

## 9. Documentacao

- Atualize `README.md` quando uma funcionalidade mudar o uso, os requisitos, os parametros ou a forma de executar o projeto.
- Atualize `docs/PLAN.md` quando uma limitacao for resolvida, uma nova prioridade surgir ou o roteiro deixar de refletir o repositorio.
- Mantenha exemplos, nomes de arquivos e caminhos coerentes entre codigo e documentacao.
- Nao documente recursos planejados como se ja estivessem implementados.

## 10. Criterios de conclusao

Uma tarefa esta concluida somente quando:

- o objetivo solicitado foi implementado integralmente;
- arquivos fora do escopo nao foram alterados;
- o codigo compila no ambiente Java 25;
- a verificacao relevante foi executada;
- edge cases ligados diretamente a mudanca foram considerados;
- erros nao sao ocultados ou transformados em resultados ficticios;
- o README ou o plano foi atualizado apenas quando necessario;
- nenhuma classe, biblioteca ou arquivo temporario inutil foi adicionado.