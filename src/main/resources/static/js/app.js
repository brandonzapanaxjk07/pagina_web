(() => {
    'use strict';

    const $ = (selector, raiz = document) => raiz.querySelector(selector);
    const $$ = (selector, raiz = document) => [...raiz.querySelectorAll(selector)];

    const PUNO = [-15.8402, -70.0219];

    const estado = {
        usuario: null,
        canchas: [],
        misCanchas: [],
        perfiles: [],
        partidos: [],
        reservas: [],
        publicas: [],
        solicitudes: [],
        cambios: [],
        misCambios: [],
        frecuencia: [],
        boletas: [],
        boletasAdmin: [],
        slotsSel: new Set(),
        aceptarGrupo: null,
        interesados: [],
        interesadosReserva: null,
        admin: [],
        gestion: [],
        amigos: [],
        solicitudesAmistad: { recibidas: [], enviadas: [] },
        canchasEncargados: [],
        perfilResultados: [],
        perfilMi: null,
        perfilVista: 'mi',
        disp: null,
        dep: 'Todos',
        canchaSel: null,
        reservaCancha: null,
        adminCancha: null,
        adminCanchaEdit: null,
        adminVista: 'resumen',
        encVista: 'resumen',
        nivel: 'Todos los niveles',
        recJugador: null,
        recEstrellas: 0,
        reservaFecha: hoy(),
        mapa: null,
        capaMarcadores: null,
        marcadores: new Map(),
        reservaMapa: null,
        reservaMarcador: null
    };

    const niveles = ['Principiante', 'Intermedio', 'Avanzado'];

    function hoy() {
        const fecha = new Date();
        const mes = String(fecha.getMonth() + 1).padStart(2, '0');
        const dia = String(fecha.getDate()).padStart(2, '0');
        return `${fecha.getFullYear()}-${mes}-${dia}`;
    }

    function rolUsuario() {
        return estado.usuario
            ? String(estado.usuario.rol || '').trim().toUpperCase()
            : '';
    }

    /** Administrador global: usuarios, contraseñas y control de la plataforma. */
    function esAdministrador() {
        return rolUsuario() === 'ADMINISTRADOR';
    }

    /** Encargado de cancha: acepta solicitudes solo de sus propias canchas. */
    function esEncargado() {
        const rol = rolUsuario();
        return rol === 'ENCARGADO' || rol === 'ADMIN';
    }

    /** Encargado o administrador: ambos tienen un panel dentro de la página. */
    function tienePanel() {
        return esAdministrador() || esEncargado();
    }

    /** Compatibilidad con llamadas antiguas: el antiguo ADMIN es encargado. */
    function esAdmin() {
        return esEncargado();
    }

    async function api(ruta, opciones = {}) {
        const config = {
            credentials: 'same-origin',
            ...opciones,
            headers: {
                ...(opciones.body ? { 'Content-Type': 'application/json' } : {}),
                ...(opciones.headers || {})
            }
        };

        const respuesta = await fetch(ruta, config);
        const texto = await respuesta.text();
        let datos = null;

        if (texto) {
            try {
                datos = JSON.parse(texto);
            } catch {
                datos = texto;
            }
        }

        if (!respuesta.ok) {
            const mensaje = (datos && datos.mensaje)
                || `No se pudo completar la operación (${respuesta.status})`;
            throw new Error(mensaje);
        }

        return datos;
    }

    function toast(mensaje) {
        const t = $('#toast');
        if (!t) return;

        t.textContent = mensaje;
        t.classList.add('show');

        clearTimeout(toast.temporizador);
        toast.temporizador = setTimeout(() => t.classList.remove('show'), 2600);
    }

    function escapar(texto) {
        return String(texto ?? '').replace(/[&<>"']/g, caracter => ({
            '&': '&amp;',
            '<': '&lt;',
            '>': '&gt;',
            '"': '&quot;',
            "'": '&#39;'
        }[caracter]));
    }

    function formatoFecha(iso) {
        if (!iso) return '';
        const fecha = new Date(iso);
        if (Number.isNaN(fecha.getTime())) return String(iso);

        return new Intl.DateTimeFormat('es-PE', {
            weekday: 'short',
            day: 'numeric',
            month: 'short',
            hour: '2-digit',
            minute: '2-digit'
        }).format(fecha);
    }

    function formatoHora(hora) {
        return hora ? String(hora).slice(0, 5) : '';
    }

    // ---------- Sesión ----------

    function drawAuth() {
        const contenedor = $('#auth');
        if (!contenedor) return;

        const navPartidos = $('#navPartidos');
        const navReservas = $('#navReservas');
        const navPerfil = $('#navPerfil');
        const navEncargado = $('#navEncargado');
        const navAreaAdmin = $('#navAreaAdmin');

        const administrador = esAdministrador();
        const encargado = esEncargado();

        // El administrador no solicita reservas ni se une a partidos.
        if (navPartidos) {
            navPartidos.hidden = !estado.usuario || administrador;
        }

        if (navReservas) {
            navReservas.hidden = !estado.usuario || administrador;
        }

        if (navPerfil) {
            navPerfil.hidden = !estado.usuario;
        }

        const buscadorTop = $('#buscarPersonasTop');
        if (buscadorTop) {
            buscadorTop.hidden = !estado.usuario || administrador;
        }

        // El administrador no busca personas ni usa amistades: su perfil
        // muestra a los encargados de cada cancha.
        const busquedaPerfil = $('#perfilBusqueda');
        if (busquedaPerfil) busquedaPerfil.hidden = administrador;

        const resultadoPerfil = $('#perfilResultado');
        if (administrador && resultadoPerfil) resultadoPerfil.innerHTML = '';

        const tabAmigos = $('#perfilTabAmigos');
        if (tabAmigos) tabAmigos.hidden = administrador;

        const tabSolicitudes = $('#perfilTabSolicitudes');
        if (tabSolicitudes) tabSolicitudes.hidden = administrador;

        if (navEncargado) {
            navEncargado.hidden = !tienePanel();
            navEncargado.textContent = administrador
                ? 'Administración'
                : 'Mi cancha';
        }

        if (navAreaAdmin) {
            navAreaAdmin.textContent = administrador
                ? 'Administración'
                : 'Área del encargado';
        }

        const grupoPublico = $('#grupoPublico');
        const grupoUsuarios = $('#grupoUsuarios');
        const grupoAdmin = $('#grupoAdmin');
        const publicoCta = $('#publicoCta');

        // Al iniciar sesion la parte superior solo muestra el area de usuario.
        if (grupoPublico) {
            grupoPublico.hidden = Boolean(estado.usuario);
        }

        if (grupoUsuarios) {
            grupoUsuarios.hidden = !estado.usuario;
        }

        if (grupoAdmin) {
            grupoAdmin.hidden = !tienePanel();
        }

        if (publicoCta) {
            publicoCta.hidden = Boolean(estado.usuario);
        }

        drawFiltroDeporte();

        if (estado.usuario) {
            const nombre = estado.usuario.nombres || 'Jugador';

            contenedor.innerHTML = `
                <span class="who">Hola, <b>${escapar(nombre)}</b></span>
                <button class="auth-btn ghost" id="btnSalir" type="button">Salir</button>
            `;

            $('#btnSalir').onclick = cerrarSesion;
        } else {
            contenedor.innerHTML = '';
        }

        actualizarArea();
    }

    function tabActivo() {
        const boton = $('nav button[data-tab][aria-selected="true"]');
        return boton ? boton.dataset.tab : 'canchas';
    }

    /** Muestra en el encabezado en qué área de la plataforma está el visitante. */
    function actualizarArea(tab = tabActivo()) {
        const pill = $('#areaActual');
        if (!pill) return;

        // La portada de canchas no se mezcla con Perfil ni con Reservar.
        const hero = $('.hero');
        if (hero) hero.hidden = tab === 'perfil' || tab === 'reservas';

        let texto = estado.usuario ? 'Área de usuarios' : 'Área pública';
        let clase = estado.usuario ? 'usuario' : '';

        if (tab === 'encargado') {
            texto = esAdministrador()
                ? 'Área de administración'
                : 'Área del encargado';
            clase = 'admin';
        } else if (estado.usuario && (tab === 'partidos' || tab === 'reservas')) {
            texto = 'Área de usuarios';
            clase = 'usuario';
        } else if (estado.usuario && tab === 'perfil') {
            texto = 'Área de usuarios';
            clase = 'usuario';
        }

        if (!estado.usuario) {
            texto = 'Área pública';
            clase = '';
        }

        const detalle = estado.usuario
            ? (estado.usuario.nombres || 'Sesión activa')
            : 'Explora sin cuenta';

        pill.textContent = `${texto} · ${detalle}`;
        pill.className = 'area-pill' + (clase ? ' ' + clase : '');
    }

    function deportesDisponibles() {
        const deportes = new Set();

        estado.canchas.forEach(cancha => {
            (cancha.deportes || []).forEach(deporte => deportes.add(deporte));
        });

        return [...deportes].sort((a, b) => a.localeCompare(b, 'es'));
    }

    /**
     * El filtro por deporte solo esta disponible para usuarios con sesion.
     * Se alimenta de los deportes reales de las canchas de la base de datos.
     */
    function drawFiltroDeporte() {
        const caja = $('#filtroMapa');
        const aviso = $('#filtroAviso');
        const seg = $('#fDep');

        if (!caja || !seg) return;

        const activo = Boolean(estado.usuario);

        caja.hidden = !activo;

        if (aviso) {
            aviso.hidden = activo;
        }

        if (!activo) {
            estado.dep = 'Todos';
            seg.innerHTML = '';
            return;
        }

        const deportes = ['Todos', ...deportesDisponibles()];

        if (!deportes.includes(estado.dep)) {
            estado.dep = 'Todos';
        }

        seg.innerHTML = deportes.map(deporte => `
            <button type="button" data-v="${escapar(deporte)}"
                    aria-pressed="${deporte === estado.dep}">${escapar(deporte)}</button>
        `).join('');
    }

    function abrirLogin() {
        const modal = $('#loginModal');
        const error = $('#loginError');

        $('#loginForm').reset();
        error.hidden = true;
        error.textContent = '';

        if (typeof modal.showModal === 'function') {
            modal.showModal();
        } else {
            modal.setAttribute('open', '');
        }

        setTimeout(() => $('#correo').focus(), 60);
    }

    /** Abre la sección de panel que corresponde al rol autenticado. */
    function irAPanelSegunRol() {

        if (tienePanel()) {
            const boton = $('#navEncargado');

            if (boton && !boton.hidden) {
                boton.click();
            }

            return;
        }

        const partidos = $('#navPartidos');

        if (partidos && !partidos.hidden) {
            partidos.click();
        }
    }

    async function despuesDeAutenticar() {

        drawAuth();

        try {
            await Promise.all([
                cargarCanchas(),
                cargarPerfiles(),
                cargarPartidos(),
                cargarReservas(),
                cargarBoletas(),
                cargarPublicas(),
                cargarMisCambios()
            ]);

            drawCanchas();
            fillPuestos();
            drawJugadores();
            drawPartidos();
            prepararReservas();
            drawReservas();
            drawPublicas();

            if (tienePanel()) {
                await cargarPanel();
            }

        } catch (e) {
            toast('No se pudieron cargar los datos: ' + e.message);
        }

        irAPanelSegunRol();
    }

    async function enviarLogin(evento) {
        evento.preventDefault();

        const boton = $('#btnLoginSubmit');
        const error = $('#loginError');

        boton.disabled = true;
        boton.textContent = 'Entrando...';
        error.hidden = true;

        try {
            estado.usuario = await api('/api/auth/login', {
                method: 'POST',
                body: JSON.stringify({
                    correo: $('#correo').value.trim(),
                    clave: $('#clave').value
                })
            });

            $('#loginModal').close();

            // La sesión se mantiene en esta misma página, sin saltar a otro panel.
            await despuesDeAutenticar();

        } catch (e) {
            error.textContent = e.message;
            error.hidden = false;
            boton.disabled = false;
            boton.textContent = 'Entrar';
        }
    }

    function actualizarCamposRegistro() {
        const encargado = $('#regRol') && $('#regRol').value === 'ENCARGADO';
        const caja = $('#regCanchaCampos');

        if (caja) {
            caja.hidden = !encargado;
        }

        ['regCanchaNombre', 'regCanchaDireccion',
         'regCanchaReferencias', 'regCanchaDetalles'].forEach(id => {
            const campo = $('#' + id);
            if (campo) campo.required = encargado;
        });
    }

    function abrirRegistro() {
        const modal = $('#registroModal');
        const error = $('#registroError');

        $('#registroForm').reset();
        error.hidden = true;
        error.textContent = '';
        actualizarCamposRegistro();

        if (typeof modal.showModal === 'function') {
            modal.showModal();
        } else {
            modal.setAttribute('open', '');
        }

        setTimeout(() => $('#regNombres').focus(), 60);
    }

    async function enviarRegistro(evento) {
        evento.preventDefault();

        const boton = $('#btnRegistroSubmit');
        const error = $('#registroError');

        boton.disabled = true;
        boton.textContent = 'Creando...';
        error.hidden = true;

        try {
            const fechaNac = $('#regFechaNac').value;
            const encargado = $('#regRol').value === 'ENCARGADO';

            estado.usuario = await api('/api/auth/registro', {
                method: 'POST',
                body: JSON.stringify({
                    nombres: $('#regNombres').value.trim(),
                    apellidos: $('#regApellidos').value.trim(),
                    genero: $('#regGenero').value,
                    fechaNac: fechaNac || null,
                    telefono: $('#regCelular').value.trim(),
                    correo: $('#regCorreo').value.trim(),
                    clave: $('#regClave').value,
                    rol: encargado ? 'ENCARGADO' : 'JUGADOR',
                    canchaNombre: encargado ? $('#regCanchaNombre').value.trim() : null,
                    canchaDireccion: encargado ? $('#regCanchaDireccion').value.trim() : null,
                    canchaReferencias: encargado ? $('#regCanchaReferencias').value.trim() : null,
                    canchaDetalles: encargado ? $('#regCanchaDetalles').value.trim() : null,
                    canchaSuperficie: encargado ? $('#regCanchaSuperficie').value : null,
                    canchaPrecio: encargado ? $('#regCanchaPrecio').value : null
                })
            });

            $('#registroModal').close();

            // La cuenta recién creada entra directamente en la misma página.
            await despuesDeAutenticar();

        } catch (e) {
            error.textContent = e.message;
            error.hidden = false;
            boton.disabled = false;
            boton.textContent = 'Crear cuenta';
        }
    }

    async function cerrarSesion() {
        try {
            await api('/api/auth/logout', { method: 'POST' });
        } catch {
            // La sesión local se cierra igual.
        }

        estado.usuario = null;
        estado.reservas = [];
        estado.publicas = [];
        estado.solicitudes = [];
        estado.cambios = [];
        estado.misCambios = [];
        estado.frecuencia = [];
        estado.misCanchas = [];
        estado.gestion = [];
        estado.amigos = [];
        estado.solicitudesAmistad = { recibidas: [], enviadas: [] };
        estado.canchasEncargados = [];
        estado.perfilResultados = [];
        estado.perfilMi = null;
        estado.perfilVista = 'mi';
        estado.adminVista = 'resumen';
        estado.encVista = 'resumen';
        estado.adminCanchaEdit = null;
        estado.disp = null;
        drawAuth();

        const resultadoPerfil = $('#perfilResultado');
        if (resultadoPerfil) resultadoPerfil.innerHTML = '';

        const campoPerfil = $('#perfilNombre');
        if (campoPerfil) campoPerfil.value = '';

        const campoTop = $('#buscarTopNombre');
        if (campoTop) campoTop.value = '';

        const perfilMi = $('#perfilMi');
        if (perfilMi) perfilMi.innerHTML = '';

        const perfilAmigos = $('#perfilAmigos');
        if (perfilAmigos) perfilAmigos.innerHTML = '';

        const perfilSolicitudes = $('#perfilSolicitudes');
        if (perfilSolicitudes) perfilSolicitudes.innerHTML = '';

        perfilTab('mi');

        drawMisCambios();

        // Las secciones privadas vuelven a Canchas al cerrar sesión.
        ['#partidos', '#reservas', '#perfil', '#encargado'].forEach(selector => {
            const seccion = $(selector);

            if (seccion && !seccion.hidden) {
                const tabCanchas = $('nav button[data-tab="canchas"]');
                if (tabCanchas) {
                    tabCanchas.click();
                }
            }
        });

        await cargarPartidos();

        drawCanchas();
        fillPuestos();
        drawJugadores();
        drawPartidos();

        toast('Sesión cerrada');
    }

    // ---------- Datos ----------

    async function cargarSesion() {
        try {
            const datos = await api('/api/auth/me');
            estado.usuario = datos && datos.autenticado ? datos : null;
        } catch {
            estado.usuario = null;
        }
    }

    async function cargarCanchas() {
        estado.canchas = await api('/api/canchas');

        if (estado.canchaSel === null && estado.canchas.length) {
            estado.canchaSel = estado.canchas[0].idCancha;
        }
    }

    async function cargarPerfiles() {
        estado.perfiles = await api('/api/jugadores/perfiles');
    }

    async function cargarPartidos() {
        estado.partidos = await api('/api/partidos');
    }

    async function cargarReservas() {

        if (!estado.usuario) {
            estado.reservas = [];
            return;
        }

        estado.reservas = await api('/api/reservas');
    }

    async function cargarSolicitudes() {

        if (!esEncargado()) {
            estado.solicitudes = [];
            return;
        }

        estado.solicitudes = await api('/api/reservas/todas');
    }

    async function cargarCambios() {

        if (!esEncargado()) {
            estado.cambios = [];
            return;
        }

        estado.cambios = await api('/api/reservas/solicitudes');
    }

    async function cargarMisCambios() {

        if (!estado.usuario || esAdministrador()) {
            estado.misCambios = [];
            return;
        }

        estado.misCambios = await api('/api/reservas/solicitudes/mias');
    }

    async function cargarMisCanchas() {

        if (!esEncargado()) {
            estado.misCanchas = [];
            return;
        }

        estado.misCanchas = await api('/api/canchas/mias');
    }

    async function cargarFrecuencia() {

        if (!esAdministrador()) {
            estado.frecuencia = [];
            return;
        }

        estado.frecuencia = await api('/api/reservas/frecuencia');
    }

    async function cargarBoletas() {

        if (!estado.usuario) {
            estado.boletas = [];
            return;
        }

        estado.boletas = await api('/api/reservas/boletas');
    }

    async function cargarBoletasAdmin() {

        if (!esEncargado()) {
            estado.boletasAdmin = [];
            return;
        }

        estado.boletasAdmin = await api('/api/reservas/boletas/todas');
    }

    async function cargarGestionJugadores() {

        if (!esAdministrador()) {
            estado.gestion = [];
            return;
        }

        estado.gestion = await api('/api/jugadores/gestion/lista');
    }

    /** Carga el panel que corresponde al rol autenticado. */
    async function cargarPanel() {

        if (esAdministrador()) {
            await cargarAdmin();
            return;
        }

        if (esEncargado()) {
            await cargarEncargado();
        }
    }

    /** Panel del encargado: solo sus canchas, solicitudes, cambios y boletas. */
    async function cargarEncargado() {

        await Promise.all([
            cargarCanchas(),
            cargarMisCanchas(),
            cargarSolicitudes(),
            cargarCambios(),
            cargarBoletasAdmin()
        ]);

        prepararEncargado();
        drawEncargado();
    }

    /** Panel del administrador: usuarios, frecuencia y partidos. */
    async function cargarAdmin() {

        if (!esAdministrador()) return;

        await Promise.all([
            cargarCanchas(),
            cargarGestionJugadores(),
            cargarPartidos(),
            cargarFrecuencia()
        ]);

        drawAdmin();
    }

    async function cargarPublicas() {

        if (!estado.usuario) {
            estado.publicas = [];
            return;
        }

        estado.publicas = await api('/api/reservas/publicas');
    }

    // ---------- Canchas y mapa ----------

    function canchasFiltradas() {
        return estado.canchas.filter(cancha =>
            estado.dep === 'Todos'
            || (cancha.deportes || []).includes(estado.dep)
        );
    }

    function canchaSeleccionada() {
        return estado.canchas.find(c => c.idCancha === estado.canchaSel) || null;
    }

    function drawCanchas() {
        const publico = !estado.usuario;
        const seccion = $('#canchas');
        if (seccion) seccion.classList.toggle('solo-mapa', publico);

        // Sin sesión no se listan canchas: la portada pública muestra solo
        // el mapa de Puno.
        if (publico) {
            const listaPublica = $('#lista');
            if (listaPublica) listaPublica.innerHTML = '';

            const detallePublico = $('#detalle');
            if (detallePublico) detallePublico.innerHTML = '';

            drawMapa();
            return;
        }

        const lista = canchasFiltradas();

        if (!lista.some(c => c.idCancha === estado.canchaSel) && lista.length) {
            estado.canchaSel = lista[0].idCancha;
        }

        $('#lista').innerHTML = lista.length
            ? lista.map(c => `
                <button class="card" type="button"
                        data-id="${c.idCancha}"
                        aria-current="${c.idCancha === estado.canchaSel}">
                    <h3>${escapar(c.nombre)}</h3>
                    <div class="meta">${escapar(c.direccion)}</div>
                    <div class="tags">
                        ${(c.deportes || []).map(d =>
                            `<span class="tag g">${escapar(d)}</span>`
                        ).join('')}
                        <span class="tag">${escapar(c.superficie)}</span>
                        ${c.techada ? '<span class="tag">Techada</span>' : ''}
                    </div>
                </button>
            `).join('')
            : '<div class="empty">No hay canchas para este deporte.</div>';

        drawMapa();
        drawDetalle();
    }

    function drawDetalle() {
        const cancha = canchaSeleccionada();
        const detalle = $('#detalle');

        if (!cancha) {
            detalle.innerHTML = '';
            return;
        }

        detalle.innerHTML = `
            <div>
                <h2>${escapar(cancha.nombre)}</h2>
                <div class="meta">${escapar(cancha.direccion)}</div>
                ${cancha.referencias ? `<div class="meta">Ref.: ${escapar(cancha.referencias)}</div>` : ''}
                ${cancha.detalles ? `<div class="meta">${escapar(cancha.detalles)}</div>` : ''}
                <div class="meta">
                    ${escapar(cancha.superficie)}${cancha.techada ? ' · Techada' : ''}
                </div>
                <div class="meta">
                    Horario: ${formatoHora(cancha.horarioInicio)} – ${formatoHora(cancha.horarioFin)}
                </div>
            </div>
            <button class="cta" type="button" id="reservar">Reservar cancha</button>
        `;

        $('#reservar').onclick = () => irAReservar(cancha.idCancha);
    }

    function initMapa() {
        const contenedor = $('#mapa');

        if (typeof L === 'undefined') {
            contenedor.innerHTML =
                '<div class="empty" style="margin:14px">No se pudo cargar el mapa. Revisa tu conexión.</div>';
            return;
        }

        estado.mapa = L.map(contenedor, { scrollWheelZoom: true })
            .setView(PUNO, 13);

        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
            maxZoom: 19,
            attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
        }).addTo(estado.mapa);

        estado.capaMarcadores = L.layerGroup().addTo(estado.mapa);
    }

    function iconoPin(seleccionado) {
        const tamano = seleccionado ? 24 : 18;

        return L.divIcon({
            className: 'map-pin' + (seleccionado ? ' sel' : ''),
            html: '<span></span>',
            iconSize: [tamano, tamano],
            iconAnchor: [tamano / 2, tamano / 2]
        });
    }

    /** Mapa independiente en Reservar: muestra la ubicación de la cancha elegida. */
    function initMapaReserva() {
        const contenedor = $('#rMapa');
        if (!contenedor || typeof L === 'undefined' || estado.reservaMapa) return;

        estado.reservaMapa = L.map(contenedor, { scrollWheelZoom: true })
            .setView(PUNO, 13);

        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
            maxZoom: 19,
            attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
        }).addTo(estado.reservaMapa);

        estado.reservaMarcador = null;
    }

    function actualizarMapaReserva(idCancha) {
        // Reservar solo está disponible con sesión; aun así evita renders públicos.
        if (!estado.usuario) return;

        const cancha = estado.canchas.find(
            c => c.idCancha === Number(idCancha)
        );

        if (!cancha) return;

        initMapaReserva();
        if (!estado.reservaMapa) return;

        const info = $('#rDireccion');
        if (info) {
            info.textContent = `${cancha.nombre} · ${cancha.direccion}`;
        }

        const lat = Number(cancha.latitud);
        const lng = Number(cancha.longitud);

        if (!Number.isFinite(lat) || !Number.isFinite(lng)) {
            if (estado.reservaMarcador) {
                estado.reservaMapa.removeLayer(estado.reservaMarcador);
                estado.reservaMarcador = null;
            }
            estado.reservaMapa.setView(PUNO, 13);
            return;
        }

        const punto = [lat, lng];
        const popup =
            `<b>${escapar(cancha.nombre)}</b><br>${escapar(cancha.direccion)}` +
            (cancha.referencias
                ? `<br>${escapar(cancha.referencias)}`
                : '');

        if (estado.reservaMarcador) {
            estado.reservaMarcador
                .setLatLng(punto)
                .setIcon(iconoPin(true))
                .setPopupContent(popup);

            estado.reservaMarcador.options.title = cancha.nombre;
            const icono = estado.reservaMarcador.getElement();
            if (icono) icono.setAttribute('title', cancha.nombre);
        } else {
            estado.reservaMarcador = L.marker(punto, {
                icon: iconoPin(true),
                title: cancha.nombre
            }).addTo(estado.reservaMapa);

            estado.reservaMarcador.bindPopup(popup);
        }

        // Cada vez que cambia la cancha, se recentra y se muestra su ubicación.
        estado.reservaMapa.setView(punto, 15);
        estado.reservaMapa.invalidateSize();
        estado.reservaMarcador.openPopup();
    }

    function drawMapa() {
        if (!estado.mapa) return;

        // El visitante ve únicamente el mapa de Puno, sin pines de canchas.
        if (!estado.usuario) {
            estado.capaMarcadores.clearLayers();
            estado.marcadores.clear();
            estado.mapa.setView(PUNO, 13);
            return;
        }

        const lista = canchasFiltradas();
        const puntos = [];

        estado.capaMarcadores.clearLayers();
        estado.marcadores.clear();

        lista.forEach(cancha => {
            const lat = Number(cancha.latitud);
            const lng = Number(cancha.longitud);

            if (!Number.isFinite(lat) || !Number.isFinite(lng)) return;

            const marcador = L.marker([lat, lng], {
                icon: iconoPin(cancha.idCancha === estado.canchaSel),
                title: cancha.nombre
            }).addTo(estado.capaMarcadores);

            marcador.bindPopup(
                `<b>${escapar(cancha.nombre)}</b><br>${escapar(cancha.direccion)}`
            );

            marcador.on('click', () => {
                seleccionarCancha(cancha.idCancha, false);
                marcador.openPopup();
            });

            estado.marcadores.set(cancha.idCancha, marcador);
            puntos.push([lat, lng]);
        });

        if (puntos.length) {
            estado.mapa.fitBounds(
                L.latLngBounds(puntos).pad(0.25),
                { maxZoom: 15 }
            );
        } else {
            estado.mapa.setView(PUNO, 13);
        }
    }

    function actualizarSeleccion() {
        $$('#lista [data-id]').forEach(tarjeta => {
            tarjeta.setAttribute(
                'aria-current',
                String(Number(tarjeta.dataset.id) === estado.canchaSel)
            );
        });

        estado.marcadores.forEach((marcador, id) => {
            marcador.setIcon(iconoPin(id === estado.canchaSel));
        });

        drawDetalle();
    }

    function seleccionarCancha(id, centrar) {
        estado.canchaSel = id;
        actualizarSeleccion();

        if (centrar && estado.mapa) {
            const cancha = canchaSeleccionada();
            if (cancha) {
                estado.mapa.panTo([Number(cancha.latitud), Number(cancha.longitud)]);
            }
        }
    }

    // ---------- Jugadores ----------

    function fillPuestos() {
        const puestos = [...new Set(
            estado.perfiles
                .filter(p => estado.dep === 'Todos'
                    || (p.deportes || []).includes(estado.dep))
                .flatMap(p => p.puestos || [])
        )].sort((a, b) => a.localeCompare(b, 'es'));

        const actual = $('#jPuesto').value;

        $('#jPuesto').innerHTML = '<option>Todos los puestos</option>'
            + puestos.map(p =>
                `<option${p === actual ? ' selected' : ''}>${escapar(p)}</option>`
            ).join('');
    }

    function habilidadIndice(habilidad) {
        const indice = niveles.indexOf(habilidad);
        return indice < 0 ? 0 : indice + 1;
    }

    /** Dibuja la calificación promedio en estrellas. */
    function estrellasHTML(promedio) {
        const valor = Math.round(Number(promedio) || 0);

        return `<span class="estrellas" aria-label="${valor} de 5 estrellas">`
            + [1, 2, 3, 4, 5].map(n =>
                `<span class="${n <= valor ? '' : 'vacia'}">★</span>`
            ).join('')
            + '</span>';
    }

    function drawJugadores() {
        const nivel = estado.nivel;
        const genero = $('#jGen').value;
        const puesto = $('#jPuesto').value;

        const lista = estado.perfiles.filter(p => {
            const deportes = p.deportes || [];
            const puestos = p.puestos || [];

            return (estado.dep === 'Todos' || deportes.includes(estado.dep))
                && (nivel.startsWith('Todos') || p.habilidad === nivel)
                && (genero.startsWith('Varones') || p.genero === genero)
                && (puesto.startsWith('Todos') || puestos.includes(puesto));
        });

        const porHabilidad = (a, b) =>
            (b.puntos - a.puntos)
            || String(a.jugador).localeCompare(String(b.jugador), 'es');

        const grupos = [
            {
                clave: 'varones',
                titulo: 'Clasificación varones',
                lista: lista.filter(p => p.genero === 'Varón').sort(porHabilidad)
            },
            {
                clave: 'mujeres',
                titulo: 'Clasificación mujeres',
                lista: lista.filter(p => p.genero === 'Mujer').sort(porHabilidad)
            }
        ].filter(grupo => grupo.lista.length);

        if (!grupos.length) {
            $('#jugs').innerHTML =
                '<div class="empty">Ningún jugador con esos filtros. Prueba con otro nivel o puesto.</div>';
            return;
        }

        $('#jugs').innerHTML = grupos.map(grupo => `
            <div class="grupo-jugadores ${grupo.clave}">
                <h3 class="grupo-titulo">
                    ${grupo.titulo}
                    <span class="meta">(${grupo.lista.length})</span>
                </h3>
                <div class="players">
                    ${grupo.lista.map((p, i) => {
                        const inicial = (p.jugador || '?').trim().charAt(0).toUpperCase();
                        const indice = habilidadIndice(p.habilidad);
                        const deportes = (p.deportes || []).join(', ')
                            || 'Sin perfil deportivo';
                        const puestos = (p.puestos || []).join(', ');
                        const recomendaciones = Number(p.recomendaciones) || 0;
                        const promedio = Number(p.promedio) || 0;
                        const esMio = Boolean(
                            estado.usuario
                            && estado.usuario.id_jugador === p.idJugador
                        );

                        return `
                            <div class="player">
                                <div class="av">${escapar(inicial)}</div>
                                <div class="p-info">
                                    <b>${escapar(p.jugador)}</b>
                                    <div class="meta">
                                        ${escapar(deportes)}${puestos ? ' · ' + escapar(puestos) : ''}
                                    </div>
                                    <div class="lvl" title="Habilidad: ${escapar(p.habilidad)}">
                                        ${[1, 2, 3].map(x =>
                                            `<i class="${x <= indice ? 'on' : ''}"></i>`
                                        ).join('')}
                                        <span class="meta" style="margin:-8px 0 0 6px">${escapar(p.habilidad)}</span>
                                    </div>
                                    <div class="rec-linea">
                                        ${estrellasHTML(promedio)}
                                        <span class="meta">
                                            ${recomendaciones
                                                ? `${promedio.toFixed(1)} · ${recomendaciones} recomendación(es)`
                                                : 'Sin recomendaciones aún'}
                                        </span>
                                        <button class="btn-mini" type="button"
                                                data-recomendar="${p.idJugador}"
                                                data-recomendar-nombre="${escapar(p.jugador)}"
                                                ${esMio ? 'hidden' : ''}>
                                            ${recomendaciones ? 'Ver y recomendar' : 'Recomendar'}
                                        </button>
                                        ${esMio ? '<span class="tag">Tu perfil</span>' : ''}
                                    </div>
                                    <div class="tags">
                                        <span class="tag g">${p.participaciones} partido(s)</span>
                                        <span class="tag">${p.victorias} victoria(s)</span>
                                    </div>
                                </div>
                                <span class="rank" title="Posición en su clasificación">#${i + 1}</span>
                            </div>
                        `;
                    }).join('')}
                </div>
            </div>
        `).join('');
    }

    // ---------- Recomendaciones ----------

    function marcarEstrellasForm() {
        $$('#recEstrellas button').forEach(boton => {
            boton.setAttribute(
                'aria-pressed',
                String(Number(boton.dataset.estrella) <= estado.recEstrellas)
            );
        });
    }

    function drawRecLista(lista) {
        $('#recLista').innerHTML = lista.length
            ? lista.map(r => `
                <div class="rec-item">
                    <div class="rec-cabecera">
                        <b>${escapar(r.autor)}</b>
                        ${estrellasHTML(r.estrellas)}
                    </div>
                    <p>${escapar(r.comentario)}</p>
                    <div class="meta">${escapar(r.fecha || '')}</div>
                </div>
            `).join('')
            : '<div class="empty">Todavía no hay recomendaciones. ¡Sé el primero en opinar!</div>';
    }

    async function abrirRecomendar(idJugador, nombre) {

        if (!estado.usuario) {
            toast('Inicia sesión para recomendar a un jugador.');
            abrirLogin();
            return;
        }

        if (estado.usuario.id_jugador === Number(idJugador)) {
            toast('No puedes recomendarte a ti mismo.');
            return;
        }

        estado.recJugador = Number(idJugador);
        estado.recEstrellas = 0;

        $('#recComentario').value = '';
        $('#recError').hidden = true;
        $('#recError').textContent = '';
        $('#recResumen').textContent =
            nombre ? `Opiniones sobre ${nombre}` : 'Opiniones de la comunidad';
        $('#recLista').innerHTML = '<div class="empty">Cargando recomendaciones…</div>';

        marcarEstrellasForm();

        const modal = $('#recomendarModal');

        if (modal && typeof modal.showModal === 'function') {
            modal.showModal();
        } else if (modal) {
            modal.setAttribute('open', '');
        }

        try {
            const lista = await api(
                `/api/jugadores/${idJugador}/recomendaciones`
            );

            drawRecLista(lista);

        } catch (e) {
            $('#recLista').innerHTML =
                `<div class="empty">${escapar(e.message)}</div>`;
        }
    }

    async function enviarRecomendacion(evento) {
        evento.preventDefault();

        const error = $('#recError');
        error.hidden = true;
        error.textContent = '';

        const comentario = $('#recComentario').value.trim();

        if (!estado.recEstrellas) {
            error.textContent = 'Elige una calificación de 1 a 5 estrellas.';
            error.hidden = false;
            return;
        }

        if (comentario.length < 3) {
            error.textContent = 'Escribe un comentario para recomendar al jugador.';
            error.hidden = false;
            return;
        }

        const boton = $('#recEnviar');
        boton.disabled = true;
        boton.textContent = 'Publicando…';

        try {
            const respuesta = await api(
                `/api/jugadores/${estado.recJugador}/recomendaciones`,
                {
                    method: 'POST',
                    body: JSON.stringify({
                        estrellas: estado.recEstrellas,
                        comentario
                    })
                }
            );

            drawRecLista(respuesta.recomendaciones || []);

            estado.recEstrellas = 0;
            $('#recComentario').value = '';
            marcarEstrellasForm();

            await cargarPerfiles();
            fillPuestos();
            drawJugadores();

            toast('¡Gracias! Tu recomendación fue publicada.');

        } catch (e) {
            error.textContent = e.message;
            error.hidden = false;
        } finally {
            boton.disabled = false;
            boton.textContent = 'Publicar recomendación';
        }
    }

    // ---------- Partidos ----------

    function drawPartidos() {
        const lista = estado.partidos.filter(p =>
            estado.dep === 'Todos' || p.deporte === estado.dep
        );

        const info = $('#partidosInfo');

        if (info) {
            info.textContent = estado.usuario
                ? 'Elige un partido y pulsa "Unirme". Puedes salir cuando quieras.'
                : 'Inicia sesión para unirte a un partido.';
        }

        $('#parts').innerHTML = lista.length
            ? lista.map(p => {
                const lleno = p.cuposLibres <= 0 || p.estado === 'Completo';

                let boton;

                if (p.inscrito) {
                    boton = `<button class="btn-ghost" type="button" data-salir="${p.idPartido}">Salir del partido</button>`;
                } else if (lleno) {
                    boton = '<button class="cta" type="button" disabled>Partido completo</button>';
                } else if (!estado.usuario) {
                    boton = '<button class="cta" type="button" data-login="1">Inicia sesión para unirte</button>';
                } else {
                    boton = `<button class="cta" type="button" data-unir="${p.idPartido}">Unirme al partido</button>`;
                }

                return `
                    <div class="card" style="cursor:default">
                        <span class="price">${p.cuposLibres} cupos libres</span>
                        <h3>${escapar(p.deporte)} ${escapar(String(p.categoria).toLowerCase())} en ${escapar(p.cancha)}</h3>
                        <div class="meta">${escapar(formatoFecha(p.fechaHora))} · ${escapar(p.direccion)}</div>
                        <div class="tags">
                            <span class="tag">${escapar(p.nivel)}</span>
                            <span class="tag g">${p.inscritos}/${p.cupo} inscritos</span>
                            <span class="tag">Organiza: ${escapar(p.organizador)}</span>
                            ${p.inscrito ? '<span class="tag ok">Estás inscrito</span>' : ''}
                            ${p.estado && p.estado !== 'Abierto' ? `<span class="tag">${escapar(p.estado)}</span>` : ''}
                        </div>
                        <p style="margin:12px 0 0">${boton}</p>
                    </div>
                `;
            }).join('')
            : '<div class="empty">No hay partidos de este deporte.</div>';
    }

    // ---------- Reservas de canchas ----------

    function irAReservar(idCancha) {

        if (!estado.usuario) {
            abrirLogin();
            return;
        }

        estado.reservaCancha = idCancha;

        const tab = $('nav button[data-tab="reservas"]');
        if (tab) {
            tab.click();
        }

        prepararReservas();
        drawReservas();
        cargarDisponibilidad();
    }

    function prepararReservas() {
        const select = $('#rCancha');
        if (!select) return;

        if (!estado.canchas.length) return;

        if (!estado.reservaCancha) {
            estado.reservaCancha = estado.canchaSel || estado.canchas[0].idCancha;
        }

        select.innerHTML = estado.canchas.map(c => `
            <option value="${c.idCancha}"${c.idCancha === estado.reservaCancha ? ' selected' : ''}>
                ${escapar(c.nombre)} · S/ ${Number(c.precioHora).toFixed(0)}/h
            </option>
        `).join('');

        estado.reservaCancha = Number(select.value);

        // El mapa sigue la cancha actualmente seleccionada para reservar.
        actualizarMapaReserva(estado.reservaCancha);

        const fecha = $('#rFecha');
        if (fecha) {
            fecha.min = hoy();
            fecha.value = estado.reservaFecha || hoy();
        }

        actualizarCondiciones();
    }

    async function cargarDisponibilidad() {
        if (!estado.usuario) return;

        const select = $('#rCancha');
        const fechaInput = $('#rFecha');
        const info = $('#rInfo');
        const caja = $('#rSlots');

        if (!select || !fechaInput || !info || !caja) return;

        const idCancha = Number(select.value);
        const fecha = fechaInput.value || hoy();

        if (!idCancha || !fecha) return;

        estado.reservaCancha = idCancha;
        estado.reservaFecha = fecha;
        estado.slotsSel = new Set();

        info.textContent = 'Consultando disponibilidad…';
        caja.innerHTML = '';
        drawResumenSeleccion();

        try {
            estado.disp = await api(
                `/api/reservas/disponibilidad/${idCancha}?fecha=${encodeURIComponent(fecha)}`
            );

            drawDisponibilidad();

        } catch (e) {
            estado.disp = null;
            info.textContent = e.message;
        }
    }

    function drawDisponibilidad() {
        const disp = estado.disp;
        const caja = $('#rSlots');

        if (!caja) return;

        if (!disp) {
            caja.innerHTML = '';
            return;
        }

        $('#rInfo').textContent =
            `${disp.cancha} · ${disp.fecha} · S/ ${Number(disp.precioHora).toFixed(2)} por hora`
            + ` (${disp.apertura}–${disp.cierre})`;

        caja.innerHTML = disp.slots.length
            ? disp.slots.map(s => {
                const estadoSlot = s.estado || (s.disponible ? 'Disponible' : (s.motivo || 'No disponible'));
                const seleccionado = estado.slotsSel.has(s.horaInicio);

                return `
                <button class="slot${seleccionado ? ' seleccionado' : ''}" type="button"
                        data-estado="${escapar(estadoSlot)}"
                        data-slot="${escapar(s.horaInicio)}"
                        data-fin="${escapar(s.horaFin)}"
                        aria-pressed="${seleccionado}"
                        ${s.disponible ? '' : 'disabled'}
                        title="${s.disponible ? 'Seleccionar este horario' : escapar(s.motivo || estadoSlot)}">
                    ${escapar(s.horaInicio)}–${escapar(s.horaFin)}
                    <small>${escapar(estadoSlot)}</small>
                </button>
            `;
            }).join('')
            : '<div class="empty">No hay bloques disponibles para esa fecha.</div>';

        drawResumenSeleccion();
    }

    function slotsSeleccionados() {
        if (!estado.disp || !Array.isArray(estado.disp.slots)) return [];

        return estado.disp.slots.filter(
            s => estado.slotsSel.has(s.horaInicio)
        );
    }

    function drawResumenSeleccion() {
        const texto = $('#rResumenTexto');
        const boton = $('#rSolicitar');

        if (!texto || !boton) return;

        const elegidos = slotsSeleccionados();
        const precio = estado.disp ? Number(estado.disp.precioHora) || 0 : 0;
        const total = elegidos.length * precio;

        if (!elegidos.length) {
            texto.textContent = 'Selecciona uno o varios horarios (pueden no ser seguidos).';
            boton.disabled = true;
            return;
        }

        const rangos = elegidos
            .map(s => `${s.horaInicio}–${s.horaFin}`)
            .join(', ');

        texto.innerHTML = `<b>${elegidos.length} ${elegidos.length === 1 ? 'hora' : 'horas'}</b>`
            + ` · ${escapar(rangos)}`
            + ` · Total estimado: <b>S/ ${total.toFixed(2)}</b>`;

        boton.disabled = false;
        boton.textContent = `Solicitar Reserva (${elegidos.length})`;
    }

    function alternarSlot(horaInicio) {
        if (!estado.disp) return;

        if (estado.slotsSel.has(horaInicio)) {
            estado.slotsSel.delete(horaInicio);
        } else {
            estado.slotsSel.add(horaInicio);
        }

        drawDisponibilidad();
    }

    function claseEstado(estadoReserva) {
        if (estadoReserva === 'Pagada') return 'ok';
        if (estadoReserva === 'Aceptada') return 'aviso';
        if (estadoReserva === 'Cancelada' || estadoReserva === 'Vencida') return 'bad';
        return 'pend';
    }

    /** Une las filas de una misma solicitud (varios bloques de horas). */
    function agruparReservas(reservas) {
        const grupos = new Map();

        reservas.forEach(r => {
            const clave = r.idGrupo || ('R' + r.idReserva);
            let grupo = grupos.get(clave);

            if (!grupo) {
                grupo = {
                    idGrupo: clave,
                    idReserva: r.idReserva,
                    idCancha: r.idCancha,
                    cancha: r.cancha,
                    direccion: r.direccion,
                    telefonoCancha: r.telefonoCancha,
                    fecha: r.fecha,
                    estado: r.estado,
                    metodoPago: r.metodoPago,
                    formaPago: r.formaPago,
                    visibilidad: r.visibilidad,
                    cupo: r.cupo,
                    interesados: r.interesados,
                    jugador: r.jugador,
                    montoTotal: 0,
                    bloques: []
                };

                grupos.set(clave, grupo);
            }

            grupo.montoTotal += Number(r.montoTotal) || 0;
            grupo.bloques.push(r);
            grupo.bloques.sort((a, b) => a.horaInicio.localeCompare(b.horaInicio));

            if (r.estado === 'Pagada') grupo.estado = r.estado;
            else if (r.estado === 'Aceptada' && grupo.estado !== 'Pagada') {
                grupo.estado = r.estado;
            }

            if (r.metodoPago) grupo.metodoPago = r.metodoPago;
        });

        return [...grupos.values()]
            .map(grupo => {
                grupo.rangos = rangosGrupo(grupo);
                grupo.horas = horasGrupo(grupo);
                return grupo;
            })
            .sort((a, b) => {
                const orden = { 'Aceptada': 0, 'Pendiente de pago': 1, 'Pagada': 2 };
                const oa = orden[a.estado] ?? 3;
                const ob = orden[b.estado] ?? 3;
                return oa - ob || String(b.fecha).localeCompare(String(a.fecha));
            });
    }

    function rangosGrupo(grupo) {
        return grupo.bloques
            .map(b => `${b.horaInicio}–${b.horaFin}`)
            .join(', ');
    }

    function horasGrupo(grupo) {
        return grupo.bloques.reduce((total, b) => {
            const [hi, mi] = String(b.horaInicio).split(':').map(Number);
            const [hf, mf] = String(b.horaFin).split(':').map(Number);
            return total + ((hf * 60 + mf) - (hi * 60 + mi)) / 60;
        }, 0);
    }

    function solicitudDeGrupo(idGrupo) {
        return (estado.misCambios || []).find(
            s => String(s.idGrupo) === String(idGrupo)
        ) || null;
    }

    /** El jugador solo puede pedir cambios hasta 2 horas antes del bloque. */
    function puedeSolicitarCambio(grupo) {
        let proximo = null;

        (grupo.bloques || []).forEach(bloque => {
            const inicio = new Date(
                `${bloque.fecha}T${String(bloque.horaInicio).slice(0, 5)}:00`
            );

            if (!Number.isNaN(inicio.getTime())
                    && (proximo === null || inicio < proximo)) {
                proximo = inicio;
            }
        });

        if (!proximo) return false;

        return proximo.getTime() - Date.now() > 2 * 60 * 60 * 1000;
    }

    function tarjetaGrupo(grupo) {
        const cupo = Number(grupo.cupo) || 1;
        const interesados = Number(grupo.interesados) || 1;
        const horas = horasGrupo(grupo);
        const pendiente = grupo.estado === 'Pendiente de pago';
        const aceptada = grupo.estado === 'Aceptada';
        const pagada = grupo.estado === 'Pagada';

        let acciones = `
            <div class="slot-acciones">
                <button class="btn-mini" type="button"
                        data-interesados="${grupo.idReserva}">
                    Ver interesados (${interesados})
                </button>
        `;

        if (pendiente) {
            acciones += `
                <button class="btn-mini rechazar" type="button"
                        data-cancelar="${grupo.idReserva}">Cancelar solicitud</button>
            `;
        }

        if (aceptada) {
            acciones += `
                <button class="btn-mini" type="button"
                        data-pagar-grupo="${escapar(grupo.idGrupo)}">Realizar Pago</button>
            `;
        }

        if (pagada) {
            acciones += `
                <button class="btn-mini" type="button"
                        data-boleta-grupo="${escapar(grupo.idGrupo)}">Ver boleta</button>
            `;

            const solicitud = solicitudDeGrupo(grupo.idGrupo);

            if (solicitud) {
                acciones += `
                    <span class="tag ${solicitud.estado === 'Rechazada' ? 'bad' : 'aviso'}">
                        Cambio ${escapar(solicitud.estado.toLowerCase())}
                    </span>
                `;
            } else if (puedeSolicitarCambio(grupo)) {
                acciones += `
                    <button class="btn-mini" type="button"
                            data-solicitar-cambio="${escapar(grupo.idGrupo)}">
                        Solicitar postergación o anulación
                    </button>
                `;
            } else {
                acciones += `
                    <span class="tag bad">Cambios cerrados (menos de 2 h)</span>
                `;
            }
        }

        acciones += '</div>';

        return `
            <div class="card" style="cursor:default">
                <span class="price">S/ ${Number(grupo.montoTotal).toFixed(2)}</span>
                <h3>${escapar(grupo.cancha)}</h3>
                <div class="meta">
                    ${escapar(grupo.fecha)} · ${escapar(rangosGrupo(grupo))}
                    · ${horas} ${horas === 1 ? 'hora' : 'horas'}
                </div>
                <div class="tags">
                    <span class="tag ${claseEstado(grupo.estado)}">${escapar(grupo.estado)}</span>
                    <span class="tag ${grupo.visibilidad === 'PUBLICA' ? 'pub' : ''}">
                        ${grupo.visibilidad === 'PUBLICA' ? 'Pública' : 'Privada'}
                    </span>
                    <span class="tag pago">${escapar(etiquetaPago(grupo.formaPago))}</span>
                    <span class="tag">${interesados}/${cupo} jugadores</span>
                    <span class="tag">${escapar(grupo.direccion || '')}</span>
                </div>
                ${aceptada && grupo.metodoPago ? `
                    <p class="meta" style="margin:8px 0 0">
                        💳 Paga con: <b>${escapar(grupo.metodoPago)}</b>
                    </p>
                ` : ''}
                ${acciones}
            </div>
        `;
    }

    function etiquetaPago(forma) {
        if (forma === 'DIVIDIDA') return 'Pago dividido';
        if (forma === 'APUESTA') return 'Apuesta: pierde y paga';
        return 'Paga el organizador';
    }

    function cuotaPorJugador(r) {
        if (r.formaPago !== 'DIVIDIDA') return null;

        const personas = Math.max(Number(r.interesados) || 1, 1);

        return Number(r.montoTotal) / personas;
    }

    function precioReserva(r) {
        const cuota = cuotaPorJugador(r);

        return cuota === null
            ? `S/ ${Number(r.montoTotal).toFixed(2)}`
            : `S/ ${cuota.toFixed(2)} c/u`;
    }

    function tarjetaReserva(r, opciones) {
        const propias = opciones && opciones.propias;
        const cupo = Number(r.cupo) || 1;
        const interesados = Number(r.interesados) || 1;
        const lleno = interesados >= cupo;

        let acciones = '';

        if (propias) {
            acciones = `
                <div class="slot-acciones">
                    <button class="btn-mini" type="button"
                            data-interesados="${r.idReserva}">
                        Ver interesados (${interesados})
                    </button>
                    ${r.estado === 'Pendiente de pago' ? `
                        <button class="btn-mini rechazar" type="button"
                                data-cancelar="${r.idReserva}">Cancelar solicitud</button>
                    ` : ''}
                </div>
            `;
        } else {
            acciones = `
                <div class="slot-acciones">
                    ${r.unido ? `
                        <button class="btn-mini rechazar" type="button"
                                data-salir-publica="${r.idReserva}">Salir del partido</button>
                    ` : lleno ? `
                        <button class="btn-mini" type="button" disabled>Reserva completa</button>
                    ` : `
                        <button class="btn-mini" type="button"
                                data-unirse="${r.idReserva}">Unirme al partido</button>
                    `}
                </div>
            `;
        }

        return `
            <div class="card" style="cursor:default">
                <span class="price">${precioReserva(r)}</span>
                <h3>${escapar(r.cancha)}</h3>
                <div class="meta">
                    ${escapar(r.fecha)} · ${escapar(r.horaInicio)}–${escapar(r.horaFin)}
                    ${r.jugador ? ' · Organiza: ' + escapar(r.jugador) : ''}
                </div>
                <div class="tags">
                    <span class="tag ${claseEstado(r.estado)}">${escapar(r.estado)}</span>
                    <span class="tag ${r.visibilidad === 'PUBLICA' ? 'pub' : ''}">
                        ${r.visibilidad === 'PUBLICA' ? 'Pública' : 'Privada'}
                    </span>
                    <span class="tag pago">${escapar(etiquetaPago(r.formaPago))}</span>
                    <span class="tag">${interesados}/${cupo} jugadores</span>
                    <span class="tag">${escapar(r.direccion)}</span>
                </div>
                ${acciones}
            </div>
        `;
    }

    function drawReservas() {
        if (!estado.usuario) return;

        prepararReservas();

        const caja = $('#misReservas');
        if (!caja) return;

        const grupos = agruparReservas(estado.reservas);

        caja.innerHTML = grupos.length
            ? grupos.map(tarjetaGrupo).join('')
            : '<div class="empty">Aún no tienes solicitudes de reserva.</div>';

        drawAvisosPago(grupos);
        drawMisCambios();
    }

    function drawMisCambios() {
        const caja = $('#misCambios');
        if (!caja) return;

        const lista = estado.misCambios || [];

        caja.innerHTML = lista.length
            ? lista.map(s => `
                <div class="card" style="cursor:default">
                    <h3>${escapar(s.tipo === 'ANULACION'
                        ? 'Anulación de reserva'
                        : 'Postergación de reserva')}</h3>
                    <div class="meta">
                        ${escapar(s.cancha)}
                        ${s.fecha ? ' · ' + escapar(s.fecha) : ''}
                        ${s.horaInicio ? ' · ' + escapar(s.horaInicio)
                            + '–' + escapar(s.horaFin || '') : ''}
                    </div>
                    <p class="meta" style="margin:8px 0 0">
                        Motivo: ${escapar(s.motivo)}
                    </p>
                    ${s.respuesta ? `
                        <p class="meta" style="margin:6px 0 0">
                            Respuesta del encargado: ${escapar(s.respuesta)}
                        </p>
                    ` : ''}
                    <div class="tags">
                        <span class="tag ${s.estado === 'Rechazada' ? 'bad'
                            : (s.estado === 'Aceptada' ? 'ok' : 'aviso')}">
                            ${escapar(s.estado)}
                        </span>
                    </div>
                </div>
            `).join('')
            : '<div class="empty">No enviaste solicitudes de cambio.</div>';
    }

    function drawAvisosPago(grupos) {
        const caja = $('#rAvisos');
        if (!caja) return;

        const porPagar = grupos.filter(g => g.estado === 'Aceptada');

        if (!porPagar.length) {
            caja.innerHTML = '';
            return;
        }

        caja.innerHTML = porPagar.map(g => `
            <div class="aviso-pago">
                <div>
                    <b>¡El encargado aceptó tu solicitud!</b>
                    <p class="meta">
                        ${escapar(g.cancha)} · ${escapar(g.fecha)} · ${escapar(rangosGrupo(g))}
                        · S/ ${Number(g.montoTotal).toFixed(2)}
                    </p>
                    <p class="meta">
                        Método de pago: <b>${escapar(g.metodoPago || 'Coordina con el encargado')}</b>
                    </p>
                </div>
                <button class="cta" type="button"
                        data-pagar-grupo="${escapar(g.idGrupo)}">Realizar Pago</button>
            </div>
        `).join('');
    }

    function drawPublicas() {
        const caja = $('#reservasPublicas');
        if (!caja) return;

        if (!estado.usuario) {
            caja.innerHTML = '<div class="empty">Inicia sesión para ver las reservas públicas.</div>';
            return;
        }

        caja.innerHTML = estado.publicas.length
            ? estado.publicas.map(r => tarjetaReserva(r, { propias: false })).join('')
            : '<div class="empty">No hay reservas públicas abiertas por ahora.</div>';
    }

    async function mostrarInteresados(idReserva) {
        const modal = $('#interesadosModal');

        $('#interesadosTitulo').textContent = 'Jugadores interesados';
        $('#interesadosResumen').textContent = 'Cargando…';
        $('#interesadosLista').innerHTML = '';

        if (modal && typeof modal.showModal === 'function') {
            modal.showModal();
        } else if (modal) {
            modal.setAttribute('open', '');
        }

        try {
            const lista = await api(`/api/reservas/${idReserva}/jugadores`);

            $('#interesadosResumen').textContent = lista.length === 1
                ? '1 jugador interesado en esta reserva.'
                : `${lista.length} jugadores interesados en esta reserva.`;

            $('#interesadosLista').innerHTML = lista.length
                ? lista.map(j => `
                    <div class="card" style="cursor:default">
                        <h3>${escapar(j.jugador)}
                            ${j.organizador ? '<span class="tag pub">Organizador</span>' : ''}
                        </h3>
                        <div class="tags">
                            <span class="tag">${escapar(j.genero || 'Sin dato')}</span>
                            <span class="tag g">${escapar(j.habilidad)}</span>
                            <span class="tag">${Number(j.participaciones)} partidos</span>
                            <span class="tag">${Number(j.victorias)} victorias</span>
                        </div>
                        <div class="contacto" style="margin-top:10px">
                            ${j.celular ? `
                                <a class="btn-mini tel-link" href="tel:${escapar(j.celular)}">
                                    Llamar: ${escapar(j.celular)}
                                </a>
                            ` : '<span class="meta">Sin teléfono registrado</span>'}
                            ${j.correo ? `
                                <a class="btn-mini btn-ghost" href="mailto:${escapar(j.correo)}">
                                    ${escapar(j.correo)}
                                </a>
                            ` : ''}
                        </div>
                    </div>
                `).join('')
                : '<div class="empty">Todavía no hay jugadores interesados.</div>';

        } catch (e) {
            $('#interesadosResumen').textContent = e.message;
        }
    }

    async function unirseReserva(idReserva, boton) {
        boton.disabled = true;

        try {
            await api(`/api/reservas/${idReserva}/unirse`, { method: 'POST' });

            await Promise.all([cargarReservas(), cargarPublicas()]);
            drawReservas();
            drawPublicas();

            toast('Te uniste al partido. El organizador ya puede ver tu perfil.');

        } catch (e) {
            toast(e.message);
            boton.disabled = false;
        }
    }

    async function salirReservaPublica(idReserva, boton) {
        boton.disabled = true;

        try {
            await api(`/api/reservas/${idReserva}/unirse`, { method: 'DELETE' });

            await Promise.all([cargarReservas(), cargarPublicas()]);
            drawReservas();
            drawPublicas();

            toast('Saliste de la reserva pública.');

        } catch (e) {
            toast(e.message);
            boton.disabled = false;
        }
    }

    function actualizarCondiciones() {
        const visibilidad = $('#rVisibilidad');
        const pago = $('#rPago');
        const cupo = $('#rCupo');
        const info = $('#rCondiciones');

        if (!visibilidad || !pago || !cupo || !info) return;

        const publica = visibilidad.value === 'PUBLICA';

        cupo.disabled = !publica;

        if (!publica) {
            cupo.value = '1';
        } else if (Number(cupo.value) < 2) {
            cupo.value = '10';
        } else if (Number(cupo.value) > 30) {
            cupo.value = '30';
        }

        const cancha = estado.canchas.find(c => c.idCancha === estado.reservaCancha);
        const precio = cancha ? Number(cancha.precioHora) : 0;
        const jugadores = publica ? Number(cupo.value) || 2 : 1;

        let texto;

        if (pago.value === 'DIVIDIDA') {
            texto = `Pago dividido: S/ ${(precio / jugadores).toFixed(2)} por jugador`
                + (publica ? ` entre ${jugadores} cupos.` : '.');
        } else if (pago.value === 'APUESTA') {
            texto = 'Apuesta: el organizador paga la cancha y el equipo perdedor le reembolsa el monto acordado.';
        } else {
            texto = `El organizador paga los S/ ${precio.toFixed(2)} de la cancha.`;
        }

        if (publica) {
            texto += ' Reserva pública: otros jugadores pueden unirse hasta completar el cupo.';
        } else {
            texto += ' Reserva privada: solo tú verás los detalles.';
        }

        info.textContent = texto;
    }

    async function solicitarReservaSeleccionada(boton) {
        const elegidos = slotsSeleccionados();

        if (!elegidos.length) {
            toast('Selecciona al menos un horario.');
            return;
        }

        boton.disabled = true;

        try {
            const respuesta = await api('/api/reservas/lote', {
                method: 'POST',
                body: JSON.stringify({
                    idCancha: estado.reservaCancha,
                    fecha: estado.reservaFecha,
                    horarios: elegidos.map(s => ({
                        horaInicio: s.horaInicio,
                        horaFin: s.horaFin
                    })),
                    visibilidad: $('#rVisibilidad') ? $('#rVisibilidad').value : 'PRIVADA',
                    formaPago: $('#rPago') ? $('#rPago').value : 'ORGANIZADOR',
                    cupo: $('#rCupo') ? Number($('#rCupo').value) : 1
                })
            });

            estado.slotsSel = new Set();

            await Promise.all([cargarReservas(), cargarPublicas()]);
            drawReservas();
            drawPublicas();
            await cargarDisponibilidad();

            toast(respuesta && respuesta.mensaje
                ? respuesta.mensaje
                : 'Solicitud enviada. El encargado debe aceptarla.');

        } catch (e) {
            toast(e.message);
            boton.disabled = false;
        }
    }

    async function realizarPago(idGrupo, boton) {
        if (boton) boton.disabled = true;

        try {
            const boleta = await api(
                `/api/reservas/grupo/${encodeURIComponent(idGrupo)}/pagar`,
                { method: 'POST', body: JSON.stringify({}) }
            );

            await Promise.all([
                cargarReservas(),
                cargarBoletas(),
                cargarPublicas()
            ]);

            if (esEncargado()) {
                await cargarBoletasAdmin();
                drawEncargado();
            }

            drawReservas();
            drawPublicas();
            drawMisCambios();

            toast('¡Pago registrado! Aquí está tu boleta.');

            if (boleta) {
                mostrarBoletaContenido(boleta);
            }

        } catch (e) {
            toast(e.message);
            if (boton) boton.disabled = false;
        }
    }

    async function verBoleta(idGrupo) {
        try {
            const boleta = await api(
                `/api/reservas/boletas/${encodeURIComponent(idGrupo)}`
            );

            mostrarBoletaContenido(boleta);

        } catch (e) {
            toast(e.message);
        }
    }

    function mostrarBoletaContenido(boleta) {
        const contenedor = $('#boletaContenido');
        const modal = $('#boletaModal');

        if (!contenedor) return;

        const emision = boleta.fechaEmision
            ? new Date(boleta.fechaEmision)
            : null;

        const fechaEmision = emision && !Number.isNaN(emision.getTime())
            ? new Intl.DateTimeFormat('es-PE', {
                day: '2-digit', month: '2-digit', year: 'numeric',
                hour: '2-digit', minute: '2-digit'
            }).format(emision)
            : '—';

        contenedor.innerHTML = `
            <div class="boleta">
                <h3>JUEGA YA</h3>
                <div class="b-sub">BOLETA DE VENTA ELECTRÓNICA</div>
                <div class="b-numero">${escapar(boleta.numero || '')}</div>
                <hr class="b-sep">
                <div class="b-linea"><span>Cliente</span><b>${escapar(boleta.jugador || '')}</b></div>
                <div class="b-linea"><span>Doc.</span><span>${escapar(boleta.celular || boleta.correo || '—')}</span></div>
                <div class="b-linea"><span>Cancha</span><b>${escapar(boleta.cancha || '')}</b></div>
                <div class="b-linea"><span>Dirección</span><span>${escapar(boleta.direccion || '')}</span></div>
                <div class="b-linea"><span>Fecha reserva</span><span>${escapar(boleta.fechaReserva || '')}</span></div>
                <div class="b-linea"><span>Emisión</span><span>${escapar(fechaEmision)}</span></div>
                <hr class="b-sep">
                <div class="b-detalle">${escapar(boleta.detalle || '')}</div>
                <hr class="b-sep">
                <div class="b-linea"><span>Horas</span><span>${Number(boleta.horas).toFixed(2)}</span></div>
                <div class="b-linea"><span>Subtotal</span><span>S/ ${Number(boleta.subtotal).toFixed(2)}</span></div>
                <div class="b-linea"><span>IGV (18%)</span><span>S/ ${Number(boleta.igv).toFixed(2)}</span></div>
                <div class="b-linea b-total"><span>TOTAL</span><span>S/ ${Number(boleta.total).toFixed(2)}</span></div>
                <hr class="b-sep">
                <div class="b-linea"><span>Método de pago</span><b>${escapar(boleta.metodoPago || '')}</b></div>
                <div class="b-pie">
                    Gracias por reservar en JuegaYa.<br>
                    Precio con IGV incluido. Conserve este comprobante.
                </div>
            </div>
        `;

        if (modal && typeof modal.showModal === 'function') {
            modal.showModal();
        } else if (modal) {
            modal.setAttribute('open', '');
        }
    }

    function abrirAceptarSolicitud(grupo) {
        const modal = $('#aceptarModal');

        if (!modal) return;

        const cancha = estado.canchas.find(
            c => c.idCancha === Number(grupo.idCancha)
        );

        const telefono = cancha && cancha.telefono
            ? cancha.telefono
            : (grupo.telefonoCancha || '');

        estado.aceptarGrupo = grupo.idGrupo;

        $('#aceptarGrupo').value = grupo.idGrupo;
        $('#aceptarResumen').textContent =
            `${grupo.cancha} · ${grupo.fecha} · ${grupo.rangos}`
            + ` · S/ ${Number(grupo.montoTotal).toFixed(2)}`;

        $('#aceptarMetodo').value = telefono
            ? `Yape / Plin al ${telefono}`
            : 'Yape / Plin / transferencia bancaria';

        $('#aceptarError').hidden = true;

        if (typeof modal.showModal === 'function') {
            modal.showModal();
        } else {
            modal.setAttribute('open', '');
        }
    }

    async function enviarAceptacion(evento) {
        evento.preventDefault();

        const idGrupo = $('#aceptarGrupo').value;
        const metodoPago = $('#aceptarMetodo').value.trim();
        const boton = $('#aceptarSubmit');
        const error = $('#aceptarError');

        if (!idGrupo) return;

        boton.disabled = true;
        error.hidden = true;

        try {
            await api(
                `/api/reservas/grupo/${encodeURIComponent(idGrupo)}/estado`,
                {
                    method: 'PATCH',
                    body: JSON.stringify({ estado: 'Aceptada', metodoPago })
                }
            );

            $('#aceptarModal').close();

            await Promise.all([
                cargarSolicitudes(),
                cargarReservas(),
                cargarPublicas()
            ]);

            drawEncargado();

            if (estado.disp) await cargarDisponibilidad();

            toast('Solicitud aceptada. El jugador verá el método de pago.');

        } catch (e) {
            error.textContent = e.message;
            error.hidden = false;
            boton.disabled = false;
        }
    }

    async function cancelarReserva(idReserva, boton) {
        boton.disabled = true;

        try {
            await api(`/api/reservas/${idReserva}`, { method: 'DELETE' });

            await cargarReservas();
            drawReservas();
            await cargarDisponibilidad();

            toast('Solicitud cancelada.');

        } catch (e) {
            toast(e.message);
            boton.disabled = false;
        }
    }

    function abrirSolicitudCambio(idGrupo) {
        const modal = $('#solicitudModal');
        const grupo = agruparReservas(estado.reservas).find(
            g => String(g.idGrupo) === String(idGrupo)
        );

        if (!modal || !grupo) return;

        $('#solicitudGrupo').value = idGrupo;
        $('#solicitudTipo').value = 'POSTERGACION';
        $('#solicitudMotivo').value = '';
        $('#solicitudError').hidden = true;
        $('#solicitudResumen').textContent =
            `${grupo.cancha} · ${grupo.fecha} · ${grupo.rangos}`;

        if (typeof modal.showModal === 'function') {
            modal.showModal();
        } else {
            modal.setAttribute('open', '');
        }
    }

    async function enviarSolicitudCambio(evento) {
        evento.preventDefault();

        const idGrupo = $('#solicitudGrupo').value;
        const boton = $('#solicitudSubmit');
        const error = $('#solicitudError');

        if (!idGrupo) return;

        boton.disabled = true;
        error.hidden = true;

        try {
            const respuesta = await api(
                `/api/reservas/grupo/${encodeURIComponent(idGrupo)}/solicitud`,
                {
                    method: 'POST',
                    body: JSON.stringify({
                        tipo: $('#solicitudTipo').value,
                        motivo: $('#solicitudMotivo').value.trim()
                    })
                }
            );

            $('#solicitudModal').close();

            await Promise.all([cargarMisCambios(), cargarReservas()]);
            drawReservas();
            drawMisCambios();

            toast(respuesta && respuesta.mensaje
                ? respuesta.mensaje
                : 'Solicitud enviada al encargado.');

        } catch (e) {
            error.textContent = e.message;
            error.hidden = false;
            boton.disabled = false;
        }
    }

    // ---------- Perfil y amigos ----------

    async function abrirPerfil() {
        if (!estado.usuario) return;

        const administrador = esAdministrador();

        perfilTab(administrador ? 'mi' : (estado.perfilVista || 'mi'));

        const descripcion = $('#perfilDescripcion');
        if (descripcion) {
            descripcion.textContent = administrador
                ? 'Como administrador ves el encargado asignado a cada cancha.'
                : 'Busca personas por su nombre, envíales una solicitud de amistad y revisa tu lista de amigos.';
        }

        if (administrador) {
            try {
                const [canchas, gestion] = await Promise.all([
                    api('/api/canchas'),
                    api('/api/jugadores/gestion/lista')
                ]);

                const usuarios = gestion || [];
                estado.gestion = usuarios;
                estado.canchas = canchas || [];
                estado.canchasEncargados = (canchas || []).map(cancha => ({
                    cancha,
                    encargado: usuarios.find(j =>
                        Number(j.idJugador) === Number(cancha.idEncargado)
                    ) || null
                }));

                const miId = Number(estado.usuario.id_jugador);
                estado.perfilMi = miId > 0
                    ? await api(`/api/jugadores/${miId}/perfil`)
                    : null;

            } catch (e) {
                toast('No se pudo cargar el perfil de administrador: ' + e.message);
            }

            drawPerfil();
            return;
        }

        try {
            const miId = Number(estado.usuario.id_jugador);
            const [amigos, solicitudes, mi] = await Promise.all([
                api('/api/amistades'),
                api('/api/amistades/solicitudes'),
                miId > 0 ? api(`/api/jugadores/${miId}/perfil`) : Promise.resolve(null)
            ]);

            estado.amigos = amigos || [];
            estado.solicitudesAmistad = solicitudes
                || { recibidas: [], enviadas: [] };
            estado.perfilMi = mi;

        } catch (e) {
            toast('No se pudo cargar tu perfil: ' + e.message);
        }

        drawPerfil();
    }

    function perfilTab(tab) {
        if (esAdministrador() && tab !== 'mi') tab = 'mi';

        estado.perfilVista = tab;

        $$('#perfilTabs button').forEach(boton => {
            boton.setAttribute('aria-pressed', boton.dataset.ptab === tab);
        });

        const secciones = {
            mi: $('#perfilMi'),
            amigos: $('#perfilAmigos'),
            solicitudes: $('#perfilSolicitudes')
        };

        Object.entries(secciones).forEach(([clave, seccion]) => {
            if (seccion) seccion.hidden = clave !== tab;
        });
    }

    function drawPerfil() {
        const amigos = estado.amigos || [];
        const solicitudes = estado.solicitudesAmistad
            || { recibidas: [], enviadas: [] };

        const numAmigos = $('#numAmigos');
        if (numAmigos) numAmigos.textContent = amigos.length;

        const numSolicitudes = $('#numSolicitudes');
        if (numSolicitudes) {
            numSolicitudes.textContent =
                (solicitudes.recibidas || []).length
                + (solicitudes.enviadas || []).length;
        }

        drawMiPerfil();
        drawAmigos();
        drawSolicitudesAmistad();
    }

    function drawMiPerfil() {
        const caja = $('#perfilMi');
        if (!caja) return;

        if (esAdministrador()) {
            caja.innerHTML = htmlPerfilAdministrador();
            return;
        }

        if (!estado.perfilMi) {
            caja.innerHTML = '<div class="empty">Cargando tu perfil...</div>';
            return;
        }

        caja.innerHTML = htmlPerfilBuscado(estado.perfilMi);
    }

    /** Perfil del administrador: identidad y encargados de cada cancha. */
    function htmlPerfilAdministrador() {
        const p = estado.perfilMi || {};
        const filas = estado.canchasEncargados || [];

        const encargados = filas.length
            ? filas.map(({ cancha, encargado }) => {
                const nombre = encargado
                    ? [encargado.nombres, encargado.apellidos]
                        .filter(Boolean).join(' ')
                    : 'Sin encargado asignado';

                const contacto = encargado
                    ? [encargado.correo, encargado.celular]
                        .filter(Boolean).map(escapar).join(' · ')
                    : 'Asigna un encargado desde Administración.';

                return `
                    <div class="persona-fila">
                        <div class="persona-datos">
                            <b>${escapar(cancha.nombre)}</b>
                            <span class="meta">${escapar(cancha.direccion || '')}</span>
                        </div>
                        <div class="persona-datos" style="text-align:right">
                            <b>${escapar(nombre)}</b>
                            <span class="meta">${contacto}</span>
                        </div>
                    </div>
                `;
            }).join('')
            : '<div class="empty">Todavía no hay canchas registradas.</div>';

        return `
            <div class="panel" style="margin-top:18px">
                <div class="perfil-cabecera">
                    <div>
                        <h2>${escapar(p.jugador || 'Administrador')}</h2>
                        <p class="meta">
                            ID ${p.idJugador || '—'} · ADMINISTRADOR
                            · ${escapar(p.estado || 'Activo')}
                        </p>
                        <p class="meta">${escapar(p.correo || '')}</p>
                    </div>
                    <span class="tag pub">Administrador</span>
                </div>
                <p class="meta" style="margin-top:10px">
                    El encargado administra la cancha y su horario. No es el
                    organizador de un partido.
                </p>
            </div>

            <div class="panel" style="margin-top:18px">
                <h2>Encargados por cancha (${filas.length})</h2>
                <div class="persona-lista">${encargados}</div>
            </div>
        `;
    }

    function drawAmigos() {
        const caja = $('#perfilAmigos');
        if (!caja) return;

        const amigos = estado.amigos || [];

        if (!amigos.length) {
            caja.innerHTML = '<div class="empty">Aún no tienes amigos agregados. '
                + 'Busca a alguien por su nombre y envíale una solicitud.</div>';
            return;
        }

        caja.innerHTML = `
            <div class="panel">
                <h2>Tus amigos (${amigos.length})</h2>
                ${amigos.map(amigo => `
                    <div class="persona-fila">
                        <div class="persona-datos">
                            <b>${escapar(amigo.jugador)}</b>
                            <span class="meta">${escapar(amigo.correo || '')}</span>
                        </div>
                        <div class="persona-acciones">
                            <span class="tag pub">${escapar(amigo.rol || 'JUGADOR')}</span>
                            <button class="btn-mini rechazar" type="button"
                                    data-quitar="${Number(amigo.idJugador)}">Quitar</button>
                        </div>
                    </div>
                `).join('')}
            </div>
        `;
    }

    function drawSolicitudesAmistad() {
        const caja = $('#perfilSolicitudes');
        if (!caja) return;

        const solicitudes = estado.solicitudesAmistad
            || { recibidas: [], enviadas: [] };
        const recibidas = solicitudes.recibidas || [];
        const enviadas = solicitudes.enviadas || [];

        const bloqueRecibidas = recibidas.length
            ? recibidas.map(s => `
                <div class="persona-fila">
                    <div class="persona-datos">
                        <b>${escapar(s.jugador)}</b>
                        <span class="meta">${escapar(s.correo || '')}</span>
                    </div>
                    <div class="persona-acciones">
                        <button class="btn-mini" type="button"
                                data-aceptar="${Number(s.idAmistad)}">Aceptar</button>
                        <button class="btn-mini rechazar" type="button"
                                data-rechazar="${Number(s.idAmistad)}">Rechazar</button>
                    </div>
                </div>
            `).join('')
            : '<div class="persona-vacio">No tienes solicitudes recibidas.</div>';

        const bloqueEnviadas = enviadas.length
            ? enviadas.map(s => `
                <div class="persona-fila">
                    <div class="persona-datos">
                        <b>${escapar(s.jugador)}</b>
                        <span class="meta">${escapar(s.correo || '')}</span>
                    </div>
                    <span class="tag">Esperando respuesta</span>
                </div>
            `).join('')
            : '<div class="persona-vacio">No tienes solicitudes enviadas pendientes.</div>';

        caja.innerHTML = `
            <div class="panel">
                <h2>Solicitudes recibidas</h2>
                ${bloqueRecibidas}
            </div>
            <div class="panel" style="margin-top:18px">
                <h2>Solicitudes enviadas</h2>
                ${bloqueEnviadas}
            </div>
        `;
    }

    async function buscarPersonas(evento) {
        if (evento) evento.preventDefault();

        if (!estado.usuario) {
            abrirLogin();
            return;
        }

        const campo = $('#perfilNombre');
        const texto = (campo ? campo.value : '').trim();

        if (texto.length < 2) {
            toast('Escribe al menos 2 letras del nombre o apellido.');
            return;
        }

        const boton = $('#perfilBuscar');
        if (boton) boton.disabled = true;

        try {
            await ejecutarBusquedaPersonas(texto);
        } finally {
            if (boton) boton.disabled = false;
        }
    }

    async function buscarDesdeArriba(evento) {
        evento.preventDefault();

        if (!estado.usuario) {
            abrirLogin();
            return;
        }

        const campoTop = $('#buscarTopNombre');
        const texto = (campoTop ? campoTop.value : '').trim();

        if (texto.length < 2) {
            toast('Escribe al menos 2 letras del nombre o apellido.');
            return;
        }

        const botonPerfil = $('nav button[data-tab="perfil"]');
        if (botonPerfil
                && botonPerfil.getAttribute('aria-selected') !== 'true') {
            botonPerfil.click();
        }

        const campoPerfil = $('#perfilNombre');
        if (campoPerfil) campoPerfil.value = texto;

        await ejecutarBusquedaPersonas(texto);
    }

    async function ejecutarBusquedaPersonas(texto) {
        const caja = $('#perfilResultado');
        if (!caja) return;

        const campoTop = $('#buscarTopNombre');
        const campoPerfil = $('#perfilNombre');

        if (campoTop) campoTop.value = texto;
        if (campoPerfil) campoPerfil.value = texto;

        caja.innerHTML = '<div class="empty">Buscando personas...</div>';

        try {
            estado.perfilResultados = await api(
                '/api/amistades/buscar?q=' + encodeURIComponent(texto));
            drawResultadosPersonas();

        } catch (e) {
            caja.innerHTML = `<div class="empty">${escapar(e.message)}</div>`;
        }
    }

    function drawResultadosPersonas() {
        const caja = $('#perfilResultado');
        if (!caja) return;

        const personas = estado.perfilResultados || [];

        if (!personas.length) {
            caja.innerHTML =
                '<div class="empty">No se encontraron personas con ese nombre.</div>';
            return;
        }

        caja.innerHTML = `
            <div class="panel" style="margin-bottom:18px">
                <h2>Resultados (${personas.length})</h2>
                ${personas.map(persona => filaPersona(persona)).join('')}
            </div>
        `;
    }

    function filaPersona(p) {
        const yo = Number(estado.usuario ? estado.usuario.id_jugador : 0);
        const estadoAmistad = p.estadoAmistad;
        const solicitante = Number(p.idSolicitante) || 0;
        const idAmistad = Number(p.idAmistad) || 0;

        let acciones = `
            <button class="btn-mini" type="button"
                    data-agregar="${Number(p.idJugador)}">Agregar amigo</button>
        `;

        if (estadoAmistad === 'Aceptada') {
            acciones = `
                <span class="tag pub">Amigo</span>
                <button class="btn-mini rechazar" type="button"
                        data-quitar="${Number(p.idJugador)}">Quitar</button>
            `;
        } else if (estadoAmistad === 'Pendiente' && solicitante === yo) {
            acciones = '<span class="tag">Solicitud enviada</span>';
        } else if (estadoAmistad === 'Pendiente') {
            acciones = `
                <button class="btn-mini" type="button"
                        data-aceptar="${idAmistad}">Aceptar</button>
                <button class="btn-mini rechazar" type="button"
                        data-rechazar="${idAmistad}">Rechazar</button>
            `;
        }

        return `
            <div class="persona-fila">
                <div class="persona-datos">
                    <b>${escapar(p.jugador)}</b>
                    <span class="meta">
                        ID ${Number(p.idJugador) || '—'}
                        · ${escapar(p.rol || 'JUGADOR')}
                        ${p.correo ? ' · ' + escapar(p.correo) : ''}
                    </span>
                </div>
                <div class="persona-acciones">${acciones}</div>
            </div>
        `;
    }

    async function accionAmistad(evento) {
        const objetivo = evento.target.closest(
            '[data-agregar],[data-aceptar],[data-rechazar],[data-quitar]');

        if (!objetivo) return;

        objetivo.disabled = true;

        try {
            if (objetivo.dataset.agregar) {
                const r = await api(`/api/amistades/${objetivo.dataset.agregar}`,
                    { method: 'POST' });
                toast(r.mensaje || 'Solicitud enviada.');

            } else if (objetivo.dataset.aceptar) {
                const r = await api(
                    `/api/amistades/${objetivo.dataset.aceptar}/aceptar`,
                    { method: 'PATCH' });
                toast(r.mensaje || 'Solicitud aceptada.');

            } else if (objetivo.dataset.rechazar) {
                const r = await api(
                    `/api/amistades/${objetivo.dataset.rechazar}/rechazar`,
                    { method: 'PATCH' });
                toast(r.mensaje || 'Solicitud rechazada.');

            } else {
                const r = await api(`/api/amistades/${objetivo.dataset.quitar}`,
                    { method: 'DELETE' });
                toast(r.mensaje || 'Amigo eliminado.');
            }

            await refrescarAmistades();

        } catch (e) {
            objetivo.disabled = false;
            toast(e.message);
        }
    }

    async function refrescarAmistades() {
        try {
            const [amigos, solicitudes] = await Promise.all([
                api('/api/amistades'),
                api('/api/amistades/solicitudes')
            ]);

            estado.amigos = amigos || [];
            estado.solicitudesAmistad = solicitudes
                || { recibidas: [], enviadas: [] };

        } catch (e) {
            toast(e.message);
            return;
        }

        drawPerfil();

        const texto = ($('#perfilNombre') ? $('#perfilNombre').value : '').trim();
        if (texto.length >= 2) {
            await ejecutarBusquedaPersonas(texto);
        }
    }

    function htmlPerfilBuscado(p) {
        const deportes = (p.deportes || []).length
            ? p.deportes.map(d => `<span class="tag g">${escapar(d)}</span>`).join('')
            : '<span class="tag">Sin deportes</span>';

        const puestos = (p.puestos || []).length
            ? p.puestos.map(d => `<span class="tag">${escapar(d)}</span>`).join('')
            : '';

        return `
            <div class="panel" style="margin-top:18px">
                <div class="perfil-cabecera">
                    <div>
                        <h2>${escapar(p.jugador || 'Usuario')}</h2>
                        <p class="meta">
                            ID ${p.idJugador} · ${escapar(p.rol || 'JUGADOR')}
                            · ${escapar(p.estado || 'Activo')}
                        </p>
                        <p class="meta">
                            ${escapar(p.correo || '')}
                            ${p.celular ? ' · Celular: ' + escapar(p.celular) : ''}
                        </p>
                    </div>
                    <span class="price" style="font-size:20px">
                        ${Number(p.puntos) || 0} pts
                    </span>
                </div>
                <div class="tags" style="margin-top:12px">
                    <span class="tag pub">${escapar(p.habilidad || 'Principiante')}</span>
                    <span class="tag">${Number(p.participaciones) || 0} partidos</span>
                    <span class="tag">${Number(p.victorias) || 0} victorias</span>
                    <span class="tag">
                        ${Number(p.recomendaciones) || 0} recomendaciones
                    </span>
                    ${deportes}
                    ${puestos}
                </div>
                <p class="meta" style="margin-top:10px">
                    Promedio de recomendaciones: ${Number(p.promedio) || 0}/5
                    ${p.fechaNac ? ' · Nacimiento: ' + escapar(p.fechaNac) : ''}
                </p>
            </div>
        `;
    }

    // ---------- Panel del encargado ----------

    function prepararEncargado() {
        const select = $('#eCancha');
        if (!select) return;

        const canchas = estado.misCanchas || [];

        if (!canchas.length) {
            select.innerHTML = '<option value="">Sin canchas asignadas</option>';
            estado.adminCancha = null;

            if ($('#eInicio')) $('#eInicio').value = '';
            if ($('#eFin')) $('#eFin').value = '';
            if ($('#eInfo')) {
                $('#eInfo').textContent =
                    'Tu cuenta todavía no tiene una cancha asignada.';
            }

            return;
        }

        if (!canchas.some(c => c.idCancha === estado.adminCancha)) {
            estado.adminCancha = canchas[0].idCancha;
        }

        select.innerHTML = canchas.map(c => `
            <option value="${c.idCancha}"${c.idCancha === estado.adminCancha ? ' selected' : ''}>
                ${escapar(c.nombre)}
            </option>
        `).join('');

        estado.adminCancha = Number(select.value);
        cargarHorarioCancha();
    }

    function cargarHorarioCancha() {
        const select = $('#eCancha');
        if (!select) return;

        const cancha = (estado.misCanchas || []).find(
            c => c.idCancha === Number(select.value)
        );

        if (!cancha) return;

        estado.adminCancha = cancha.idCancha;

        $('#eInicio').value = formatoHora(cancha.horarioInicio) || '07:00';
        $('#eFin').value = formatoHora(cancha.horarioFin) || '22:00';

        $('#eInfo').textContent =
            `${cancha.nombre} · ${cancha.direccion} · `
            + `S/ ${Number(cancha.precioHora).toFixed(2)} por hora`;
    }

    async function guardarHorario(boton) {
        const idCancha = Number($('#eCancha').value);
        const horaInicio = $('#eInicio').value;
        const horaFin = $('#eFin').value;

        boton.disabled = true;

        try {
            await api(`/api/canchas/${idCancha}/horario`, {
                method: 'PUT',
                body: JSON.stringify({ horaInicio, horaFin })
            });

            await Promise.all([cargarCanchas(), cargarMisCanchas()]);
            drawCanchas();
            drawAdminCanchas();
            prepararEncargado();

            toast('Horario actualizado. Los jugadores ya ven la nueva disponibilidad.');

        } catch (e) {
            toast(e.message);
        } finally {
            boton.disabled = false;
        }
    }

    function drawEncargado() {
        if (!esEncargado()) return;

        drawEncMetricas();
        drawAdminCanchas();
        drawEncPendientes();
        drawEncSolicitudes();
        drawEncCambios();
        drawAdminBoletas();
        mostrarEncVista(estado.encVista || 'resumen');
    }

    function drawEncMetricas() {
        const caja = $('#encMetricas');
        if (!caja) return;

        const grupos = agruparReservas(estado.solicitudes);

        const datos = [
            { valor: (estado.misCanchas || []).length, texto: 'Mis canchas' },
            {
                valor: grupos.filter(g => g.estado === 'Pendiente de pago').length,
                texto: 'Solicitudes pendientes'
            },
            {
                valor: grupos.filter(g => g.estado === 'Pagada').length,
                texto: 'Reservas pagadas'
            },
            {
                valor: (estado.cambios || []).filter(
                    s => s.estado === 'Pendiente').length,
                texto: 'Cambios por revisar'
            },
            { valor: (estado.boletasAdmin || []).length, texto: 'Boletas emitidas' }
        ];

        caja.innerHTML = datos.map(d => `
            <div class="metrica">
                <b>${d.valor}</b>
                <span>${d.texto}</span>
            </div>
        `).join('');
    }

    function tarjetaSolicitudEncargado(g, compacta) {
        const pendiente = g.estado === 'Pendiente de pago';
        const pagada = g.estado === 'Pagada';

        return `
            <div class="card" style="cursor:default">
                <span class="price">S/ ${Number(g.montoTotal).toFixed(2)}</span>
                <h3>${escapar(g.cancha)}</h3>
                <div class="meta">
                    ${escapar(g.fecha)} · ${escapar(g.rangos)}
                    · ${escapar(g.jugador || '')}
                </div>
                <div class="tags">
                    <span class="tag ${claseEstado(g.estado)}">${escapar(g.estado)}</span>
                    <span class="tag ${g.visibilidad === 'PUBLICA' ? 'pub' : ''}">
                        ${g.visibilidad === 'PUBLICA' ? 'Pública' : 'Privada'}
                    </span>
                    <span class="tag pago">${escapar(etiquetaPago(g.formaPago))}</span>
                    <span class="tag">${Number(g.interesados) || 1}/${Number(g.cupo) || 1} jugadores</span>
                    <span class="tag">${g.horas} ${g.horas === 1 ? 'hora' : 'horas'}</span>
                </div>
                ${g.estado === 'Aceptada' && g.metodoPago ? `
                    <p class="meta" style="margin:8px 0 0">
                        Método de pago notificado: <b>${escapar(g.metodoPago)}</b>
                    </p>
                ` : ''}
                <div class="slot-acciones">
                    ${compacta ? `
                        <button class="btn-mini" type="button"
                                data-ver-enc-reservas="1">Revisar en reservas</button>
                    ` : `
                        <button class="btn-mini" type="button"
                                data-interesados="${g.idReserva}">Ver interesados</button>
                    `}
                    ${pendiente ? `
                        <button class="btn-mini" type="button"
                                data-aceptar-grupo="${escapar(g.idGrupo)}">Aceptar</button>
                        <button class="btn-mini rechazar" type="button"
                                data-rechazar-grupo="${escapar(g.idGrupo)}">Rechazar</button>
                    ` : ''}
                    ${pagada ? `
                        <button class="btn-mini" type="button"
                                data-boleta-grupo="${escapar(g.idGrupo)}">Ver boleta</button>
                    ` : ''}
                </div>
            </div>
        `;
    }

    function drawEncPendientes() {
        const caja = $('#encPendientes');
        if (!caja) return;

        const pendientes = agruparReservas(estado.solicitudes).filter(
            g => g.estado === 'Pendiente de pago'
        );

        caja.innerHTML = pendientes.length
            ? pendientes.map(g => tarjetaSolicitudEncargado(g, true)).join('')
            : '<div class="empty">No hay solicitudes pendientes. Todo al día.</div>';
    }

    function drawEncSolicitudes() {
        const caja = $('#encSolicitudes');
        if (!caja) return;

        const grupos = agruparReservas(estado.solicitudes);

        caja.innerHTML = grupos.length
            ? grupos.map(g => tarjetaSolicitudEncargado(g, false)).join('')
            : '<div class="empty">No hay solicitudes de reserva.</div>';
    }

    function drawEncCambios() {
        const caja = $('#encCambios');
        if (!caja) return;

        const lista = estado.cambios || [];

        caja.innerHTML = lista.length
            ? lista.map(s => {
                const pendiente = s.estado === 'Pendiente';

                return `
                    <div class="card" style="cursor:default">
                        <h3>${escapar(s.tipo === 'ANULACION'
                            ? 'Anulación' : 'Postergación')}
                            · ${escapar(s.cancha)}</h3>
                        <div class="meta">
                            ${escapar(s.jugador || '')}
                            ${s.fecha ? ' · ' + escapar(s.fecha) : ''}
                            ${s.horaInicio ? ' · ' + escapar(s.horaInicio)
                                + '–' + escapar(s.horaFin || '') : ''}
                        </div>
                        <p class="meta" style="margin:8px 0 0">
                            Motivo: ${escapar(s.motivo)}
                        </p>
                        ${s.respuesta ? `
                            <p class="meta" style="margin:6px 0 0">
                                Respuesta: ${escapar(s.respuesta)}
                            </p>
                        ` : ''}
                        <div class="tags">
                            <span class="tag ${s.estado === 'Rechazada' ? 'bad'
                                : (s.estado === 'Aceptada' ? 'ok' : 'aviso')}">
                                ${escapar(s.estado)}
                            </span>
                        </div>
                        ${pendiente ? `
                            <div class="slot-acciones">
                                <button class="btn-mini" type="button"
                                        data-cambio-aceptar="${s.idSolicitud}">Aceptar</button>
                                <button class="btn-mini rechazar" type="button"
                                        data-cambio-rechazar="${s.idSolicitud}">Rechazar</button>
                            </div>
                        ` : ''}
                    </div>
                `;
            }).join('')
            : '<div class="empty">No hay solicitudes de cambio.</div>';
    }

    function drawAdminBoletas() {
        const caja = $('#encBoletas');
        if (!caja) return;

        caja.innerHTML = estado.boletasAdmin.length
            ? estado.boletasAdmin.map(b => `
                <div class="card" style="cursor:default">
                    <span class="price">S/ ${Number(b.total).toFixed(2)}</span>
                    <h3>${escapar(b.numero)}</h3>
                    <div class="meta">
                        ${escapar(b.jugador)} · ${escapar(b.cancha)}
                        · ${escapar(b.fechaReserva)}
                    </div>
                    <div class="tags">
                        <span class="tag">${Number(b.horas).toFixed(2)} horas</span>
                        <span class="tag">IGV: S/ ${Number(b.igv).toFixed(2)}</span>
                        <span class="tag pago">${escapar(b.metodoPago)}</span>
                    </div>
                    <div class="slot-acciones">
                        <button class="btn-mini" type="button"
                                data-boleta-grupo="${escapar(b.idGrupo)}">Ver boleta</button>
                    </div>
                </div>
            `).join('')
            : '<div class="empty">Todavía no se emitió ninguna boleta.</div>';
    }

    function mostrarEncVista(vista) {
        estado.encVista = vista;

        $$('#encTabs button').forEach(boton => {
            boton.setAttribute(
                'aria-pressed',
                String(boton.dataset.enc === vista)
            );
        });

        $$('[data-enc-panel]').forEach(panel => {
            panel.hidden = panel.dataset.encPanel !== vista;
        });
    }

    async function rechazarGrupo(idGrupo, boton) {
        if (boton) boton.disabled = true;

        try {
            await api(
                `/api/reservas/grupo/${encodeURIComponent(idGrupo)}/estado`,
                {
                    method: 'PATCH',
                    body: JSON.stringify({ estado: 'Cancelada' })
                }
            );

            await Promise.all([
                cargarSolicitudes(),
                cargarReservas(),
                cargarPublicas()
            ]);

            drawEncargado();

            if (estado.disp) await cargarDisponibilidad();

            toast('Solicitud rechazada.');

        } catch (e) {
            toast(e.message);
            if (boton) boton.disabled = false;
        }
    }

    async function responderCambio(idSolicitud, estado, boton) {
        if (boton) boton.disabled = true;

        const respuesta = window.prompt(
            estado === 'Aceptada'
                ? 'Respuesta para el jugador (opcional):'
                : 'Motivo del rechazo (opcional):',
            ''
        );

        try {
            await api(`/api/reservas/solicitudes/${idSolicitud}/estado`, {
                method: 'PATCH',
                body: JSON.stringify({
                    estado,
                    respuesta: respuesta || null
                })
            });

            await Promise.all([
                cargarCambios(),
                cargarSolicitudes(),
                cargarBoletasAdmin()
            ]);

            drawEncargado();

            toast(`Solicitud ${estado.toLowerCase()}.`);

        } catch (e) {
            toast(e.message);
            if (boton) boton.disabled = false;
        }
    }

    // ---------- Área de administración ----------

    function drawAdmin() {
        if (!esAdministrador()) return;

        drawAdminMetricas();
        drawAdminFrecuencia();
        drawAdminJugadores();
        drawAdminPartidos();
        mostrarAdminVista(estado.adminVista || 'resumen');
    }

    function drawAdminMetricas() {
        const caja = $('#adminMetricas');
        if (!caja) return;

        const frecuencia = estado.frecuencia || [];
        const totalReservas = frecuencia.reduce(
            (total, fila) => total + Number(fila.reservas || 0), 0);
        const totalCambios = frecuencia.reduce(
            (total, fila) => total + Number(fila.solicitudes || 0), 0);

        const abiertos = estado.partidos.filter(
            p => p.estado === 'Abierto'
        ).length;

        const datos = [
            { valor: estado.canchas.length, texto: 'Canchas' },
            { valor: estado.gestion.length, texto: 'Usuarios' },
            { valor: totalReservas, texto: 'Reservas registradas' },
            { valor: totalCambios, texto: 'Solicitudes de cambio' },
            { valor: abiertos, texto: 'Partidos abiertos' }
        ];

        caja.innerHTML = datos.map(d => `
            <div class="metrica">
                <b>${d.valor}</b>
                <span>${d.texto}</span>
            </div>
        `).join('');
    }

    function htmlFrecuencia(lista, limite) {
        if (!lista.length) {
            return '<div class="empty">Todavía no hay datos de frecuencia.</div>';
        }

        const maximo = Math.max(
            ...lista.map(fila => Number(fila.frecuencia) || 0), 1
        );

        const visibles = limite ? lista.slice(0, limite) : lista;

        return `
            <div class="frec-lista">
                ${visibles.map((fila, indice) => {
                    const valor = Number(fila.frecuencia) || 0;
                    const ancho = Math.max(4, (valor / maximo) * 100);

                    return `
                        <div class="frec-fila">
                            <div class="frec-nombre">
                                ${indice + 1}. ${escapar(fila.cancha)}
                            </div>
                            <div class="frec-barra" aria-hidden="true">
                                <i style="width:${ancho.toFixed(1)}%"></i>
                            </div>
                            <div class="frec-datos">
                                ${fila.reservas} reservas ·
                                ${fila.solicitudes} cambios
                            </div>
                        </div>
                    `;
                }).join('')}
            </div>
        `;
    }

    function drawAdminFrecuencia() {
        const caja = $('#adminFrecuencia');
        const resumen = $('#adminFrecuenciaResumen');

        if (caja) {
            caja.innerHTML = htmlFrecuencia(estado.frecuencia || []);
        }

        if (resumen) {
            resumen.innerHTML = htmlFrecuencia(estado.frecuencia || [], 5);
        }
    }

    function drawAdminCanchas() {
        const caja = $('#adminCanchas');
        if (!caja) return;

        const canchas = estado.misCanchas || [];

        caja.innerHTML = canchas.length
            ? canchas.map(c => `
                <button class="card" type="button"
                        data-editar-cancha="${c.idCancha}"
                        aria-current="${c.idCancha === estado.adminCanchaEdit}">
                    <span class="price">S/ ${Number(c.precioHora).toFixed(0)}/h</span>
                    <h3>${escapar(c.nombre)}</h3>
                    <div class="meta">${escapar(c.direccion)}</div>
                    <div class="tags">
                        ${(c.deportes || []).map(d =>
                            `<span class="tag g">${escapar(d)}</span>`
                        ).join('')}
                        <span class="tag">${escapar(c.superficie)}</span>
                        ${c.techada ? '<span class="tag">Techada</span>' : ''}
                        <span class="tag">
                            ${formatoHora(c.horarioInicio)}–${formatoHora(c.horarioFin)}
                        </span>
                    </div>
                </button>
            `).join('')
            : '<div class="empty">No tienes canchas asignadas.</div>';

        if (!canchas.length) {
            estado.adminCanchaEdit = null;
            return;
        }

        if (!canchas.some(c => c.idCancha === estado.adminCanchaEdit)) {
            estado.adminCanchaEdit = canchas[0].idCancha;
        }

        cargarCanchaFormulario(estado.adminCanchaEdit);
    }

    function cargarCanchaFormulario(idCancha) {
        const cancha = (estado.misCanchas || []).find(
            c => c.idCancha === Number(idCancha)
        );

        if (!cancha) return;

        estado.adminCanchaEdit = cancha.idCancha;

        $('#acId').value = cancha.idCancha;
        $('#acNombre').value = cancha.nombre || '';
        $('#acDireccion').value = cancha.direccion || '';
        $('#acReferencias').value = cancha.referencias || '';
        $('#acDetalles').value = cancha.detalles || '';
        $('#acSuperficie').value = cancha.superficie || 'Grass sintético';
        $('#acPrecio').value = Number(cancha.precioHora).toFixed(2);
        $('#acTelefono').value = cancha.telefono || '';
        $('#acTechada').checked = Boolean(cancha.techada);
        $('#acInicio').value = formatoHora(cancha.horarioInicio) || '07:00';
        $('#acFin').value = formatoHora(cancha.horarioFin) || '22:00';

        const deportes = cancha.deportes || [];

        if ($('#acFutbol')) {
            $('#acFutbol').checked = deportes.includes('Fútbol');
        }

        if ($('#acVoley')) {
            $('#acVoley').checked = deportes.includes('Vóley');
        }

        $('#acInfo').textContent =
            `Editando: ${cancha.nombre} · ${cancha.direccion}`;

        $$('#adminCanchas [data-editar-cancha]').forEach(boton => {
            boton.setAttribute(
                'aria-current',
                String(Number(boton.dataset.editarCancha) === cancha.idCancha)
            );
        });
    }

    async function guardarCanchaAdmin(evento) {
        evento.preventDefault();

        const boton = $('#acGuardar');
        const id = Number($('#acId').value);

        if (!id) {
            toast('Selecciona una cancha para editar.');
            return;
        }

        boton.disabled = true;
        boton.textContent = 'Guardando...';

        const deportes = [];

        if ($('#acFutbol') && $('#acFutbol').checked) deportes.push('Fútbol');
        if ($('#acVoley') && $('#acVoley').checked) deportes.push('Vóley');

        if (!deportes.length) {
            toast('Selecciona al menos un deporte: Fútbol o Vóley.');
            boton.disabled = false;
            boton.textContent = 'Guardar cancha';
            return;
        }

        try {
            await api(`/api/canchas/${id}`, {
                method: 'PUT',
                body: JSON.stringify({
                    nombre: $('#acNombre').value.trim(),
                    direccion: $('#acDireccion').value.trim(),
                    referencias: $('#acReferencias').value.trim(),
                    detalles: $('#acDetalles').value.trim(),
                    superficie: $('#acSuperficie').value,
                    precioHora: Number($('#acPrecio').value),
                    telefono: $('#acTelefono').value.trim(),
                    techada: $('#acTechada').checked,
                    horaInicio: $('#acInicio').value,
                    horaFin: $('#acFin').value
                })
            });

            await api(`/api/canchas/${id}/deportes`, {
                method: 'PUT',
                body: JSON.stringify({ deportes })
            });

            await Promise.all([cargarCanchas(), cargarMisCanchas()]);
            drawCanchas();
            prepararEncargado();
            drawAdminCanchas();
            drawEncMetricas();

            toast('Cancha y deportes actualizados correctamente.');

        } catch (e) {
            toast(e.message);
        } finally {
            boton.disabled = false;
            boton.textContent = 'Guardar cancha';
        }
    }

    function drawAdminJugadores() {
        const caja = $('#adminJugadores');
        if (!caja) return;

        caja.innerHTML = estado.gestion.length
            ? estado.gestion.map(j => {
                const esYo = estado.usuario
                    && estado.usuario.id_jugador === j.idJugador;

                const esAdministradorFila = j.rol === 'ADMINISTRADOR';
                const esEncargadoFila = j.rol === 'ENCARGADO';
                const activo = j.estado === 'Activo';
                const bloqueado = esYo || esAdministradorFila;

                return `
                    <div class="card" style="cursor:default">
                        <span class="price" style="font-size:17px">
                            ${escapar(j.rol)}
                        </span>
                        <h3>
                            ${escapar(j.nombres)} ${escapar(j.apellidos)}
                            ${esYo ? ' (tú)' : ''}
                        </h3>
                        <div class="meta">
                            ${escapar(j.correo)} · Celular: ${escapar(j.celular || '—')}
                        </div>
                        <div class="tags">
                            <span class="tag ${activo ? 'g' : 'bad'}">
                                ${escapar(j.estado)}
                            </span>
                            <span class="tag ${esEncargadoFila ? 'pub' : ''}">
                                ${escapar(j.rol)}
                            </span>
                        </div>
                        <div class="slot-acciones">
                            <button class="btn-mini" type="button"
                                    data-rol="${j.idJugador}"
                                    data-nuevo-rol="${esEncargadoFila ? 'JUGADOR' : 'ENCARGADO'}"
                                    ${bloqueado ? 'disabled' : ''}>
                                ${esEncargadoFila ? 'Quitar encargado' : 'Hacer encargado'}
                            </button>
                            <button class="btn-mini ${activo ? 'rechazar' : ''}" type="button"
                                    data-estado-jugador="${j.idJugador}"
                                    data-nuevo-estado="${activo ? 'Suspendido' : 'Activo'}"
                                    ${bloqueado ? 'disabled' : ''}>
                                ${activo ? 'Bloquear' : 'Desbloquear'}
                            </button>
                            <button class="btn-mini" type="button"
                                    data-clave-jugador="${j.idJugador}"
                                    data-nombre-jugador="${escapar(j.nombres)} ${escapar(j.apellidos)}"
                                    ${esAdministradorFila ? 'disabled' : ''}>
                                Restablecer contraseña
                            </button>
                        </div>
                    </div>
                `;
            }).join('')
            : '<div class="empty">No hay jugadores registrados.</div>';
    }

    async function cambiarGestionJugador(id, cambios, boton) {
        const jugador = estado.gestion.find(
            j => j.idJugador === Number(id)
        );

        if (!jugador || !boton) return;

        boton.disabled = true;

        try {
            await api(`/api/jugadores/gestion/${id}`, {
                method: 'PATCH',
                body: JSON.stringify({
                    rol: cambios.rol || jugador.rol,
                    estado: cambios.estado || jugador.estado
                })
            });

            await Promise.all([cargarGestionJugadores(), cargarPerfiles()]);
            drawAdminJugadores();
            drawJugadores();
            drawAdminMetricas();

            toast('Jugador actualizado correctamente.');

        } catch (e) {
            toast(e.message);
            boton.disabled = false;
        }
    }

    async function restablecerClaveJugador(id, nombre, boton) {
        const clave = window.prompt(
            `Nueva contraseña para ${nombre || 'el usuario'}:`,
            '123456'
        );

        if (clave === null) return;

        if (clave.trim().length < 6) {
            toast('La contraseña debe tener al menos 6 caracteres.');
            return;
        }

        if (boton) boton.disabled = true;

        try {
            const respuesta = await api(
                `/api/jugadores/gestion/${id}/clave`,
                {
                    method: 'PATCH',
                    body: JSON.stringify({ clave: clave.trim() })
                }
            );

            toast(respuesta && respuesta.mensaje
                ? respuesta.mensaje
                : 'Contraseña restablecida.');

        } catch (e) {
            toast(e.message);
            if (boton) boton.disabled = false;
        }
    }

    function drawAdminPartidos() {
        const caja = $('#adminPartidos');
        if (!caja) return;

        caja.innerHTML = estado.partidos.length
            ? estado.partidos.map(p => {
                const cancelado = p.estado === 'Cancelado';

                return `
                    <div class="card" style="cursor:default">
                        <span class="price" style="font-size:17px">
                            ${p.inscritos}/${p.cupo}
                        </span>
                        <h3>
                            ${escapar(p.deporte)}
                            ${escapar(String(p.categoria).toLowerCase())}
                            · ${escapar(p.cancha)}
                        </h3>
                        <div class="meta">
                            ${escapar(formatoFecha(p.fechaHora))} · ${escapar(p.direccion)}
                        </div>
                        <div class="tags">
                            <span class="tag">${escapar(p.nivel)}</span>
                            <span class="tag ${cancelado ? 'bad' : (p.estado === 'Jugado' ? 'ok' : '')}">
                                ${escapar(p.estado)}
                            </span>
                            <span class="tag">Organiza: ${escapar(p.organizador)}</span>
                        </div>
                        <div class="slot-acciones">
                            ${cancelado ? `
                                <button class="btn-mini" type="button"
                                        data-partido="${p.idPartido}"
                                        data-nuevo-estado="Abierto">Reabrir</button>
                            ` : `
                                <button class="btn-mini" type="button"
                                        data-partido="${p.idPartido}"
                                        data-nuevo-estado="Jugado">Marcar jugado</button>
                                <button class="btn-mini rechazar" type="button"
                                        data-partido="${p.idPartido}"
                                        data-nuevo-estado="Cancelado">Cancelar partido</button>
                            `}
                        </div>
                    </div>
                `;
            }).join('')
            : '<div class="empty">No hay partidos registrados.</div>';
    }

    async function cambiarEstadoPartido(id, nuevoEstado, boton) {
        if (!boton) return;

        boton.disabled = true;

        try {
            await api(`/api/partidos/${id}/estado`, {
                method: 'PATCH',
                body: JSON.stringify({ estado: nuevoEstado })
            });

            await cargarPartidos();
            drawPartidos();
            drawAdminPartidos();
            drawAdminMetricas();

            toast('Estado del partido actualizado.');

        } catch (e) {
            toast(e.message);
            boton.disabled = false;
        }
    }

    function mostrarAdminVista(vista) {
        estado.adminVista = vista;

        $$('#adminTabs button').forEach(boton => {
            boton.setAttribute(
                'aria-pressed',
                String(boton.dataset.admin === vista)
            );
        });

        $$('[data-admin-panel]').forEach(panel => {
            panel.hidden = panel.dataset.adminPanel !== vista;
        });
    }

    // ---------- Eventos ----------

    function conectarEventos() {
        $('#lista').onclick = evento => {
            const tarjeta = evento.target.closest('[data-id]');
            if (!tarjeta) return;

            seleccionarCancha(Number(tarjeta.dataset.id), true);
        };

        $('#parts').onclick = async evento => {
            const botonLogin = evento.target.closest('[data-login]');
            const botonUnir = evento.target.closest('[data-unir]');
            const botonSalir = evento.target.closest('[data-salir]');

            if (botonLogin) {
                abrirLogin();
                return;
            }

            const boton = botonUnir || botonSalir;
            if (!boton) return;

            const id = Number(
                botonUnir ? boton.dataset.unir : boton.dataset.salir
            );

            boton.disabled = true;
            boton.textContent = 'Procesando...';

            try {
                await api(`/api/partidos/${id}/inscripcion`, {
                    method: botonUnir ? 'POST' : 'DELETE'
                });

                await cargarPartidos();
                drawPartidos();

                toast(botonUnir
                    ? 'Te uniste al partido.'
                    : 'Saliste del partido.');
            } catch (e) {
                toast(e.message);
                drawPartidos();
            }
        };

        $('#fDep').onclick = evento => {
            if (!estado.usuario) return;

            const boton = evento.target.closest('button[data-v]');
            if (!boton) return;

            estado.dep = boton.dataset.v;

            $$('#fDep button').forEach(b =>
                b.setAttribute('aria-pressed', b === boton)
            );

            // Lleva al usuario a la seccion del mapa para ver el filtro aplicado.
            const tabCanchas = $('nav button[data-tab="canchas"]');
            if (tabCanchas) {
                tabCanchas.click();
            }

            drawCanchas();
            fillPuestos();
            drawJugadores();
            drawPartidos();
        };

        document.querySelector('nav').onclick = evento => {
            const boton = evento.target.closest('button[data-tab]');
            if (!boton) return;

            const tab = boton.dataset.tab;

            // Las secciones privadas exigen sesión; el panel exige rol con permiso.
            if ((tab === 'partidos' || tab === 'reservas' || tab === 'perfil')
                    && !estado.usuario) {
                abrirLogin();
                return;
            }

            if ((tab === 'partidos' || tab === 'reservas')
                    && esAdministrador()) {
                toast('El administrador no solicita ni gestiona reservas.');
                return;
            }

            if (tab === 'encargado' && !tienePanel()) {
                abrirLogin();
                return;
            }

            $$('nav button').forEach(b =>
                b.setAttribute('aria-selected', b === boton)
            );

            ['canchas', 'jugadores', 'partidos', 'reservas', 'perfil', 'encargado'].forEach(id => {
                $('#' + id).hidden = id !== tab;
            });

            actualizarArea(tab);

            if (tab === 'canchas' && estado.mapa) {
                setTimeout(() => estado.mapa.invalidateSize(), 60);
            }

            if (tab === 'reservas' && estado.usuario) {
                prepararReservas();
                drawReservas();
                drawPublicas();
                cargarPublicas().then(drawPublicas);
                cargarDisponibilidad();

                setTimeout(() => {
                    if (estado.reservaMapa) estado.reservaMapa.invalidateSize();
                    actualizarMapaReserva(Number($('#rCancha').value));
                }, 60);
            }

            if (tab === 'perfil') {
                abrirPerfil();
                setTimeout(() => {
                    const campo = $('#perfilNombre');
                    if (campo) campo.focus();
                }, 60);
            }

            if (tab === 'encargado') {
                const panelEncargado = $('#panelEncargado');
                const panelAdmin = $('#panelAdmin');

                if (panelEncargado) panelEncargado.hidden = !esEncargado();
                if (panelAdmin) panelAdmin.hidden = !esAdministrador();

                cargarPanel();
            }
        };

        if ($('#rVer')) {
            $('#rVer').onclick = cargarDisponibilidad;

            $('#rCancha').onchange = () => {
                estado.reservaCancha = Number($('#rCancha').value);

                actualizarMapaReserva(estado.reservaCancha);
                cargarDisponibilidad();
            };

            $('#rFecha').onchange = cargarDisponibilidad;

            $('#rSlots').onclick = evento => {
                const boton = evento.target.closest('[data-slot]');
                if (!boton || boton.disabled) return;

                alternarSlot(boton.dataset.slot);
            };

            if ($('#rSolicitar')) {
                $('#rSolicitar').onclick = evento =>
                    solicitarReservaSeleccionada(evento.currentTarget);
            }

            $('#misReservas').onclick = evento => {
                const interesados = evento.target.closest('[data-interesados]');
                const cancelar = evento.target.closest('[data-cancelar]');
                const pagar = evento.target.closest('[data-pagar-grupo]');
                const boleta = evento.target.closest('[data-boleta-grupo]');
                const solicitar = evento.target.closest('[data-solicitar-cambio]');

                if (interesados) {
                    mostrarInteresados(Number(interesados.dataset.interesados));
                    return;
                }

                if (pagar) {
                    realizarPago(pagar.dataset.pagarGrupo, pagar);
                    return;
                }

                if (boleta) {
                    verBoleta(boleta.dataset.boletaGrupo);
                    return;
                }

                if (solicitar) {
                    abrirSolicitudCambio(solicitar.dataset.solicitarCambio);
                    return;
                }

                if (!cancelar) return;

                cancelarReserva(Number(cancelar.dataset.cancelar), cancelar);
            };

            if ($('#reservasPublicas')) {
                $('#reservasPublicas').onclick = evento => {
                    const interesados = evento.target.closest('[data-interesados]');
                    const unirse = evento.target.closest('[data-unirse]');
                    const salir = evento.target.closest('[data-salir-publica]');

                    if (interesados) {
                        mostrarInteresados(Number(interesados.dataset.interesados));
                        return;
                    }

                    if (unirse) {
                        unirseReserva(Number(unirse.dataset.unirse), unirse);
                    } else if (salir) {
                        salirReservaPublica(Number(salir.dataset.salirPublica), salir);
                    }
                };
            }

            ['#rVisibilidad', '#rPago', '#rCupo'].forEach(selector => {
                if ($(selector)) {
                    $(selector).onchange = actualizarCondiciones;
                }
            });

            if ($('#cerrarInteresados')) {
                $('#cerrarInteresados').onclick = () => $('#interesadosModal').close();
            }
        }

        if ($('#eGuardar')) {
            $('#eGuardar').onclick = evento =>
                guardarHorario(evento.currentTarget);

            $('#eCancha').onchange = cargarHorarioCancha;
        }

        /** Maneja acciones comunes de tarjetas de reserva del encargado. */
        function manejarAccionesEncargado(evento) {
            const aceptar = evento.target.closest('[data-aceptar-grupo]');
            const rechazar = evento.target.closest('[data-rechazar-grupo]');
            const boleta = evento.target.closest('[data-boleta-grupo]');
            const interesados = evento.target.closest('[data-interesados]');
            const verReservas = evento.target.closest('[data-ver-enc-reservas]');

            if (verReservas) {
                mostrarEncVista('reservas');
                return;
            }

            if (interesados) {
                mostrarInteresados(Number(interesados.dataset.interesados));
                return;
            }

            if (boleta) {
                verBoleta(boleta.dataset.boletaGrupo);
                return;
            }

            if (rechazar) {
                rechazarGrupo(rechazar.dataset.rechazarGrupo, rechazar);
                return;
            }

            if (!aceptar) return;

            const grupo = agruparReservas(estado.solicitudes).find(
                g => String(g.idGrupo) === String(aceptar.dataset.aceptarGrupo)
            );

            if (grupo) abrirAceptarSolicitud(grupo);
        }

        if ($('#encPendientes')) {
            $('#encPendientes').onclick = manejarAccionesEncargado;
        }

        if ($('#encSolicitudes')) {
            $('#encSolicitudes').onclick = manejarAccionesEncargado;
        }

        if ($('#encBoletas')) {
            $('#encBoletas').onclick = evento => {
                const boleta = evento.target.closest('[data-boleta-grupo]');
                if (!boleta) return;

                verBoleta(boleta.dataset.boletaGrupo);
            };
        }

        if ($('#encCambios')) {
            $('#encCambios').onclick = evento => {
                const aceptar = evento.target.closest('[data-cambio-aceptar]');
                const rechazar = evento.target.closest('[data-cambio-rechazar]');

                if (aceptar) {
                    responderCambio(
                        Number(aceptar.dataset.cambioAceptar), 'Aceptada', aceptar);
                } else if (rechazar) {
                    responderCambio(
                        Number(rechazar.dataset.cambioRechazar), 'Rechazada', rechazar);
                }
            };
        }

        if ($('#encTabs')) {
            $('#encTabs').onclick = evento => {
                const boton = evento.target.closest('button[data-enc]');
                if (boton) mostrarEncVista(boton.dataset.enc);
            };
        }

        if ($('#ctaEntrar')) {
            $('#ctaEntrar').onclick = abrirLogin;
        }

        if ($('#ctaRegistrar')) {
            $('#ctaRegistrar').onclick = abrirRegistro;
        }

        if ($('#adminTabs')) {
            $('#adminTabs').onclick = evento => {
                const boton = evento.target.closest('button[data-admin]');
                if (boton) {
                    mostrarAdminVista(boton.dataset.admin);
                }
            };
        }

        if ($('#adminCanchas')) {
            $('#adminCanchas').onclick = evento => {
                const boton = evento.target.closest('[data-editar-cancha]');
                if (!boton) return;

                cargarCanchaFormulario(Number(boton.dataset.editarCancha));
            };
        }

        if ($('#adminCanchaForm')) {
            $('#adminCanchaForm').addEventListener('submit', guardarCanchaAdmin);
        }

        if ($('#rAvisos')) {
            $('#rAvisos').onclick = evento => {
                const pagar = evento.target.closest('[data-pagar-grupo]');
                if (pagar) realizarPago(pagar.dataset.pagarGrupo, pagar);
            };
        }

        if ($('#aceptarForm')) {
            $('#aceptarForm').addEventListener('submit', enviarAceptacion);
        }

        if ($('#cancelarAceptar')) {
            $('#cancelarAceptar').onclick = () => $('#aceptarModal').close();
        }

        if ($('#aceptarModal')) {
            $('#aceptarModal').addEventListener('click', evento => {
                if (evento.target === $('#aceptarModal')) {
                    $('#aceptarModal').close();
                }
            });
        }

        if ($('#cerrarBoleta')) {
            $('#cerrarBoleta').onclick = () => $('#boletaModal').close();
        }

        if ($('#boletaModal')) {
            $('#boletaModal').addEventListener('click', evento => {
                if (evento.target === $('#boletaModal')) {
                    $('#boletaModal').close();
                }
            });
        }

        if ($('#adminJugadores')) {
            $('#adminJugadores').onclick = evento => {
                const rol = evento.target.closest('[data-rol]');
                const estadoBoton = evento.target.closest('[data-estado-jugador]');
                const clave = evento.target.closest('[data-clave-jugador]');

                if (rol) {
                    cambiarGestionJugador(
                        Number(rol.dataset.rol),
                        { rol: rol.dataset.nuevoRol },
                        rol
                    );
                } else if (estadoBoton) {
                    cambiarGestionJugador(
                        Number(estadoBoton.dataset.estadoJugador),
                        { estado: estadoBoton.dataset.nuevoEstado },
                        estadoBoton
                    );
                } else if (clave) {
                    restablecerClaveJugador(
                        Number(clave.dataset.claveJugador),
                        clave.dataset.nombreJugador,
                        clave
                    );
                }
            };
        }

        if ($('#adminPartidos')) {
            $('#adminPartidos').onclick = evento => {
                const boton = evento.target.closest('[data-partido]');
                if (!boton) return;

                cambiarEstadoPartido(
                    Number(boton.dataset.partido),
                    boton.dataset.nuevoEstado,
                    boton
                );
            };
        }

        ['#jGen', '#jPuesto'].forEach(selector => {
            $(selector).onchange = drawJugadores;
        });

        if ($('#jNiveles')) {
            $('#jNiveles').onclick = evento => {
                const boton = evento.target.closest('button[data-nivel]');
                if (!boton) return;

                estado.nivel = boton.dataset.nivel;

                $$('#jNiveles button').forEach(b => b.setAttribute(
                    'aria-pressed',
                    String(b === boton)
                ));

                drawJugadores();
            };
        }

        if ($('#jugs')) {
            $('#jugs').onclick = evento => {
                const boton = evento.target.closest('[data-recomendar]');
                if (!boton) return;

                abrirRecomendar(
                    Number(boton.dataset.recomendar),
                    boton.dataset.recomendarNombre
                );
            };
        }

        if ($('#recEstrellas')) {
            $('#recEstrellas').onclick = evento => {
                const boton = evento.target.closest('button[data-estrella]');
                if (!boton) return;

                estado.recEstrellas = Number(boton.dataset.estrella);
                marcarEstrellasForm();
            };
        }

        if ($('#recForm')) {
            $('#recForm').addEventListener('submit', enviarRecomendacion);
        }

        if ($('#cerrarRecomendar')) {
            $('#cerrarRecomendar').onclick = () => $('#recomendarModal').close();
        }

        if ($('#recomendarModal')) {
            $('#recomendarModal').addEventListener('click', evento => {
                if (evento.target === $('#recomendarModal')) {
                    $('#recomendarModal').close();
                }
            });
        }

        if ($('#perfilBusqueda')) {
            $('#perfilBusqueda').addEventListener('submit', buscarPersonas);
        }

        if ($('#buscarPersonasTop')) {
            $('#buscarPersonasTop').addEventListener('submit', buscarDesdeArriba);
        }

        if ($('#perfilTabs')) {
            $('#perfilTabs').addEventListener('click', evento => {
                const boton = evento.target.closest('button[data-ptab]');
                if (boton) perfilTab(boton.dataset.ptab);
            });
        }

        ['#perfilResultado', '#perfilAmigos', '#perfilSolicitudes'].forEach(selector => {
            const caja = $(selector);
            if (caja) caja.addEventListener('click', accionAmistad);
        });

        if ($('#solicitudForm')) {
            $('#solicitudForm').addEventListener('submit', enviarSolicitudCambio);
        }

        if ($('#cancelarSolicitud')) {
            $('#cancelarSolicitud').onclick = () => $('#solicitudModal').close();
        }

        if ($('#solicitudModal')) {
            $('#solicitudModal').addEventListener('click', evento => {
                if (evento.target === $('#solicitudModal')) {
                    $('#solicitudModal').close();
                }
            });
        }

        $('#loginForm').addEventListener('submit', enviarLogin);
        $('#cancelarLogin').onclick = () => $('#loginModal').close();

        $('#loginModal').addEventListener('click', evento => {
            if (evento.target === $('#loginModal')) {
                $('#loginModal').close();
            }
        });

        $('#registroForm').addEventListener('submit', enviarRegistro);
        $('#cancelarRegistro').onclick = () => $('#registroModal').close();

        if ($('#regRol')) {
            $('#regRol').onchange = actualizarCamposRegistro;
        }

        $('#registroModal').addEventListener('click', evento => {
            if (evento.target === $('#registroModal')) {
                $('#registroModal').close();
            }
        });
    }

    // ---------- Inicio ----------

    async function iniciar() {
        drawAuth();

        try {
            await cargarSesion();

            await Promise.all([
                cargarCanchas(),
                cargarPerfiles(),
                cargarPartidos(),
                estado.usuario ? cargarReservas() : Promise.resolve(),
                estado.usuario && !esAdministrador()
                    ? cargarMisCambios() : Promise.resolve(),
                estado.usuario ? cargarBoletas() : Promise.resolve(),
                estado.usuario ? cargarPublicas() : Promise.resolve(),
                tienePanel() ? cargarPanel() : Promise.resolve()
            ]);
        } catch (e) {
            toast('No se pudieron cargar los datos: ' + e.message);
        }

        drawAuth();
        initMapa();
        fillPuestos();
        drawCanchas();
        drawJugadores();
        drawPartidos();
        prepararReservas();
        drawReservas();
        drawPublicas();
        drawMisCambios();

        conectarEventos();

        if (estado.usuario) {
            irAPanelSegunRol();
        }
    }

    iniciar();
})();
