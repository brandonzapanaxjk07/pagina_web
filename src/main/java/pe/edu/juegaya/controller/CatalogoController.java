package pe.edu.juegaya.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import pe.edu.juegaya.dao.CatalogoDAO;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/catalogo")
@CrossOrigin(origins = "*")
public class CatalogoController {

    private final CatalogoDAO catalogoDAO;

    public CatalogoController(CatalogoDAO catalogoDAO) {
        this.catalogoDAO = catalogoDAO;
    }

    @GetMapping("/deportes")
    public List<Map<String, Object>> listarDeportes() {
        return catalogoDAO.listarDeportes();
    }

    @GetMapping("/puestos")
    public List<Map<String, Object>> listarPuestos() {
        return catalogoDAO.listarPuestos();
    }
}
