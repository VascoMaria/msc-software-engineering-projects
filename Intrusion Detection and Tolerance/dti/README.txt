TRABALHO 2 DTI

Henrique Catarino 56278
Vasco Maria 56374

Pré-requisitos
Antes de começar, você precisará ter instalado:

Um navegador da Web compatível com a extensão MetaMask para interagir com o contrato inteligente na rede Ethereum.
Live-server como extensão no Visual Studio para correr o html

READ ME :

(A classe foi testada com ambos contratos a serem executados no remix com contas metamask e por sua vez a página executada localmente)

1 - Dar Compile e fazer Deploy do decentralized_finance.sol usando o https://remix.ethereum.org/
2 - Dar Compile e fazer Deploy do nft.sol usando o https://remix.ethereum.org/
3 - Copiar os endereços de cada contrato e meter no ficheiro main.js e trocar as linhas 4 e 5 pelos os endereços respetivos de cada contrato
4 - Executar o ficheiro html com o live Server




A função updateDexSwapRate ajusta a taxa de swap do token DEX com base no saldo do contrato de tokens DEX e ETH. Caso o contrato tenha mais DEX do que ETH, a taxa diminui 0,5%. 
Por outro lado, se houver mais ETH do que DEX, a taxa aumenta 0,5%. Isso garante que a taxa de swap equilibre dinamicamente a oferta e a demanda de DEX e ETH dentro do contrato.