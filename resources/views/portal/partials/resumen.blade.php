    @if(!empty($avisos))
        <div class="pp-notice" role="status">@foreach($avisos as $aviso)<p>{{ $aviso }}</p>@endforeach</div>
    @endif
    @if(count($estadisticas))
    <div class="stats-grid">
        @foreach($estadisticas as $stat)
            <a class="stat-card" href="{{ route($stat['ruta']) }}">
                <div class="stat-icon {{ $stat['color'] }}" aria-hidden="true">{{ $stat['icono'] }}</div>
                <div class="stat-details"><h3>{{ $stat['titulo'] }}</h3><p class="stat-number">{{ $stat['total'] ?? '—' }}</p></div>
            </a>
        @endforeach
    </div>
    @endif
