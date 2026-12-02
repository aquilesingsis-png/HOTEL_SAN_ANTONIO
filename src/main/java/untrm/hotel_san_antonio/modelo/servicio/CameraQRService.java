package untrm.hotel_san_antonio.modelo.servicio;

import com.github.sarxos.webcam.Webcam;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.NotFoundException;
import com.google.zxing.Result;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import javafx.application.Platform;

/** Captura cuadros de una webcam y decodifica QR sin bloquear el hilo JavaFX. */
public final class CameraQRService implements AutoCloseable {
    private Webcam webcam;
    private ScheduledExecutorService ejecutor;
    private volatile boolean encontrado;

    public void iniciar(Consumer<BufferedImage> cuadro, Consumer<String> resultado,
            Consumer<Exception> error) throws Exception {
        if (webcam != null) throw new IllegalStateException("La cámara ya está activa.");
        webcam = Webcam.getDefault();
        if (webcam == null) throw new IllegalStateException("No se encontró una cámara web disponible.");
        webcam.setViewSize(new Dimension(640, 480));
        webcam.open();
        ejecutor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread hilo = new Thread(r, "san-antonio-camera-qr");
            hilo.setDaemon(true);
            return hilo;
        });
        ejecutor.scheduleWithFixedDelay(() -> {
            if (encontrado || webcam == null || !webcam.isOpen()) return;
            try {
                BufferedImage imagen = webcam.getImage();
                if (imagen == null) return;
                Platform.runLater(() -> cuadro.accept(imagen));
                String texto = decodificar(imagen);
                if (texto != null && !encontrado) {
                    encontrado = true;
                    Platform.runLater(() -> resultado.accept(texto));
                }
            } catch (Exception ex) {
                if (!encontrado) Platform.runLater(() -> error.accept(ex));
            }
        }, 0, 160, TimeUnit.MILLISECONDS);
    }

    private String decodificar(BufferedImage imagen) {
        try {
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(imagen)));
            Result resultado = new MultiFormatReader().decode(bitmap);
            return resultado.getText();
        } catch (NotFoundException ex) {
            return null;
        }
    }

    @Override
    public void close() {
        encontrado = true;
        if (ejecutor != null) {
            ejecutor.shutdownNow();
            ejecutor = null;
        }
        if (webcam != null) {
            if (webcam.isOpen()) webcam.close();
            webcam = null;
        }
    }
}
