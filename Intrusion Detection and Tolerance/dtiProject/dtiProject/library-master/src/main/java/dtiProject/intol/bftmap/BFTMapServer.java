/**
 * BFT Map implementation (server side).
 *
 */
package dtiProject.intol.bftmap;

import bftsmart.tom.MessageContext;
import bftsmart.tom.ServiceReplica;
import bftsmart.tom.server.defaultservices.DefaultSingleRecoverable;
import dtiProject.intol.tokens.Coin;
import dtiProject.intol.tokens.NFT;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;
import java.io.*;

public class BFTMapServer<K, V> extends DefaultSingleRecoverable {
    private final Logger logger = LoggerFactory.getLogger("bftsmart");
    private final ServiceReplica replica;

    private TreeMap<Integer, List<Coin> > userCoinMap;
    private TreeMap<Integer, List<NFT>> userNFTMap;

    private TreeMap<Integer, Coin> serverCoins;
    private TreeMap<Integer, NFT> serverNFTs;
    private List<NFT> listNFTSInicial;
    private List <Coin> listCoinsInicial;
    private Coin defaultServerCoins = new Coin(1,1001,50); //just a test inicial coin can be ignored
    private NFT defaultServerNFT = new NFT(1, 1001, "c00lM0nk3y", "www.rhcr68837.ru", 3); //just a test inicial nft can be ignored
    private int nServerCoins = 1 ;
    private int nServerNft = 1 ;

