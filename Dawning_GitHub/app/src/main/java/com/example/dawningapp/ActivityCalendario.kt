
package com.example.dawningapp

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.dawningapp.data.DawningDatabase
import com.example.dawningapp.data.Evento
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ActivityCalendario : AppCompatActivity() {

    private lateinit var banco: DawningDatabase

    private lateinit var gridDias: GridLayout
    private lateinit var txtMesAno: TextView
    private lateinit var txtDataSelecionada: TextView
    private lateinit var txtDiaSemanaSelecionado: TextView

    private lateinit var listaEventosDia: LinearLayout
    private lateinit var txtSemEventos: TextView

    private lateinit var btnMesAnterior: TextView
    private lateinit var btnProximoMes: TextView
    private lateinit var btnAdicionarEvento: TextView
    private lateinit var btnAdicionarEventoDia: TextView
    private lateinit var btnPesquisarEvento: TextView

    private lateinit var navInicio: TextView
    private lateinit var navRotina: TextView
    private lateinit var navCalendario: TextView

    private val calendarioMes = Calendar.getInstance()
    private val dataSelecionada = Calendar.getInstance()

    private var eventos: List<Evento> = emptyList()

    private val formatoBanco =
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    private val formatoMes =
        SimpleDateFormat("MMMM yyyy", Locale("pt", "BR"))

    private val formatoDataCompleta =
        SimpleDateFormat("d 'de' MMMM 'de' yyyy", Locale("pt", "BR"))

    private val formatoDiaSemana =
        SimpleDateFormat("EEEE", Locale("pt", "BR"))

    private val tiposEvento = arrayOf(
        "Tarefa",
        "Evento",
        "Anotação",
        "Lembrete"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calendario)

        banco = DawningDatabase.getDatabase(this)

        inicializarComponentes()
        configurarNavegacao()
        configurarBotoes()

        calendarioMes.time = dataSelecionada.time

        atualizarCalendario()
        carregarEventos()
    }

    override fun onResume() {
        super.onResume()

        if (::banco.isInitialized) {
            carregarEventos()
        }
    }

    private fun inicializarComponentes() {
        gridDias = findViewById(R.id.gridDiasCalendario)

        txtMesAno = findViewById(R.id.txtMesAno)
        txtDataSelecionada = findViewById(R.id.txtDataSelecionada)
        txtDiaSemanaSelecionado = findViewById(R.id.txtDiaSemanaSelecionado)

        listaEventosDia = findViewById(R.id.listaEventosDia)
        txtSemEventos = findViewById(R.id.txtSemEventos)

        btnMesAnterior = findViewById(R.id.btnMesAnterior)
        btnProximoMes = findViewById(R.id.btnProximoMes)
        btnAdicionarEvento = findViewById(R.id.btnAdicionarEvento)
        btnAdicionarEventoDia = findViewById(R.id.btnAdicionarEventoDia)
        btnPesquisarEvento = findViewById(R.id.btnPesquisarEvento)

        navInicio = findViewById(R.id.navInicio)
        navRotina = findViewById(R.id.navRotina)
        navCalendario = findViewById(R.id.navCalendario)
    }

    private fun configurarNavegacao() {
        navInicio.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        navRotina.setOnClickListener {
            startActivity(Intent(this, ActivityRotina::class.java))
            finish()
        }

        navCalendario.setOnClickListener {
            // Já estamos no calendário.
        }
    }

    private fun configurarBotoes() {
        btnMesAnterior.setOnClickListener {
            calendarioMes.add(Calendar.MONTH, -1)
            selecionarPrimeiroDiaDoMes()
        }

        btnProximoMes.setOnClickListener {
            calendarioMes.add(Calendar.MONTH, 1)
            selecionarPrimeiroDiaDoMes()
        }

        btnAdicionarEvento.setOnClickListener {
            abrirFormularioEvento()
        }

        btnAdicionarEventoDia.setOnClickListener {
            abrirFormularioEvento()
        }

        btnPesquisarEvento.setOnClickListener {
            pesquisarEventos()
        }
    }

    private fun selecionarPrimeiroDiaDoMes() {
        dataSelecionada.time = calendarioMes.time
        dataSelecionada.set(Calendar.DAY_OF_MONTH, 1)
        calendarioMes.set(Calendar.DAY_OF_MONTH, 1)

        atualizarCalendario()
        atualizarDataSelecionada()
        exibirEventosDoDia()
    }

    private fun carregarEventos() {
        lifecycleScope.launch {
            try {
                eventos = withContext(Dispatchers.IO) {
                    banco.eventoDao().listarTodos()
                }

                atualizarCalendario()
                atualizarDataSelecionada()
                exibirEventosDoDia()

            } catch (erro: Exception) {
                Toast.makeText(
                    this@ActivityCalendario,
                    "Não foi possível carregar os eventos.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun atualizarCalendario() {
        gridDias.removeAllViews()

        txtMesAno.text = formatoMes.format(calendarioMes.time)
            .replaceFirstChar { it.uppercase() }

        val primeiroDia = calendarioMes.clone() as Calendar
        primeiroDia.set(Calendar.DAY_OF_MONTH, 1)

        val deslocamento =
            primeiroDia.get(Calendar.DAY_OF_WEEK) - 1

        val quantidadeDias =
            calendarioMes.getActualMaximum(Calendar.DAY_OF_MONTH)

        val mesAnterior = calendarioMes.clone() as Calendar
        mesAnterior.add(Calendar.MONTH, -1)

        val diasMesAnterior =
            mesAnterior.getActualMaximum(Calendar.DAY_OF_MONTH)

        for (indice in 0 until 42) {

            val numeroDia = indice - deslocamento + 1
            val dataDia = Calendar.getInstance()

            val pertenceAoMes: Boolean

            if (numeroDia < 1) {
                dataDia.time = mesAnterior.time
                dataDia.set(
                    Calendar.DAY_OF_MONTH,
                    diasMesAnterior + numeroDia
                )
                pertenceAoMes = false

            } else if (numeroDia > quantidadeDias) {
                dataDia.time = calendarioMes.time
                dataDia.add(Calendar.MONTH, 1)
                dataDia.set(
                    Calendar.DAY_OF_MONTH,
                    numeroDia - quantidadeDias
                )
                pertenceAoMes = false

            } else {
                dataDia.time = calendarioMes.time
                dataDia.set(Calendar.DAY_OF_MONTH, numeroDia)
                pertenceAoMes = true
            }

            val dataTexto = formatoBanco.format(dataDia.time)

            val possuiEvento = eventos.any {
                it.data == dataTexto
            }

            val selecionado = mesmoDia(dataDia, dataSelecionada)
            val hoje = mesmoDia(dataDia, Calendar.getInstance())

            val dia = TextView(this).apply {
                text = if (possuiEvento) {
                    "${dataDia.get(Calendar.DAY_OF_MONTH)}\n•"
                } else {
                    dataDia.get(Calendar.DAY_OF_MONTH).toString()
                }

                gravity = Gravity.CENTER
                textSize = if (possuiEvento) 11f else 12f

                setTextColor(
                    when {
                        selecionado -> Color.WHITE
                        !pertenceAoMes -> Color.rgb(161, 169, 186)
                        possuiEvento -> Color.rgb(73, 63, 224)
                        else -> Color.rgb(25, 39, 71)
                    }
                )

                if (selecionado) {
                    setBackgroundResource(
                        R.drawable.bg_dia_calendario_selecionado
                    )
                } else {
                    setBackgroundColor(Color.TRANSPARENT)
                }

                if (hoje && !selecionado) {
                    setTypeface(null, Typeface.BOLD)
                }

                isClickable = true
                isFocusable = true

                setOnClickListener {
                    dataSelecionada.time = dataDia.time
                    calendarioMes.time = dataDia.time

                    atualizarCalendario()
                    atualizarDataSelecionada()
                    exibirEventosDoDia()
                }
            }

            val parametros = GridLayout.LayoutParams().apply {
                width = 0
                height = 44.dp()
                columnSpec = GridLayout.spec(indice % 7, 1f)
                rowSpec = GridLayout.spec(indice / 7)
                setMargins(1.dp(), 1.dp(), 1.dp(), 1.dp())
            }

            dia.layoutParams = parametros
            gridDias.addView(dia)
        }
    }

    private fun mesmoDia(
        primeiro: Calendar,
        segundo: Calendar
    ): Boolean {
        return primeiro.get(Calendar.YEAR) ==
                segundo.get(Calendar.YEAR) &&
                primeiro.get(Calendar.MONTH) ==
                segundo.get(Calendar.MONTH) &&
                primeiro.get(Calendar.DAY_OF_MONTH) ==
                segundo.get(Calendar.DAY_OF_MONTH)
    }

    private fun atualizarDataSelecionada() {
        txtDataSelecionada.text =
            formatoDataCompleta.format(dataSelecionada.time)
                .replaceFirstChar { it.uppercase() }

        txtDiaSemanaSelecionado.text =
            formatoDiaSemana.format(dataSelecionada.time)
                .replaceFirstChar { it.uppercase() }
    }

    private fun dataSelecionadaTexto(): String {
        return formatoBanco.format(dataSelecionada.time)
    }

    private fun exibirEventosDoDia() {
        listaEventosDia.removeAllViews()

        atualizarDataSelecionada()

        val data = dataSelecionadaTexto()

        val eventosDoDia = eventos
            .filter { it.data == data }
            .sortedBy { it.horario }

        if (eventosDoDia.isEmpty()) {
            txtSemEventos.visibility = View.VISIBLE
            return
        }

        txtSemEventos.visibility = View.GONE

        eventosDoDia.forEachIndexed { indice, evento ->

            val linha = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, 8.dp(), 0, 8.dp())
                isClickable = true
                isFocusable = true
            }

            val faixa = View(this).apply {
                setBackgroundColor(corTipo(evento.tipo))

                layoutParams = LinearLayout.LayoutParams(
                    4.dp(),
                    42.dp()
                )
            }

            val informacoes = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(10.dp(), 0, 0, 0)

                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            val titulo = TextView(this).apply {
                text = evento.titulo
                textSize = 13f
                setTextColor(Color.rgb(25, 39, 71))
                setTypeface(null, Typeface.BOLD)
            }

            val detalhes = TextView(this).apply {
                text = "${evento.horario} • ${evento.tipo}"
                textSize = 11f
                setTextColor(Color.rgb(120, 129, 150))
                setPadding(0, 3.dp(), 0, 0)
            }

            informacoes.addView(titulo)
            informacoes.addView(detalhes)

            val botao = TextView(this).apply {
                text = "⋮"
                textSize = 24f
                gravity = Gravity.CENTER
                setTextColor(Color.rgb(120, 129, 150))
                layoutParams = LinearLayout.LayoutParams(
                    40.dp(),
                    42.dp()
                )
                isClickable = true
                isFocusable = true
            }

            linha.addView(faixa)
            linha.addView(informacoes)
            linha.addView(botao)

            linha.setOnClickListener {
                abrirDetalhesEvento(evento)
            }

            botao.setOnClickListener {
                abrirDetalhesEvento(evento)
            }

            listaEventosDia.addView(linha)

            if (indice != eventosDoDia.lastIndex) {
                val divisor = View(this).apply {
                    setBackgroundColor(Color.rgb(237, 240, 246))

                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        1.dp()
                    )
                }

                listaEventosDia.addView(divisor)
            }
        }
    }

    private fun corTipo(tipo: String): Int {
        return when (tipo) {
            "Tarefa" -> Color.rgb(73, 63, 224)
            "Evento" -> Color.rgb(35, 140, 114)
            "Anotação" -> Color.rgb(214, 155, 40)
            "Lembrete" -> Color.rgb(228, 90, 112)
            else -> Color.rgb(73, 63, 224)
        }
    }

    private fun abrirFormularioEvento(evento: Evento? = null) {

        val formulario = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24.dp(), 8.dp(), 24.dp(), 4.dp())
        }

        fun criarCampo(
            dica: String,
            valor: String = "",
            tipo: Int = android.text.InputType.TYPE_CLASS_TEXT
        ): EditText {
            return EditText(this).apply {
                hint = dica
                setText(valor)
                textSize = 14f
                inputType = tipo
                setSingleLine(true)

                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }
        }

        val campoTitulo = criarCampo(
            "Título do evento",
            evento?.titulo ?: ""
        )

        val campoDescricao = criarCampo(
            "Descrição (opcional)",
            evento?.descricao ?: ""
        )

        val campoData = criarCampo(
            "Data (AAAA-MM-DD)",
            evento?.data ?: dataSelecionadaTexto()
        )

        val campoHorario = criarCampo(
            "Horário (HH:mm)",
            evento?.horario ?: "08:00"
        )

        val campoLembrete = criarCampo(
            "Lembrete em minutos antes (opcional)",
            evento?.lembreteMinutosAntes?.toString() ?: "",
            android.text.InputType.TYPE_CLASS_NUMBER
        )

        val seletorTipo = Spinner(this)

        val adaptador = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            tiposEvento
        )

        adaptador.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        seletorTipo.adapter = adaptador

        val indiceTipo = tiposEvento.indexOf(evento?.tipo)

        if (indiceTipo >= 0) {
            seletorTipo.setSelection(indiceTipo)
        }

        formulario.addView(campoTitulo)
        formulario.addView(campoDescricao)
        formulario.addView(campoData)
        formulario.addView(campoHorario)
        formulario.addView(seletorTipo)
        formulario.addView(campoLembrete)

        val dialogo = AlertDialog.Builder(this)
            .setTitle(
                if (evento == null) "Novo compromisso"
                else "Editar compromisso"
            )
            .setView(formulario)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton(
                if (evento == null) "Salvar" else "Atualizar",
                null
            )
            .create()

        dialogo.setOnShowListener {
            dialogo.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val titulo = campoTitulo.text.toString().trim()
                    val descricao = campoDescricao.text.toString().trim()
                    val data = campoData.text.toString().trim()
                    val horario = campoHorario.text.toString().trim()
                    val tipo = seletorTipo.selectedItem.toString()

                    val lembreteTexto =
                        campoLembrete.text.toString().trim()

                    if (titulo.isEmpty()) {
                        campoTitulo.error = "Informe o título"
                        return@setOnClickListener
                    }

                    if (!validarData(data)) {
                        campoData.error = "Use o formato AAAA-MM-DD"
                        return@setOnClickListener
                    }

                    if (!validarHorario(horario)) {
                        campoHorario.error = "Use o formato HH:mm"
                        return@setOnClickListener
                    }

                    val lembrete = if (lembreteTexto.isEmpty()) {
                        null
                    } else {
                        lembreteTexto.toIntOrNull()
                    }

                    if (lembreteTexto.isNotEmpty() &&
                        (lembrete == null || lembrete < 0)
                    ) {
                        campoLembrete.error = "Informe minutos válidos"
                        return@setOnClickListener
                    }

                    val novoEvento = Evento(
                        id = evento?.id ?: 0,
                        titulo = titulo,
                        descricao = descricao,
                        data = data,
                        horario = horario,
                        tipo = tipo,
                        lembreteMinutosAntes = lembrete
                    )

                    salvarEvento(novoEvento, evento != null)
                    dialogo.dismiss()
                }
        }

        dialogo.show()
    }

    private fun validarData(data: String): Boolean {
        if (!data.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) {
            return false
        }

        return try {
            val formato = SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
            )
            formato.isLenient = false
            formato.parse(data) != null
        } catch (erro: Exception) {
            false
        }
    }

    private fun validarHorario(horario: String): Boolean {
        if (!horario.matches(Regex("\\d{2}:\\d{2}"))) {
            return false
        }

        return try {
            val partes = horario.split(":")
            val hora = partes[0].toInt()
            val minuto = partes[1].toInt()

            hora in 0..23 && minuto in 0..59
        } catch (erro: Exception) {
            false
        }
    }

    private fun salvarEvento(evento: Evento, editar: Boolean) {
        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    if (editar) {
                        banco.eventoDao().atualizar(evento)
                    } else {
                        banco.eventoDao().inserir(evento)
                    }
                }

                Toast.makeText(
                    this@ActivityCalendario,
                    if (editar) "Evento atualizado!"
                    else "Evento cadastrado!",
                    Toast.LENGTH_SHORT
                ).show()

                carregarEventos()

            } catch (erro: Exception) {
                Toast.makeText(
                    this@ActivityCalendario,
                    "Não foi possível salvar o evento.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun abrirDetalhesEvento(evento: Evento) {

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24.dp(), 12.dp(), 24.dp(), 12.dp())
        }

        val informacoes = TextView(this).apply {
            val descricao = if (evento.descricao.isBlank()) {
                "Nenhuma descrição informada."
            } else {
                evento.descricao
            }

            text = "Data: ${evento.data}\n" +
                    "Horário: ${evento.horario}\n" +
                    "Tipo: ${evento.tipo}\n\n" +
                    "Descrição:\n$descricao"

            textSize = 15f
            setTextColor(Color.rgb(50, 58, 78))
            setPadding(0, 8.dp(), 0, 20.dp())
        }

        val botaoEditar = Button(this).apply {
            text = "EDITAR COMPROMISSO"
            isAllCaps = false
        }

        val botaoExcluir = Button(this).apply {
            text = "EXCLUIR COMPROMISSO"
            isAllCaps = false
        }

        val botaoFechar = Button(this).apply {
            text = "FECHAR"
            isAllCaps = false
        }

        layout.addView(informacoes)
        layout.addView(botaoEditar)
        layout.addView(botaoExcluir)
        layout.addView(botaoFechar)

        val dialogo = AlertDialog.Builder(this)
            .setTitle(evento.titulo)
            .setView(layout)
            .create()

        botaoEditar.setOnClickListener {
            dialogo.dismiss()
            abrirFormularioEvento(evento)
        }

        botaoExcluir.setOnClickListener {
            dialogo.dismiss()
            confirmarExclusao(evento)
        }

        botaoFechar.setOnClickListener {
            dialogo.dismiss()
        }

        dialogo.show()
    }

    private fun confirmarExclusao(evento: Evento) {
        AlertDialog.Builder(this)
            .setTitle("Excluir compromisso")
            .setMessage(
                "Deseja realmente excluir \"${evento.titulo}\"?"
            )
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Excluir") { _, _ ->
                excluirEvento(evento)
            }
            .show()
    }

    private fun excluirEvento(evento: Evento) {
        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    banco.eventoDao().excluir(evento)
                }

                Toast.makeText(
                    this@ActivityCalendario,
                    "Evento excluído.",
                    Toast.LENGTH_SHORT
                ).show()

                carregarEventos()

            } catch (erro: Exception) {
                Toast.makeText(
                    this@ActivityCalendario,
                    "Não foi possível excluir o evento.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun pesquisarEventos() {
        val campoPesquisa = EditText(this).apply {
            hint = "Digite o título do evento"
            setSingleLine(true)
            setPadding(20.dp(), 8.dp(), 20.dp(), 8.dp())
        }

        AlertDialog.Builder(this)
            .setTitle("Pesquisar compromissos")
            .setView(campoPesquisa)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Pesquisar") { _, _ ->

                val pesquisa =
                    campoPesquisa.text.toString().trim()

                if (pesquisa.isNotEmpty()) {
                    executarPesquisa(pesquisa)
                }
            }
            .show()
    }

    private fun executarPesquisa(pesquisa: String) {
        lifecycleScope.launch {
            try {
                val resultados = withContext(Dispatchers.IO) {
                    banco.eventoDao().pesquisar(pesquisa)
                }

                if (resultados.isEmpty()) {
                    Toast.makeText(
                        this@ActivityCalendario,
                        "Nenhum compromisso encontrado.",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@launch
                }

                val descricoes = resultados.map {
                    "${it.titulo} • ${it.data} • ${it.horario}"
                }

                AlertDialog.Builder(this@ActivityCalendario)
                    .setTitle("Resultados da pesquisa")
                    .setItems(descricoes.toTypedArray()) { _, indice ->

                        val evento = resultados[indice]
                        val partes = evento.data.split("-")

                        if (partes.size == 3) {
                            dataSelecionada.set(
                                partes[0].toInt(),
                                partes[1].toInt() - 1,
                                partes[2].toInt()
                            )

                            calendarioMes.time = dataSelecionada.time

                            atualizarCalendario()
                            atualizarDataSelecionada()
                            exibirEventosDoDia()

                            abrirDetalhesEvento(evento)
                        }
                    }
                    .setNegativeButton("Fechar", null)
                    .show()

            } catch (erro: Exception) {
                Toast.makeText(
                    this@ActivityCalendario,
                    "Erro ao pesquisar eventos.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun Int.dp(): Int {
        return (
                this * resources.displayMetrics.density
                ).toInt()
    }
}
