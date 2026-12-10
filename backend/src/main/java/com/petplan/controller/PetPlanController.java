package com.petplan.controller;
import com.petplan.service.*; import com.petplan.dto.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*; import org.springframework.http.*; import jakarta.validation.Valid;
import java.util.*; import java.io.IOException;
import static com.petplan.service.CuentaService.*; import static com.petplan.service.Reglas.*;
@RestController @RequestMapping("/api")
public class PetPlanController {
 private final CuentaService cuentas;private final MascotaService mascotas;private final VeterinariaService vets;private final ClinicaService clinica;private final ReporteService reportes;
 public PetPlanController(CuentaService c,MascotaService m,VeterinariaService v,ClinicaService cl,ReporteService r){cuentas=c;mascotas=m;vets=v;clinica=cl;reportes=r;}
 private long u(CuentaService.Actor actor){actor.exige(USUARIO);return actor.id();}
 @GetMapping("/comprobacion") public Map<String,String> check(){return Map.of("estado","OK");}
 @PostMapping("/registro") @ResponseStatus(HttpStatus.CREATED) public Object registro(@RequestBody Map<String,Object>d){return cuentas.registro(d);}
 @PostMapping("/login") public Object login(@RequestBody Map<String,Object>d){return cuentas.login(d);}
 @GetMapping("/me") public Object me(@AuthenticationPrincipal CuentaService.Actor actor){return cuentas.perfil(actor.id());}
 @PostMapping("/logout") @ResponseStatus(HttpStatus.NO_CONTENT) public void logout(@RequestHeader("Authorization") String header){cuentas.logout(header.substring(7));}
 @PutMapping("/perfil") @ResponseStatus(HttpStatus.NO_CONTENT) public void perfil(@AuthenticationPrincipal CuentaService.Actor actor,@RequestBody Map<String,Object>d){cuentas.editar(actor,d);}
 @PutMapping("/password") @ResponseStatus(HttpStatus.NO_CONTENT) public void password(@AuthenticationPrincipal CuentaService.Actor actor,@RequestBody Map<String,Object>d){cuentas.cambiarPassword(actor,d);}
 @PostMapping("/recuperacion") @ResponseStatus(HttpStatus.NO_CONTENT) public void recuperar(@RequestBody Map<String,Object>d){cuentas.recuperar(d);}
 @PostMapping("/reset") @ResponseStatus(HttpStatus.NO_CONTENT) public void reset(@RequestBody Map<String,Object>d){cuentas.reset(d);}
 @GetMapping("/mascotas") public Object mascotas(@AuthenticationPrincipal CuentaService.Actor actor){return mascotas.listar(u(actor));}
 @GetMapping("/mascotas/{id}") public Object mascota(@AuthenticationPrincipal CuentaService.Actor actor,@PathVariable long id){return mascotas.ver(u(actor),id);}
 @PostMapping("/mascotas") @ResponseStatus(HttpStatus.CREATED) public Object crearMascota(@AuthenticationPrincipal CuentaService.Actor actor,@Valid @RequestBody MascotaRequest d){return mascotas.crear(u(actor),d);}
 @PutMapping("/mascotas/{id}") public Object editarMascota(@AuthenticationPrincipal CuentaService.Actor actor,@PathVariable long id,@Valid @RequestBody MascotaRequest d){return mascotas.editar(u(actor),id,d);}
 @DeleteMapping("/mascotas/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void eliminar(@AuthenticationPrincipal CuentaService.Actor actor,@PathVariable long id){mascotas.eliminar(u(actor),id);}
 @GetMapping("/veterinarias") public Object veterinarias(@AuthenticationPrincipal CuentaService.Actor actor){return vets.listar(actor);}
 @PostMapping("/veterinarias") @ResponseStatus(HttpStatus.CREATED) public Object crearVetClinica(@AuthenticationPrincipal CuentaService.Actor actor,@RequestBody Map<String,Object>d){return Map.of("codigo_veterinarias",vets.crear(actor,d));}
 @PutMapping("/veterinarias/{id}/estado") @ResponseStatus(HttpStatus.NO_CONTENT) public void estado(@AuthenticationPrincipal CuentaService.Actor actor,@PathVariable long id,@RequestBody Map<String,Object>d){vets.estado(actor,id,d);}
 @GetMapping("/administradores") public Object admins(@AuthenticationPrincipal CuentaService.Actor actor){return vets.administradores(actor);}
 @PostMapping("/administradores") @ResponseStatus(HttpStatus.CREATED) public Object admin(@AuthenticationPrincipal CuentaService.Actor actor,@RequestBody Map<String,Object>d){return Map.of("codigo_usuario",vets.crearAdmin(actor,d));}
 @GetMapping("/veterinarios") public Object veterinarios(@AuthenticationPrincipal CuentaService.Actor actor){return vets.veterinarios(actor);}
 @PostMapping("/veterinarios") @ResponseStatus(HttpStatus.NO_CONTENT) public void vet(@AuthenticationPrincipal CuentaService.Actor actor,@RequestBody Map<String,Object>d){vets.crearVet(actor,d);}
 @PutMapping("/veterinarios/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void editarVet(@AuthenticationPrincipal CuentaService.Actor actor,@PathVariable long id,@RequestBody Map<String,Object>d){vets.editarVet(actor,id,d);}
 @GetMapping("/agenda/profesionales") public Object profesionales(@AuthenticationPrincipal CuentaService.Actor actor,@RequestParam long clinicaId){return clinica.profesionales(actor,clinicaId);}
 @GetMapping("/citas") public Object citas(@AuthenticationPrincipal CuentaService.Actor actor,@RequestParam Map<String,String> f){return clinica.citas(actor,f);}
 @GetMapping("/citas/{id}") public Object cita(@AuthenticationPrincipal CuentaService.Actor actor,@PathVariable long id){return clinica.cita(actor,id);}
 @PostMapping("/citas") @ResponseStatus(HttpStatus.CREATED) public Object agendar(@AuthenticationPrincipal CuentaService.Actor actor,@RequestBody Map<String,Object>d){return Map.of("codigo_cita",clinica.agendar(actor,d));}
 @PutMapping("/citas/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void reprogramar(@AuthenticationPrincipal CuentaService.Actor actor,@PathVariable long id,@RequestBody Map<String,Object>d){clinica.reprogramar(actor,id,d);}
 @DeleteMapping("/citas/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void cancelar(@AuthenticationPrincipal CuentaService.Actor actor,@PathVariable long id){clinica.cancelar(actor,id);}
 @PostMapping("/citas/{id}/aceptar") @ResponseStatus(HttpStatus.NO_CONTENT) public void aceptar(@AuthenticationPrincipal CuentaService.Actor actor,@PathVariable long id){clinica.confirmar(actor,id);}
 @PostMapping("/citas/{id}/historia") @ResponseStatus(HttpStatus.NO_CONTENT) public void historia(@AuthenticationPrincipal CuentaService.Actor actor,@PathVariable long id,@RequestBody Map<String,Object>d){clinica.historia(actor,id,d);}
 @GetMapping("/historial") public Object historial(@AuthenticationPrincipal CuentaService.Actor actor,@RequestParam Map<String,String> f){return clinica.historiales(actor,f);}
 @GetMapping("/citas/{id}/mascotas") public Object mascotasCita(@AuthenticationPrincipal CuentaService.Actor actor,@PathVariable long id){return clinica.mascotasCita(actor,id);}
 private Map<String,String> filtrosReporte(CuentaService.Actor actor,Map<String,String> f){var filtros=new HashMap<>(f);if(actor.rol().equals(USUARIO))filtros.remove("cita");return filtros;}
 @GetMapping("/reportes/historial") public ResponseEntity<byte[]> reporte(@AuthenticationPrincipal CuentaService.Actor actor,@RequestParam Map<String,String> f)throws IOException{return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).header("Content-Disposition","attachment; filename=petplan-historial.pdf").body(reportes.generar(clinica.historiales(actor,f),filtrosReporte(actor,f)));}
}
