package com.petplan.service;

import com.petplan.repository.Datos;
import com.petplan.service.CuentaService.Actor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;
import static com.petplan.service.Reglas.*;
import static com.petplan.service.CuentaService.*;

@Service
public class DisponibilidadService {
    private final Datos db;
    private final VeterinariaService vet;
    public DisponibilidadService(Datos db,VeterinariaService vet){this.db=db;this.vet=vet;}
    private long profesional(Actor a){return n(db.uno("SELECT codigo_veterinario FROM veterinario WHERE codigo_usuario=?",a.id()),"codigo_veterinario");}
    private void bloquear(long c){if(!"Aprobada".equals(db.uno("SELECT estado FROM veterinarias WHERE codigo_veterinarias=? FOR UPDATE",c).get("estado")))throw conflicto("Veterinaria no disponible");}
    public Map<String,Object> configuracion(Actor a){
        a.exige(ADMIN,VET);long c=vet.clinica(a);
        var clinica=db.lista("SELECT dia,TIME_FORMAT(inicio,'%H:%i:%s') inicio,TIME_FORMAT(fin,'%H:%i:%s') fin FROM horario_veterinaria WHERE codigo_veterinarias=? ORDER BY dia",c);
        var personal=a.rol().equals(VET)?db.lista("SELECT dia,TIME_FORMAT(inicio,'%H:%i:%s') inicio,TIME_FORMAT(fin,'%H:%i:%s') fin FROM horario_veterinario WHERE codigo_veterinario=? ORDER BY dia",profesional(a)):List.<Map<String,Object>>of();
        return Map.of("clinica",clinica,"personal",personal,"procedimientos",procedimientos(c));
    }
    public List<Map<String,Object>> procedimientos(long c){
        vet.aprobada(c);return db.lista("SELECT codigo_procedimiento,nombre,duracion_minutos FROM procedimiento WHERE codigo_veterinarias=? ORDER BY nombre",c);
    }
    public List<Map<String,Object>> procedimientos(Actor a,long c){a.exige(USUARIO);return procedimientos(c);}
    public Map<String,Object> procedimiento(long c,long id){
        return db.lista("SELECT nombre,duracion_minutos FROM procedimiento WHERE codigo_veterinarias=? AND codigo_procedimiento=? FOR UPDATE",c,id).stream().findFirst().orElseThrow(()->invalido("Procedimiento no disponible en la clínica"));
    }
    private LocalTime hora(Object x){try{return LocalTime.parse(String.valueOf(x));}catch(Exception e){throw invalido("Hora inválida");}}
    private int entero(Object x,int min,int max){try{int v=Integer.parseInt(String.valueOf(x));if(v<min||v>max)throw new NumberFormatException();return v;}catch(Exception e){throw invalido("Número fuera del rango permitido");}}
    @Transactional public void guardarHorario(Actor a,Map<String,Object>d){
        a.exige(ADMIN,VET);long c=vet.clinica(a);bloquear(c);
        boolean personal=a.rol().equals(VET);long id=personal?profesional(a):c;
        // Los nombres de tabla y columna proceden del rol, nunca de la solicitud.
        String tabla=personal?"horario_veterinario":"horario_veterinaria",col=personal?"codigo_veterinario":"codigo_veterinarias";
        int dia=entero(d.get("dia"),1,7);
        if("1".equals(String.valueOf(d.get("cerrado")))||Boolean.TRUE.equals(d.get("cerrado"))){db.cambiar("DELETE FROM "+tabla+" WHERE "+col+"=? AND dia=?",id,dia);return;}
        var inicio=hora(d.get("inicio"));var fin=hora(d.get("fin"));
        if(!fin.isAfter(inicio))throw invalido("La hora final debe ser posterior a la inicial");
        db.cambiar("INSERT INTO "+tabla+"("+col+",dia,inicio,fin) VALUES(?,?,?,?) ON DUPLICATE KEY UPDATE inicio=?,fin=?",id,dia,inicio,fin,inicio,fin);
    }
    @Transactional public void guardarProcedimiento(Actor a,Map<String,Object>d){
        a.exige(ADMIN);long c=vet.clinica(a);bloquear(c);
        String nombre=texto(d,"nombre",50,true);int duracion=entero(d.get("duracion_minutos"),5,720);
        db.cambiar("INSERT INTO procedimiento(codigo_veterinarias,nombre,duracion_minutos) VALUES(?,?,?) ON DUPLICATE KEY UPDATE duracion_minutos=?",c,nombre,duracion,duracion);
    }
    private record Ventana(LocalTime inicio,LocalTime fin){}
    private Optional<Ventana> ventana(long c,long p,LocalDate dia,boolean bloqueo){
        String sufijo=bloqueo?" FOR UPDATE":"";int d=dia.getDayOfWeek().getValue();
        var h=db.lista("SELECT inicio,fin FROM horario_veterinaria WHERE codigo_veterinarias=? AND dia=?"+sufijo,c,d);
        var v=db.lista("SELECT inicio,fin FROM horario_veterinario WHERE codigo_veterinario=? AND dia=?"+sufijo,p,d);
        if(h.isEmpty()||v.isEmpty())return Optional.empty();
        var hi=hora(h.getFirst().get("inicio"));var hf=hora(h.getFirst().get("fin"));var vi=hora(v.getFirst().get("inicio"));var vf=hora(v.getFirst().get("fin"));
        var i=hi.isAfter(vi)?hi:vi;var f=hf.isBefore(vf)?hf:vf;
        return f.isAfter(i)?Optional.of(new Ventana(i,f)):Optional.empty();
    }
    public void validar(long c,long p,LocalDateTime inicio,int duracion){
        var fin=inicio.plusMinutes(duracion);var w=ventana(c,p,inicio.toLocalDate(),true).orElseThrow(()->conflicto("No hay horario disponible ese día"));
        if(!inicio.toLocalDate().equals(fin.toLocalDate())||inicio.toLocalTime().isBefore(w.inicio())||fin.toLocalTime().isAfter(w.fin()))throw conflicto("La cita no cabe en el horario del profesional y la clínica");
    }
    public boolean ocupada(long u,long p,LocalDateTime inicio,int duracion,long excepto,boolean bloqueo){
        return !db.lista("SELECT c.codigo_cita FROM cita c JOIN usuario_cita uc ON uc.codigo_cita=c.codigo_cita WHERE (uc.codigo_usuario=? OR c.codigo_veterinario=?) AND c.fecha<? AND TIMESTAMPADD(MINUTE,c.duracion_minutos,c.fecha)>? AND c.codigo_cita<>?"+(bloqueo?" FOR UPDATE":""),u,p,inicio.plusMinutes(duracion),inicio,excepto).isEmpty();
    }
    // Consulta orientativa; la reserva definitiva vuelve a comprobar todo bajo bloqueo.
    public List<String> turnos(Actor a,long c,long p,long procedimiento,LocalDate dia){
        a.exige(USUARIO);vet.aprobada(c);
        if(db.lista("SELECT codigo_veterinario FROM veterinario WHERE codigo_veterinario=? AND codigo_veterinarias=?",p,c).isEmpty())throw invalido("Veterinario de otra clínica");
        var pr=db.lista("SELECT duracion_minutos FROM procedimiento WHERE codigo_procedimiento=? AND codigo_veterinarias=?",procedimiento,c).stream().findFirst().orElseThrow(()->invalido("Procedimiento no disponible"));
        int duracion=(int)n(pr,"duracion_minutos");var w=ventana(c,p,dia,false);List<String> turnos=new ArrayList<>();if(w.isEmpty())return turnos;
        var inicio=dia.atTime(w.get().inicio());var fin=dia.atTime(w.get().fin());var limite=LocalDateTime.now(ZoneId.of("America/Bogota")).plusHours(2);
        for(var f=inicio;!f.plusMinutes(duracion).isAfter(fin);f=f.plusMinutes(15))if(!f.isBefore(limite)&&!ocupada(a.id(),p,f,duracion,0,false))turnos.add(f.toString());
        return turnos;
    }
}
