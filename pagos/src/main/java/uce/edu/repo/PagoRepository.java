package uce.edu.repo;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import uce.edu.db.Pago;

import java.util.List;

@ApplicationScoped
public class PagoRepository implements PanacheRepository<Pago> {
    
    public List<Pago> findByPrestamoId(Integer prestamoId) {
        return find("prestamoId", prestamoId).list();
    }
}
