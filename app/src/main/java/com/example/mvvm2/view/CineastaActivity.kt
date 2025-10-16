@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.mvvm2.view

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mvvm2.model.database.CinetecaDb
import com.example.mvvm2.model.entity.Cineasta
import com.example.mvvm2.viewmodel.CineastaVMFactory
import com.example.mvvm2.viewmodel.CineastaViewModel

class CineastaActivity : ComponentActivity() {
    private val vm: CineastaViewModel by viewModels {
        val dao = CinetecaDb.instance(applicationContext).cineastas()
        CineastaVMFactory(dao)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CineastaScreen(viewModel = vm, onVoltar = { finish() }) }
    }
}

@Composable
fun CineastaScreen(viewModel: CineastaViewModel, onVoltar: () -> Unit) {
    val ctx = LocalContext.current
    val paises = listOf("Brasil","EUA","Reino Unido","França","Alemanha","Itália",
        "Espanha","Portugal","Japão","Coreia do Sul","México","Argentina")

    // form
    var nome by rememberSaveable { mutableStateOf("") }
    var anos by rememberSaveable { mutableStateOf("") }
    var nacionalidade by rememberSaveable { mutableStateOf<String?>(null) }
    var avaliacao by rememberSaveable { mutableFloatStateOf(0f) }

    var dropPais by remember { mutableStateOf(false) }
    var erroNome by remember { mutableStateOf<String?>(null) }
    var erroAnos by remember { mutableStateOf<String?>(null) }
    var erroPais by remember { mutableStateOf<String?>(null) }

    // edição/remoção
    var editando by rememberSaveable { mutableStateOf(false) }
    var alvo by rememberSaveable { mutableStateOf<Cineasta?>(null) }
    var confirmar by remember { mutableStateOf(false) }

    // dados
    val lista by viewModel.listaCineastas

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cadastro de Cineasta") },
                actions = { TextButton(onClick = onVoltar) { Text("Voltar") } }
            )
        }
    ) { inner ->
        Column(
            modifier = Modifier.padding(inner).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ---------- CARD FORM ----------
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(2.dp),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = nome, onValueChange = { nome = it; erroNome = null },
                        label = { Text("Nome do Cineasta") }, singleLine = true,
                        isError = erroNome != null,
                        supportingText = { if (erroNome != null) Text(erroNome!!) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = anos, onValueChange = { anos = it; erroAnos = null },
                        label = { Text("Anos de Experiência") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = erroAnos != null,
                        supportingText = { if (erroAnos != null) Text(erroAnos!!) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    ExposedDropdownMenuBox(expanded = dropPais, onExpandedChange = { dropPais = !dropPais }) {
                        OutlinedTextField(
                            readOnly = true, value = nacionalidade ?: "", onValueChange = {},
                            label = { Text("Nacionalidade") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(dropPais) },
                            isError = erroPais != null,
                            supportingText = { if (erroPais != null) Text(erroPais!!) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = dropPais, onDismissRequest = { dropPais = false }) {
                            paises.forEach { p ->
                                DropdownMenuItem(text = { Text(p) }, onClick = {
                                    nacionalidade = p; dropPais = false; erroPais = null
                                })
                            }
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically) {
                            Text("Avaliação (0–5)")
                            Text(String.format("%.1f", avaliacao))
                        }
                        Slider(value = avaliacao, onValueChange = { avaliacao = it },
                            valueRange = 0f..5f, steps = 9)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        val podeSalvar = nome.isNotBlank() && anos.isNotBlank() && nacionalidade != null
                        Button(enabled = podeSalvar, onClick = {
                            val xp = anos.toIntOrNull()
                            if (nome.isBlank()) erroNome = "Informe o nome"
                            if (xp == null || xp < 0) erroAnos = "Digite um número válido"
                            if (nacionalidade == null) erroPais = "Selecione a nacionalidade"

                            if (erroNome == null && erroAnos == null && erroPais == null) {
                                if (editando && alvo != null) {
                                    viewModel.atualizarCineasta(
                                        id = alvo!!.id,
                                        nome = nome,
                                        anos = xp!!,
                                        nacionalidade = nacionalidade!!,
                                        avaliacao = avaliacao
                                    )
                                    Toast.makeText(ctx, "Cineasta atualizado!", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.registrarCineasta(
                                        nome = nome,
                                        anos = xp!!,
                                        nacionalidade = nacionalidade!!,
                                        avaliacao = avaliacao
                                    )
                                    Toast.makeText(ctx, "Cineasta cadastrado!", Toast.LENGTH_SHORT).show()
                                }
                                // limpar form
                                nome = ""; anos = ""; nacionalidade = null; avaliacao = 0f
                                editando = false; alvo = null
                            }
                        }) { Text(if (editando) "Atualizar" else "Salvar Cineasta") }

                        OutlinedButton(onClick = {
                            nome = ""; anos = ""; nacionalidade = null; avaliacao = 0f
                            erroNome = null; erroAnos = null; erroPais = null
                            editando = false; alvo = null
                        }) { Text("Limpar") }
                    }
                }
            }

            // ---------- LISTA / HISTÓRICO ----------
            if (lista.isEmpty()) {
                Text("Nenhum cineasta cadastrado ainda.")
            } else {
                androidx.compose.foundation.lazy.LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(lista) { c ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.extraLarge,
                            elevation = CardDefaults.cardElevation(1.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(c.nome, fontSize = 18.sp)
                                    Text("${c.nacionalidade} • ${c.anosDeExperiencia} anos • ${"%.1f".format(c.avaliacao)}⭐",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = LocalContentColor.current.copy(alpha = 0.7f)
                                        )
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    IconButton(onClick = {
                                        // preenche o form para edição
                                        alvo = c; editando = true
                                        nome = c.nome
                                        anos = c.anosDeExperiencia.toString()
                                        nacionalidade = c.nacionalidade
                                        avaliacao = c.avaliacao
                                    }) { Icon(Icons.Filled.Edit, "Editar") }
                                    IconButton(onClick = { alvo = c; confirmar = true }) {
                                        Icon(Icons.Filled.Delete, "Excluir")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // diálogo de exclusão
    if (confirmar) {
        AlertDialog(
            onDismissRequest = { confirmar = false },
            title = { Text("Confirmar exclusão") },
            text = { Text("Excluir o cineasta \"${alvo?.nome}\"?") },
            confirmButton = {
                Button(onClick = {
                    alvo?.let { viewModel.removerCineasta(it) }
                    confirmar = false; alvo = null
                    Toast.makeText(ctx, "Cineasta removido", Toast.LENGTH_SHORT).show()
                }) { Text("Excluir") }
            },
            dismissButton = { OutlinedButton(onClick = { confirmar = false }) { Text("Cancelar") } }
        )
    }
}