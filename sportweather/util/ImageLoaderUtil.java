package sportweather.util;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;

/**
 * Utility class to load and scale images for Facilities and Equipment screens.
 * Supports relative workspace paths, classpath resources, absolute file paths,
 * and generates a clean fallback graphic when an image is unavailable.
 */
public class ImageLoaderUtil {

	public static ImageIcon loadScaledImage(String imagePath, int width, int height, String fallbackTitle) {
		Image source = null;

		if (imagePath != null && !imagePath.trim().isEmpty()) {
			String trimmed = imagePath.trim();

			// 1. Try direct file path (absolute or relative to project root)
			File file = new File(trimmed);
			if (file.exists() && file.isFile()) {
				source = new ImageIcon(file.getAbsolutePath()).getImage();
			}

			// 2. Try inside src/ folder (in case teammate places files under src/ in Eclipse)
			if (source == null) {
				File srcFile = new File("src" + File.separator + trimmed);
				if (srcFile.exists() && srcFile.isFile()) {
					source = new ImageIcon(srcFile.getAbsolutePath()).getImage();
				}
			}

			// 3. Try classpath resource
			if (source == null) {
				String resourcePath = trimmed.startsWith("/") ? trimmed : "/" + trimmed.replace("\\", "/");
				URL resourceUrl = ImageLoaderUtil.class.getResource(resourcePath);
				if (resourceUrl != null) {
					source = new ImageIcon(resourceUrl).getImage();
				}
			}
		}

		if (source != null && source.getWidth(null) > 0 && source.getHeight(null) > 0) {
			Image scaled = source.getScaledInstance(width, height, Image.SCALE_SMOOTH);
			return new ImageIcon(scaled);
		}

		return createPlaceholderIcon(width, height, fallbackTitle);
	}

	private static ImageIcon createPlaceholderIcon(int width, int height, String title) {
		BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = img.createGraphics();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		GradientPaint gp = new GradientPaint(0, 0, new Color(36, 99, 179), width, height, new Color(18, 52, 102));
		g2.setPaint(gp);
		g2.fillRoundRect(0, 0, width, height, 18, 18);

		g2.setColor(new Color(255, 255, 255, 220));
		g2.setFont(new Font("Arial", Font.BOLD, 16));
		String label = (title != null && !title.trim().isEmpty()) ? title.trim() : "SportWeather";
		FontMetrics fm = g2.getFontMetrics();
		int textWidth = fm.stringWidth(label);
		if (textWidth > width - 20) {
			label = label.substring(0, Math.min(label.length(), 18)) + "...";
			textWidth = fm.stringWidth(label);
		}
		g2.drawString(label, (width - textWidth) / 2, height / 2 + 5);

		g2.dispose();
		return new ImageIcon(img);
	}
}
