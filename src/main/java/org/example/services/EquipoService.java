package org.example.services;

import jakarta.transaction.Transactional;
import org.example.models.Equipo;
import org.example.repositories.EquipoRepository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;

public class EquipoService {

    private final SessionFactory sessionFactory;
    private final EquipoRepository repoEquipo;

    public EquipoService(SessionFactory sf, EquipoRepository repo) {
        this.sessionFactory = sf;
        this.repoEquipo = repo;
    }

    public List<Equipo> buscarDisponiblesPorCategoria(String categoria) {
        // 1. Validación antes siquiera de abrir transacción
        if (categoria == null || categoria.isBlank()) {
            throw new IllegalArgumentException("Debes elegir una categoría");
        }

        Transaction tx = null;
        try {
            Session session = sessionFactory.getCurrentSession();
            tx = session.beginTransaction();

            // 2. Llamada al repositorio
            List<Equipo> equipos = repoEquipo.consultarPorCategoria(categoria.trim());

            // 3. Validación del resultado
            if (equipos.isEmpty()) {
                throw new IllegalStateException("No hay equipos disponibles en la categoría: " + categoria);
            }

            tx.commit();
            return equipos;

        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }
    @Transactional
    public List<Equipo> buscarDisponiblesPorNombre(String texto) {
        // 1. Validación antes siquiera de abrir transacción
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("Debes elegir una categoría");
        }

        Transaction tx = null;
        try {
            Session session = sessionFactory.getCurrentSession();
            tx = session.beginTransaction();

            // 2. Llamada al repositorio
            List<Equipo> equipos = repoEquipo.consultarPorNombre(texto.trim());

            // 3. Validación del resultado
            if (equipos.isEmpty()) {
                throw new IllegalStateException("No hay equipos disponibles con el texto: " + texto);
            }

            tx.commit();
            return equipos;

        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    public void addNewEquipo(String name, String category) {

        if (name == null || category == null) {
            throw new NullPointerException("name and category cannot be null");
        }

        name = name.trim();
        category = category.trim();

        if (name.isEmpty() || category.isEmpty()) {
            throw new IllegalArgumentException("name and category cannot be empty");
        }

        Equipo equipo = new Equipo();
        equipo.setNombre(name);
        equipo.setCategoria(category);
        equipo.setDisponible(true);

        sessionFactory.getCurrentSession().beginTransaction();
        repoEquipo.save(equipo);
        sessionFactory.getCurrentSession().getTransaction().commit();

    }

}
