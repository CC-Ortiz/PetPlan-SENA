<?php
use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;
return new class extends Migration {
    public function up(): void {
        Schema::create('horario_veterinaria', function (Blueprint $t) {
            $t->engine='InnoDB'; $t->unsignedInteger('codigo_veterinarias'); $t->unsignedTinyInteger('dia');
            $t->time('inicio'); $t->time('fin'); $t->primary(['codigo_veterinarias','dia']);
            $t->foreign('codigo_veterinarias')->references('codigo_veterinarias')->on('veterinarias')->onDelete('cascade');
        });
        Schema::create('horario_veterinario', function (Blueprint $t) {
            $t->engine='InnoDB'; $t->unsignedInteger('codigo_veterinario'); $t->unsignedTinyInteger('dia');
            $t->time('inicio'); $t->time('fin'); $t->primary(['codigo_veterinario','dia']);
            $t->foreign('codigo_veterinario')->references('codigo_veterinario')->on('veterinario')->onDelete('cascade');
        });
        Schema::create('procedimiento', function (Blueprint $t) {
            $t->engine='InnoDB'; $t->increments('codigo_procedimiento'); $t->unsignedInteger('codigo_veterinarias');
            $t->string('nombre',50); $t->unsignedSmallInteger('duracion_minutos');
            $t->unique(['codigo_veterinarias','nombre']);
            $t->foreign('codigo_veterinarias')->references('codigo_veterinarias')->on('veterinarias')->onDelete('cascade');
        });
        Schema::table('cita', fn(Blueprint $t)=>$t->unsignedSmallInteger('duracion_minutos')->default(30));
    }
    public function down(): void {
        Schema::table('cita',fn(Blueprint $t)=>$t->dropColumn('duracion_minutos'));
        Schema::dropIfExists('procedimiento'); Schema::dropIfExists('horario_veterinario'); Schema::dropIfExists('horario_veterinaria');
    }
};
