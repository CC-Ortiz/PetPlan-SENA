@extends('layouts.portal')
@section('titulo','Panel de administración')
@section('contenido')
<section class="pp-role-hero"><div><span class="pp-eyebrow">GESTIÓN DEL ESTABLECIMIENTO</span><h2>Operación de mi veterinaria</h2><p>Coordina al equipo, revisa la agenda de la clínica y define los horarios de atención.</p></div><a class="btn btn-primary" href="{{route('agenda.configuracion')}}">Configurar horarios</a></section>
@include('portal.partials.resumen')
<div class="pp-dashboard-columns">
<section class="card pp-dashboard-card"><div class="card-header pp-section-header"><h2>Equipo veterinario</h2><a class="pp-link" href="{{route('cuentas')}}">Gestionar</a></div><div class="pp-table"><table><thead><tr><th>Profesional</th><th>Licencia</th></tr></thead><tbody>@forelse($equipo as $v)<tr><td>{{$v['nombres_vet']}} {{$v['apellidos_vet']}}</td><td>{{$v['num_licencia']}}</td></tr>@empty<tr><td colspan="2">No hay profesionales para mostrar.</td></tr>@endforelse</tbody></table></div></section>
@include('portal.partials.agenda-lista',['tituloLista'=>'Agenda de la clínica hoy','lista'=>$agendaHoy])
</div>
@include('portal.partials.accesos')
@endsection
