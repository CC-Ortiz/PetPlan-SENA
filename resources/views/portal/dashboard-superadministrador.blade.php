@extends('layouts.portal')
@section('titulo','Panel de superadministración')
@section('contenido')
<section class="pp-role-hero"><div><span class="pp-eyebrow">GOBIERNO DE LA PLATAFORMA</span><h2>Gestión global de PetPlan</h2><p>Supervisa establecimientos, solicitudes de aprobación y cuentas administrativas.</p></div><a class="btn btn-primary" href="{{route('veterinarias.index')}}">Gestionar veterinarias</a></section>
@include('portal.partials.resumen')
<div class="pp-dashboard-columns">
<section class="card pp-dashboard-card"><div class="card-header pp-section-header"><h2>Solicitudes pendientes</h2><a class="pp-link" href="{{route('veterinarias.index')}}">Revisar</a></div><ul class="activity-list">@forelse($clinicas??[] as $c)<li><div class="activity-icon" aria-hidden="true">🏥</div><div class="activity-text"><p><strong>{{$c['nombre']}}</strong></p><span class="time">NIT: {{$c['nit']}}</span></div><span class="pp-status is-pending">Pendiente</span></li>@empty<li>No hay solicitudes pendientes para mostrar.</li>@endforelse</ul></section>
<section class="card pp-dashboard-card"><div class="card-header"><h2>Estado de establecimientos</h2></div><div class="pp-table"><table><thead><tr><th>Estado</th><th>Total</th></tr></thead><tbody>@foreach(['Aprobada','Pendiente','Rechazada','Inactiva'] as $e)<tr><td>{{$e}}</td><td>{{count(array_filter($resumenClinicas,fn($c)=>$c['estado']===$e))}}</td></tr>@endforeach</tbody></table></div></section>
</div>
<section class="card pp-dashboard-card"><div class="card-header pp-section-header"><h2>Cuentas administrativas</h2><a class="pp-link" href="{{route('cuentas')}}">Gestionar cuentas</a></div><div class="pp-table"><table><thead><tr><th>Nombre</th><th>Correo</th></tr></thead><tbody>@forelse($cuentasAdmin as $a)<tr><td>{{$a['nombres']}} {{$a['apellidos']}}</td><td>{{$a['email']}}</td></tr>@empty<tr><td colspan="2">No hay cuentas para mostrar.</td></tr>@endforelse</tbody></table></div></section>
@include('portal.partials.accesos')
@endsection
