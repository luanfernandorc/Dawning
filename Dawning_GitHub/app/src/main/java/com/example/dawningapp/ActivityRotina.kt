
package com.example.dawningapp

import android.app.AlertDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.dawningapp.data.Atividade
import com.example.dawningapp.data.ConclusaoAtividade
import com.example.dawningapp.data.DawningDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ActivityRotina : AppCompatActivity() {

    private lateinit var navInicio: TextView
    private lateinit var navRotina: TextView
    private lateinit var navCalendario: TextView

    private lateinit var btnAdicionarRotina: TextView
    private lateinit var btnHojeRotina: TextView
    private lateinit var btnSemanaRotina: TextView

    private lateinit var containerAtividades: LinearLayout
    private lateinit var txtListaVazia: TextView
    private lateinit var txtTituloLista: TextView

    private lateinit var txtResumoRotina: TextView
    private lateinit var txtPorcentagemRotina: TextView

    private lateinit var barraProgressoRotina: View
    private lateinit var barraProgressoRestante: View

    private lateinit var banco: DawningDatabase

    private var mostrarSemana = false

    private val formatoData =
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    private val formatoTituloDia =
        SimpleDateFormat("EEEE, dd/MM", Locale("pt", "BR"))

    private data class ItemAtividade(
        val atividade: Atividade,
        val concluida: Boolean,
        val data: String
    )

    private data class GrupoAtividades(
        val titulo: String,
        val itens: List<ItemAtividade>
    )

    private fun dataAtual(): String {
        return formatoData.format(Date())
    }

    private fun diaSemana(calendar: Calendar): Int {
        return (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7 + 1
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_rotina)

        banco = DawningDatabase.getDatabase(this)

        inicializarComponentes()
        configurarNavegacao()
        configurarAbas()
        configurarBotaoAdicionar()
        prepararBanco()
    }

    private fun inicializarComponentes() {
        navInicio = findViewById(R.id.navInicio)
        navRotina = findViewById(R.id.navRotina)
        navCalendario = findViewById(R.id.navCalendario)

        btnAdicionarRotina = findViewById(R.id.btnAdicionarRotina)
        btnHojeRotina = findViewById(R.id.btnHojeRotina)
        btnSemanaRotina = findViewById(R.id.btnSemanaRotina)

        containerAtividades = findViewById(R.id.containerAtividadesRotina)
        txtListaVazia = findViewById(R.id.txtListaVaziaRotina)
        txtTituloLista = findViewById(R.id.txtTituloListaRotina)

        txtResumoRotina = findViewById(R.id.txtResumoRotina)
        txtPorcentagemRotina = findViewById(R.id.txtPorcentagemRotina)

        barraProgressoRotina = findViewById(R.id.barraProgressoRotina)
        barraProgressoRestante = findViewById(R.id.barraProgressoRestante)
    }

    private fun configurarNavegacao() {
        navInicio.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        navRotina.setOnClickListener {
            // Já estamos na tela de rotina.
        }

        navCalendario.setOnClickListener {
            startActivity(Intent(this, ActivityCalendario::class.java))
            finish()
        }
    }

    private fun configurarAbas() {
        btnHojeRotina.setOnClickListener {
            if (mostrarSemana) {
                mostrarSemana = false
                atualizarAparenciaAbas()
                carregarAtividades()
            }
        }

        btnSemanaRotina.setOnClickListener {
            if (!mostrarSemana) {
                mostrarSemana = true
                atualizarAparenciaAbas()
                carregarAtividades()
            }
        }

        atualizarAparenciaAbas()
    }

    private fun atualizarAparenciaAbas() {
        if (mostrarSemana) {
            btnSemanaRotina.setBackgroundResource(R.drawable.bg_tab_dawning_ativa)
            btnSemanaRotina.setTextColor(Color.WHITE)
            btnSemanaRotina.setTypeface(null, Typeface.BOLD)

            btnHojeRotina.setBackgroundColor(Color.TRANSPARENT)
            btnHojeRotina.setTextColor(Color.rgb(120, 129, 152))
            btnHojeRotina.setTypeface(null, Typeface.NORMAL)

            txtTituloLista.text = "Atividades da semana"
        } else {
            btnHojeRotina.setBackgroundResource(R.drawable.bg_tab_dawning_ativa)
            btnHojeRotina.setTextColor(Color.WHITE)
            btnHojeRotina.setTypeface(null, Typeface.BOLD)

            btnSemanaRotina.setBackgroundColor(Color.TRANSPARENT)
            btnSemanaRotina.setTextColor(Color.rgb(120, 129, 152))
            btnSemanaRotina.setTypeface(null, Typeface.NORMAL)

            txtTituloLista.text = "Atividades de hoje"
        }
    }

    private fun configurarBotaoAdicionar() {
        btnAdicionarRotina.setOnClickListener {
            abrirFormularioAtividade()
        }
    }

    private fun prepararBanco() {
        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val existentes = banco.atividadeDao().listarTodas()

                    if (existentes.isEmpty()) {
                        val exemplos = listOf(
                            Atividade(
                                nome = "Acordar",
                                horario = "07:00",
                                categoria = "Rotina matinal"
                            ),
                            Atividade(
                                nome = "Café da manhã",
                                horario = "07:30",
                                categoria = "Alimentação"
                            ),
                            Atividade(
                                nome = "Estudar",
                                horario = "08:00",
                                categoria = "Estudos"
                            ),
                            Atividade(
                                nome = "Almoço",
                                horario = "12:00",
                                categoria = "Alimentação"
                            ),
                            Atividade(
                                nome = "Projeto",
                                horario = "14:00",
                                categoria = "Trabalho e estudos"
                            ),
                            Atividade(
                                nome = "Exercício",
                                horario = "18:00",
                                categoria = "Saúde"
                            )
                        )

                        exemplos.forEach { atividade ->
                            banco.atividadeDao().inserir(atividade)
                        }
                    }
                }

                carregarAtividades()
            } catch (erro: Exception) {
                Toast.makeText(
                    this@ActivityRotina,
                    "Erro ao carregar o banco de dados.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun carregarAtividades() {
        lifecycleScope.launch {
            try {
                val grupos = withContext(Dispatchers.IO) {
                    val calendarioInicial = Calendar.getInstance()

                    calendarioInicial.set(Calendar.HOUR_OF_DAY, 0)
                    calendarioInicial.set(Calendar.MINUTE, 0)
                    calendarioInicial.set(Calendar.SECOND, 0)
                    calendarioInicial.set(Calendar.MILLISECOND, 0)

                    if (mostrarSemana) {
                        val diasDesdeSegunda =
                            (calendarioInicial.get(Calendar.DAY_OF_WEEK) + 5) % 7

                        calendarioInicial.add(
                            Calendar.DAY_OF_MONTH,
                            -diasDesdeSegunda
                        )
                    }

                    val quantidadeDias = if (mostrarSemana) 7 else 1

                    (0 until quantidadeDias).map { indice ->
                        val calendarioDia =
                            calendarioInicial.clone() as Calendar

                        calendarioDia.add(Calendar.DAY_OF_MONTH, indice)

                        val data = formatoData.format(calendarioDia.time)
                        val numeroDia = diaSemana(calendarioDia)

                        val atividades =
                            banco.atividadeDao().listarPorDia(numeroDia)

                        val itens = atividades.map { atividade ->
                            val conclusao = banco.conclusaoAtividadeDao()
                                .buscar(atividade.id, data)

                            ItemAtividade(
                                atividade = atividade,
                                concluida = conclusao?.concluida ?: false,
                                data = data
                            )
                        }

                        val titulo = formatoTituloDia
                            .format(calendarioDia.time)
                            .replaceFirstChar { it.uppercase() }

                        GrupoAtividades(
                            titulo = titulo,
                            itens = itens
                        )
                    }
                }

                exibirGrupos(grupos)

            } catch (erro: Exception) {
                Toast.makeText(
                    this@ActivityRotina,
                    "Não foi possível carregar as atividades.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun exibirGrupos(grupos: List<GrupoAtividades>) {
        containerAtividades.removeAllViews()

        val todosItens = grupos.flatMap { it.itens }

        if (todosItens.isEmpty()) {
            containerAtividades.visibility = View.GONE
            txtListaVazia.visibility = View.VISIBLE
            atualizarProgresso(emptyList())
            return
        }

        containerAtividades.visibility = View.VISIBLE
        txtListaVazia.visibility = View.GONE

        grupos.forEachIndexed { indiceGrupo, grupo ->

            if (mostrarSemana) {
                adicionarTituloDia(grupo.titulo)
            }

            if (grupo.itens.isEmpty()) {
                if (mostrarSemana) {
                    val vazio = TextView(this).apply {
                        text = "Nenhuma atividade neste dia."
                        textSize = 12f
                        setTextColor(Color.rgb(120, 129, 152))
                        setPadding(0, 8.dp(), 0, 14.dp())
                    }

                    containerAtividades.addView(vazio)
                }
            } else {
                grupo.itens.forEachIndexed { indice, item ->
                    adicionarLinhaAtividade(
                        item = item,
                        ultima = indice == grupo.itens.lastIndex &&
                                indiceGrupo == grupos.lastIndex
                    )
                }
            }

            if (mostrarSemana && indiceGrupo != grupos.lastIndex) {
                val divisorDia = View(this).apply {
                    setBackgroundColor(Color.rgb(225, 229, 239))

                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        1.dp()
                    )

                    val parametros = layoutParams as LinearLayout.LayoutParams
                    parametros.setMargins(0, 10.dp(), 0, 10.dp())
                    layoutParams = parametros
                }

                containerAtividades.addView(divisorDia)
            }
        }

        atualizarProgresso(todosItens)
    }

    private fun adicionarTituloDia(titulo: String) {
        val texto = TextView(this).apply {
            text = titulo
            textSize = 13f
            setTextColor(Color.rgb(73, 63, 224))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 14.dp(), 0, 4.dp())
        }

        containerAtividades.addView(texto)
    }

    private fun adicionarLinhaAtividade(
        item: ItemAtividade,
        ultima: Boolean
    ) {
        val atividade = item.atividade

        val linha = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 12.dp(), 0, 12.dp())

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            minimumHeight = 62.dp()
        }

        val horario = TextView(this).apply {
            text = atividade.horario
            textSize = 11f
            setTextColor(Color.rgb(120, 129, 152))

            layoutParams = LinearLayout.LayoutParams(
                42.dp(),
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val textos = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )

            setPadding(6.dp(), 0, 4.dp(), 0)
        }

        val nome = TextView(this).apply {
            text = atividade.nome
            textSize = 14f
            setTextColor(Color.rgb(25, 39, 71))
            setTypeface(null, Typeface.BOLD)
        }

        val categoria = TextView(this).apply {
            text = atividade.categoria
            textSize = 12f
            setTextColor(Color.rgb(120, 129, 152))
            setPadding(0, 2.dp(), 0, 0)
        }

        textos.addView(nome)
        textos.addView(categoria)

        val check = CheckBox(this).apply {
            buttonTintList = ColorStateList.valueOf(
                Color.rgb(35, 140, 114)
            )

            isChecked = item.concluida

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        check.setOnCheckedChangeListener { _, marcado ->
            lifecycleScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        banco.conclusaoAtividadeDao().salvar(
                            ConclusaoAtividade(
                                atividadeId = atividade.id,
                                data = item.data,
                                concluida = marcado
                            )
                        )
                    }

                    carregarAtividades()

                } catch (erro: Exception) {
                    Toast.makeText(
                        this@ActivityRotina,
                        "Não foi possível salvar a conclusão.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        val excluir = TextView(this).apply {
            text = "×"
            textSize = 24f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(228, 90, 112))

            layoutParams = LinearLayout.LayoutParams(
                32.dp(),
                48.dp()
            )

            contentDescription = "Excluir atividade"

            setOnClickListener {
                confirmarExclusao(atividade)
            }
        }

        linha.addView(horario)
        linha.addView(textos)
        linha.addView(check)
        linha.addView(excluir)

        containerAtividades.addView(linha)

        if (!ultima) {
            val divisor = View(this).apply {
                setBackgroundColor(Color.rgb(237, 240, 246))

                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    1.dp()
                )
            }

            containerAtividades.addView(divisor)
        }
    }

    private fun confirmarExclusao(atividade: Atividade) {
        AlertDialog.Builder(this)
            .setTitle("Excluir atividade")
            .setMessage(
                "Deseja realmente excluir \"${atividade.nome}\"?"
            )
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Excluir") { _, _ ->

                lifecycleScope.launch {
                    try {
                        withContext(Dispatchers.IO) {
                            banco.atividadeDao().excluir(atividade)
                        }

                        Toast.makeText(
                            this@ActivityRotina,
                            "Atividade excluída.",
                            Toast.LENGTH_SHORT
                        ).show()

                        carregarAtividades()

                    } catch (erro: Exception) {
                        Toast.makeText(
                            this@ActivityRotina,
                            "Não foi possível excluir a atividade.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .show()
    }

    private fun abrirFormularioAtividade() {
        val formulario = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24.dp(), 8.dp(), 24.dp(), 0)
        }

        val campoNome = EditText(this).apply {
            hint = "Nome da atividade"
            inputType = InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        }

        val campoHorario = EditText(this).apply {
            hint = "Horário (ex.: 07:30)"
            inputType = InputType.TYPE_CLASS_DATETIME or
                    InputType.TYPE_DATETIME_VARIATION_TIME
        }

        val campoCategoria = EditText(this).apply {
            hint = "Categoria (ex.: Estudos)"
            inputType = InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        }

        formulario.addView(campoNome)
        formulario.addView(campoHorario)
        formulario.addView(campoCategoria)

        val dialogo = AlertDialog.Builder(this)
            .setTitle("Nova atividade")
            .setView(formulario)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Salvar", null)
            .create()

        dialogo.setOnShowListener {
            dialogo.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val nome = campoNome.text.toString().trim()
                    val horario = campoHorario.text.toString().trim()
                    val categoria = campoCategoria.text.toString().trim()

                    if (nome.isEmpty() ||
                        horario.isEmpty() ||
                        categoria.isEmpty()
                    ) {
                        Toast.makeText(
                            this,
                            "Preencha todos os campos.",
                            Toast.LENGTH_SHORT
                        ).show()

                        return@setOnClickListener
                    }

                    val horarioValido = horario.matches(
                        Regex("^([01]\\d|2[0-3]):[0-5]\\d$")
                    )

                    if (!horarioValido) {
                        Toast.makeText(
                            this,
                            "Informe um horário válido, como 07:30.",
                            Toast.LENGTH_SHORT
                        ).show()

                        return@setOnClickListener
                    }

                    dialogo.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = false

                    lifecycleScope.launch {
                        try {
                            withContext(Dispatchers.IO) {
                                banco.atividadeDao().inserir(
                                    Atividade(
                                        nome = nome,
                                        horario = horario,
                                        categoria = categoria,
                                        diasSemana = "1,2,3,4,5,6,7"
                                    )
                                )

                                banco.atividadeDao().listarTodas()
                            }

                            Toast.makeText(
                                this@ActivityRotina,
                                "Atividade salva no banco de dados!",
                                Toast.LENGTH_SHORT
                            ).show()

                            dialogo.dismiss()
                            carregarAtividades()

                        } catch (erro: Exception) {
                            dialogo.getButton(AlertDialog.BUTTON_POSITIVE)
                                .isEnabled = true

                            Toast.makeText(
                                this@ActivityRotina,
                                "Erro ao salvar a atividade no banco.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
        }

        dialogo.show()
    }

    private fun atualizarProgresso(
        atividades: List<ItemAtividade>
    ) {
        val total = atividades.size
        val concluidas = atividades.count { it.concluida }

        val porcentagem = if (total == 0) {
            0
        } else {
            (concluidas * 100) / total
        }

        txtResumoRotina.text =
            "$concluidas de $total atividades concluídas"

        txtPorcentagemRotina.text = "$porcentagem%"

        val parametrosBarra =
            barraProgressoRotina.layoutParams as LinearLayout.LayoutParams

        parametrosBarra.weight = porcentagem.toFloat()
        barraProgressoRotina.layoutParams = parametrosBarra

        val parametrosRestante =
            barraProgressoRestante.layoutParams as LinearLayout.LayoutParams

        parametrosRestante.weight = (100 - porcentagem).toFloat()
        barraProgressoRestante.layoutParams = parametrosRestante
    }

    private fun Int.dp(): Int {
        return (
                this * resources.displayMetrics.density
                ).toInt()
    }
}
