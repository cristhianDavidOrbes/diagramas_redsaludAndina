import { prepararAltaUsuarios } from "./assets/alta-usuarios.js";

const profiles = {
  MEDICO_RURAL: { label: "Médico rural", initials: "MR" },
  ESPECIALISTA: { label: "Especialista", initials: "ES" },
  AUDITOR: { label: "Auditor", initials: "AU" },
  ADMIN: { label: "Administrador", initials: "AD" },
};
const patient = "PAC-001";
const center = "CENTRO-01";
const specialist = "ESP-CARD-1";
const iso = offset => new Date(Date.now() + offset).toISOString();
const pathParam = (name, label, value, options) => ({ name, label, value, options, kind: "path" });
const header = (name, value, label = name) => ({ name, label, value, kind: "header" });
const query = (name, label, value) => ({ name, label, value, kind: "query" });

function newExample() {
  const stamp = Date.now().toString(36).toUpperCase();
  return {
    referral: "INT-" + stamp,
    slot: "CUPO-" + stamp,
    episode: "EP-" + stamp,
    prescription: "REC-" + stamp,
    idempotency: "SYNC-" + stamp,
    date: iso(3600000),
  };
}

const examples = {
  authHeaders: [
    header("X-Paciente-Id", () => patient, "Paciente (X-Paciente-Id)"),
    header("X-Centro-Id", () => center, "Centro del recurso (X-Centro-Id)"),
    header("X-Motivo", () => "teleconsulta", "Motivo (X-Motivo)"),
  ],
  syncBody: (data, scenario) => scenario === "reserva"
    ? { agregadoId: data.slot, tipo: "RESERVA_CUPO", campo: "reserva", valorEntrante: patient, selloTiempoCentro: iso(0) }
    : {
        agregadoId: data.episode,
        tipo: "NOTA_EVOLUCION",
        campo: "notaEvolucion",
        valorEntrante: scenario === "conflicto" ? "Observación anterior del centro" : "Nota sincronizada desde el centro",
        selloTiempoCentro: iso(scenario === "conflicto" ? -300000 : 0),
      },
};

