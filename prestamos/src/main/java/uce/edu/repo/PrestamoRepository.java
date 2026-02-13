package uce.edu.repo;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import uce.edu.db.Prestamo;

import java.util.List;

@ApplicationScoped
public class PrestamoRepository implements PanacheRepository<Prestamo> {
    
    public List<Prestamo> findByClienteId(Integer clienteId) {
        return find("clienteId", clienteId).list();
    }
}
