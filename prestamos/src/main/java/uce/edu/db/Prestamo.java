package uce.edu.db;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "prestamos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Prestamo {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    
    @Column(name = "monto_total")
    private BigDecimal montoTotal;
    
    @Column(name = "tasa_interes")
    private BigDecimal tasaInteres;
    
    @Column(name = "cliente_id")
    private Integer clienteId;
}
