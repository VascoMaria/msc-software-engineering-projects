import pandas as pd
import matplotlib.pyplot as plt
from scipy.stats import kruskal


filepathSeq = "C:/Vasco/Trabalhos/Assigment2/Sequential.csv"
filepathParQueuedTask4 = "C:/Vasco/Trabalhos/Assigment2/QueuedTask4.csv"
filepathParQueuedTask8 = "C:/Vasco/Trabalhos/Assigment2/QueuedTask8.csv"
filepathParQueuedTask12 = "C:/Vasco/Trabalhos/Assigment2/QueuedTask12.csv"
filepathParSurplusQueuedTask2 = "C:/Vasco/Trabalhos/Assigment2/SurplusQueuedTask2.csv"
filepathParSurplusQueuedTask4 = "C:/Vasco/Trabalhos/Assigment2/SurplusQueuedTask4.csv"
filepathParSurplusQueuedTask6 = "C:/Vasco/Trabalhos/Assigment2/SurplusQueuedTask6.csv"
fpimpar7 = "C:/Vasco/Trabalhos/Assigment2/ImparMaior7.csv"
fpar7 = "C:/Vasco/Trabalhos/Assigment2/ParMaior7.csv"
tforks = "C:/Vasco/Trabalhos/Assigment2/TrocaForks.csv"
forks2 =  "C:/Vasco/Trabalhos/Assigment2/2Forks.csv"


dfSeq = pd.read_csv(filepathSeq)
dfPQ4 = pd.read_csv(filepathParQueuedTask4)
dfPQ8 = pd.read_csv(filepathParQueuedTask8)
dfPQ12 = pd.read_csv(filepathParQueuedTask12)
dfPSQ2 = pd.read_csv(filepathParSurplusQueuedTask2)
dfPSQ4 = pd.read_csv(filepathParSurplusQueuedTask4)
dfPSQ6 = pd.read_csv(filepathParSurplusQueuedTask6)
fpimpar7 = pd.read_csv(fpimpar7)
fpar7 = pd.read_csv(fpar7)
tforks = pd.read_csv(tforks)
forks2 = pd.read_csv(forks2)




coluna1_Seq = dfSeq['seconds']
coluna2_dfPQ4 = dfPQ4['seconds']
coluna2_dfPQ8 = dfPQ8['seconds']
coluna2_dfPQ12 = dfPQ12['seconds']
coluna2_dfPSQ2 = dfPSQ2['seconds']
coluna2_dfPSQ4 = dfPSQ4['seconds']
coluna2_dfPSQ6 = dfPSQ6['seconds']
coluna_fpimpar7 = fpimpar7['seconds']
coluna_fpar7 = fpar7['seconds']
coluna_tforks= tforks['seconds']
coluna_forks2 = forks2['seconds']

plt.boxplot([coluna1_Seq, coluna2_dfPQ4, coluna2_dfPQ8,coluna2_dfPQ12,coluna2_dfPSQ2 ,coluna2_dfPSQ4,coluna2_dfPSQ6,coluna_fpimpar7,coluna_fpar7,coluna_tforks,coluna_forks2], labels=['Seq','PQ4','PQ8','PQ12','PSQ2','PSQ4','PSQ6','Impar7','Par7', 'TForks','2Forks'])

plt.title('Assignment 2')


plt.ylabel('Seconds')
plt.xlabel('PQ = QueuedTask  && PSQ = SurplusQueuedTask && \n Impar7 = Index Impar e maior que 7 && Par7 = Index Par e maior que 7\n TForks = troca de forks a passa a compute e b a fork && 2forks = Dois passam a fork' )

plt.show()

#É PRECISO FECHAR A JANELA DO PLOT PARA CORRER O CODIGO A SEGUIR  

result = kruskal(coluna1_Seq, coluna2_dfPQ4, coluna2_dfPQ8,coluna2_dfPQ12 ,coluna2_dfPSQ2,coluna2_dfPSQ4,coluna2_dfPSQ6,coluna_fpimpar7,coluna_fpar7,coluna_tforks,coluna_forks2)

# Exibe os resultados
print("Estatística de teste de Mann-Whitney U:", result.statistic)
print("Valor p:", result.pvalue)

# Analisa o valor de p
alpha = 0.05  # Nivel de significancia
if result.pvalue < alpha:
    print("Há diferenças significativas entre as colunas.")
else:
    print("Não há diferenças significativas entre as colunas.")




