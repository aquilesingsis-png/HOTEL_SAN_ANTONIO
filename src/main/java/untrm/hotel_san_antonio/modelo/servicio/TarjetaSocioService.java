package untrm.hotel_san_antonio.modelo.servicio;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import untrm.hotel_san_antonio.modelo.CredencialQR;
import untrm.hotel_san_antonio.modelo.Huesped;

/** Genera la misma composición visual que se utiliza para previsualizar/imprimir la tarjeta. */
public final class TarjetaSocioService {
    private static final int ANCHO = 856;
    private static final int ALTO = 540;

    public Path generarTemporal(Huesped huesped, CredencialQR credencial, String contenidoQR)
            throws IOException {
        try {
            BitMatrix matriz = new MultiFormatWriter().encode(contenidoQR, BarcodeFormat.QR_CODE, 300, 300);
            BufferedImage qr = MatrixToImageWriter.toBufferedImage(matriz);
            BufferedImage tarjeta = new BufferedImage(ANCHO, ALTO, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = tarjeta.createGraphics();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(new Color(255, 249, 240));
                g.fillRect(0, 0, ANCHO, ALTO);
                g.setColor(new Color(92, 53, 22));
                g.fillRect(0, 0, ANCHO, 92);
                g.setColor(new Color(184, 134, 45));
                g.fillRect(0, 92, ANCHO, 8);
                g.setColor(Color.WHITE);
                g.setFont(new Font("SansSerif", Font.BOLD, 34));
                g.drawString("SAN ANTONIO", 38, 58);
                g.setColor(new Color(59, 33, 15));
                g.setFont(new Font("SansSerif", Font.BOLD, 28));
                g.drawString("REWARDS", 38, 155);
                g.setFont(new Font("SansSerif", Font.BOLD, 24));
                g.drawString(huesped.getNombreCompleto(), 38, 220);
                g.setFont(new Font("SansSerif", Font.PLAIN, 20));
                g.drawString("Código de socio: " + credencial.id(), 38, 265);
                g.drawString("Personal e intransferible", 38, 315);
                g.setFont(new Font("SansSerif", Font.PLAIN, 16));
                g.drawString("Presenta esta tarjeta en recepción para identificarte.", 38, 470);
                g.drawImage(qr, 510, 145, 300, 300, null);
                g.setColor(new Color(117, 105, 94));
                g.drawString("Hotel San Antonio", 38, 505);
                cargarLogo(g);
            } finally {
                g.dispose();
            }
            Path salida = Files.createTempFile("san-antonio-rewards-", ".png");
            ImageIO.write(tarjeta, "PNG", salida.toFile());
            return salida;
        } catch (com.google.zxing.WriterException e) {
            throw new IOException("No se pudo generar el código QR.", e);
        }
    }

    /** Genera la cara posterior de la misma tarjeta, conservando el mismo QR identificador. */
    public Path generarTemporalPosterior(Huesped huesped, CredencialQR credencial, String contenidoQR)
            throws IOException {
        try {
            BitMatrix matriz = new MultiFormatWriter().encode(contenidoQR, BarcodeFormat.QR_CODE, 300, 300);
            BufferedImage qr = MatrixToImageWriter.toBufferedImage(matriz);
            BufferedImage tarjeta = new BufferedImage(ANCHO, ALTO, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = tarjeta.createGraphics();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(new Color(247, 239, 226)); g.fillRect(0, 0, ANCHO, ALTO);
                g.setColor(new Color(235, 220, 193)); g.fillRoundRect(24, 24, ANCHO - 48, ALTO - 48, 28, 28);
                g.setColor(new Color(176, 145, 93)); g.drawRoundRect(42, 42, ANCHO - 84, ALTO - 84, 24, 24);
                g.setColor(new Color(78, 48, 24)); g.setFont(new Font("SansSerif", Font.BOLD, 27));
                g.drawString("TU FIDELIDAD TIENE BENEFICIOS", 70, 120);
                g.setColor(new Color(176, 134, 45)); g.fillRect(70, 145, ANCHO - 140, 3);
                g.setColor(new Color(92, 53, 22)); g.setFont(new Font("SansSerif", Font.PLAIN, 21));
                g.drawString("Presenta tu tarjeta en cada visita.", 70, 205);
                g.drawString("Consulta tus puntos, categoría", 70, 255);
                g.drawString("y recompensas en recepción.", 70, 290);
                g.setFont(new Font("SansSerif", Font.BOLD, 19)); g.drawString("Personal e intransferible.", 70, 360);
                g.setFont(new Font("SansSerif", Font.PLAIN, 18)); g.drawString("SAN ANTONIO REWARDS", 70, 430);
                g.drawImage(qr, 590, 170, 190, 190, null);
                g.setFont(new Font("SansSerif", Font.PLAIN, 15)); g.drawString("Escanea en recepción", 594, 390);
            } finally { g.dispose(); }
            Path salida = Files.createTempFile("san-antonio-rewards-posterior-", ".png");
            ImageIO.write(tarjeta, "PNG", salida.toFile());
            return salida;
        } catch (com.google.zxing.WriterException e) {
            throw new IOException("No se pudo generar el código QR posterior.", e);
        }
    }

    private void cargarLogo(Graphics2D g) {
        try (InputStream in = TarjetaSocioService.class.getResourceAsStream(
                "/untrm/hotel_san_antonio/images/logo_san_antonio.png")) {
            if (in == null) return;
            BufferedImage logo = ImageIO.read(in);
            if (logo != null) g.drawImage(logo, 700, 18, 105, 55, null);
        } catch (IOException ignored) {
            // El logo es decorativo; la tarjeta sigue siendo válida si el recurso no está disponible.
        }
    }
}
