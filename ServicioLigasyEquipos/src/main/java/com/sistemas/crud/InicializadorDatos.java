package com.sistemas.crud;

import java.util.Arrays;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class InicializadorDatos implements CommandLineRunner {

    private final LigaRepositorio ligarepo;
    private final EquipoRepositorio equiporepo;

    @Override
    public void run(String... args) throws Exception {
        if (ligarepo.count() == 0) {
            crearLigaConEquipos("Liga 1 Perú", "Perú", Arrays.asList(
                    "Universitario de Deportes",
                    "Alianza Lima",
                    "Sporting Cristal",
                    "FBC Melgar",
                    "Cienciano",
                    "Cusco FC",
                    "Sport Huancayo",
                    "ADT de Tarma"
            ));

            crearLigaConEquipos("Argentina", "Argentina", Arrays.asList(
                    "River Plate",
                    "Boca Juniors",
                    "Racing Club",
                    "Independiente",
                    "San Lorenzo",
                    "Vélez Sarsfield",
                    "Estudiantes de La Plata",
                    "Newell's Old Boys"
            ));

            crearLigaConEquipos("Brasileirão", "Brasil", Arrays.asList(
                    "Flamengo",
                    "Palmeiras",
                    "São Paulo FC",
                    "Corinthians",
                    "Fluminense",
                    "Atlético Mineiro",
                    "Grêmio",
                    "Internacional"
            ));

            crearLigaConEquipos("Premier League", "Inglaterra", Arrays.asList(
                    "Manchester City",
                    "Arsenal FC",
                    "Liverpool FC",
                    "Manchester United",
                    "Chelsea FC",
                    "Tottenham Hotspur",
                    "Aston Villa",
                    "Newcastle United"
            ));

            crearLigaConEquipos("LaLiga", "España", Arrays.asList(
                    "Real Madrid",
                    "FC Barcelona",
                    "Atlético de Madrid",
                    "Athletic Club",
                    "Real Sociedad",
                    "Real Betis",
                    "Villarreal CF",
                    "Sevilla FC"
            ));

            crearLigaConEquipos("Serie A", "Italia", Arrays.asList(
                    "Inter de Milán",
                    "AC Milan",
                    "Juventus",
                    "Napoli",
                    "AS Roma",
                    "SS Lazio",
                    "Atalanta",
                    "Fiorentina"
            ));
        }
    }

    private void crearLigaConEquipos(String nombreLiga, String pais, List<String> nombresEquipos) {
        Liga liga = new Liga();
        liga.setNombre(nombreLiga);
        liga.setPais(pais);
        Liga ligaGuardada = ligarepo.save(liga);

        for (String nombreEquipo : nombresEquipos) {
            Equipo equipo = new Equipo();
            equipo.setNombre(nombreEquipo);
            equipo.setLiga(ligaGuardada);
            equiporepo.save(equipo);
        }
    }
}
