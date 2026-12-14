package org.example.repositories;

import org.example.models.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select p from Producto p where p.idProducto = :id")
	Optional<Producto> findByIdForUpdate(@Param("id") Long id);
}
