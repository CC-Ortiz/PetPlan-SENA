package com.petplan.service;
import com.petplan.repository.Datos; import com.petplan.service.CuentaService.Actor; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import java.time.*; import java.util.*; import static com.petplan.service.Reglas.*; import static com.petplan.service.CuentaService.*;
@Service public class ClinicaService {
 private final Datos db; private final VeterinariaService vet; private final DisponibilidadService disponibilidad;
 public ClinicaService(Datos db,VeterinariaService vet,DisponibilidadService disponibilidad){this.db=db;this.vet=vet;this.disponibilidad=disponibilidad;}
 private static final String CITAS="SELECT c.codigo_cita,c.tipo_cita,c.descripcion,DATE_FORMAT(c.fecha,'%Y-%m-%dT%H:%i:%s') fecha,c.confirmacion,c.codigo_veterinarias,c.duracion_minutos,DATE_FORMAT(TIMESTAMPADD(MINUTE,c.duracion_minutos,c.fecha),'%Y-%m-%dT%H:%i:%s') fecha_fin,c.codigo_mascota,c.codigo_veterinario,m.nombre_mascota,CONCAT(p.nombres_vet,' ',p.apellidos_vet) veterinario,v.nombre veterinaria FROM cita c JOIN veterinarias v ON v.codigo_veterinarias=c.codigo_veterinarias LEFT JOIN mascota m ON m.codigo_mascota=c.codigo_mascota LEFT JOIN veterinario p ON p.codigo_veterinario=c.codigo_veterinario WHERE ";
 public List<Map<String,Object>> citas(Actor a,Map<String,String> f){a.exige(USUARIO,VET,ADMIN);List<Object> args=new ArrayList<>();String where;if(a.rol().equals(USUARIO)){where="EXISTS(SELECT 1 FROM usuario_cita uc WHERE uc.codigo_cita=c.codigo_cita AND uc.codigo_usuario=?)";args.add(a.id());}else{where="c.codigo_veterinarias=?";args.add(vet.clinica(a));if(a.rol().equals(VET)){where+=" AND p.codigo_usuario=?";args.add(a.id());}}if(f.get("desde")!=null&&!f.get("desde").isBlank()){where+=" AND c.fecha>=?";args.add(fecha(f.get("desde")).atStartOfDay());}if(f.get("hasta")!=null&&!f.get("hasta").isBlank()){where+=" AND c.fecha<?";args.add(fecha(f.get("hasta")).plusDays(1).atStartOfDay());}if(f.get("estado")!=null&&!f.get("estado").isBlank()){where+=switch(f.get("estado")){case "Pendiente"->" AND c.confirmacion=FALSE";case "Confirmada"->" AND c.confirmacion=TRUE";default->throw invalido("Estado inválido");};}if(f.get("veterinaria")!=null&&!f.get("veterinaria").isBlank()){where+=" AND c.codigo_veterinarias=?";args.add(id(f.get("veterinaria")));}return db.lista(CITAS+where+" ORDER BY c.fecha DESC",args.toArray());}
 public Map<String,Object> cita(Actor a,long id){return citas(a,Map.of()).stream().filter(c->n(c,"codigo_cita")==id).findFirst().orElseThrow(()->noEncontrado("Cita no encontrada"));}
 // Todas las fechas de la agenda se interpretan en hora de Colombia.
 private LocalDateTime ahora(){return LocalDateTime.now(ZoneId.of("America/Bogota"));}
 private LocalDateTime fechaCita(Map<String,Object> d){
  try { var f=LocalDateTime.parse(texto(d,"fecha",30,true));
   if(f.isBefore(ahora().plusHours(2))) throw invalido("Agenda con al menos 2 horas de anticipación");
   return f;
  } catch(java.time.format.DateTimeParseException e){throw invalido("Fecha y hora inválidas");}
 }
 private void bloquearUsuario(long u){db.uno("SELECT codigo_usuario FROM usuario WHERE codigo_usuario=? FOR UPDATE",u);}
 private void bloquearClinica(long c){if(!"Aprobada".equals(db.uno("SELECT estado FROM veterinarias WHERE codigo_veterinarias=? FOR UPDATE",c).get("estado")))throw conflicto("Veterinaria no disponible");}
 private void validarAsignacion(long u,long c,long m,long p){
  if(db.lista("SELECT codigo_mascota FROM mascota WHERE codigo_mascota=? AND codigo_usuario=?",m,u).isEmpty())throw invalido("Selecciona una mascota propia");
  if(db.lista("SELECT codigo_veterinario FROM veterinario WHERE codigo_veterinario=? AND codigo_veterinarias=?",p,c).isEmpty())throw invalido("Selecciona un veterinario de la clínica");
 }
 public List<Map<String,Object>> profesionales(Actor a,long c){
  a.exige(USUARIO);vet.aprobada(c);
  return db.lista("SELECT codigo_veterinario,nombres_vet,apellidos_vet FROM veterinario WHERE codigo_veterinarias=? ORDER BY nombres_vet,apellidos_vet",c);
 }
 private void duplicada(long u,long p,LocalDateTime f,int duracion,long excepto){
  if(disponibilidad.ocupada(u,p,f,duracion,excepto,true))throw conflicto("El usuario o veterinario tiene una cita que se cruza con ese horario");
 }
 @Transactional public long agendar(Actor a,Map<String,Object>d){
  a.exige(USUARIO);long c=id(d.get("codigo_veterinarias")),m=id(d.get("codigo_mascota")),p=id(d.get("codigo_veterinario"));
  bloquearUsuario(a.id());bloquearClinica(c);validarAsignacion(a.id(),c,m,p);
  var f=fechaCita(d);var procedimiento=disponibilidad.procedimiento(c,id(d.get("codigo_procedimiento")));int duracion=(int)n(procedimiento,"duracion_minutos");
  disponibilidad.validar(c,p,f,duracion);duplicada(a.id(),p,f,duracion,0);
  long cita=db.insertar("INSERT INTO cita(tipo_cita,descripcion,fecha,codigo_veterinarias,codigo_mascota,codigo_veterinario,duracion_minutos) VALUES(?,?,?,?,?,?,?)",procedimiento.get("nombre"),texto(d,"descripcion",5000,false),f,c,m,p,duracion);
  db.cambiar("INSERT INTO usuario_cita(codigo_usuario,codigo_cita) VALUES(?,?)",a.id(),cita);return cita;
 }
 @Transactional public void reprogramar(Actor a,long id,Map<String,Object>d){
  a.exige(USUARIO);bloquearUsuario(a.id());var r=cita(a,id);bloquearClinica(n(r,"codigo_veterinarias"));
  if(si(r.get("confirmacion")))throw conflicto("Cita confirmada");
  if(r.get("codigo_mascota")==null||r.get("codigo_veterinario")==null)throw conflicto("Cita anterior sin asignación: cancélala y agenda otra");
  if(db.lista("SELECT codigo_usuario FROM usuario_cita WHERE codigo_cita=?",id).size()!=1)throw conflicto("Cita compartida: no se puede reprogramar individualmente");
  long p=n(r,"codigo_veterinario");validarAsignacion(a.id(),n(r,"codigo_veterinarias"),n(r,"codigo_mascota"),p);
  var f=fechaCita(d);int duracion=(int)n(r,"duracion_minutos");disponibilidad.validar(n(r,"codigo_veterinarias"),p,f,duracion);duplicada(a.id(),p,f,duracion,id);
  if(db.cambiar("UPDATE cita SET fecha=? WHERE codigo_cita=? AND confirmacion=FALSE",f,id)==0)throw conflicto("Cita confirmada o no disponible");
 }
 @Transactional public void cancelar(Actor a,long id){
  a.exige(USUARIO);bloquearUsuario(a.id());var r=cita(a,id);
  if(si(r.get("confirmacion")))throw conflicto("No se puede eliminar una cita confirmada");
  db.uno("SELECT codigo_cita FROM cita WHERE codigo_cita=? AND confirmacion=FALSE FOR UPDATE",id);
  if(db.lista("SELECT codigo_usuario FROM usuario_cita WHERE codigo_cita=?",id).size()!=1)throw conflicto("Cita compartida: no se puede eliminar individualmente");
  if(db.cambiar("DELETE FROM cita WHERE codigo_cita=? AND confirmacion=FALSE",id)==0)throw conflicto("Cita no disponible");
 }
 @Transactional public void confirmar(Actor a,long id){
  a.exige(VET);var r=cita(a,id);bloquearClinica(n(r,"codigo_veterinarias"));
  // La condición se evalúa sobre la fila actual, no sobre una lectura anterior.
  if(db.cambiar("UPDATE cita SET confirmacion=TRUE WHERE codigo_cita=? AND confirmacion=FALSE AND TIMESTAMPADD(MINUTE,duracion_minutos,fecha)<=?",id,ahora())==0)throw conflicto("Solo puedes confirmar una cita pendiente una vez terminado su horario");
 }
 public List<Map<String,Object>> mascotasCita(Actor a,long id){
  a.exige(VET);var c=cita(a,id);if(!si(c.get("confirmacion")))throw conflicto("Primero confirma la cita");
  return db.lista("SELECT m.codigo_mascota,m.nombre_mascota,m.especie,u.nombres,u.apellidos FROM cita c JOIN mascota m ON m.codigo_mascota=c.codigo_mascota JOIN usuario u ON u.codigo_usuario=m.codigo_usuario JOIN usuario_cita uc ON uc.codigo_cita=c.codigo_cita AND uc.codigo_usuario=u.codigo_usuario WHERE c.codigo_cita=?",id);
 }
 @Transactional public void historia(Actor a,long id,Map<String,Object>d){
  a.exige(VET);long m=id(d.get("codigo_mascota"));if(mascotasCita(a,id).stream().noneMatch(r->n(r,"codigo_mascota")==m))throw prohibido();
  db.cambiar("INSERT INTO historia_clinica(diagnostico,fecha_hc,observaciones,codigo_mascota) VALUES(?,CURDATE(),?,?)",texto(d,"diagnostico",5000,true),texto(d,"observaciones",10000,false),m);
 }
 public List<Map<String,Object>> historiales(Actor a,Map<String,String> f){a.exige(USUARIO,VET);List<Object> args=new ArrayList<>();String where;if(a.rol().equals(USUARIO)){where="m.codigo_usuario=?";args.add(a.id());}else{if(f.get("cita")==null||f.get("cita").isBlank())throw invalido("Selecciona una cita confirmada");long c=id(f.get("cita"));var r=cita(a,c);if(!si(r.get("confirmacion")))throw prohibido();where="m.codigo_mascota=?";if(r.get("codigo_mascota")==null)throw prohibido();args.add(n(r,"codigo_mascota"));}if(f.get("mascota")!=null&&!f.get("mascota").isBlank()){where+=" AND m.codigo_mascota=?";args.add(id(f.get("mascota")));}if(f.get("desde")!=null&&!f.get("desde").isBlank()){where+=" AND h.fecha_hc>=?";args.add(fecha(f.get("desde")));}if(f.get("hasta")!=null&&!f.get("hasta").isBlank()){where+=" AND h.fecha_hc<=?";args.add(fecha(f.get("hasta")));}return db.lista("SELECT h.codigo_historia_clinica,h.diagnostico,DATE_FORMAT(h.fecha_hc,'%Y-%m-%d') fecha_hc,h.observaciones,m.codigo_mascota,m.nombre_mascota FROM historia_clinica h JOIN mascota m ON m.codigo_mascota=h.codigo_mascota WHERE "+where+" ORDER BY h.fecha_hc DESC,h.codigo_historia_clinica DESC",args.toArray());}
}
