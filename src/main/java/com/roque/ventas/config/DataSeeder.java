package com.roque.ventas.config;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.roque.ventas.entity.Cliente;
import com.roque.ventas.entity.Producto;
import com.roque.ventas.entity.Usuario;
import com.roque.ventas.service.ClienteService;
import com.roque.ventas.service.ProductoService;
import com.roque.ventas.service.UsuarioService;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

	private final UsuarioService usuarioService;
	private final ClienteService clienteService;
	private final ProductoService productoService;
	private final PasswordEncoder passwordEncoder;

	@Override
	public void run(String... args) {

		// Usuarios iniciales
		if (usuarioService.listar().isEmpty()) {

			usuarioService.crearUsuario(Usuario.builder().username("admin").password(passwordEncoder.encode("admin123"))
					.rol("ADMIN").activo(true).build());

			usuarioService
					.crearUsuario(Usuario.builder().username("vendedor").password(passwordEncoder.encode("vendedor123"))
							.nombre("Vendedor Principal").rol("VENDEDOR").activo(true).build());

		}

		// Clientes iniciales
		if (clienteService.listar().isEmpty()) {
			clienteService.crearCliente(Cliente.builder().nombre("Juan").apellido("Pérez").email("juan.perez@mail.com")
					.telefono("0981123456").direccion("Av. Principal 123").build());

			clienteService.crearCliente(Cliente.builder().nombre("María").apellido("Gómez")
					.email("maria.gomez@mail.com").telefono("0981987654").direccion("Calle Secundaria 456").build());
		}

		// Productos iniciales
		if (productoService.listar().isEmpty()) {
			productoService.crearProducto(Producto.builder().nombre("Laptop Lenovo")
					.descripcion("Laptop de uso general").precio(new BigDecimal("3500000")).stock(10).build());

			productoService.crearProducto(Producto.builder().nombre("Mouse Logitech").descripcion("Mouse inalámbrico")
					.precio(new BigDecimal("120000")).stock(50).build());

			productoService.crearProducto(Producto.builder().nombre("Teclado Mecánico Redragon")
					.descripcion("Teclado gamer RGB").precio(new BigDecimal("450000")).stock(20).build());
		}
	}
}
