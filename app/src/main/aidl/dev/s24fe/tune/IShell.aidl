package dev.s24fe.tune;

interface IShell {
    // Devuelve "codigoDeSalida\nsalida"
    String run(String cmd) = 1;
    // Transacción reservada por Shizuku para cerrar el servicio
    void destroy() = 16777114;
}
