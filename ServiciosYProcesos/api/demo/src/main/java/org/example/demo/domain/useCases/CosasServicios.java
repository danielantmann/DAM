package org.example.demo.domain.useCases;

import org.example.demo.data.CosaRepository;
import org.example.demo.domain.model.Cosa;
import org.springframework.stereotype.Service;

@Service
public class CosasServicios {
    private final CosaRepository cosaRepository;

    public CosasServicios(CosaRepository cosaRepository) {
        this.cosaRepository = cosaRepository;
    }

    public  Cosa newCosa(Cosa cosa){
       return  cosaRepository.save(cosa);
    }
}
