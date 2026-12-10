@extends('layouts.portal')
@section('titulo','Agendar cita')
@section('contenido')
<div class="pp-panel"><form method="get" class="pp-form" action="{{route('citas.create')}}">
<label>Veterinaria<select name="veterinaria" required><option value="">Seleccionar</option>@foreach($clinicas as $c)<option value="{{$c['codigo_veterinarias']}}" @selected($seleccion==$c['codigo_veterinarias'])>{{$c['nombre']}}</option>@endforeach</select></label>
<button class="btn btn-primary">Elegir veterinaria</button></form></div>
@if($seleccion)
@if(empty($mascotas))<div class="pp-panel">Registra una mascota antes de agendar. <a class="pp-link" href="{{route('mascotas.create')}}">Registrar mascota</a></div>
@elseif(empty($profesionales)||empty($procedimientos))<div class="pp-panel">La veterinaria aún no tiene profesionales o procedimientos configurados.</div>
@else
<div class="pp-panel"><h2>Consultar disponibilidad</h2><form method="get" class="pp-form" action="{{route('citas.create')}}"><input type="hidden" name="veterinaria" value="{{$seleccion}}">
<label>Veterinario<select name="profesional" required><option value="">Seleccionar</option>@foreach($profesionales as $p)<option value="{{$p['codigo_veterinario']}}" @selected($profesional==$p['codigo_veterinario'])>{{$p['nombres_vet']}} {{$p['apellidos_vet']}}</option>@endforeach</select></label>
<label>Procedimiento<select name="procedimiento" required><option value="">Seleccionar</option>@foreach($procedimientos as $p)<option value="{{$p['codigo_procedimiento']}}" @selected($procedimiento==$p['codigo_procedimiento'])>{{$p['nombre']}} ({{$p['duracion_minutos']}} min)</option>@endforeach</select></label>
<label>Fecha (Colombia)<input type="date" name="dia" required min="{{now('America/Bogota')->toDateString()}}" value="{{$dia}}"></label><button class="btn btn-primary">Ver horarios disponibles</button></form></div>
@if($turnos!==null)<div class="pp-panel"><h2>Reservar atención</h2>
@if(empty($turnos))<p>No hay horarios disponibles para esta selección. Elige otra fecha o profesional.</p>
@else<form method="post" class="pp-form" action="{{route('citas.store')}}">@csrf
<input type="hidden" name="codigo_veterinarias" value="{{$seleccion}}"><input type="hidden" name="codigo_veterinario" value="{{$profesional}}"><input type="hidden" name="codigo_procedimiento" value="{{$procedimiento}}">
<label>Mascota<select name="codigo_mascota" required><option value="">Seleccionar</option>@foreach($mascotas as $m)<option value="{{$m['codigo_mascota']}}" @selected(old('codigo_mascota')==$m['codigo_mascota'])>{{$m['nombre_mascota']}}</option>@endforeach</select></label>
<label>Hora<select name="fecha" required><option value="">Seleccionar</option>@foreach($turnos as $t)<option value="{{$t}}" @selected(old('fecha')===$t)>{{substr($t,11,5)}}</option>@endforeach</select></label>
<label>Descripción<textarea name="descripcion">{{old('descripcion')}}</textarea></label><button class="btn btn-primary">Agendar</button></form><p class="pp-muted">Los horarios se comprueban nuevamente al guardar. Anticipación mínima: dos horas.</p>@endif</div>@endif
@endif @endif
@endsection
