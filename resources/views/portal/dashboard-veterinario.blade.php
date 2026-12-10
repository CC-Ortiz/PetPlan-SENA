@extends('layouts.portal')
@section('titulo','Panel veterinario')
@section('contenido')
<section class="pp-role-hero"><div><span class="pp-eyebrow">ATENCIÓN CLÍNICA</span><h2>Mi agenda profesional</h2><p>Consulta las atenciones asignadas a tu cuenta y gestiona tu disponibilidad.</p></div><a class="btn btn-primary" href="{{route('agenda.configuracion')}}">Mi disponibilidad</a></section>
@include('portal.partials.resumen')
<div class="pp-dashboard-columns">
@include('portal.partials.agenda-lista',['tituloLista'=>'Agenda de hoy','lista'=>$agendaHoy])
@include('portal.partials.agenda-lista',['tituloLista'=>'Atenciones terminadas por confirmar','lista'=>array_slice($porCerrar,0,8)])
</div>
@include('portal.partials.accesos')
@endsection
