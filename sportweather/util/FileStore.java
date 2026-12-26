package sportweather.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Very small text-file storage (no database).
 * Files live in the "data" folder inside the project folder.
 * One record per line, fields separated by '|'.
 * If a file does not exist yet it is created with default lines.
 * To reset all data, just delete the "data" folder.
 */
public class FileStore {

	private static final Path DIR =
			Paths.get(System.getProperty("user.dir"), "data");

	private FileStore() {
	}

	public static synchronized List<String> read(String fileName,
			List<String> defaults) throws ServiceException {

		Path file = DIR.resolve(fileName);

		try {
			if (!Files.exists(file)) {
				Files.createDirectories(DIR);
				Files.write(file, defaults, StandardCharsets.UTF_8);
			}

			List<String> lines = new ArrayList<>();
			for (String line : Files.readAllLines(file,
					StandardCharsets.UTF_8)) {
				if (!line.trim().isEmpty()) {
					lines.add(line);
				}
			}
			return lines;

		} catch (IOException e) {
			throw new ServiceException(
					"Cannot read file " + file + ": " + e.getMessage(), e);
		}
	}

	public static synchronized void write(String fileName,
			List<String> lines) throws ServiceException {

		Path file = DIR.resolve(fileName);

		try {
			Files.createDirectories(DIR);
			Files.write(file, lines, StandardCharsets.UTF_8);

		} catch (IOException e) {
			throw new ServiceException(
					"Cannot write file " + file + ": " + e.getMessage(), e);
		}
	}

	/** Makes sure text never contains the field separator or line breaks. */
	public static String clean(String text) {
		return text.replace('|', '/').replace('\n', ' ').replace('\r', ' ')
				.trim();
	}
}
