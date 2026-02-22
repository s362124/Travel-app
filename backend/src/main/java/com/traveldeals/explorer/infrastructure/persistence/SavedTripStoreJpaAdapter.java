package com.traveldeals.explorer.infrastructure.persistence;

import com.traveldeals.explorer.domain.exception.SavedTripNotFoundException;
import com.traveldeals.explorer.domain.model.SavedTrip;
import com.traveldeals.explorer.domain.port.SavedTripStore;
import com.traveldeals.explorer.infrastructure.persistence.mapper.SavedTripEntityMapper;
import com.traveldeals.explorer.infrastructure.persistence.repository.SavedTripJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class SavedTripStoreJpaAdapter implements SavedTripStore {

    private final SavedTripJpaRepository repository;
    private final SavedTripEntityMapper mapper;

    public SavedTripStoreJpaAdapter(SavedTripJpaRepository repository, SavedTripEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public SavedTrip save(SavedTrip savedTrip) {
        var persisted = repository.save(mapper.toEntity(savedTrip));
        return mapper.toDomain(persisted);
    }

    @Override
    public List<SavedTrip> findAll() {
        return repository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new SavedTripNotFoundException(id);
        }
        repository.deleteById(id);
    }
}
