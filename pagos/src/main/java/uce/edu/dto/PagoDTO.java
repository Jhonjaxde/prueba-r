package uce.edu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PagoDTO {
    
    private Long id;
    private LocalDate fechaPago;
    private BigDecimal montoPago;
    private Integer prestamoId;
}
