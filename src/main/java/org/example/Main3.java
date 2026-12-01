package org.example;

import org.example.models.Equipo;
import org.example.repositories.EquipoRepository;
import org.example.services.EquipoService;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import java.util.List;

public class Main3 {

    public static void main(String[] args) {
        // 1. Arrancamos Hibernate leyendo hibernate.cfg.xml (o usando tu clase HibernateUtil)
        try (SessionFactory sessionFactory = new Configuration().configure().buildSessionFactory()) {

            // 2. Montamos las capas manualmente (Inyección por constructor)
            EquipoRepository equipoRepository = new EquipoRepository(sessionFactory);
            EquipoService equipoService = new EquipoService(sessionFactory, equipoRepository);


            System.out.println("=== Buscando equipos disponibles en 'Portátiles' ===");
            try {
                List<Equipo> disponibles = equipoService.buscarDisponiblesPorCategoria("Portátiles");
                disponibles.forEach(e -> System.out.println(" - " + e.getNombre() + " (ID: " + e.getId() + ")"));
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Aviso: " + e.getMessage());
            }

            System.out.println("=== Buscando equipos disponibles por texto 'Think' ===");
            try {
                List<Equipo> disponibles = equipoService.buscarDisponiblesPorNombre("Think");
                disponibles.forEach(e -> System.out.println(" - " + e.getNombre() + "(ID: " + e.getId() + ")"));
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Aviso: " + e.getMessage());
            }

        } catch (Exception e) {
            System.err.println("Error con Hibernate: " + e.getMessage());
        }
    }
}