package com.bisontx.common.service;

import com.bisontx.exception.ReglaNegocioException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class AlmacenamientoImagenService {

	public static final long MAX_TAMANIO_BYTES = 5L * 1024L * 1024L;

	private static final String PREFIJO_PUBLICO = "/uploads/";
	private static final Set<String> MIME_PERMITIDOS = Set.of(
		"image/jpeg",
		"image/jpg",
		"image/pjpeg",
		"image/png",
		"image/webp"
	);
	private static final Set<String> EXTENSIONES_PERMITIDAS = Set.of("jpg", "jpeg", "jfif", "png", "webp");

	private final Path uploadsRoot;

	public AlmacenamientoImagenService(@Value("${app.uploads.dir:uploads}") String uploadsDir) {
		this.uploadsRoot = Paths.get(uploadsDir).toAbsolutePath().normalize();
	}

	public void asegurarDirectorios() {
		try {
			Files.createDirectories(uploadsRoot);
			for (CategoriaImagen categoria : CategoriaImagen.values()) {
				Files.createDirectories(uploadsRoot.resolve(categoria.getCarpeta()).normalize());
			}
		} catch (IOException ex) {
			throw new IllegalStateException("No se pudo inicializar el directorio de almacenamiento de imágenes.", ex);
		}
	}

	public void validarImagen(@Nullable MultipartFile archivo) {
		if (archivo == null || archivo.isEmpty()) {
			return;
		}
		validarYResolverFormatoReal(archivo);
	}

	public String guardarImagen(MultipartFile archivo, CategoriaImagen categoria) {
		if (archivo.isEmpty()) {
			throw new ReglaNegocioException("Seleccioná un archivo de imagen válido.");
		}
		String extensionFinal = validarYResolverFormatoReal(archivo);

		String nombreArchivo = UUID.randomUUID() + "." + extensionFinal;
		Path carpetaCategoria = uploadsRoot.resolve(categoria.getCarpeta()).normalize();
		Path destino = carpetaCategoria.resolve(nombreArchivo).normalize();
		if (!destino.startsWith(carpetaCategoria)) {
			throw new ReglaNegocioException("Ruta de almacenamiento inválida.");
		}

		try {
			Files.createDirectories(carpetaCategoria);
			try (InputStream in = archivo.getInputStream()) {
				Files.copy(in, destino, StandardCopyOption.REPLACE_EXISTING);
			}
			return PREFIJO_PUBLICO + categoria.getCarpeta() + "/" + nombreArchivo;
		} catch (IOException ex) {
			throw new ReglaNegocioException("No se pudo guardar la imagen en el servidor. Intentá nuevamente.");
		}
	}

	public void eliminarSiEsLocal(@Nullable String rutaWeb) {
		if (rutaWeb == null) {
			return;
		}
		String limpia = rutaWeb.trim();
		if (!limpia.startsWith(PREFIJO_PUBLICO)) {
			return;
		}
		String relativo = limpia.substring(PREFIJO_PUBLICO.length());
		if (relativo.isEmpty() || relativo.contains("..") || relativo.contains("\\")) {
			return;
		}
		Path archivo = uploadsRoot.resolve(relativo).normalize();
		if (!archivo.startsWith(uploadsRoot)) {
			return;
		}
		try {
			Files.deleteIfExists(archivo);
		} catch (IOException ignored) {
			// La limpieza física posterior no debe abortar la transacción ya confirmada.
		}
	}

	public String resolverRutaPublicaRoot() {
		String uri = uploadsRoot.toUri().toString();
		return uri.endsWith("/") ? uri : uri + "/";
	}

	@Nullable
	private String extraerExtensionSegura(@Nullable String nombreOriginal) {
		if (nombreOriginal == null || nombreOriginal.isBlank()) {
			return null;
		}
		String soloNombre = Paths.get(nombreOriginal).getFileName().toString();
		int ultimoPunto = soloNombre.lastIndexOf('.');
		if (ultimoPunto <= 0 || ultimoPunto == soloNombre.length() - 1) {
			return null;
		}
		return soloNombre.substring(ultimoPunto + 1).toLowerCase(Locale.ROOT);
	}

	private String validarYResolverFormatoReal(MultipartFile archivo) {
		if (archivo.getSize() > MAX_TAMANIO_BYTES) {
			throw new ReglaNegocioException("La imagen supera el tamaño máximo permitido de 5 MB.");
		}

		String extensionDeclarada = extraerExtensionSegura(archivo.getOriginalFilename());
		if (extensionDeclarada == null || !EXTENSIONES_PERMITIDAS.contains(extensionDeclarada)) {
			throw new ReglaNegocioException("Extensión de archivo no válida. Solo se permiten JPG, PNG o WEBP.");
		}

		String contentType = archivo.getContentType();
		String mime = contentType != null ? contentType.trim().toLowerCase(Locale.ROOT) : "";
		boolean mimeTolerado = mime.isEmpty()
			|| "application/octet-stream".equals(mime)
			|| MIME_PERMITIDOS.contains(mime);
		if (!mimeTolerado) {
			throw new ReglaNegocioException("Formato no permitido. Subí una imagen JPG, PNG o WEBP.");
		}

		byte[] cabecera = new byte[32];
		int leidos;
		try (InputStream in = archivo.getInputStream()) {
			leidos = in.readNBytes(cabecera, 0, cabecera.length);
		} catch (IOException ex) {
			throw new ReglaNegocioException(
				"No se pudo leer el contenido del archivo recibido. Intentá seleccionarlo nuevamente."
			);
		}

		if (leidos < 3) {
			throw new ReglaNegocioException(
				"El archivo está vacío o dañado y no corresponde a una imagen JPG, PNG o WEBP válida."
			);
		}

		String formatoReal = detectarFormatoReal(cabecera, leidos);
		if (formatoReal == null) {
			throw new ReglaNegocioException(construirMensajeFormatoNoSoportado(cabecera, leidos));
		}
		return formatoReal;
	}

	@Nullable
	private String detectarFormatoReal(byte[] cabecera, int leidos) {
		if (leidos >= 3
			&& cabecera[0] == (byte) 0xFF
			&& cabecera[1] == (byte) 0xD8
			&& cabecera[2] == (byte) 0xFF) {
			return "jpg";
		}

		if (leidos >= 8
			&& cabecera[0] == (byte) 0x89
			&& cabecera[1] == 0x50
			&& cabecera[2] == 0x4E
			&& cabecera[3] == 0x47
			&& cabecera[4] == 0x0D
			&& cabecera[5] == 0x0A
			&& cabecera[6] == 0x1A
			&& cabecera[7] == 0x0A) {
			return "png";
		}

		if (leidos >= 12
			&& cabecera[0] == 'R'
			&& cabecera[1] == 'I'
			&& cabecera[2] == 'F'
			&& cabecera[3] == 'F'
			&& cabecera[8] == 'W'
			&& cabecera[9] == 'E'
			&& cabecera[10] == 'B'
			&& cabecera[11] == 'P') {
			return "webp";
		}

		return null;
	}

	private String construirMensajeFormatoNoSoportado(byte[] cabecera, int leidos) {
		if (leidos >= 12
			&& cabecera[4] == 'f'
			&& cabecera[5] == 't'
			&& cabecera[6] == 'y'
			&& cabecera[7] == 'p') {
			String marca = new String(cabecera, 8, 4, StandardCharsets.US_ASCII).toLowerCase(Locale.ROOT);
			if (marca.startsWith("avif")
				|| marca.startsWith("avis")
				|| marca.startsWith("heic")
				|| marca.startsWith("heix")
				|| marca.startsWith("mif1")
				|| marca.startsWith("msf1")) {
				return "El archivo tiene contenido en formato AVIF/HEIF, que no está soportado. Exportalo o convertilo a JPG, PNG o WEBP.";
			}
		}

		if (leidos >= 6
			&& cabecera[0] == 'G'
			&& cabecera[1] == 'I'
			&& cabecera[2] == 'F'
			&& cabecera[3] == '8'
			&& (cabecera[4] == '7' || cabecera[4] == '9')
			&& cabecera[5] == 'a') {
			return "El archivo tiene formato GIF, que no está soportado. Usá una imagen JPG, PNG o WEBP.";
		}

		if (leidos >= 2 && cabecera[0] == 'B' && cabecera[1] == 'M') {
			return "El archivo tiene formato BMP, que no está soportado. Usá una imagen JPG, PNG o WEBP.";
		}

		String inicioTexto = new String(cabecera, 0, leidos, StandardCharsets.UTF_8)
			.replace("\uFEFF", "")
			.stripLeading()
			.toLowerCase(Locale.ROOT);
		if (inicioTexto.startsWith("<svg") || inicioTexto.startsWith("<?xml")) {
			return "El archivo es un gráfico vectorial SVG, que no está soportado. Exportalo como JPG, PNG o WEBP.";
		}

		return "El contenido real del archivo no coincide con una imagen JPG, PNG o WEBP válida.";
	}

}
