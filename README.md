SENAI - SP
Unidade Curricular: Lógica de Programação e Algoritmos
Docente: Paulo Ygor e Natália Lima
Sistema Integrado do Agronegócio (AgroJava)
Requisitos de Projeto - Arrays e Matrizes
Visão geral
A aplicação simulará o controle de produção agrícola e monitoramento de talhões de uma propriedade rural, permitindo ao estudante praticar a manipulação de dados estruturados em memória.
Objetivos

1.	Compreensão de Arrays Unidimensionais: Armazenar dados lineares como histórico de precipitação diária ou cadastro de culturas agrícolas.
2.	Domínio de Matrizes Bidimensionais: Mapear o campo agrícola em linhas e colunas para registrar a produtividade ou umidade por setor/talhão.
3.	Algoritmos de Busca e Acumulação: Calcular médias de colheita, identificar o maior/menor índice de umidade e somar a produção total da fazenda.
Especificações
O sistema deve ser desenvolvido em Java (disponível na máquina, versão 11 ou superior) utilizando a classe Scanner para entrada de dados via terminal. Não é necessário uso de banco de dados ou interface gráfica.
Todos os dados serão mantidos em arrays e matrizes durante a execução do programa.
Marcos
1.	RF01 - Módulo de Registro de Chuvas (Array Unidimensional)
O sistema deve permitir o cadastro do volume de chuva (em mm) dos 7 dias da semana usando um array double[7]. 
O programa deve calcular a média semanal de pluviosidade e indicar o dia com maior índice de chuva.
2.	RF02 - Mapeamento de Umidade do Solo (Matriz Bidimensional)
Representar a fazenda como uma matriz 4x4 (4 linhas e 4 colunas de talhões). O usuário informará a umidade (%) de cada talhão. 
O programa exibirá a matriz formatada na tela e alertará quais talhões estão com umidade abaixo de 30% (necessitam de irrigação).
3.	RF03 - Relatório Consolidação de Safra
Exibir um menu interativo contendo:
 1) Cadastrar Dados
 2) Exibir Mapa do Campo
