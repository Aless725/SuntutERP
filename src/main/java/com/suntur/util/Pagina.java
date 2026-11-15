package com.suntur.util;

import java.util.List;
import java.util.Set;

/** Una página de resultados de una lista en memoria, con los datos que necesita el paginador de las vistas. */
public final class Pagina<T> {

    /** Tamaños de página permitidos en los listados. */
    public static final Set<Integer> TAMAÑOS = Set.of(10, 20, 30);
    public static final int TAMAÑO_POR_DEFECTO = 10;

    private final List<T> items;
    private final int pagina;
    private final int totalPaginas;
    private final int total;
    private final int tam;

    private Pagina(List<T> items, int pagina, int totalPaginas, int total, int tam) {
        this.items = items;
        this.pagina = pagina;
        this.totalPaginas = totalPaginas;
        this.total = total;
        this.tam = tam;
    }

    /** Tamaño válido (10, 20 o 30); cualquier otro valor vuelve al tamaño por defecto. */
    public static int tamañoValido(Integer pedido) {
        return pedido != null && TAMAÑOS.contains(pedido) ? pedido : TAMAÑO_POR_DEFECTO;
    }

    /** Corta la lista: la página pedida se ajusta al rango válido (nunca falla por una página fuera de rango). */
    public static <T> Pagina<T> de(List<T> todos, int pedida, int tam) {
        int total = todos.size();
        int paginas = Math.max(1, (total + tam - 1) / tam);
        int p = Math.min(Math.max(pedida, 1), paginas);
        int desde = (p - 1) * tam;
        return new Pagina<>(todos.subList(desde, Math.min(desde + tam, total)), p, paginas, total, tam);
    }

    public List<T> getItems() { return items; }
    public int getPagina() { return pagina; }
    public int getTotalPaginas() { return totalPaginas; }
    public int getTotal() { return total; }
    public int getTam() { return tam; }
    /** Número (1-based) del primer registro mostrado, o 0 si no hay registros. */
    public int getDesde() { return total == 0 ? 0 : (pagina - 1) * tam + 1; }
    public int getHasta() { return Math.min(pagina * tam, total); }
    public boolean isHayAnterior() { return pagina > 1; }
    public boolean isHaySiguiente() { return pagina < totalPaginas; }
    public boolean isVacia() { return total == 0; }
}