const modules = [
  {
    title: "Interconsulta", context: "Atención teleclínica",
    description: "Crea una derivación, gestiona su estado y consulta a Agenda por el bus.",
    routes: [
      {
        name: "Solicitar interconsulta", method: "POST", paths: ["/api/v1/interconsultas"],
        body: data => ({ interconsultaId: data.referral, pacienteId: patient, centroOrigenId: center, especialidad: "CARDIOLOGIA" }),
        note: "Crea la interconsulta en estado SOLICITADA. Usa los mismos ejemplos para consultarla o avanzar su estado.",
      },
      {
        name: "Avanzar estado", method: "PATCH", paths: ["/api/v1/interconsultas/{id}/estado/{nuevoEstado}"],
        fields: [
          pathParam("id", "ID de interconsulta", data => data.referral),
          pathParam("nuevoEstado", "Nuevo estado", () => "AGENDADA", ["AGENDADA", "ATENDIDA", "CERRADA"]),
        ],
        note: "Avanza de AGENDADA a ATENDIDA y finalmente a CERRADA.",
      },
      {
        name: "Consultar cupo (request/reply)", method: "GET", paths: ["/api/v1/interconsultas/{id}/cupos/{cupoId}"],
        fields: [
          pathParam("id", "ID de interconsulta", data => data.referral),
          pathParam("cupoId", "ID del cupo", data => data.slot),
        ],
        note: "Crea la interconsulta y publica un cupo en Agenda. La respuesta incluye el correlationId de la consulta.",
      },
    ],
  },
  {
    title: "Agenda", context: "Atención teleclínica",
    description: "Publica cupos de especialista y reserva una teleconsulta.",
    routes: [
      {
        name: "Publicar cupo", method: "POST", paths: ["/api/v1/agenda/cupos"],
        body: data => ({ cupoId: data.slot, especialistaId: specialist, centroId: center, fechaHora: data.date }),
        note: "Crea el cupo con una hora futura. Luego selecciona Reservar cupo y conserva el ID de ejemplo.",
      },
      {
        name: "Reservar cupo", method: "POST", paths: ["/api/v1/agenda/cupos/{cupoId}/reservar"],
        fields: [pathParam("cupoId", "ID del cupo", data => data.slot)],
        body: data => ({ pacienteId: patient, interconsultaId: data.referral }),
        note: "Publica el cupo antes de reservarlo. Una reserva exitosa publica CupoReservado y Analítica lo cuenta.",
      },
    ],
  },
  {
    title: "Episodio clínico", context: "Atención teleclínica",
    description: "Registra una atención y adjunta un archivo de prueba.",
    routes: [
      {
        name: "Registrar episodio", method: "POST", paths: ["/api/v1/episodios"],
        body: data => ({ episodioId: data.episode, pacienteId: patient, centroId: center, notaEvolucion: "Evolución favorable", signosVitales: "Control de demostración" }),
      },
      {
        name: "Agregar adjunto", method: "POST", paths: ["/api/v1/episodios/{episodioId}/adjuntos"],
        fields: [pathParam("episodioId", "ID del episodio", data => data.episode)],
        body: () => ({ nombreArchivo: "examen-demo.txt", contenidoBase64: "ZGVtbw==" }),
        note: "Registra el episodio primero. El ejemplo contiene texto ficticio codificado en Base64.",
      },
    ],
  },
  {
    title: "Receta electrónica", context: "Atención teleclínica",
    description: "Firma una receta de prueba y guarda el pedido en la cola local de farmacia.",
    routes: [{
      name: "Emitir receta de prueba", method: "POST", paths: ["/api/v1/recetas"],
      body: data => ({ recetaId: data.prescription, episodioId: data.episode, pacienteId: patient, especialistaId: specialist, medicamentos: "Ítem ficticio de demostración" }),
      note: "Registra primero el episodio para el mismo paciente. Receta lo verifica mediante request/reply.",
    }],
  },
  {
    title: "Sincronización offline", context: "Soporte",
    description: "Reproduce envíos del cliente rural, reintentos y conflictos por campo.",
    routes: [{
      name: "Sincronizar episodio", method: "POST", paths: ["/sync/episodios"],
      scenarios: [
        ["nota", "Nota y reintento idempotente"],
        ["conflicto", "Conflicto clínico (LWW)"],
        ["reserva", "Reserva offline (rechazo)"],
      ],
      fields: [header("Idempotency-Key", (data, scenario) => data.idempotency + "-" + scenario)],
      body: examples.syncBody,
      note: "Registra el episodio primero. Reenvía la misma clave y cuerpo para comprobar que el cambio se aplica una sola vez.",
    }],
  },
  {
    title: "Analítica de uso", context: "Soporte",
    description: "Consulta el tablero o registra indicadores por centro.",
    routes: [
      { name: "Consultar tablero", method: "GET", paths: ["/api/v1/analitica/tablero", "/tablero"] },
      {
        name: "Registrar métrica", method: "POST", paths: ["/api/v1/analitica/metricas", "/tablero"],
        body: () => ({ centroId: "CENTRO-02", teleconsultas: 30, disponibilidadPct: 99.8, p95SyncMinutos: 5.2 }),
      },
    ],
  },
  {
    title: "Identidad y acceso", context: "Acceso y cumplimiento",
    description: "Prueba la emisión del token y la autorización de acceso clínico.",
    routes: [
      {
        name: "Emitir token local", method: "POST", paths: ["/auth/token", "/api/v1/identidad/token"],
        login: true,
        note: "El resultado oculta el token de prueba y conserva la sesión actual.",
      },
      { name: "Consultar perfil", method: "GET", paths: ["/api/v1/identidad/perfil"] },
      {
        name: "Evaluar acceso clínico", method: "POST", paths: ["/api/v1/identidad/evaluar"],
        body: (_data, _scenario, user) => ({ usuarioId: user.usuarioId, pacienteId: patient, centroRecurso: center, recursoId: "HIST-PAC-001", motivo: "teleconsulta" }),
        note: "Prueba con un médico rural y con el administrador para observar la decisión ABAC.",
      },
      {
        name: "Consultar recurso protegido", method: "GET", paths: ["/api/v1/identidad/protegido/{recursoId}"],
        fields: [pathParam("recursoId", "ID del recurso", () => "HIST-PAC-001"), ...examples.authHeaders],
      },
      { name: "Crear usuario", method: "POST", paths: ["/api/v1/identidad/usuarios"], altaUsuario: true },
    ],
  },
  {
    title: "Integración legado", context: "Sistemas externos",
    description: "Consulta el historial de prueba y revisa la frescura de los datos.",
    routes: [{
      name: "Consultar historial", method: "GET", paths: ["/historial/{id}"],
      fields: [pathParam("id", "ID del paciente", () => patient), query("motivo", "Motivo de consulta", () => "teleconsulta")],
      note: "Médico rural permite consultar PAC-001. Con el perfil Administrador puedes comprobar el 403.",
    }],
  },
  {
    title: "Auditoría", context: "Acceso y cumplimiento",
    description: "Registra trazas de demostración y consulta el reporte de un recurso.",
    routes: [
      {
        name: "Consultar reporte", method: "GET", paths: ["/api/v1/auditoria/reporte/{recursoId}", "/auditoria/{recursoId}"],
        fields: [pathParam("recursoId", "ID del recurso", () => "HIST-PAC-001")],
        note: "Consulta el historial primero o registra una traza para observar el reporte.",
      },
      {
        name: "Registrar traza", method: "POST", paths: ["/api/v1/auditoria/trazas", "/auditoria"],
        body: (_data, _scenario, user) => ({ usuarioId: user.usuarioId, rol: user.rol, recursoId: "HIST-PAC-001", motivo: "teleconsulta de prueba", permitido: true, centroId: user.centroId || center }),
      },
    ],
  },
  {
    title: "Estado del backend", context: "Observabilidad",
    description: "Revisa Actuator y verifica el contador de los eventos de Agenda.",
    routes: [
      { name: "Ver salud", method: "GET", paths: ["/actuator/health"] },
      { name: "Descubrir endpoints de Actuator", method: "GET", paths: ["/actuator"] },
      { name: "Ver información", method: "GET", paths: ["/actuator/info"] },
      { name: "Listar métricas", method: "GET", paths: ["/actuator/metrics"] },
      {
        name: "Consultar métrica", method: "GET", paths: ["/actuator/metrics/{nombre}"],
        fields: [pathParam("nombre", "Nombre de la métrica", () => "redsalud.cupos.reservados")],
        note: "Reserva un cupo para verificar CupoReservado mediante el contador de Analítica.",
      },
      { name: "Consultar Prometheus", method: "GET", paths: ["/actuator/prometheus"] },
    ],
  },
];

