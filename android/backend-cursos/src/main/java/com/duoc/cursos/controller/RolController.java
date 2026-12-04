package com.duoc.cursos.controller;

import com.duoc.cursos.common.dto.ApiResponse;
import com.duoc.cursos.model.Rol;
import com.duoc.cursos.repository.SupabaseRolRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supabase/roles")
@RequiredArgsConstructor
public class RolController {

    private final SupabaseRolRepository rolRepo;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Rol>>> listar() {
        return ResponseEntity.ok(ApiResponse.ok(rolRepo.findAll(), "Roles obtenidos"));
    }
}