package co.edu.poli.grpcpaula.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.edu.poli.grpcpaula.model.Producto;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, String> {

}