const refs = Object.fromEntries(Array.from(document.querySelectorAll("[id]"), node => [node.id, node]));
const altaUsuarios = prepararAltaUsuarios(refs);
const state = { token: "", user: null, module: 0, operation: 0, generation: 0, examples: newExample() };

const format = value => JSON.stringify(value, null, 2);
const selected = () => modules[state.module].routes[state.operation];
const caseValue = () => refs.scenario.value;

function errorAt(element, message = "") {
  element.textContent = message;
  element.hidden = !message;
}

function setOptions(select, values) {
  select.replaceChildren(...values.map(([value, label]) => new Option(label, value)));
}

function responseMessage(status) {
  switch (status) {
    case 400: return "Revisa el formato de la solicitud, sus parámetros y encabezados.";
    case 401: return "Credenciales incorrectas o sesión vencida.";
    case 403: return "El usuario autenticado no tiene permiso para esta operación.";
    case 404: return "El recurso solicitado no está disponible.";
    case 409: return "La solicitud produjo un conflicto con el estado actual.";
    default: return "La API respondió con un error.";
  }
}

async function readResponse(response) {
  const raw = await response.text();
  if (!raw) return { raw: "", json: null };
  try {
    const json = JSON.parse(raw);
    return { raw: format(json), json };
  } catch {
    return { raw, json: null };
  }
}

