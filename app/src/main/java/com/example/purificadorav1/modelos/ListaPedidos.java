package com.example.purificadorav1.modelos;

import java.util.List;


public class ListaPedidos {
    private List<Pedido> pedidos;
    private int total;
    private int pagina;
    private int totalPaginas;

    public List<Pedido> getPedidos() { return pedidos; }
    public void setPedidos(List<Pedido> pedidos) { this.pedidos = pedidos; }

    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }

    public int getPagina() { return pagina; }
    public void setPagina(int pagina) { this.pagina = pagina; }

    public int getTotalPaginas() { return totalPaginas; }
    public void setTotalPaginas(int totalPaginas) { this.totalPaginas = totalPaginas; }
}