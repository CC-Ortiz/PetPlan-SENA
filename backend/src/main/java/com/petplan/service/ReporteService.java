package com.petplan.service;

import org.springframework.stereotype.Service;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.*;
import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class ReporteService {
    interface Estrategia { String titulo(); List<String> lineas(Map<String,Object> fila); }
    static class Historial implements Estrategia {
        public String titulo(){return "Historial clínico";}
        public List<String> lineas(Map<String,Object> f){return List.of(campo(f,"diagnostico","Diagnóstico"),campo(f,"observaciones","Observaciones"));}
    }
    static String campo(Map<String,Object> f,String k,String l){return l+": "+Objects.toString(f.get(k),"Sin registrar");}
    public byte[] generar(List<Map<String,Object>> filas)throws IOException{return generar(filas,Map.of());}
    public byte[] generar(List<Map<String,Object>> filas,Map<String,String> filtros)throws IOException {
        return generar(filas,filtros,new Historial());
    }
    private byte[] generar(List<Map<String,Object>> filas,Map<String,String> filtros,Estrategia estrategia)throws IOException {
        try(var doc=new PDDocument();var out=new ByteArrayOutputStream()){
            doc.getDocumentInformation().setTitle("PetPlan | "+estrategia.titulo());
            doc.getDocumentInformation().setAuthor("PetPlan");
            var normal=new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            var negrita=new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            // Construcción de páginas con cabecera, bloques de registro y pie repetidos.
            try(var pdf=new Paginas(doc,normal,negrita,estrategia.titulo(),filas.size())){
                pdf.nueva();
                pdf.seccion("RESUMEN DE LA CONSULTA");
                pdf.parrafo("Registros encontrados: "+filas.size());
                pdf.parrafo("Mascota: "+valor(filtros,"mascota","Todas las autorizadas")+"  |  Cita: "+valor(filtros,"cita","No aplica"));
                pdf.parrafo("Desde: "+valor(filtros,"desde","Sin límite")+"  |  Hasta: "+valor(filtros,"hasta","Sin límite"));
                pdf.espacio(14);
                if(filas.isEmpty())pdf.parrafo("Sin registros para los filtros seleccionados.");
                int numero=0;
                for(var fila:filas){
                    pdf.reserva(64);
                    pdf.seccion(String.format(Locale.ROOT,"REGISTRO %02d  |  %s",++numero,Objects.toString(fila.get("fecha_hc"),"Sin fecha")));
                    pdf.parrafo(campo(fila,"nombre_mascota","Mascota"));
                    pdf.parrafo(campo(fila,"codigo_historia_clinica","Código de historia"));
                    for(String linea:estrategia.lineas(fila))pdf.parrafo(linea);
                    pdf.espacio(12);
                }
            }
            doc.save(out);return out.toByteArray();
        }
    }
    private static String valor(Map<String,String> f,String k,String defecto){String v=f.get(k);return v==null||v.isBlank()?defecto:v;}
    private static String limpio(String s,PDFont f)throws IOException{
        StringBuilder b=new StringBuilder();
        for(int cp:s.codePoints().toArray()){
            if(cp=='\n'||cp=='\r'||cp=='\t'){b.append(' ');continue;}
            if(Character.isISOControl(cp)){b.append(' ');continue;}
            String c=new String(Character.toChars(cp));
            try{f.encode(c);b.append(c);}catch(IllegalArgumentException e){b.append('?');}
        }return b.toString();
    }
    private static float ancho(String s,PDFont f,float size)throws IOException{return f.getStringWidth(s)/1000f*size;}
    private static List<String> envolver(String texto,PDFont f,float size,float max)throws IOException {
        List<String> lineas=new ArrayList<>();String actual="";
        for(String palabra:limpio(texto,f).split("\\s+")){
            if(palabra.isEmpty())continue;
            String propuesta=actual.isEmpty()?palabra:actual+" "+palabra;
            if(ancho(propuesta,f,size)<=max){actual=propuesta;continue;}
            if(!actual.isEmpty()){lineas.add(actual);actual="";}
            for(char ch:palabra.toCharArray()){
                if(ancho(actual+ch,f,size)>max&&!actual.isEmpty()){lineas.add(actual);actual="";}
                actual+=ch;
            }
        }
        if(!actual.isEmpty())lineas.add(actual);if(lineas.isEmpty())lineas.add("");return lineas;
    }
    private static final class Paginas implements AutoCloseable {
        private final PDDocument doc;private final PDFont normal,negrita;private final String titulo;private final int total;
        private final float x=42,w=PDRectangle.A4.getWidth()-84,alto=PDRectangle.A4.getHeight();
        private final String momento=LocalDateTime.now(ZoneId.of("America/Bogota")).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        private PDPageContentStream cs;private float y;private int numero;
        Paginas(PDDocument doc,PDFont normal,PDFont negrita,String titulo,int total){this.doc=doc;this.normal=normal;this.negrita=negrita;this.titulo=titulo;this.total=total;}
        private void rect(float x,float y,float w,float h,int r,int g,int b)throws IOException{cs.setNonStrokingColor(r/255f,g/255f,b/255f);cs.addRect(x,y,w,h);cs.fill();}
        private void texto(String t,float x,float y,PDFont f,float size,int r,int g,int b)throws IOException{
            cs.beginText();cs.setFont(f,size);cs.setNonStrokingColor(r/255f,g/255f,b/255f);cs.newLineAtOffset(x,y);cs.showText(limpio(t,f));cs.endText();
        }
        void nueva()throws IOException{
            cerrarPagina();var page=new PDPage(PDRectangle.A4);doc.addPage(page);cs=new PDPageContentStream(doc,page);numero++;
            rect(0,alto-112,PDRectangle.A4.getWidth(),112,1,83,74);
            texto("PETPLAN",x,alto-34,negrita,13,255,255,255);
            texto(titulo,x,alto-65,negrita,25,255,255,255);
            texto("Generado: "+momento+" (Colombia)  |  "+total+" registros",x,alto-89,normal,10,221,241,236);
            y=alto-138;
        }
        void reserva(float h)throws IOException{if(y-h<60)nueva();}
        void seccion(String t)throws IOException{
            var lineas=envolver(t,negrita,10,w-20);reserva(lineas.size()*15+17);float altura=lineas.size()*15+12;
            rect(x,y-altura+6,w,altura,225,243,239);float pos=y-8;
            for(String l:lineas){texto(l,x+10,pos,negrita,10,1,83,74);pos-=15;}
            y-=altura+5;
        }
        void parrafo(String t)throws IOException{
            for(String linea:envolver(t,normal,11,w-12)){reserva(17);texto(linea,x+6,y,normal,11,31,41,55);y-=16;}y-=4;
        }
        void espacio(float h){y-=h;}
        private void cerrarPagina()throws IOException{
            if(cs==null)return;
            try{rect(x,48,w,1,211,225,222);texto("PetPlan | Información clínica de uso autorizado",x,33,normal,8,90,105,108);texto("Página "+numero,x+w-54,33,normal,8,90,105,108);}finally{cs.close();cs=null;}
        }
        @Override public void close()throws IOException{cerrarPagina();}
    }
}