async function checkHealth() {
  try {
    const response = await fetch("/actuator/health", { headers: { Accept: "application/json" }, signal: AbortSignal.timeout(5000) });
    if (!response.ok || (await response.json()).status !== "UP") throw new Error("health");
    refs.health.textContent = "API en línea";
    refs.health.dataset.state = "ok";
  } catch {
    refs.health.textContent = "API sin confirmar";
    refs.health.dataset.state = "error";
  }
}

function lock(button, busy, label, idleLabel) {
  button.disabled = busy;
  button.textContent = busy ? label : idleLabel;
}

function renderSession() {
  const profile = state.user.puedeCrearUsuarios === true
    ? { label: "Admin de red / TI", initials: "TI" }
    : profiles[state.user.rol] || { label: state.user.rol || "Sesión local", initials: "RS" };
  refs["profile-icon"].textContent = profile.initials;
  refs["profile-name"].textContent = profile.label;
  refs["profile-detail"].textContent = [state.user.usuarioId, state.user.centroId].filter(Boolean).join(" · ");
  refs["login-view"].hidden = true;
  refs.workspace.hidden = false;
  refs.logout.hidden = false;
  renderModule(0);
  refs.operation.focus();
}

async function login(event) {
  event.preventDefault();
  errorAt(refs["login-error"]);
  lock(refs["login-submit"], true, "Entrando…", "Entrar al laboratorio");
  try {
    const response = await fetch("/auth/token", {
      method: "POST",
      headers: { "Content-Type": "application/json", Accept: "application/json" },
      body: JSON.stringify({ usuarioId: refs.username.value.trim(), contrasena: refs.password.value }),
      signal: AbortSignal.timeout(15000),
    });
    const { json } = await readResponse(response);
    if (!response.ok) {
      errorAt(refs["login-error"], response.status === 401 ? "Usuario o contraseña incorrectos." : responseMessage(response.status));
      return;
    }
    if (!json?.token) throw new Error("Respuesta sin token");
    const perfil = await fetch("/api/v1/identidad/perfil", {
      headers: { Accept: "application/json", Authorization: "Bearer " + json.token },
      signal: AbortSignal.timeout(15000),
    });
    if (!perfil.ok) {
      errorAt(refs["login-error"], responseMessage(perfil.status));
      return;
    }
    const usuario = await perfil.json();
    if (!usuario?.usuarioId) throw new Error("Respuesta sin perfil");
    state.user = usuario;
    state.token = json.token;
    refs.password.value = "";
    renderSession();
  } catch (error) {
    errorAt(refs["login-error"], error.name === "TimeoutError" ? "La API tardó demasiado en responder." : "No se pudo iniciar sesión. Revisa que el backend local esté activo.");
  } finally {
    lock(refs["login-submit"], false, "Entrando…", "Entrar al laboratorio");
  }
}

function clearResult() {
  refs["response-meta"].replaceChildren();
  refs["response-body"].textContent = "";
  refs["response-body"].hidden = true;
  refs["response-empty"].hidden = false;
  refs.copy.hidden = true;
  refs.copy.textContent = "Copiar";
}

function logout() {
  state.generation++;
  state.token = "";
  state.user = null;
  altaUsuarios.mostrar(false);
  clearResult();
  refs.parameters.replaceChildren();
  refs.payload.value = "";
  refs.workspace.hidden = true;
  refs.logout.hidden = true;
  refs["login-view"].hidden = false;
  refs.password.value = "";
  refs.username.focus();
}

