package com.example.backend.service.interfaces;

import com.example.backend.entity.Actualite;

import java.util.List;

public interface IActualiteService {

    List<Actualite> getAll();

    Actualite getById(Long id);

    Actualite save(Actualite actualite);

    Actualite update(Long id, Actualite actualite);

    void delete(Long id);
}