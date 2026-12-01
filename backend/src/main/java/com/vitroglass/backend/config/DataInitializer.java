package com.vitroglass.backend.config;

import com.vitroglass.backend.model.EstadoPedido;
import com.vitroglass.backend.model.TipoVidrio;
import com.vitroglass.backend.model.Usuario;
import com.vitroglass.backend.repository.EstadoPedidoRepository;
import com.vitroglass.backend.repository.TipoVidrioRepository;
import com.vitroglass.backend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Inicializa catálogos mínimos y cuentas base cuando la base de datos arranca vacía
 * (ej. nuevo contenedor MySQL en Docker Compose o Railway).
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

    private final EstadoPedidoRepository estadoPedidoRepository;
    private final UsuarioRepository usuarioRepository;
    private final TipoVidrioRepository tipoVidrioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.admin-password:Admin123!}")
    private String adminPassword;

    @Value("${app.seed.vendedor-password:Vendedor123!}")
    private String vendedorPassword;

    public DataInitializer(
            EstadoPedidoRepository estadoPedidoRepository,
            UsuarioRepository usuarioRepository,
            TipoVidrioRepository tipoVidrioRepository,
            PasswordEncoder passwordEncoder) {
        this.estadoPedidoRepository = estadoPedidoRepository;
        this.usuarioRepository = usuarioRepository;
        this.tipoVidrioRepository = tipoVidrioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedEstadosPedido();
        seedUsuarios();
        seedTiposVidrio();
    }

    private void seedEstadosPedido() {
        if (estadoPedidoRepository.count() > 0) {
            return;
        }
        List<String[]> estados = List.of(
                new String[]{"PENDIENTE", "Pedido registrado pendiente de atención"},
                new String[]{"EN PROCESO", "Pedido en corte y fabricación"},
                new String[]{"COMPLETADO", "Pedido terminado y listo para entrega"},
                new String[]{"CANCELADO", "Pedido anulado"}
        );
        for (String[] item : estados) {
            EstadoPedido estado = new EstadoPedido();
            estado.setNombreEstado(item[0]);
            estado.setDescripcion(item[1]);
            estadoPedidoRepository.save(estado);
        }
    }

    private void seedUsuarios() {
        if (usuarioRepository.count() > 0) {
            return;
        }
        Usuario admin = new Usuario();
        admin.setNombres("Admin");
        admin.setApellidos("Sistema");
        admin.setDni("12345678");
        admin.setCorreoElectronico("admin@vitroglass.com");
        admin.setContrasena(passwordEncoder.encode(adminPassword));
        admin.setRol("ADMIN");
        admin.setEstado("ACTIVO");
        admin.setFechaCreacion(LocalDateTime.now());
        usuarioRepository.save(admin);

        Usuario vendedor = new Usuario();
        vendedor.setNombres("Sofia");
        vendedor.setApellidos("Mendoza");
        vendedor.setDni("87654321");
        vendedor.setCorreoElectronico("sofia@vitroglass.com");
        vendedor.setContrasena(passwordEncoder.encode(vendedorPassword));
        vendedor.setRol("VENDEDOR");
        vendedor.setEstado("ACTIVO");
        vendedor.setFechaCreacion(LocalDateTime.now());
        usuarioRepository.save(vendedor);
    }

    private void seedTiposVidrio() {
        if (tipoVidrioRepository.count() > 0) {
            return;
        }
        tipoVidrioRepository.saveAll(List.of(
                new TipoVidrio(null, "Vidrio Claro", "Transparente estándar para ventanas", 6.0, 55.0, "ACTIVO"),
                new TipoVidrio(null, "Vidrio Templado", "Alta resistencia térmica y seguridad", 8.0, 130.0, "ACTIVO"),
                new TipoVidrio(null, "Vidrio Laminado", "Seguridad reforzada con lámina interna", 10.0, 160.0, "ACTIVO"),
                new TipoVidrio(null, "Vidrio Esmerilado", "Vidrio opaco decorativo para privacidad", 6.0, 85.0, "INACTIVO")
        ));
    }
}
