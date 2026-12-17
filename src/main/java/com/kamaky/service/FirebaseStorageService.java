
package com.kamaky.service;

import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FirebaseStorageService {

    @Value("${firebase.bucket.name}")
    private String nombreBucket;

    @Value("${firebase.storage.path}")
    private String rutaStorage;

    private final Storage storage;

    public FirebaseStorageService(Storage storage) {
        this.storage = storage;
    }

    // Subir una imagen a Firebase Storage
    public String subirImagen(
            MultipartFile archivoLocal,
            String carpeta,
            Integer id) throws IOException {

        if (archivoLocal == null || archivoLocal.isEmpty()) {
            throw new IOException("No se seleccionó ninguna imagen.");
        }

        String nombreOriginal = archivoLocal.getOriginalFilename();

        if (nombreOriginal == null || nombreOriginal.isBlank()) {
            throw new IOException("El archivo no tiene un nombre válido.");
        }

        String extension = obtenerExtension(nombreOriginal);

        if (!extension.equals(".jpg")
                && !extension.equals(".jpeg")
                && !extension.equals(".png")) {
            throw new IOException(
                    "Formato no permitido. Solo se aceptan JPG, JPEG y PNG.");
        }

        String tipoContenido = archivoLocal.getContentType();

        if (tipoContenido == null
                || (!tipoContenido.equalsIgnoreCase("image/jpeg")
                && !tipoContenido.equalsIgnoreCase("image/png"))) {
            throw new IOException(
                    "El archivo seleccionado no es una imagen válida.");
        }

        // Generar un nombre único para no sobrescribir la imagen anterior
        String nombreArchivo = "img"
                + String.format("%014d", id)
                + "-"
                + UUID.randomUUID()
                + extension;

        File archivoTemporal = convertirArchivo(archivoLocal);

        try {
            return subirAFirebase(
                    archivoTemporal,
                    carpeta,
                    nombreArchivo,
                    tipoContenido
            );
        } finally {
            Files.deleteIfExists(archivoTemporal.toPath());
        }
    }

    // Obtener la extensión del archivo
    private String obtenerExtension(String nombreArchivo) {
        int posicion = nombreArchivo.lastIndexOf(".");

        if (posicion < 0) {
            return "";
        }

        return nombreArchivo.substring(posicion).toLowerCase(Locale.ROOT);
    }

    // Convertir MultipartFile a archivo temporal
    private File convertirArchivo(MultipartFile archivo) throws IOException {
        File temporal = File.createTempFile("subida-", ".tmp");

        try (FileOutputStream salida = new FileOutputStream(temporal)) {
            salida.write(archivo.getBytes());
        }

        return temporal;
    }

    // Subir archivo a Firebase Storage
    private String subirAFirebase(
            File archivo,
            String carpeta,
            String nombreArchivo,
            String tipoContenido) throws IOException {

        String rutaObjeto = rutaStorage + "/" + carpeta + "/" + nombreArchivo;

        BlobId blobId = BlobId.of(nombreBucket, rutaObjeto);

        BlobInfo blobInfo = BlobInfo.newBuilder(blobId)
                .setContentType(tipoContenido)
                .build();

        storage.create(blobInfo, Files.readAllBytes(archivo.toPath()));

        // URL firmada con vigencia de cinco años
        return storage.signUrl(blobInfo, 1825, TimeUnit.DAYS).toString();
    }

    // Eliminar una imagen de Firebase Storage mediante su URL
    public void eliminarImagen(String urlImagen) {

        if (urlImagen == null || urlImagen.isBlank()) {
            return;
        }

        try {
            URI uri = URI.create(urlImagen);
            String ruta = uri.getRawPath();

            if (ruta == null) {
                return;
            }

            String nombreObjeto;

            // Formato de URL de Firebase Storage
            if (ruta.contains("/o/")) {
                int posicion = ruta.indexOf("/o/");
                nombreObjeto = ruta.substring(posicion + 3);

            } else {
                // Formato de URL firmada de Google Cloud Storage
                String rutaBucket = "/" + nombreBucket + "/";
                int posicion = ruta.indexOf(rutaBucket);

                if (posicion == -1) {
                    return;
                }

                nombreObjeto = ruta.substring(
                        posicion + rutaBucket.length()
                );
            }

            nombreObjeto = URLDecoder.decode(
                    nombreObjeto,
                    StandardCharsets.UTF_8
            );

            BlobId blobId = BlobId.of(nombreBucket, nombreObjeto);

            storage.delete(blobId);

        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(FirebaseStorageService.class)
                    .warn("No se pudo eliminar la imagen de Firebase.", e);
        }
    }
}
