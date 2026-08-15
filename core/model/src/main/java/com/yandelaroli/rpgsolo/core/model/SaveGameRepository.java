package com.yandelaroli.rpgsolo.core.model;

import java.util.List;
import java.util.Optional;

public interface SaveGameRepository {
    Optional<SaveGame> findById(String slotId);
    List<SaveGame> listAll();
    void save(SaveGame saveGame);
    void delete(String slotId);
}
