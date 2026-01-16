/**
 * BFT Map implementation (interactive client).
 *
 */
package dtiProject.intol.bftmap;

import java.io.Console;
import java.io.IOException;

public class BFTMapInteractiveClient {

    public static void main(String[] args) throws IOException {
        int clientId = (args.length > 0) ? Integer.parseInt(args[0]) : 1001;
        BFTMap<Integer, String> bftMap = new BFTMap<>(clientId);

        Console console = System.console();
        
        System.out.println("\nCommands your id: " + clientId + "\n");
        System.out.println("\tMY_COINS: : Get the ids and values of the coins");
        System.out.println("\tMINT: Creats a coin and returns the id of the newly created coin");
        System.out.println("\tSPEND: Transfers coin(s) from one client to another");
        System.out.println("\tMY_NFTS: Lists the id, name, URI, and value of the NFTs the issuer possesses.");
        System.out.println("\tMINT_NFT: Creates an NFT for the issuer with the name and uri specified. ");
        System.out.println("\tSET_NFT_PRICE: change the price of a given NFT owned by the issuer to a new value");
        System.out.println("\tSEARCH_NFT: List the id, name, URI, and value of the NFTs whose the name contains the provided text");
        System.out.println("\tBUY_NFT: Buys one nft from 1 user to another using coins as paying method");

        while (true) {
            String cmd = console.readLine("\n  > ");

            if (cmd.equalsIgnoreCase("MINT")) {

                float value;
                try {
                    value = Float.parseFloat(console.readLine("Insert value of the coin to create: "));
                } catch (NumberFormatException e) {
                    System.out.println("\t Is supposed to be an float!\n");
                    continue;
                }
                String s=Float.toString(value);  
                
                String resultado = bftMap.mint(clientId, s);

                int id =Integer.parseInt(resultado);
                if(id <0 ){
                    System.out.println("Id of the minted coin is : " + id);
                }

                System.out.println("\nkey-value pair added to the map\n"); //editar


            } else if (cmd.equalsIgnoreCase("MINT_NFT")) {
                String name;
                String URI;
                float value;

                try {
                    value = Float.parseFloat(console.readLine("Insert the nft value to be created: "));
                } catch (NumberFormatException e) {
                    System.out.println("\t Value is supposed to be a float!\n");
                    continue;
                }
                String s = Float.toString(value);

                
                do {
                    URI = console.readLine("Enter NFT URI: ");
                    if (URI.isEmpty()) {
                        System.out.println("\t URI cannot be empty. Please enter a valid URI.");
                    }
                } while (URI.isEmpty());

                
                do {
                    name = console.readLine("Enter NFT name: ");
                    if (name.isEmpty()) {
                        System.out.println("\t Name cannot be empty. Please enter a valid name.");
                    }
                } while (name.isEmpty());

                
                String nftDetails = s + ":" + name + ":" + URI;

                
                String resultado = bftMap.mint_NFT(clientId, nftDetails);

                int id = Integer.parseInt(resultado);
                if (id < 0) {
                    System.out.println("An error occurred. ID received: " + id);
                } else {
                    System.out.println("NFT successfully minted with ID: " + id);
                }
                
            } else if (cmd.equalsIgnoreCase("SET_NFT_PRICE")) {
                int id_in;
                String URI;
                String name;
                float newValue;
                
                try {
                    id_in = Integer.parseInt(console.readLine("Enter the existing NFT id, name, uri and new Value one at the time: "));
                } catch (NumberFormatException e) {
                    System.out.println("\t Value is supposed to be a integer!\n");
                    continue;
                }

                String s = Integer.toString(id_in);

                do {
                    name = console.readLine("name: ");
                    if (name.isEmpty()) {
                        System.out.println("\t Name cannot be empty. Please enter a valid name.");
                    }
                } while (name.isEmpty());

                
                do {
                    URI = console.readLine("URI: ");
                    if (URI.isEmpty()) {
                        System.out.println("\t URI cannot be empty. Please enter a valid URI.");
                    }
                } while (URI.isEmpty());

                try {
                    newValue = Float.parseFloat(console.readLine("Insert the nft new value to be replaced: "));
                } catch (NumberFormatException e) {
                    System.out.println("\t Value is supposed to be a float!\n");
                    continue;
                }
                String s2 = Float.toString(newValue);

                String nftDetails2 = s + ":" + name + ":" + URI + ":" + s2;

                
                String resultado = bftMap.set_NFT_price(clientId, nftDetails2);

                int id = Integer.parseInt(resultado);
                if (id < 0) {
                    System.out.println("An error occurred. ID received: " + id);
                } else {
                    System.out.println("Value of NFT with ID:" + id + "changed succesfully");
                }
               
            } else if (cmd.equalsIgnoreCase("SPEND")) {

                System.out.println("\t Insert the id's of the different coins you might want to use. ex: 3,5,1 \n");
                String sIds = console.readLine("Ids: ");
                
                int ids[] = splitNumbers(sIds);

                System.out.println("\t Insert the receiver \n");
                int receiver = Integer.parseInt(console.readLine());

                System.out.println("\t Insert the value to be transfered \n");
                float value = Float.parseFloat(console.readLine("Insert value of the coin to create: "));

                String send = arrayParaString(ids) + ","+ receiver +","+value;

                String resultado = bftMap.spend(clientId, send);
                System.out.println(resultado);

            } else if (cmd.equalsIgnoreCase("MY_COINS")) {
                //invokes the op on the servers
                String value = bftMap.get(clientId);

                System.out.println("\n Your ID associated with " + clientId + "\n Your coins: " + value + "\n");

            } else if (cmd.equalsIgnoreCase("MY_NFTS")) {
                String value = bftMap.get_NFT(clientId);
                System.out.println("\n Your ID associated with " + clientId + "\n Your NFTS: " + value + "\n");
                
            } else if (cmd.equalsIgnoreCase("SEARCH_NFT")) {
                
                String name;
                do {
                    name = console.readLine("name: ");
                    if (name.isEmpty()) {
                        System.out.println("\t Name cannot be empty. Please enter a valid name.");
                    }
                } while (name.isEmpty());

                String Value = bftMap.get_name(name);
                System.out.println("\n Here are all nfts with the name " + name + "\n" + Value + "\n" );
                
            } else if (cmd.equalsIgnoreCase("BUY_NFT")) {
                int idNft;

                System.out.println("\t Insert the id of the nft you want to buy \n");

                try {
                    idNft = Integer.parseInt(console.readLine("id: "));
                } catch (NumberFormatException e) {
                    System.out.println("\t Value is supposed to be a integer!\n");
                    continue;
                }

                System.out.println("\t Insert the id's of the different coins you might want to use. ex: 3,5,1 \n");
                String sIds = console.readLine("Ids: ");
                int idsCoins[] = splitNumbers(sIds);
                
                String send = idNft + ","+arrayParaString(idsCoins);
                String resultado = bftMap.buyNft(clientId, send);//t amal por causa do type
                System.out.println(resultado);
                
            } else {
                System.out.println("\tInvalid command :P\n");
            }
        }
    }

    public static int[] splitNumbers(String input) {
        String[] parts = input.split(",");
        int[] numbers = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            numbers[i] = Integer.parseInt(parts[i]);
        }
        return numbers;
    }

    public static String arrayParaString(int[] array) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < array.length; i++) {
            sb.append(array[i]);
            if (i < array.length - 1) {
                sb.append(",");
            }
        }
        return sb.toString();
    }

}
