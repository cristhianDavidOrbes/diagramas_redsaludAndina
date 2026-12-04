export function prepararAltaUsuarios(refs) {
  const campos = refs["alta-usuario"];
  const rol = refs["alta-rol"];
  const pacientes = refs["alta-pacientes"];
  const contrasena = refs["alta-contrasena"];

  function mostrarPacientes() {
    const esClinico = rol.value === "MEDICO_RURAL" || rol.value === "ESPECIALISTA";
    refs["alta-pacientes-field"].hidden = !esClinico;
    pacientes.disabled = !esClinico;
    if (!esClinico) pacientes.value = "";
  }

  function limpiar() {
    for (const campo of campos.querySelectorAll("input")) campo.value = "";
    rol.selectedIndex = 0;
    mostrarPacientes();
  }

  function mostrar(visible) {
    limpiar();
    campos.hidden = !visible;
    campos.disabled = !visible;
  }

  function tomarCuerpo() {
    const pacientesAsignados = pacientes.disabled
      ? []
      : [...new Set(pacientes.value.split(",").map(id => id.trim()).filter(Boolean))];
    const cuerpo = JSON.stringify({
      usuarioId: refs["alta-id"].value.trim(),
      contrasena: contrasena.value,
      rol: rol.value,
      centroId: refs["alta-centro"].value.trim(),
      especialidad: refs["alta-especialidad"].value.trim(),
      pacientesAsignados,
    });
    contrasena.value = "";
    return cuerpo;
  }

  rol.addEventListener("change", mostrarPacientes);
  return { mostrar, limpiar, tomarCuerpo };
}
