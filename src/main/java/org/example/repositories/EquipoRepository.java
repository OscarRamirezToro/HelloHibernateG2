package org.example.repositories;

import org.example.models.Equipo;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;

public class EquipoRepository implements Repository<Equipo,Long>{

    private SessionFactory sessionFactory;

    public EquipoRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Optional<Equipo> findById(Long id) {
        return Optional.ofNullable(
                sessionFactory.getCurrentSession()
                        .find(Equipo.class, id)
        );
    }

    @Override
    public List<Equipo> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("from Equipo", Equipo.class)
                .list();
    }

    public List<Equipo> consultarPorCategoria(String categoria) {
        if (categoria == null || categoria.isBlank()) {
            throw new IllegalArgumentException("Debes elegir una categoría");
        }
        return sessionFactory.getCurrentSession()
                .createQuery("select e from Equipo e where lower(e.categoria) = lower(:categoria) and e.disponible = true order by nombre", Equipo.class)
                .setParameter("categoria", categoria)
                .list();
    }
    
    public List<Equipo> consultarPorNombre(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("Debes buscar por un texto");
        }
        return sessionFactory.getCurrentSession()
                .createQuery("select e from Equipo e where lower(e.nombre) like lower(:texto) order by e.nombre", Equipo.class)
                .setParameter("texto", "%" + texto.trim() + "%")
                .list();
    }

    @Override
    public Equipo save(Equipo entity) {
        var session = sessionFactory.getCurrentSession();
        if (entity.getId() != null && session.find(Equipo.class, entity.getId()) != null) {
            return session.merge(entity);
        }
        session.persist(entity);
        return entity;
    }

    @Override
    public void delete(Equipo entity) {

    }
}
