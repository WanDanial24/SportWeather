package sportweather.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import sportweather.util.FileStore;
import sportweather.util.ServiceException;

/** Login / register. Users are stored in data/users.txt (id|username|hash). */
public class UserService {

	private static final String FILE = "users.txt";

	private List<String[]> loadUsers() throws ServiceException {

		List<String> defaults = Arrays.asList(
				"1|admin|" + hash("admin123"),
				"2|iqbal|" + hash("iqbal123"),
				"3|test|" + hash("test123"));

		List<String[]> users = new ArrayList<>();

		for (String line : FileStore.read(FILE, defaults)) {
			String[] p = line.split("\\|");
			if (p.length >= 3) {
				users.add(p);
			}
		}

		return users;
	}

	/** Returns user_id if login is valid, otherwise -1. */
	public int login(String username, String password)
			throws ServiceException {

		String hashed = hash(password);

		for (String[] u : loadUsers()) {
			if (u[1].equals(username) && u[2].equals(hashed)) {
				return Integer.parseInt(u[0]);
			}
		}

		return -1;
	}

	/** Returns true if registered, false if the username already exists. */
	public synchronized boolean register(String username, String password)
			throws ServiceException {

		List<String[]> users = loadUsers();
		int maxId = 0;

		for (String[] u : users) {
			if (u[1].equalsIgnoreCase(username)) {
				return false;
			}
			maxId = Math.max(maxId, Integer.parseInt(u[0]));
		}

		List<String> lines = new ArrayList<>();
		for (String[] u : users) {
			lines.add(String.join("|", u));
		}
		lines.add((maxId + 1) + "|" + FileStore.clean(username)
				+ "|" + hash(password));

		FileStore.write(FILE, lines);
		return true;
	}

	/** Returns user_id for a username, or -1 if not found. */
	public int getUserId(String username) throws ServiceException {

		for (String[] u : loadUsers()) {
			if (u[1].equals(username)) {
				return Integer.parseInt(u[0]);
			}
		}

		return -1;
	}

	// SHA-256 hex
	private String hash(String password) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] bytes = md.digest(
					password.getBytes(StandardCharsets.UTF_8));

			StringBuilder sb = new StringBuilder();
			for (byte b : bytes) {
				sb.append(String.format("%02x", b));
			}
			return sb.toString();

		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
