package uce.edu.servicios;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import uce.edu.db.Prestamo;
import uce.edu.dto.PrestamoDTO;
import uce.edu.repo.PrestamoRepository;

import java.util.List;

@ApplicationScoped
public class PrestamoService {
    
    @Inject
    PrestamoRepository repository;
    
    @Inject
    @RestClient
    ClienteClient clienteClient;
    
    public List<Prestamo> listar() {
        return repository.listAll();
    }
    
    public Prestamo obtenerPorId(Long id) {
        return repository.findById(id);
    }
    
    public List<Prestamo> obtenerPorClienteId(Integer clienteId) {
        return repository.findByClienteId(clienteId);
    }
    
    @Transactional
    public Prestamo crear(PrestamoDTO dto) {
        // Validar que el cliente existe
        try {
            clienteClient.obtenerCliente(dto.getClienteId());
        } catch (Exception e) {
            throw new RuntimeException("Cliente no encontrado");
        }
        
        Prestamo prestamo = new Prestamo();
        prestamo.setMontoTotal(dto.getMontoTotal());
        prestamo.setTasaInteres(dto.getTasaInteres());
        prestamo.setClienteId(dto.getClienteId());
        repository.persist(prestamo);
        return prestamo;
    }
    
    @Transactional
    public Prestamo actualizar(Long id, PrestamoDTO dto) {
        Prestamo prestamo = repository.findById(id);
        if (prestamo != null) {
            prestamo.setMontoTotal(dto.getMontoTotal());
            prestamo.setTasaInteres(dto.getTasaInteres());
            prestamo.setClienteId(dto.getClienteId());
            repository.persist(prestamo);
        }
        return prestamo;
    }
    
    @Transactional
    public boolean eliminar(Long id) {
        return repository.deleteById(id);
    }
}
