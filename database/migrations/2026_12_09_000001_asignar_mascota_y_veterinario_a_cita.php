<?php
use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;
return new class extends Migration {
    public function up(): void {
        Schema::table('cita', function (Blueprint $table) {
            $table->unsignedInteger('codigo_mascota')->nullable();
            $table->unsignedInteger('codigo_veterinario')->nullable();
            $table->foreign('codigo_mascota','fk_cita_mascota')->references('codigo_mascota')->on('mascota')->onDelete('restrict')->onUpdate('cascade');
            $table->foreign('codigo_veterinario','fk_cita_profesional')->references('codigo_veterinario')->on('veterinario')->onDelete('restrict')->onUpdate('cascade');
            $table->index(['codigo_veterinario','fecha'],'idx_cita_vet_fecha');
        });
    }
    public function down(): void {
        Schema::table('cita', function (Blueprint $table) {
            $table->dropForeign('fk_cita_mascota'); $table->dropForeign('fk_cita_profesional');
            $table->dropIndex('idx_cita_vet_fecha');
            $table->dropColumn(['codigo_mascota','codigo_veterinario']);
        });
    }
};
