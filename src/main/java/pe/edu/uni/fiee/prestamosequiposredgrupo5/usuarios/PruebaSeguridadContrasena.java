package pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios;

public class PruebaSeguridadContrasena {

    public static void main(String[] args) {

        // Hashes ficticios del script SQL de Velarde.
        String hashAdmin =
                "pbkdf2_sha256$600000$eA4C8twIP3goiyHW1tKCGA==$XkfU267l2DTUj9lHeObH5hx1vor+E58ipGRDn6sTack=";

        String hashEncargado =
                "pbkdf2_sha256$600000$lqrRC9BhLvWY2rGnlo68Mg==$c+xePaYZr2lp2zGvK5MbeSiMKS5KwNR0oCzbFP4WfkI=";

        probar("Administrador correcto",
                SeguridadContrasena.verificar("DemoAdmin2026!", hashAdmin));

        probar("Encargado correcto",
                SeguridadContrasena.verificar("DemoEncargado2026!", hashEncargado));

        probar("Contrasena incorrecta",
                !SeguridadContrasena.verificar("Incorrecta123", hashAdmin));

        probar("Contrasena vacia",
                !SeguridadContrasena.verificar("", hashAdmin));

        probar("Hash invalido",
                !SeguridadContrasena.verificar("DemoAdmin2026!", "hash_invalido"));

        System.out.println("TODAS LAS PRUEBAS SUPERADAS");
    }

    private static void probar(String nombre, boolean resultado) {
        if (!resultado) {
            throw new AssertionError("ERROR: " + nombre);
        }

        System.out.println("OK: " + nombre);
    }
}