package org.example.demo.domain.useCases.cosa;

import org.example.demo.data.CosaRepository;
import org.example.demo.domain.model.Cosa;
import org.springframework.stereotype.Service;

@Service
public class AddCosaUseCase {

    private final CosaRepository cosaRepository;

    public AddCosaUseCase(CosaRepository cosaRepository) {
        this.cosaRepository = cosaRepository;
    }

    public Cosa newCosa(Cosa cosa){
        return  cosaRepository.save(cosa);
    }
}
