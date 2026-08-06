package br.edu.ifs.academico.gerenciamentoMilhas.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifs.academico.gerenciamentoMilhas.Entity.ProgramaPontos;
import br.edu.ifs.academico.gerenciamentoMilhas.service.ProgramaPontosService;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/programas")
public class ProgramaPontosController {

    @Autowired
    private ProgramaPontosService programaPontosService;

    @GetMapping
    public ResponseEntity<List<ProgramaPontos>> listarProgramas() {
        List<ProgramaPontos> programas = programaPontosService.listarTodos();
        return ResponseEntity.ok(programas);
    }

    @PostMapping
    public ResponseEntity<ProgramaPontos> criarPrograma(@RequestBody ProgramaPontos programa) {
        ProgramaPontos novoPrograma = programaPontosService.salvar(programa);
        return ResponseEntity.status(201).body(novoPrograma);
    }
}