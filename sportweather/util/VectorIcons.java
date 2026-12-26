package sportweather.util;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/**
 * Minimalist single-weight geometric vector icons drawn via Graphics2D.
 * Ensures a unified icon grammar (1.6px stroke, round caps/joins, no mixed emoji).
 */
public final class VectorIcons {

	public enum Type {
		BRAND_MARK,
		WEATHER,
		RECOMMEND,
		FACILITIES,
		EQUIPMENT,
		PLANNER,
		BOOKINGS,
		LOGOUT,
		SEARCH,
		PLUS,
		EDIT,
		TRASH,
		REFRESH,
		DOWNLOAD,
		ARROW_LEFT,
		ALERT_HEAT,
		ALERT_RAIN,
		ALERT_UV,
		ALERT_WIND,
		CHECK_CIRCLE,
		USER,
		CHEVRON_DOWN,
		BELL
	}

	private VectorIcons() {
	}

	public static Icon of(Type type, int size, Color color) {
		return of(type, size, color, 1.7f);
	}

	public static Icon of(Type type, int size, Color color, float strokeWidth) {
		return new Icon() {
			@Override
			public void paintIcon(Component c, Graphics g, int x, int y) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
				g2.translate(x, y);
				float s = size / 24.0f;
				g2.scale(s, s);
				g2.setColor(color);
				g2.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				draw(g2, type, color);
				g2.dispose();
			}

			@Override
			public int getIconWidth() {
				return size;
			}

			@Override
			public int getIconHeight() {
				return size;
			}
		};
	}

	private static void draw(Graphics2D g, Type type, Color color) {
		switch (type) {
			case BRAND_MARK:
				// Clean sun arc + wind/horizon wave
				g.draw(new Arc2D.Double(6, 5, 12, 12, 10, 160, Arc2D.OPEN));
				g.draw(new Line2D.Double(12, 2.2, 12, 4));
				g.draw(new Line2D.Double(4.8, 5.2, 6.1, 6.5));
				g.draw(new Line2D.Double(19.2, 5.2, 17.9, 6.5));
				Path2D w1 = new Path2D.Double();
				w1.moveTo(3, 14.2);
				w1.curveTo(7, 11.4, 11, 17, 15.5, 14.2);
				w1.curveTo(18, 12.6, 19.6, 13, 21, 13.8);
				g.draw(w1);
				Path2D w2 = new Path2D.Double();
				w2.moveTo(5, 18.6);
				w2.curveTo(9, 16.4, 12.5, 20.6, 19, 18.2);
				g.draw(w2);
				break;

			case WEATHER:
				// Sun + cloud outline
				g.draw(new Arc2D.Double(11.5, 4, 7.5, 7.5, -25, 230, Arc2D.OPEN));
				g.draw(new Line2D.Double(15.25, 1.8, 15.25, 3));
				g.draw(new Line2D.Double(20.5, 7.5, 21.6, 7.5));
				g.draw(new Line2D.Double(19.2, 3.6, 20.1, 2.7));
				Path2D cloud = new Path2D.Double();
				cloud.moveTo(6.5, 18.5);
				cloud.lineTo(16.5, 18.5);
				cloud.curveTo(19.5, 18.5, 19.5, 13.2, 16.2, 13.2);
				cloud.curveTo(15.8, 9.2, 9.5, 8.8, 8.6, 12.7);
				cloud.curveTo(4.2, 12.4, 3.2, 18.5, 6.5, 18.5);
				g.draw(cloud);
				break;

			case RECOMMEND:
				// Activity pulse / bolt inside circle
				g.draw(new Ellipse2D.Double(2.8, 2.8, 18.4, 18.4));
				Path2D bolt = new Path2D.Double();
				bolt.moveTo(13, 6.8);
				bolt.lineTo(8.6, 12.6);
				bolt.lineTo(12, 12.6);
				bolt.lineTo(11, 17.2);
				bolt.lineTo(15.4, 11.4);
				bolt.lineTo(12, 11.4);
				bolt.closePath();
				g.draw(bolt);
				break;

			case FACILITIES:
				// Minimalist court / venue floorplan
				g.draw(new RoundRectangle2D.Double(3, 5, 18, 14, 2.5, 2.5));
				g.draw(new Line2D.Double(12, 5, 12, 19));
				g.draw(new Ellipse2D.Double(9.2, 9.2, 5.6, 5.6));
				g.draw(new Line2D.Double(3, 9, 5.8, 9));
				g.draw(new Line2D.Double(5.8, 9, 5.8, 15));
				g.draw(new Line2D.Double(3, 15, 5.8, 15));
				g.draw(new Line2D.Double(21, 9, 18.2, 9));
				g.draw(new Line2D.Double(18.2, 9, 18.2, 15));
				g.draw(new Line2D.Double(21, 15, 18.2, 15));
				break;

			case EQUIPMENT:
				// Minimalist badminton/tennis racket
				AffineTransform old = g.getTransform();
				g.rotate(Math.toRadians(45), 12, 12);
				g.draw(new Ellipse2D.Double(7.2, 2.8, 9.6, 12.2));
				g.draw(new Line2D.Double(12, 15, 12, 21.2));
				g.draw(new Line2D.Double(10.6, 21.2, 13.4, 21.2));
				g.draw(new Line2D.Double(9.8, 4.4, 9.8, 13.4));
				g.draw(new Line2D.Double(14.2, 4.4, 14.2, 13.4));
				g.draw(new Line2D.Double(7.8, 8.9, 16.2, 8.9));
				g.setTransform(old);
				break;

			case PLANNER:
				// Clock with highlight arc
				g.draw(new Ellipse2D.Double(3, 3, 18, 18));
				g.draw(new Line2D.Double(12, 7.2, 12, 12.2));
				g.draw(new Line2D.Double(12, 12.2, 15.6, 14.4));
				break;

			case BOOKINGS:
				// Calendar grid
				g.draw(new RoundRectangle2D.Double(3.5, 5, 17, 15.5, 2.5, 2.5));
				g.draw(new Line2D.Double(3.5, 9.6, 20.5, 9.6));
				g.draw(new Line2D.Double(8, 3, 8, 6.4));
				g.draw(new Line2D.Double(16, 3, 16, 6.4));
				g.fill(new Ellipse2D.Double(7.3, 12.8, 2.2, 2.2));
				g.fill(new Ellipse2D.Double(11.1, 12.8, 2.2, 2.2));
				g.fill(new Ellipse2D.Double(14.9, 12.8, 2.2, 2.2));
				break;

			case LOGOUT:
				g.draw(new Line2D.Double(9, 4, 5.5, 4));
				g.draw(new Arc2D.Double(3.5, 4, 4, 4, 90, 90, Arc2D.OPEN));
				g.draw(new Line2D.Double(3.5, 6, 3.5, 18));
				g.draw(new Arc2D.Double(3.5, 16, 4, 4, 180, 90, Arc2D.OPEN));
				g.draw(new Line2D.Double(5.5, 20, 9, 20));
				g.draw(new Line2D.Double(10, 12, 20, 12));
				g.draw(new Line2D.Double(16.2, 8.2, 20, 12));
				g.draw(new Line2D.Double(16.2, 15.8, 20, 12));
				break;

			case SEARCH:
				g.draw(new Ellipse2D.Double(4, 4, 12.5, 12.5));
				g.draw(new Line2D.Double(15.1, 15.1, 20.2, 20.2));
				break;

			case PLUS:
				g.draw(new Line2D.Double(12, 5, 12, 19));
				g.draw(new Line2D.Double(5, 12, 19, 12));
				break;

			case EDIT:
				Path2D pen = new Path2D.Double();
				pen.moveTo(4, 20);
				pen.lineTo(5.2, 15.2);
				pen.lineTo(16.4, 4);
				pen.lineTo(20, 7.6);
				pen.lineTo(8.8, 18.8);
				pen.closePath();
				g.draw(pen);
				g.draw(new Line2D.Double(14.2, 6.2, 17.8, 9.8));
				break;

			case TRASH:
				g.draw(new Line2D.Double(4.5, 6.5, 19.5, 6.5));
				g.draw(new Line2D.Double(9, 6.5, 9, 4));
				g.draw(new Line2D.Double(9, 4, 15, 4));
				g.draw(new Line2D.Double(15, 4, 15, 6.5));
				g.draw(new Line2D.Double(6.5, 6.5, 7.6, 19.8));
				g.draw(new Line2D.Double(17.5, 6.5, 16.4, 19.8));
				g.draw(new Line2D.Double(7.6, 19.8, 16.4, 19.8));
				g.draw(new Line2D.Double(10.5, 10.5, 10.8, 16));
				g.draw(new Line2D.Double(13.5, 10.5, 13.2, 16));
				break;

			case REFRESH:
				g.draw(new Arc2D.Double(4, 4, 16, 16, 40, 290, Arc2D.OPEN));
				g.draw(new Line2D.Double(16.5, 4, 17.4, 8.2));
				g.draw(new Line2D.Double(13.4, 7.4, 17.4, 8.2));
				break;

			case DOWNLOAD:
				g.draw(new Line2D.Double(12, 4, 12, 15));
				g.draw(new Line2D.Double(7.5, 10.8, 12, 15.2));
				g.draw(new Line2D.Double(16.5, 10.8, 12, 15.2));
				g.draw(new Line2D.Double(4.5, 18.8, 19.5, 18.8));
				break;

			case ARROW_LEFT:
				g.draw(new Line2D.Double(19, 12, 5.5, 12));
				g.draw(new Line2D.Double(11, 6.5, 5.5, 12));
				g.draw(new Line2D.Double(11, 17.5, 5.5, 12));
				break;

			case ALERT_HEAT:
				// Thermometer
				g.draw(new RoundRectangle2D.Double(9.5, 3, 5, 12, 5, 5));
				g.draw(new Ellipse2D.Double(8, 13.5, 8, 7.5));
				g.draw(new Line2D.Double(12, 8.5, 12, 16.8));
				g.fill(new Ellipse2D.Double(10.4, 15.6, 3.2, 3.2));
				break;

			case ALERT_RAIN:
				// Droplet
				Path2D drop = new Path2D.Double();
				drop.moveTo(12, 3.5);
				drop.curveTo(16.5, 9, 18.5, 12.2, 18.5, 14.8);
				drop.curveTo(18.5, 18.4, 15.6, 20.8, 12, 20.8);
				drop.curveTo(8.4, 20.8, 5.5, 18.4, 5.5, 14.8);
				drop.curveTo(5.5, 12.2, 7.5, 9, 12, 3.5);
				g.draw(drop);
				break;

			case ALERT_UV:
				// Sun rays
				g.draw(new Ellipse2D.Double(7.5, 7.5, 9, 9));
				for (int i = 0; i < 8; i++) {
					double ang = Math.toRadians(i * 45);
					g.draw(new Line2D.Double(
							12 + Math.cos(ang) * 6.8,
							12 + Math.sin(ang) * 6.8,
							12 + Math.cos(ang) * 9.6,
							12 + Math.sin(ang) * 9.6
					));
				}
				break;

			case ALERT_WIND:
				Path2D g1 = new Path2D.Double();
				g1.moveTo(3, 9.5);
				g1.lineTo(15.5, 9.5);
				g1.curveTo(19, 9.5, 19, 4.8, 15.5, 4.8);
				g1.curveTo(13.8, 4.8, 13, 6, 13, 6.8);
				g.draw(g1);
				Path2D g2 = new Path2D.Double();
				g2.moveTo(3, 14);
				g2.lineTo(17.5, 14);
				g2.curveTo(21, 14, 21, 18.8, 17.5, 18.8);
				g2.curveTo(15.8, 18.8, 15, 17.6, 15, 16.8);
				g.draw(g2);
				g.draw(new Line2D.Double(3, 18, 10.5, 18));
				break;

			case CHECK_CIRCLE:
				g.draw(new Ellipse2D.Double(3, 3, 18, 18));
				g.draw(new Line2D.Double(8.2, 12.2, 11, 15));
				g.draw(new Line2D.Double(11, 15, 16.2, 9.2));
				break;

			case USER:
				g.draw(new Ellipse2D.Double(8.2, 4, 7.6, 7.6));
				g.draw(new Arc2D.Double(4.2, 13.5, 15.6, 11, 0, 180, Arc2D.OPEN));
				break;

			case BELL:
				Path2D bell = new Path2D.Double();
				bell.moveTo(4.5, 17);
				bell.curveTo(7, 15, 6, 11, 6.5, 9);
				bell.curveTo(7.5, 2.8, 16.5, 2.8, 17.5, 9);
				bell.curveTo(18, 11, 17, 15, 19.5, 17);
				bell.closePath();
				g.draw(bell);
				g.draw(new Arc2D.Double(9.8, 17, 4.4, 4, 180, 180, Arc2D.OPEN));
				break;

			case CHEVRON_DOWN:
				g.draw(new Line2D.Double(6, 9.5, 12, 15.5));
				g.draw(new Line2D.Double(12, 15.5, 18, 9.5));
				break;
		}
	}
}
