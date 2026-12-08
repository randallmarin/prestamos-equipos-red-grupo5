package pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.GeneralSecurityException;
import java.util.Base64;

public final class SeguridadContrasena {

    private SeguridadContrasena() {
    }

    public static boolean verificar(String contrasena, String hashGuardado) {

        if (contrasena == null || hashGuardado == null) {
            return false;
        }

        try {
            String[] partes = hashGuardado.split("\\$");

            if (partes.length != 4 ||
                    !partes[0].equals("pbkdf2_sha256")) {
                return false;
            }

            int iteraciones = Integer.parseInt(partes[1]);

            if (iteraciones != 600000) {
                return false;
            }

            byte[] sal = Base64.getDecoder().decode(partes[2]);
            byte[] hashEsperado = Base64.getDecoder().decode(partes[3]);

            if (sal.length != 16 || hashEsperado.length != 32) {
                return false;
            }

            PBEKeySpec especificacion = new PBEKeySpec(
                    contrasena.toCharArray(),
                    sal,
                    iteraciones,
                    256
            );

            try {
                SecretKeyFactory fabrica =
                        SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

                byte[] hashCalculado =
                        fabrica.generateSecret(especificacion).getEncoded();

                return MessageDigest.isEqual(hashEsperado, hashCalculado);

            } finally {
                especificacion.clearPassword();
            }

        } catch (GeneralSecurityException | IllegalArgumentException e) {
            return false;
        }
    }
}