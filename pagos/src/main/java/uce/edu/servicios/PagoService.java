package uce.edu.servicios;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import uce.edu.db.Pago;
import uce.edu.dto.PagoDTO;
import uce.edu.repo.PagoRepository;

import java.util.List;

@ApplicationScoped
public class PagoService {
    
    @Inject
    PagoRepository repository;
    
    @Inject
    @RestClient
    PrestamoClient prestamoClient;
    
    public List<Pago> listar() {
        return repository.listAll();
    }
    
    public Pago obtenerPorId(Long id) {
        return repository.findById(id);
    }
    
    public List<Pago> obtenerPorPrestamoId(Integer prestamoId) {
        return repository.findByPrestamoId(prestamoId);
    }
    
    @Transactional
    public Pago crear(PagoDTO dto) {
        // Validar que el préstamo existe
        try {
            prestamoClient.obtenerPrestamo(dto.getPrestamoId());
        } catch (Exception e) {
            throw new RuntimeException("Préstamo no encontrado");
        }
        
        Pago pago = new Pago();
        pago.setFechaPago(dto.getFechaPago());
        pago.setMontoPago(dto.getMontoPago());
        pago.setPrestamoId(dto.getPrestamoId());
        repository.persist(pago);
        return pago;
    }
    
    @Transactional
    public Pago actualizar(Long id, PagoDTO dto) {
        Pago pago = repository.findById(id);
        if (pago != null) {
            pago.setFechaPago(dto.getFechaPago());
            pago.setMontoPago(dto.getMontoPago());
            pago.setPrestamoId(dto.getPrestamoId());
            repository.persist(pago);
        }
        return pago;
    }
    
    @Transactional
    public boolean eliminar(Long id) {
        return repository.deleteById(id);
    }
}
