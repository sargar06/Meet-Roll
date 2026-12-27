// Mapa de eventos con Leaflet (https://leafletjs.com).
//
// La clase MapaWeb de Java llama a las funciones iniciar, mostrarEventos, mostrarPunto y mostrarRadio.
// En el otro sentido, la página avisa a Java con los métodos del objeto "puente", que crea MapaWeb.

const mapa = L.map('mapa', { zoomControl: false });
L.control.zoom({ zoomInTitle: 'Acercar', zoomOutTitle: 'Alejar' }).addTo(mapa);

// El mapa es un mosaico de imágenes de 256x256 píxeles que se piden a OpenStreetMap según se
// necesitan. Su licencia obliga a citarlos en una esquina.
const imagenes = L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
    maxZoom: 19,
    attribution: '© colaboradores de OpenStreetMap (openstreetmap.org/copyright)'
}).addTo(mapa);
mapa.attributionControl.setPrefix('Leaflet');

const aviso = document.getElementById('aviso');
imagenes.on('tileerror', () => aviso.hidden = false);
imagenes.on('tileload', () => aviso.hidden = true);

const marcadores = L.layerGroup().addTo(mapa);
let circulo = null;      // zona en la que se busca, o null si no hay límite de distancia
let ultimosEventos = ''; // para no volver a dibujar los marcadores si no han cambiado

function iniciar(latitud, longitud, zoom) {
    mapa.on('move', () => {
        if (circulo) {
            circulo.setLatLng(mapa.getCenter());
        }
    });
    // moveend: el usuario ha soltado el mapa o ha cambiado el zoom.
    mapa.on('moveend', () => {
        // wrap: si se da la vuelta al mundo, la longitud vuelve a estar entre -180 y 180.
        const centro = mapa.getCenter().wrap();
        puente.mapaMovido(centro.lat, centro.lng);
    });
    mapa.on('click', e => {
        const punto = e.latlng.wrap();
        puente.mapaPulsado(punto.lat, punto.lng);
    });
    mapa.setView([latitud, longitud], zoom);
}

// eventos: lista de EventoDTO en JSON.
function mostrarEventos(eventos) {
    if (eventos === ultimosEventos) {
        return;
    }
    ultimosEventos = eventos;
    marcadores.clearLayers();

    // Una tienda puede tener varios eventos en el mismo punto. Se agrupan en un solo marcador con
    // el número de eventos: si no, quedarían uno encima de otro y solo se vería el último.
    const porLugar = {};
    for (const evento of JSON.parse(eventos)) {
        const clave = evento.lugar.latitud + ',' + evento.lugar.longitud;
        porLugar[clave] = porLugar[clave] || [];
        porLugar[clave].push(evento);
    }

    for (const grupo of Object.values(porLugar)) {
        const lugar = grupo[0].lugar;
        const marcador = L.marker([lugar.latitud, lugar.longitud], { icon: icono(grupo.length) });
        marcador.bindTooltip(texto(grupo.length === 1 ? grupo[0].titulo : lugar.nombre));
        marcador.on('click', () => {
            marcador.closeTooltip();
            puente.marcadorPulsado(grupo[0].id);
        });
        marcador.addTo(marcadores);
    }
}

// Marca un solo punto. Se usa en el formulario de eventos.
function mostrarPunto(latitud, longitud) {
    marcadores.clearLayers();
    L.marker([latitud, longitud], { icon: icono(1) }).addTo(marcadores);
}

// Dibuja la zona en la que se busca y ajusta el zoom para que se vea entera. 0 = sin límite.
function mostrarRadio(km) {
    if (circulo) {
        circulo.remove();
        circulo = null;
    }
    if (km > 0) {
        circulo = L.circle(mapa.getCenter(), {
            radius: km * 1000, color: '#4A77A8', weight: 1, fillOpacity: 0.06, interactive: false
        }).addTo(mapa);
        mapa.setZoom(mapa.getBoundsZoom(circulo.getBounds()));
    }
}

// Marcador dibujado con SVG, con el número de eventos dentro si hay más de uno. iconAnchor es el
// píxel del dibujo que queda sobre el punto del mapa: la punta.
function icono(cantidad) {
    const numero = cantidad > 1 ? cantidad : '';
    return L.divIcon({
        className: 'marcador',
        html: `<svg width="30" height="38">
                   <path d="M15 37 C 11 29, 2 24, 2 14 A 13 13 0 0 1 28 14 C 28 24, 19 29, 15 37 Z"/>
                   <text x="15" y="19">${numero}</text>
               </svg>`,
        iconSize: [30, 38],
        iconAnchor: [15, 37],
        tooltipAnchor: [13, -23]
    });
}

// Leaflet interpreta como HTML los textos que recibe. Con textContent, un título que contenga
// etiquetas se ve tal cual en vez de ejecutarse.
function texto(contenido) {
    const elemento = document.createElement('span');
    elemento.textContent = contenido;
    return elemento;
}
