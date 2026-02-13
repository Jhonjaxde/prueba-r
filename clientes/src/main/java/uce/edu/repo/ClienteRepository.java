package uce.edu.repo;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import uce.edu.db.Cliente;

@ApplicationScoped
public class ClienteRepository implements PanacheRepository<Cliente> {
    
    public Cliente findByCedula(String cedula) {
        return find("cedula", cedula).firstResult();
    }
    
    public Cliente findByEmail(String email) {
        return find("email", email).firstResult();
    }
}
