package org.example.demo.ui;

import jakarta.servlet.http.HttpSession;
import org.example.demo.data.CosaRepository;
import org.example.demo.domain.model.Cosa;
import org.example.demo.domain.useCases.CosasServicios;
import org.example.demo.domain.useCases.cosa.AddCosaUseCase;
import org.example.demo.ui.model.CosaPostDTO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rest/cosas")
public class RestCosas {

    private final CosaRepository cosaRepository;
    private final CosasServicios cosasServicios;
    private final AddCosaUseCase addCosaUseCase;

    public RestCosas(CosaRepository cosaRepository, CosasServicios cosasServicios, AddCosaUseCase addCosaUseCase) {
        this.cosaRepository = cosaRepository;
        this.cosasServicios = cosasServicios;
        this.addCosaUseCase = addCosaUseCase;
    }

    @GetMapping
    public List<Cosa> listCosas(HttpSession session) {
        return cosaRepository.findAll();
    }

    @GetMapping("/{id}")
    public Cosa getCosaById(@PathVariable int id, HttpSession session) {
        return cosaRepository.findById(id).get();
    }

    @PostMapping
    public Cosa createCosa(@RequestBody CosaPostDTO cosa, HttpSession session) {
        addCosaUseCase.newCosa(new Cosa(0,cosa.userId(),cosa.nombre(),cosa.descripcion()));
        return cosasServicios.newCosa(new Cosa(0,cosa.userId(),cosa.nombre(),cosa.descripcion()));
    }

    @PutMapping
    public Cosa updateCosa(@RequestBody Cosa cosa, @RequestParam int id, HttpSession session) {
        return cosaRepository.update(id, cosa).get();
    }

    @DeleteMapping
    public void deleteCosa(@RequestParam int id, HttpSession session) {
        cosaRepository.delete(id,1L);
    }
}
