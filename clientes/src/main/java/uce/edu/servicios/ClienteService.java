package uce.edu.servicios;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import uce.edu.db.Cliente;
import uce.edu.dto.ClienteDTO;
import uce.edu.repo.ClienteRepository;

import java.util.List;

@ApplicationScoped
public class ClienteService {
    
    @Inject
    ClienteRepository repository;
    
    public List<Cliente> listar() {
        return repository.listAll();
    }
    
    public Cliente obtenerPorId(Long id) {
        return repository.findById(id);
    }
    
    public Cliente obtenerPorCedula(String cedula) {
        return repository.findByCedula(cedula);
    }
    
    @Transactional
    public Cliente crear(ClienteDTO dto) {
        Cliente cliente = new Cliente();
        cliente.setCedula(dto.getCedula());
        cliente.setEmail(dto.getEmail());
        repository.persist(cliente);
        return cliente;
    }
    
    @Transactional
    public Cliente actualizar(Long id, ClienteDTO dto) {
        Cliente cliente = repository.findById(id);
        if (cliente != null) {
            cliente.setCedula(dto.getCedula());
            cliente.setEmail(dto.getEmail());
            repository.persist(cliente);
        }
        return cliente;
    }
    
    @Transactional
    public boolean eliminar(Long id) {
        return repository.deleteById(id);
    }
}