function renderModule(index) {
  state.module = index;
  state.operation = 0;
  const module = modules[index];
  refs["module-title"].textContent = module.title;
  refs["module-context"].textContent = module.context;
  refs["module-description"].textContent = module.description;
  refs["module-filter"].value = String(index);
  for (const [i, button] of Array.from(refs["module-nav"].children).entries()) {
    if (index === i) button.setAttribute("aria-current", "page");
    else button.removeAttribute("aria-current");
  }
  const operations = module.routes.flatMap((operation, i) =>
    operation.altaUsuario && state.user?.puedeCrearUsuarios !== true ? [] : [[i, operation.name]],
  );
  setOptions(refs.operation, operations);
  renderOperation();
}

function renderOperation() {
  const op = selected();
  refs.method.textContent = op.method;
  refs.method.dataset.method = op.method;
  refs["alias-field"].hidden = op.paths.length === 1;
  setOptions(refs["route-option"], op.paths.map((path, i) => [i, path]));
  refs["scenario-field"].hidden = !op.scenarios;
  setOptions(refs.scenario, op.scenarios || []);
  refs["operation-note"].textContent = op.note || "";
  renderScenario();
}

function renderScenario() {
  state.generation++;
  clearResult();
  errorAt(refs["request-error"]);
  const op = selected();
  const action = op.altaUsuario ? "Crear usuario" : "Enviar solicitud";
  lock(refs.send, false, "Enviando…", action);
  altaUsuarios.mostrar(op.altaUsuario === true);
  refs.parameters.replaceChildren();
  for (const field of op.fields || []) {
    addField(field.name, field.label, field.value(state.examples, caseValue()), { options: field.options, required: field.kind !== "query" });
  }
  if (op.login) {
    addField("usuarioId", "Usuario de prueba", state.user.usuarioId, { required: true });
    addField("contrasena", "Contraseña de prueba", "", { required: true, type: "password", autocomplete: "off" });
  }
  refs["payload-field"].hidden = !op.body;
  restorePayload();
  updateRoute();
}

function control(name) {
  return refs["request-form"].elements.namedItem(name);
}

function addField(name, labelText, value, options) {
  const field = document.createElement("div");
  const label = document.createElement("label");
  const input = document.createElement(options.options ? "select" : "input");
  field.className = "field";
  input.id = "param-" + name;
  input.name = name;
  input.required = !!options.required;
  if (options.options) setOptions(input, options.options.map(option => [option, option]));
  else {
    input.type = options.type || "text";
    if (options.autocomplete) input.autocomplete = options.autocomplete;
  }
  input.value = value;
  label.htmlFor = input.id;
  label.textContent = labelText;
  field.append(label, input);
  refs.parameters.append(field);
}

function restorePayload() {
  const body = selected().body?.(state.examples, caseValue(), state.user);
  refs.payload.value = body ? format(body) : "";
}

function getRoute() {
  const op = selected();
  let url = op.paths[Number(refs["route-option"].value)] || op.paths[0];
  const params = new URLSearchParams();
  for (const field of op.fields || []) {
    const value = control(field.name).value.trim();
    if (!value) continue;
    if (field.kind === "path") url = url.replace("{" + field.name + "}", encodeURIComponent(value));
    if (field.kind === "query") params.set(field.name, value);
  }
  return params.size ? url + "?" + params.toString() : url;
}

function updateRoute() {
  refs.url.textContent = getRoute();
}

function showResult(response, elapsed, raw) {
  const status = document.createElement("span");
  status.className = "response-status" + (!response.ok ? " error-status" : "");
  status.textContent = response.status + (response.statusText ? " " + response.statusText : "");
  const detail = document.createElement("span");
  detail.className = "response-detail";
  const freshness = response.headers.get("X-Data-Freshness");
  detail.textContent = Math.round(elapsed) + " ms" + (freshness ? " · X-Data-Freshness: " + freshness : "");
  refs["response-meta"].replaceChildren(status, detail);
  refs["response-body"].textContent = raw || (response.ok ? "(Respuesta sin cuerpo)" : responseMessage(response.status));
  refs["response-body"].hidden = false;
  refs["response-empty"].hidden = true;
  refs.copy.hidden = false;
}