3) Relatório de Alertas de Irrigação 
4) Sair
Evolução 1 - AgroJava Analytics
Objetivo
Permitir o armazenamento histórico dos dados climáticos para análise de tendências agrícolas. Esta evolução transforma o sistema de uma aplicação temporária para uma aplicação com persistência de dados. [AgroJava | Word]
________________________________________
RF04 - Registrar Semana Agrícola
Descrição
O sistema deverá permitir o cadastro dos índices de chuva da semana e armazenar essas informações em um arquivo CSV.
Entradas
•	Data da semana
•	Chuva de segunda-feira
•	Chuva de terça-feira
•	Chuva de quarta-feira
•	Chuva de quinta-feira
•	Chuva de sexta-feira
•	Chuva de sábado
•	Chuva de domingo
Processamento
•	Calcular média semanal
•	Calcular total de precipitação
Saída Esperada
data,seg,ter,qua,qui,sex,sab,dom,media,total
10/11/2026,10,12,0,5,20,15,8,10.0,70
Critérios de Aceitação
•	Deve gravar o registro ao final do cadastro.
•	Não deve sobrescrever semanas anteriores.
•	Deve acrescentar registros ao arquivo.
________________________________________
RF05 - Consultar Histórico de Chuvas
Descrição
O sistema deverá carregar os registros salvos no arquivo CSV e exibi-los ao usuário.
Entradas
Opção: Consultar Histórico
Processamento
•	Ler todo o arquivo CSV.
•	Ignorar cabeçalho.
•	Exibir todas as linhas.
Saída Esperada
Semana: 10/11/2026
Média: 10 mm
Total: 70 mm
Critérios de Aceitação
•	Deve exibir todos os registros salvos.
•	Deve funcionar mesmo após reiniciar o programa.
________________________________________
RF06 - Identificar Semana Mais Chuvosa
Descrição
O sistema deverá identificar qual semana acumulou maior quantidade de chuva.
Processamento
•	Percorrer todos os registros.
•	Comparar o campo total.
Saída Esperada
Semana mais chuvosa:
24/11/2026
Total:
120 mm
Critérios de Aceitação
•	Deve considerar todos os registros cadastrados.
•	Deve exibir apenas a maior ocorrência.
________________________________________
RF07 - Dashboard Climático
Descrição
Gerar indicadores automáticos.
Indicadores
•	Média geral das semanas
•	Semana mais seca
•	Semana mais chuvosa
•	Volume total acumulado
•	Quantidade de semanas registradas
Exemplo
===== DASHBOARD =====
Semanas cadastradas: 12
Volume acumulado: 860 mm
Maior chuva:
120 mm
Menor chuva:
30 mm
Média geral:
71.6 mm
________________________________________
Evolução 2 - AgroJava SmartFarm
Objetivo
Transformar o monitoramento dos talhões em um sistema básico de apoio à irrigação. 
________________________________________
RF08 - Salvar Mapa de Umidade
Descrição
Após o preenchimento da matriz 4x4, o sistema deverá salvar os dados em arquivo CSV.
Estrutura
talhao,umidade
A1,45
A2,22
A3,38
...
Critérios de Aceitação
•	Todos os 16 talhões devem ser exportados.
•	O arquivo deve ser criado automaticamente.
________________________________________
RF09 - Classificar Talhões
Descrição
Cada talhão deverá receber uma classificação automática.
Regras
Umidade	Classificação
< 20	Crítico
20 - 30	Atenção
> 30	Adequado
Saída
talhao,umidade,status
A1,18,Crítico
A2,25,Atenção
A3,40,Adequado
Critérios de Aceitação
•	Todo talhão deve possuir status.
•	Nenhum registro pode ficar sem classificação.
________________________________________
RF10 - Gerar Relatório de Irrigação
Descrição
O sistema deverá gerar um relatório contendo as áreas que exigem intervenção.
Regras
Entram no relatório:
Crítico
Atenção
Exemplo
===== ALERTAS =====
A1 - Critico
B2 - Atencao
D4 - Critico
Critérios de Aceitação
•	Mostrar apenas talhões que necessitam ação.
•	Exibir total de alertas.
________________________________________
RF11 - Relatório Gerencial da Fazenda
Descrição
Gerar indicadores consolidados do campo.
Processamento
Calcular:
•	média de umidade;
•	total de talhões adequados;
•	total de talhões críticos;
•	percentual de irrigação necessária;
•	talhão mais seco;
•	talhão mais úmido.
Exemplo
===== RELATORIO DA FAZENDA =====
Media Geral: 37%
Talhoes Criticos: 3
Talhoes Adequados: 9
Necessidade de Irrigacao:
18%
Talhao mais seco:
C2 - 14%
Talhao mais umido:
D4 - 85%
Critérios de Aceitação
•	Todos os indicadores devem ser calculados automaticamente.
•	Os valores devem ser atualizados a cada novo cadastro.
________________________________________
RF12 - Exportação dos Relatórios
Descrição
Permitir que os relatórios sejam armazenados em arquivo.
Arquivo
relatorio_fazenda.txt
Conteúdo
===== RELATORIO DA FAZENDA =====
Data: 17/11/2026
Media Geral: 37%
Talhoes Criticos: 3
Talhoes Adequados: 9
Conceitos Trabalhados
•	BufferedReader
•	BufferedWriter
•	Modularização
•	Matrizes
•	Arrays
•	Estatística básica
•	Relatórios
•	Separação de responsabilidades
•	Persistência de dados
________________________________________
Estrutura sugerida de módulos
menuPrincipal()
cadastrarChuvas()
salvarHistoricoChuvas()
consultarHistoricoChuvas()
gerarDashboardClimatico()
cadastrarTalhoes()
salvarMapaTalhoes()
classificarTalhao()
gerarRelatorioIrrigacao()
gerarRelatorioGerencial()
exportarRelatorio()
