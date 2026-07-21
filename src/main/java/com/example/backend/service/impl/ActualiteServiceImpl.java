package com.example.backend.service.impl;


import com.example.backend.entity.Actualite;
import com.example.backend.repository.ActualiteRepository;
import com.example.backend.service.interfaces.IActualiteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ActualiteServiceImpl
        implements IActualiteService {

    private final ActualiteRepository actualiteRepository;

    @Override
    public List<Actualite> getAll() {

        return actualiteRepository.findAll();
    }

    @Override
    public Actualite getById( Long id) {

        return actualiteRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Actualité introuvable"
                        )
                );
    }

    @Override
    public Actualite save( Actualite actualite) {

        return actualiteRepository.save(actualite);
    }

    @Override
    public Actualite update(
             Long id,
             Actualite actualite
    ) {

         Actualite existing = getById(id);

        existing.setTitre(actualite.getTitre());

        existing.setContenu(actualite.getContenu());

        existing.setImage(actualite.getImage());

        existing.setPublished(actualite.getPublished());

        return actualiteRepository.save(existing);
    }

    @Override
    public void delete( Long id) {

        actualiteRepository.deleteById(id);
    }
}