function responseOutput(op, response, { raw, json }) {
  if (op.altaUsuario) {
    if (!response.ok) return responseMessage(response.status);
    altaUsuarios.limpiar();
    return json?.usuarioId
      ? format({ usuarioId: json.usuarioId, rol: json.rol, centroId: json.centroId })
      : "Usuario creado.";
  }
  if (op.login && json?.token) {
    return format({ tipo: json.tipo, algoritmo: json.algoritmo, token: "(oculto)" });
  }
  return raw;
}

async function sendRequest(event) {
  event.preventDefault();
  errorAt(refs["request-error"]);
  const op = selected();
  const action = op.altaUsuario ? "Crear usuario" : "Enviar solicitud";
  const headers = { Accept: "application/json, text/plain, */*" };
  if (!op.login) headers.Authorization = "Bearer " + state.token;
  for (const field of op.fields || []) {
    if (field.kind === "header") headers[field.name] = control(field.name).value.trim();
  }
  let body;
  if (op.body) {
    try {
      const value = JSON.parse(refs.payload.value);
      if (value === null || Array.isArray(value) || typeof value !== "object") throw new Error("Cuerpo inválido");
      body = JSON.stringify(value);
    } catch {
      errorAt(refs["request-error"], "Escribe un objeto JSON válido antes de enviar.");
      refs.payload.focus();
      return;
    }
  } else if (op.altaUsuario) {
    body = altaUsuarios.tomarCuerpo();
  } else if (op.login) {
    body = JSON.stringify({ usuarioId: control("usuarioId").value.trim(), contrasena: control("contrasena").value });
  }
  if (body !== undefined) headers["Content-Type"] = "application/json";
  const generation = state.generation;
  const start = performance.now();
  clearResult();
  lock(refs.send, true, "Enviando…", action);
  try {
    const response = await fetch(getRoute(), { method: op.method, headers, body, signal: AbortSignal.timeout(20000) });
    const result = await readResponse(response);
    if (generation !== state.generation) return;
    showResult(response, performance.now() - start, responseOutput(op, response, result));
  } catch (error) {
    if (generation !== state.generation) return;
    errorAt(refs["request-error"], error.name === "TimeoutError" ? "La solicitud superó el tiempo de espera." : "No se pudo obtener una respuesta del backend.");
  } finally {
    if (generation === state.generation) lock(refs.send, false, "Enviando…", action);
  }
}

refs["login-form"].addEventListener("submit", login);
refs.logout.addEventListener("click", logout);
refs["demo-profiles"].addEventListener("click", event => {
  const button = event.target.closest("button[data-user]");
  if (!button) return;
  refs.username.value = button.dataset.user;
  refs.password.value = "";
  refs.password.focus();
});
refs["module-filter"].addEventListener("change", event => renderModule(Number(event.target.value)));
refs.operation.addEventListener("change", event => {
  state.operation = Number(event.target.value);
  renderOperation();
});
refs.scenario.addEventListener("change", renderScenario);
refs["route-option"].addEventListener("change", updateRoute);
refs.parameters.addEventListener("input", updateRoute);
refs["request-form"].addEventListener("submit", sendRequest);
refs["restore-example"].addEventListener("click", restorePayload);
refs["refresh-examples"].addEventListener("click", () => {
  state.examples = newExample();
  renderScenario();
});
refs.copy.addEventListener("click", async () => {
  try {
    await navigator.clipboard.writeText(refs["response-body"].textContent);
    refs.copy.textContent = "Copiado";
  } catch {
    refs.copy.textContent = "Selecciona el texto para copiar";
  }
});
setOptions(refs["module-filter"], modules.map((module, i) => [i, module.title]));
for (const [i, module] of modules.entries()) {
  const button = document.createElement("button");
  button.type = "button";
  button.className = "module-button";
  button.textContent = module.title;
  button.addEventListener("click", () => renderModule(i));
  refs["module-nav"].append(button);
}
refs["current-origin"].textContent = location.origin;
checkHealth();
