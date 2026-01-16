/**
 * @author Grupo 10
 * @author Henrique Catarino - 56278
 * @author JoÃ£o OsÃ³rio - 56353
 * @author Vasco Maria - 56374
 */

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map.Entry;

public class TintolmarketServer {
	
	private static File LOGINS_FILE;
	private static File WALLETS_FILE;
	private static File WINES_FILE;
	private static File MSG_FILE;
	
	private static HashMap<String, String> LOGINS;
	private static HashMap<String, Integer> WALLETS;
	private static HashMap<String, Wine> WINES;
	private static HashMap<String, ArrayList<String>> MESSAGES;
	
	private static final String URL = "jdbc:sqlite:database.db";
    // Definir consultas SQL para autenticação e obtenção de senha
    private static final String QUERY_AUTHENTICATE = "SELECT password FROM users WHERE username = ?";

	
	
	public static void main(String[] args) throws IOException {
		int port = 12345;
		if (args.length != 0 ) {
			port = Integer.parseInt(args[0]);
		}
		LOGINS_FILE = new File("logins.txt");
		LOGINS_FILE.createNewFile();
		LOGINS = new HashMap<>();
		BufferedReader buffReader = new BufferedReader(new FileReader(LOGINS_FILE));
		String line;


		while((line = buffReader.readLine()) != null) {
			String[] lineSplit=line.split(":");
			//LOGINS.put(lineSplit[0], lineSplit[1]);
			System.out.println("ddd"+lineSplit[0]);
			authenticate(lineSplit[0], lineSplit[1]);
			

		}


		buffReader.close();
		WALLETS_FILE = new File("wallets.txt");
		WALLETS_FILE.createNewFile();
		WALLETS = new HashMap<>();
		buffReader = new BufferedReader(new FileReader(WALLETS_FILE));
		while((line = buffReader.readLine()) != null) {
			String[] lineSplit = line.split(":");
			WALLETS.put(lineSplit[0], Integer.parseInt(lineSplit[1]));
		}
		buffReader.close();
		WINES_FILE = new File("wines.txt");
		WINES_FILE.createNewFile();
		new File("./images").mkdir();
		WINES = new HashMap<>();
		buffReader = new BufferedReader(new FileReader(WINES_FILE));
		while((line = buffReader.readLine()) != null) {
			String[] lineSplit = line.split(";");
			String[] sectionSplit = lineSplit[0].split(":");
			Wine wine = new Wine(sectionSplit[0], new File(sectionSplit[1]), Double.parseDouble(sectionSplit[2]),
					Integer.parseInt(sectionSplit[3]));
			for (int i = 1; i < lineSplit.length; i++) {
				sectionSplit = lineSplit[i].split(":");
				wine.sellWine(sectionSplit[0], Integer.parseInt(sectionSplit[1]), Integer.parseInt(sectionSplit[2]));
			}
			WINES.put(wine.getName(), wine);
		}
		buffReader.close();
		MSG_FILE = new File("messages.txt");
		MSG_FILE.createNewFile();
		MESSAGES = new HashMap<>();
		buffReader = new BufferedReader(new FileReader(MSG_FILE));
		while((line = buffReader.readLine()) != null) {
			String[] lineSplit = line.split(";");
			ArrayList<String> messages = new ArrayList<>();
			for (int i = 1; i < lineSplit.length; i++) {
				messages.add(lineSplit[i]);
			}
			MESSAGES.put(lineSplit[0], messages);
		}
		buffReader.close();
		TintolmarketServer server = new TintolmarketServer();
		server.startServer(port);
	}

	@SuppressWarnings("resource")
	public void startServer(int port) {
		ServerSocket sSoc = null;
		try {
			sSoc = new ServerSocket(port);
		} catch (IOException e) {
			System.err.println(e.getMessage());
			System.exit(-1);
		}	
		while (true) {
			try {
				Socket inSoc = sSoc.accept();
				ServerThread newServerThread = new ServerThread(inSoc);
				newServerThread.start();
		    }
		    catch (IOException e) {
		        e.printStackTrace();
		    }
		}
	}
	
	private class ServerThread extends Thread {

		private Socket socket;

		ServerThread(Socket inSoc) {
			socket = inSoc;
		}
 
