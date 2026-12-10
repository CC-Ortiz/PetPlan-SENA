@extends('layouts.portal')
@section('titulo','Disponibilidad y horarios')
@section('contenido')
@php($admin=session('petplan_usuario.rol')==='ADMINISTRADOR')
@php($dias=[1=>'Lunes',2=>'Martes',3=>'Miércoles',4=>'Jueves',5=>'Viernes',6=>'Sábado',7=>'Domingo'])
<div class="pp-panel"><h2>Horario de la veterinaria</h2><div class="pp-table"><table><thead><tr><th>Día</th><th>Horario</th></tr></thead><tbody>@foreach($dias as $d=>$nombre)@php($h=collect($clinica)->firstWhere('dia',$d))<tr><td>{{$nombre}}</td><td>{{$h?substr($h['inicio'],0,5).' – '.substr($h['fin'],0,5):'Cerrado'}}</td></tr>@endforeach</tbody></table></div></div>
@if(!$admin)<div class="pp-panel"><h2>Mi disponibilidad</h2><div class="pp-table"><table><thead><tr><th>Día</th><th>Horario</th></tr></thead><tbody>@foreach($dias as $d=>$nombre)@php($h=collect($personal)->firstWhere('dia',$d))<tr><td>{{$nombre}}</td><td>{{$h?substr($h['inicio'],0,5).' – '.substr($h['fin'],0,5):'No disponible'}}</td></tr>@endforeach</tbody></table></div></div>@endif
<div class="pp-panel"><h2>{{$admin?'Editar horario del establecimiento':'Editar mi horario personal'}}</h2>
<form class="pp-form" method="post" action="{{route('agenda.horario')}}">@csrf @method('PUT')
<label>Día<select name="dia">@foreach($dias as $d=>$nombre)<option value="{{$d}}">{{$nombre}}</option>@endforeach</select></label>
<label>Desde<input type="time" name="inicio" value="08:00"></label><label>Hasta<input type="time" name="fin" value="17:00"></label>
<label><input style="width:auto;display:inline" type="checkbox" name="cerrado" value="1"> Cerrar / no disponible ese día</label>
<button class="btn btn-primary">Guardar horario</button></form><p class="pp-muted">La disponibilidad es semanal y se aplica a nuevas reservas y reprogramaciones. Las citas existentes conservan su horario.</p></div>
<div class="pp-panel"><h2>Procedimientos</h2><div class="pp-table"><table><thead><tr><th>Procedimiento</th><th>Duración (minutos)</th></tr></thead><tbody>@forelse($procedimientos as $p)<tr><td>{{$p['nombre']}}</td><td>{{$p['duracion_minutos']}}</td></tr>@empty<tr><td colspan="2">Sin procedimientos configurados.</td></tr>@endforelse</tbody></table></div>
@if($admin)<form class="pp-form" method="post" action="{{route('agenda.procedimientos')}}">@csrf<label>Nombre<input name="nombre" required maxlength="50" placeholder="Consulta general"></label><label>Duración en minutos<input type="number" name="duracion_minutos" min="5" max="720" required value="30"></label><button class="btn btn-primary">Guardar procedimiento</button><p class="pp-muted">Si el nombre ya existe, se actualiza su duración para nuevas reservas.</p></form>@endif</div>
@endsection
