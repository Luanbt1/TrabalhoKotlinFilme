@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.mvvm2.view

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mvvm2.model.database.CinetecaDb
import com.example.mvvm2.model.entity.Cineasta
import com.example.mvvm2.model.entity.Obra
import com.example.mvvm2.viewmodel.CineastaVMFactory
import com.example.mvvm2.viewmodel.CineastaViewModel
import com.example.mvvm2.viewmodel.ObraVMFactory
import com.example.mvvm2.viewmodel.ObraViewModel
import java.time.Instant
import java.time.ZoneId

class HomeActivity : ComponentActivity() {

    private val obrasVM: ObraViewModel by viewModels {
        val dao = CinetecaDb.instance(applicationContext).obras()
        ObraVMFactory(dao)
    }

    private val cineastasVM: CineastaViewModel by viewModels {
        val dao = CinetecaDb.instance(applicationContext).cineastas()
        CineastaVMFactory(dao)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HomeScreen(obrasVM, cineastasVM) }
    }

    override fun onResume() {
        super.onResume()
        cineastasVM.carregarTodos()
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreen(obrasVM: ObraViewModel, cineastasVM: CineastaViewModel) {
    val ctx = LocalContext.current
    val focus = LocalFocusManager.current

    // ---- estados do formulário ----
    var titulo by rememberSaveable { mutableStateOf("") }
    var cineastaSelecionado by rememberSaveable { mutableStateOf<Cineasta?>(null) }
    val generosLista = listOf(
        "Ação", "Comédia", "Drama", "Ficção científica", "Suspense",
        "Terror", "Animação", "Romance", "Documentário"
    )
    val classificacoes = listOf(0, 10, 12, 14, 16, 18)
    var genero by rememberSaveable { mutableStateOf<String?>(null) }
    var classificacao by rememberSaveable { mutableStateOf<Int?>(null) }
    var anoLancamento by rememberSaveable { mutableStateOf<Int?>(null) }

    // date picker
    var abrirDatePicker by remember { mutableStateOf(false) }
    val dateState = rememberDatePickerState()

    // edição/remoção
    var editando by rememberSaveable { mutableStateOf(false) }
    var obraAlvo by rememberSaveable { mutableStateOf<Obra?>(null) }
    var mostrarDialogo by remember { mutableStateOf(false) }

    // ---- dados ----
    val obras by obrasVM.listaObras
    val cineastas by cineastasVM.listaCineastas

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Catálogo de Obras") },
                actions = {
                    IconButton(onClick = {
                        ctx.startActivity(Intent(ctx, CineastaActivity::class.java))
                    }) {
                        Icon(Icons.Filled.PersonAdd, contentDescription = "Adicionar cineasta")
                    }
                }
            )
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ===== Card do formulário =====
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(if (editando) "Editar Obra" else "Nova Obra", fontSize = 20.sp)

                    OutlinedTextField(
                        value = titulo,
                        onValueChange = { titulo = it },
                        label = { Text("Título da obra") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Cineasta
                    CineastaDropdown(
                        diretores = cineastas,
                        selecionado = cineastaSelecionado,
                        onSelecionar = { cineastaSelecionado = it }
                    )

                    // Gênero
                    SimpleDropdown(
                        label = "Gênero",
                        value = genero ?: "",
                        items = generosLista,
                        onPick = { genero = it }
                    )

                    // Classificação
                    SimpleDropdown(
                        label = "Classificação indicativa",
                        value = classificacao?.toString() ?: "",
                        items = classificacoes.map { it.toString() },
                        onPick = { classificacao = it.toInt() }
                    )

                    // Ano (usa DatePicker e mostra só o ano)
                    OutlinedTextField(
                        value = anoLancamento?.toString() ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Ano de lançamento") },
                        trailingIcon = { TextButton(onClick = { abrirDatePicker = true }) { Text("Selecionar") } },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val podeSalvar = titulo.isNotBlank() &&
                                cineastaSelecionado != null &&
                                genero != null &&
                                classificacao != null &&
                                anoLancamento != null

                        Button(
                            enabled = podeSalvar,
                            onClick = {
                                val msg = if (editando) {
                                    obraAlvo?.let {
                                        obrasVM.atualizarObra(
                                            id = it.id,
                                            titulo = titulo,
                                            cineastaId = cineastaSelecionado!!.id,
                                            genero = genero!!,
                                            classificacao = classificacao!!,
                                            anoLancamento = anoLancamento!!
                                        ).also {
                                            editando = false
                                            obraAlvo = null
                                        }
                                    }
                                } else {
                                    obrasVM.incluirObra(
                                        titulo = titulo,
                                        cineastaId = cineastaSelecionado!!.id,
                                        genero = genero!!,
                                        classificacao = classificacao!!,
                                        anoLancamento = anoLancamento!!
                                    )
                                }
                                Toast.makeText(ctx, msg.orEmpty(), Toast.LENGTH_LONG).show()
                                // limpa
                                titulo = ""; cineastaSelecionado = null
                                genero = null; classificacao = null; anoLancamento = null
                                focus.clearFocus()
                            }
                        ) {
                            Icon(if (editando) Icons.Filled.Edit else Icons.Filled.Add, null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (editando) "Atualizar" else "Salvar")
                        }

                        OutlinedButton(
                            enabled = titulo.isNotBlank() || cineastaSelecionado != null ||
                                    genero != null || classificacao != null || anoLancamento != null || editando,
                            onClick = {
                                titulo = ""; cineastaSelecionado = null
                                genero = null; classificacao = null; anoLancamento = null
                                editando = false; obraAlvo = null
                                focus.clearFocus()
                            }
                        ) { Text("Limpar") }
                    }
                }
            }

            // ===== Lista =====
            if (obras.isEmpty()) {
                AssistChip(onClick = {}, label = { Text("Nenhuma obra cadastrada ainda") })
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(obras) { obra ->
                        val cineasta = cineastas.find { it.id == obra.cineastaId }
                        val sub = buildString {
                            append(cineasta?.nome ?: "Cineasta não encontrado")
                            if (obra.genero.isNotBlank()) append("  •  ${obra.genero}")
                            append("  •  ${obra.classificacao}+")
                            append("  •  ${obra.anoLancamento}")
                        }
                        ObraItemCard(
                            titulo = obra.titulo,
                            sub = sub,
                            onExcluir = { obraAlvo = obra; mostrarDialogo = true },
                            onEditar = {
                                editando = true
                                obraAlvo = obra
                                titulo = obra.titulo
                                cineastaSelecionado = cineasta
                                genero = obra.genero
                                classificacao = obra.classificacao
                                anoLancamento = obra.anoLancamento
                            }
                        )
                    }
                }
            }
        }

        // DatePicker - salva apenas o ano
        if (abrirDatePicker) {
            DatePickerDialog(
                onDismissRequest = { abrirDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        val millis = dateState.selectedDateMillis
                        val year = millis?.let {
                            Instant.ofEpochMilli(it)
                                .atZone(ZoneId.systemDefault())
                                .year
                        }
                        if (year != null) anoLancamento = year
                        abrirDatePicker = false
                    }) { Text("OK") }
                },
                dismissButton = {
                    TextButton(onClick = { abrirDatePicker = false }) { Text("Cancelar") }
                }
            ) {
                DatePicker(state = dateState, showModeToggle = true)
            }

        }

        if (mostrarDialogo) {
            ConfirmarExclusao(
                onConfirm = { obraAlvo?.let { obrasVM.removerObra(it) }; mostrarDialogo = false; obraAlvo = null },
                onDismiss = { mostrarDialogo = false }
            )
        }
    }
}