		public void run() {
			boolean stop = false;
			try {
				ObjectOutputStream outStream = new ObjectOutputStream(socket.getOutputStream());
				ObjectInputStream inStream = new ObjectInputStream(socket.getInputStream());
				String user = (String) inStream.readObject();
				String password = (String) inStream.readObject();
				if (!authenticate(user, password)) {
					stop = true;
					outStream.writeBoolean(false);
				}
				else {
					outStream.writeBoolean(true);
				}
				outStream.flush();
				while (!stop) {
					String command = (String) inStream.readObject();
					if (command.equals("add") || command.equals("a")) {
						String name = (String) inStream.readObject();
						if (WINES.containsKey(name)) {
							outStream.writeBoolean(false);
						}
						else {
							outStream.writeBoolean(true);
							outStream.flush();
							long size = inStream.readLong();
							FileOutputStream fileOut = new FileOutputStream("./images/" + name + ".jpg");
							byte[] buffer = new byte [1024];
							int bytes = 0;
							while(size > 0 && (bytes = inStream.read(buffer, 0,
									(int) Math.min(buffer.length, size))) != -1) {
								fileOut.write(buffer, 0, bytes);
								size -= bytes;
							}
							fileOut.close();
							boolean success = add(name, new File("./images/" + name + ".jpg"));
							outStream.writeBoolean(success);
						}
					}
					else if (command.equals("talk") || command.equals("t")) {
						boolean success = saveMessage(user, (String) inStream.readObject(),
								(String) inStream.readObject());
						outStream.writeBoolean(success);
					}
					else if (command.equals("read") || command.equals("r")) {
						String messages = getMessages(user);
						outStream.writeObject(messages);
					}
					outStream.flush();
				}
				outStream.close();
				inStream.close();
				socket.close();
			} catch (IOException | ClassNotFoundException e) {
				e.printStackTrace();
			}
		}
 
	}
	
	private static boolean  authenticate(String username, String password) {
        String url = "jdbc:sqlite:database.db";
        String sql = "INSERT INTO users(username, password) VALUES(?, ?)";

        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.executeUpdate();

            System.out.println("Usuário inserido com sucesso.");
			return true;
        } catch (SQLException e) {
            System.out.println("Erro ao inserir usuário: " + e.getMessage());
			return false;
        }
    }
	
	private synchronized boolean add(String wineName, File imagem) throws IOException {
		if (WINES.containsKey(wineName)) {
			return false ;
		}
		else {
			WINES.put(wineName, new Wine(wineName, imagem));
			BufferedWriter buffWriter = new BufferedWriter(new FileWriter(WINES_FILE, true));
			buffWriter.write(wineName + ":" + imagem.getPath() + ":0:0\n");
			buffWriter.close();
			return true;
		}
	}
	
	
	
	
	private synchronized boolean saveMessage(String user, String username, String message) throws IOException {
		if (LOGINS.get(username) == null) {
			return false;
		}
		ArrayList<String> messages = MESSAGES.get(username);
		if (messages == null) {
			messages = new ArrayList<>();
		}
		messages.add(user + ":" + message);
		MESSAGES.put(username, messages);
		StringBuilder lines = new StringBuilder();
		for (Entry<String, ArrayList<String>> entry : MESSAGES.entrySet()) {
			messages = entry.getValue();
			lines.append(entry.getKey());
			for (int i = 0; i < messages.size(); i++) {
				lines.append(";" + messages.get(i));
			}
			lines.append("\n");
		}
		BufferedWriter buffWriter = new BufferedWriter(new FileWriter(MSG_FILE));
		buffWriter.write(lines.toString());
		buffWriter.close();
		return true;
	}
	
	private synchronized String getMessages(String user) throws IOException {
		StringBuilder messages = new StringBuilder();
		BufferedReader buffReader = new BufferedReader(new FileReader(MSG_FILE));
		StringBuilder lines = new StringBuilder();
		String line;
		while ((line = buffReader.readLine()) != null) {
			if (line.split(";")[0].equals(user)) {
				ArrayList<String> messageList = MESSAGES.get(user);
				for (String msg : messageList) {
					String[] msgSplit = msg.split(":");
					messages.append("From: " + msgSplit[0] + "\n" + msgSplit[1] + "\n");
				}
			}
			else {
				lines.append(line + "\n");
			}
		}
		buffReader.close();
		BufferedWriter buffWriter = new BufferedWriter(new FileWriter(MSG_FILE));
		buffWriter.write(lines.toString());
		buffWriter.close();
		if (messages.toString().equals("")) {
			return "No Messages!\n";
		}
		else {
			return messages.toString();
		}
	}
	
}