    //The constructor passes the id of the server to the super class
    public BFTMapServer(int id) {
        replica = new ServiceReplica(id, this, this);

        userCoinMap = new TreeMap<>();
        serverCoins = new TreeMap<>();
        serverCoins.put(nServerCoins, defaultServerCoins);
        List<Coin> listCoinsDoInicial = new ArrayList<>();
        listCoinsDoInicial.add(defaultServerCoins);
        userCoinMap.put(1001, listCoinsDoInicial);
        listCoinsInicial = new ArrayList<>();

        
        userNFTMap = new TreeMap<>();
        serverNFTs = new TreeMap<>();
        serverNFTs.put(nServerNft, defaultServerNFT);

        listNFTSInicial = new ArrayList<>();
        //listNFTSInicial.add(defaultServerNFT);
        userNFTMap.put(1001, listNFTSInicial);
        
    }

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Use: java BFTMapServer <server id>");
            System.exit(-1);
        }
        new BFTMapServer<Integer, String>(Integer.parseInt(args[0]));
    }


     // Retorna as moedas de um usuário
    private List<Coin> myCoins(int ownerId) {
        return getUserCoins(ownerId);
    }

        // Retorna as moedas associadas a um usuário
    private List<Coin> getUserCoins(int ownerId) {
        return userCoinMap.getOrDefault(ownerId, new ArrayList<>());
    }

    public static void verificarEAdicionar(int n, TreeMap<Integer, List<Coin>> u) {
        if (!u.containsKey(n)) {
            u.put(n, new ArrayList<>());
        }
    }
 
    @Override
    public byte[] appExecuteOrdered(byte[] command, MessageContext msgCtx) {
        try {
            BFTMapMessage<K,V> response = new BFTMapMessage<>();
            BFTMapMessage<K,V> request = BFTMapMessage.fromBytes(command);


            BFTMapRequestType cmd = request.getType();

            logger.info("Ordered execution of a {} request from {}", cmd, msgCtx.getSender());

            switch (cmd) {
                //write operations on the map
                case MINT_COIN:

                    if((Integer) request.getKey() <3 && (Integer)request.getKey() >0){ //garante que tem permisão para dar mint pensei nesta hipotese , mas falar com henrique
                        nServerCoins++;
                        Float valor = Float.parseFloat((String)request.getValue());
                        Coin newCoinMint = new Coin(nServerCoins,(Integer) request.getKey(),valor);
                        serverCoins.put(nServerCoins,newCoinMint);
                        List<Coin> listCoinsUser = userCoinMap.getOrDefault((Integer) request.getKey(), new ArrayList<>());
                        listCoinsUser.add(newCoinMint);
                        userCoinMap.put((Integer) request.getKey(),listCoinsUser);
                        String res = String.valueOf(nServerCoins);
                        response.setValue(res);

                    }
                    else{
                        //Nao tem permisao para dar mint pq id maior ou igual a 3 
                        response.setValue("-1");
                    }
                    
                    return BFTMapMessage.toBytes(response);

                case MINT_NFT:
                    if((Integer) request.getKey() < 3 && (Integer)request.getKey() >0){ 
                        nServerNft++;

                        String details = (String) request.getValue(); 
                        String[] parts = details.split(":", 3); 

                        if (parts.length < 3) {
                            logger.error("Invalid NFT details format");
                            return new byte[0]; 
                        }

                        float value;
                        try {
                            value = Float.parseFloat(parts[0]);
                        } catch (NumberFormatException e) {
                            logger.error("Invalid NFT value format", e);
                            return new byte[0]; 
                        }

                        String name = parts[1];
                        String uri = parts[2];

                        NFT newNftMint = new NFT(nServerNft, (Integer) request.getKey(), name, uri, value);
                        listNFTSInicial.add(newNftMint);
                        serverNFTs.put(nServerNft, newNftMint);
                        List<NFT> listNFTsUser = userNFTMap.getOrDefault((Integer) request.getKey(), new ArrayList<>());
                        listNFTsUser.add(newNftMint);
                        userNFTMap.put((Integer) request.getKey(),listNFTsUser);
                        String res = String.valueOf(nServerNft);
                        response.setValue(res);

                    }
                    else{
                        //Nao tem permisao para dar mint pq id maior ou igual a 3 
                        response.setValue("-1");
                    }
                    return BFTMapMessage.toBytes(response);

                case SPEND_COINS:
                    String req = (String)request.getValue();
                    String reqArray [] = req.split(",");
                    int coinsIDs [] = stringArrayToIntArray(reqArray);
                    int idRecetor = Integer.parseInt(reqArray[reqArray.length -2]);
                    float valor =  Float.parseFloat(reqArray[reqArray.length -1]);
                    List<Coin> coinsUser = userCoinMap.get((Integer)request.getKey());
                    String resposta;
                    List<Coin> coinsToSpend= getMoedasIguais(coinsUser,coinsIDs);

                    if(coinsToSpend.size()==0){
                        response.setValue("-1");//Nao tem essas coins
                    }

                    float valueTest= 0;
                    for (Coin coin : coinsToSpend) {
                        valueTest+=coin.getValue();
                    }

                    if(valueTest<valor){
                        response.setValue("-1" );//"Nao tem essas valor suficiente"
                    }
                    else{
                        float valorColocar = valueTest - valor;
                        for (Coin coin : coinsToSpend) {
                            userCoinMap.get((Integer)request.getKey()).remove(coin);
                        }


                        if(valorColocar > 0){
                            nServerCoins++;
                            userCoinMap.get((Integer)request.getKey()).add(new Coin(nServerCoins,(Integer) request.getKey(), valorColocar));
                            verificarEAdicionar(idRecetor,userCoinMap);
                            nServerCoins++;
                            userCoinMap.get(idRecetor).add(new Coin(nServerCoins,idRecetor, valor));
                            int coinEmissorID = nServerCoins -1;
                            resposta= "ID of the new coin and it's corresponding value: ["+ coinEmissorID +","+valorColocar +"]";
                            response.setValue(resposta);
                        }else{
                            verificarEAdicionar(idRecetor,userCoinMap);
                            nServerCoins++;
                            userCoinMap.get(idRecetor).add(new Coin(nServerCoins,idRecetor, valor));
                            resposta= "0";
                            response.setValue(resposta);
                        }

                    }
                    return BFTMapMessage.toBytes(response);

                case SET_NFT_PRICE:
                    if((Integer) request.getKey() < 3 && (Integer)request.getKey() >0){

                        String details = (String) request.getValue(); 
                        String[] parts = details.split(":", 4);

                        if (parts.length < 4) {
                            logger.error("Invalid SET_NFT_PRICE details format");
                            return new byte[0]; 
                        }

                        int nftId;
                        float newPrice;

                        try {
                            nftId = Integer.parseInt(parts[0]);
                        } catch (NumberFormatException e) {
                            logger.error("Invalid format for NFT ID or new price", e);
                            return new byte[0]; 
                        }

                        try {
                            newPrice = Float.parseFloat(parts[3]); 
                        } catch (NumberFormatException e) {
                            logger.error("Invalid format for NFT ID or new price", e);
                            return new byte[0]; 
                        }

                        String name = parts[1];
                        String uri = parts[2];

                        List<NFT> listNFTsUser = userNFTMap.getOrDefault((Integer) request.getKey(), new ArrayList<>());

                        NFT nftToUpdate = null;
                        for (NFT nft : listNFTsUser) {
                            if (nft.getId() == nftId) {
                                nftToUpdate = nft;
                                break;
                            }
                        }

                        if (nftToUpdate == null) {
                            response.setValue("-1"); // NFT not found
                            return BFTMapMessage.toBytes(response);
                        }

                        if (!nftToUpdate.getName().equals(name) || !nftToUpdate.getUri().equals(uri)) {
                            response.setValue("-1"); // Name or URI mismatch
                            return BFTMapMessage.toBytes(response);
                        }

                        listNFTSInicial.remove(nftToUpdate);
                        nftToUpdate.setValue(newPrice);
                        
                        userNFTMap.put((Integer) request.getKey(), listNFTsUser);

                        listNFTSInicial.add(nftToUpdate);                  

                        String res = String.valueOf(nftToUpdate.getId());
                        response.setValue(res);
                                       
                    }
                    else{
                        //Nao tem permisao para dar mint pq id maior ou igual a 3 
                        response.setValue("-3");
                    }
                    return BFTMapMessage.toBytes(response);

                case BUY_NFT:

                    String buyDetails = (String) request.getValue(); 
                    String[] parts = buyDetails.split(",", 2);
                    int buyerId = (Integer) request.getKey(); 

                    if (parts.length < 2) {
                        logger.error("Invalid BUY_NFT request format.");
                        response.setValue("-1"); // Invalid request format
                        return BFTMapMessage.toBytes(response);
                    }

                    int nftId = Integer.parseInt(parts[0]);
                    List<Integer> coinIds = Arrays.stream(parts[1].split(",")).map(Integer::parseInt)
                                                .collect(Collectors.toList());

                    NFT nft = serverNFTs.get(nftId); 
                    if (nft == null) {
                        response.setValue("-1"); // NFT not found
                        return BFTMapMessage.toBytes(response);
                    }

                    int originalOwner = nft.getOwner();
                    listNFTSInicial.remove(nft);

                    float totalCoinsValue = 0;
                    for (int coinId : coinIds) {
                        Coin coin = serverCoins.get(coinId);
                        if (coin == null || coin.getOwner() != buyerId) {
                            response.setValue("-1"); // Coin not found or not owned by the buyer
                            return BFTMapMessage.toBytes(response);
                        }
                        totalCoinsValue += coin.getValue();
                    }

                    if (totalCoinsValue < nft.getValue()) {
                        response.setValue("-1"); // Insufficient funds
                        return BFTMapMessage.toBytes(response);
                    }

                    
                    coinIds.forEach(coinId -> {
                        serverCoins.remove(coinId);
                        userCoinMap.get(buyerId).removeIf(coin -> coin.getId() == coinId);
                    });

                    
                    nft.setOwner(buyerId);
                    serverNFTs.put(nft.getId(), nft); 
                    listNFTSInicial.add(nft);
                    nServerCoins++;

                    
                    Coin sellerCoin = new Coin(nServerCoins, originalOwner, nft.getValue());
                    serverCoins.put(sellerCoin.getId(), sellerCoin);

                    userCoinMap.computeIfAbsent(originalOwner, k -> new ArrayList<>()).add(sellerCoin);

                    Integer changeCoinId = null;                  

                    if (totalCoinsValue > nft.getValue()) {
                        nServerCoins++;
                        float remainingValue = totalCoinsValue - nft.getValue();
                        Coin changeCoin = new Coin(nServerCoins, buyerId, remainingValue);
                        serverCoins.put(changeCoin.getId(), changeCoin);
                        userCoinMap.computeIfAbsent(buyerId, k -> new ArrayList<>()).add(changeCoin);
                        changeCoinId = changeCoin.getId(); 
                    }
                    
                    
                    userNFTMap.computeIfAbsent(originalOwner, k -> new ArrayList<>()).remove(nft);
                    userNFTMap.computeIfAbsent(buyerId, k -> new ArrayList<>()).add(nft);
                    String res = "Foi criada uma nova coin com id " + String.valueOf(changeCoinId) + " e valor "
                     + (totalCoinsValue - nft.getValue());

                    // Prepare the response
                    response.setValue(changeCoinId != null ? res : "0");
                    return BFTMapMessage.toBytes(response);
           }
           

        }catch (IOException | ClassNotFoundException ex) {
            logger.error("Failed to process ordered request", ex);
            return new byte[0];
        }
        return null;
    }

    public static List<Coin> getMoedasIguais(List<Coin> moedas, int[] segundoArray) {
        List<Coin> moedasIguais = new ArrayList<>();
        for (Coin coin : moedas) {
            for (int num : segundoArray) {
                if (coin.getId() == num) {
                    moedasIguais.add(coin);
                }
            }
        }
        return moedasIguais;
    }

    public static int[] stringArrayToIntArray(String[] stringArray) {
        int[] intArray = new int[stringArray.length-2];
        for (int i = 0; i < stringArray.length-2; i++) {
            intArray[i] = Integer.parseInt(stringArray[i]);
        }
        return intArray;
    }

    @Override
    public byte[] appExecuteUnordered(byte[] command, MessageContext msgCtx) {
        try {
            BFTMapMessage<K,V> response = new BFTMapMessage<>();
            BFTMapMessage<K,V> request = BFTMapMessage.fromBytes(command);
            BFTMapRequestType cmd = request.getType();

            logger.info("Unordered execution of a {} request from {}", cmd, msgCtx.getSender());

            switch (cmd) {
                //read operations on the map
                case MY_COINS:
                    List<Coin> coins = userCoinMap.get(request.getKey());

                    if (coins != null) {

                        String ret = coinsToString(coins);
                        response.setValue(ret);
                    }

                    return BFTMapMessage.toBytes(response);
                
                case MY_NFTS:
                    List<NFT> nfts = userNFTMap.get(request.getKey());

                    if (nfts != null) {

                        String ret = nftsToString(nfts);
                        response.setValue(ret);
                    }

                    return BFTMapMessage.toBytes(response);

                case SEARCH_NFT:
                    List<NFT> tempNFT = new ArrayList<>();
                    String nName = (String)request.getKey();

                        if (listNFTSInicial.isEmpty() ){
                            response.setValue("-5"); // NFT list is not found
                            return BFTMapMessage.toBytes(response);
                        }
                        for (NFT nft : listNFTSInicial){
                            if (nft.getName().equals(nName)){
                                tempNFT.add(nft);
                        }
                    }

                    String ret =nftsToString(tempNFT);
                    response.setValue(ret);
                    return BFTMapMessage.toBytes(response);
                
            }
        } catch (IOException | ClassNotFoundException ex) {
            logger.error("Failed to process unordered request", ex);
            return new byte[0];
        }
        return null;
    }
    
    private static String coinsToString(List<Coin> coins) {
        StringBuilder result = new StringBuilder();
        for (Coin coin : coins) {
            result.append("id: ").append(coin.getId()).append(" valor: ").append(coin.getValue()).append("\n");
        }
        return result.toString();
    }

    private static String nftsToString(List<NFT> nfts) {
        StringBuilder result = new StringBuilder();
        for (NFT nft : nfts) {
            result.append("id:").append(nft.getId()).append(" name: ").append(nft.getName()).append(" URI:").
            append(nft.getUri()).append(" valor: ").append(nft.getValue()).append("\n");
        }
        return result.toString();
    }

    private static int[] stringArrayToIntArrayBuy(String[] stringArray) {
        int[] intArray = new int[stringArray.length-1];
        for (int i = 1; i < stringArray.length; i++) {
            intArray[i] = Integer.parseInt(stringArray[i]);
        }
        return intArray;
    }

    @Override
    public byte[] getSnapshot() {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             ObjectOutput out = new ObjectOutputStream(bos)) {
            out.writeObject(userCoinMap);
            out.flush();
            bos.flush();
            return bos.toByteArray();
        } catch (IOException ex) {
            ex.printStackTrace(); //debug instruction
            return new byte[0];
        }
    }

    @Override
    public void installSnapshot(byte[] state) {
        try (ByteArrayInputStream bis = new ByteArrayInputStream(state);
             ObjectInput in = new ObjectInputStream(bis)) {
             userCoinMap = (TreeMap<Integer, List<Coin>>) in.readObject();
        } catch (ClassNotFoundException | IOException ex) {
            ex.printStackTrace(); //debug instruction
        }
    }


}