/* ---------- Componentes reutilizáveis ---------- */

@Composable
private fun CineastaDropdown(
    diretores: List<Cineasta>,
    selecionado: Cineasta?,
    onSelecionar: (Cineasta) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            readOnly = true,
            value = selecionado?.nome ?: "",
            onValueChange = {},
            label = { Text("Selecione um cineasta") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            diretores.forEach { c ->
                DropdownMenuItem(
                    text = { Text(c.nome) },
                    onClick = { onSelecionar(c); expanded = false }
                )
            }
        }
    }
}

@Composable
private fun SimpleDropdown(
    label: String,
    value: String,
    items: List<String>,
    onPick: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
        OutlinedTextField(
            readOnly = true,
            value = value,
            onValueChange = {},
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            items.forEach { opt ->
                DropdownMenuItem(text = { Text(opt) }, onClick = { onPick(opt); expanded = false })
            }
        }
    }
}

@Composable
private fun ObraItemCard(
    titulo: String,
    sub: String,
    onExcluir: () -> Unit,
    onEditar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(titulo, fontSize = 18.sp)
                Text(
                    sub,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = LocalContentColor.current.copy(alpha = 0.7f)
                    )
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onEditar) { Icon(Icons.Filled.Edit, "Editar") }
                IconButton(onClick = onExcluir) { Icon(Icons.Filled.Delete, "Excluir") }
            }
        }
    }
}

@Composable
fun ConfirmarExclusao(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Confirmar exclusão") },
        text = { Text("Tem certeza que deseja excluir este item?") },
        confirmButton = { Button(onClick = onConfirm) { Text("Sim, excluir") } },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
