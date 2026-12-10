package com.petplan.controller;
import com.petplan.service.CuentaService.Actor;
import com.petplan.service.DisponibilidadService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.Map;
import static com.petplan.service.Reglas.fecha;
@RestController @RequestMapping("/api/agenda")
public class AgendaController {
    private final DisponibilidadService agenda;
    public AgendaController(DisponibilidadService agenda){this.agenda=agenda;}
    @GetMapping("/configuracion") public Object configuracion(@AuthenticationPrincipal Actor a){return agenda.configuracion(a);}
    @PutMapping("/horario") @ResponseStatus(HttpStatus.NO_CONTENT) public void horario(@AuthenticationPrincipal Actor a,@RequestBody Map<String,Object>d){agenda.guardarHorario(a,d);}
    @PostMapping("/procedimientos") @ResponseStatus(HttpStatus.NO_CONTENT) public void procedimiento(@AuthenticationPrincipal Actor a,@RequestBody Map<String,Object>d){agenda.guardarProcedimiento(a,d);}
    @GetMapping("/procedimientos") public Object procedimientos(@AuthenticationPrincipal Actor a,@RequestParam long clinicaId){return agenda.procedimientos(a,clinicaId);}
    @GetMapping("/turnos") public Object turnos(@AuthenticationPrincipal Actor a,@RequestParam long clinicaId,@RequestParam long veterinarioId,@RequestParam long procedimientoId,@RequestParam String dia){return agenda.turnos(a,clinicaId,veterinarioId,procedimientoId,fecha(dia));}
}
