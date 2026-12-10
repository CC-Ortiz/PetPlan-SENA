    <section class="card pp-dashboard-card" aria-labelledby="accesos">
        <div class="card-header"><h2 id="accesos">Accesos Rápidos</h2></div>
        <div class="pp-quick-grid">
            @foreach($accesos as $acceso)
                <a class="pp-quick" href="{{ route($acceso['ruta']) }}"><span class="activity-icon" aria-hidden="true">{{ $acceso['icono'] }}</span><span><strong>{{ $acceso['titulo'] }}</strong><small>{{ $acceso['descripcion'] }}</small></span><span aria-hidden="true">›</span></a>
            @endforeach
        </div>
    </section>
