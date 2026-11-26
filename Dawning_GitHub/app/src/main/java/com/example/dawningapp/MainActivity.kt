
package com.example.dawningapp

import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.dawningapp.data.Atividade
import com.example.dawningapp.data.DawningDatabase
import com.example.dawningapp.data.Evento
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var txtDataAtual: TextView
    private lateinit var txtTotalTarefas: TextView
    private lateinit var txtConcluidas: TextView
    private lateinit var txtPendentes: TextView

    private lateinit var containerAtividades: LinearLayout
    private lateinit var txtAtividadesVazias: TextView

    private lateinit var containerProximosPrazos: LinearLayout
    private lateinit var txtPrazosVazios: TextView

    private lateinit var txtProximaAtividade: TextView

    private lateinit var navInicio: TextView
    private lateinit var navRotina: TextView
    private lateinit var navCalendario: TextView

    private lateinit var banco: DawningDatabase

    private val formatoData =
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    private val formatoHorario =
        SimpleDateFormat("HH:mm", Locale.getDefault())

    private val formatoDataExibicao =
        SimpleDateFormat("EEEE, dd 'de' MMMM", Locale("pt", "BR"))

    private val formatoDiaMes =
        SimpleDateFormat("dd/MM", Locale("pt", "BR"))

    private data class DadosInicio(
        val atividades: List<Pair<Atividade, Boolean>>,
        val eventos: List<Evento>
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        banco = DawningDatabase.getDatabase(this)

        inicializarComponentes()
        exibirDataAtual()
        configurarNavegacao()
    }

    override fun onResume() {
        super.onResume()

        if (::banco.isInitialized) {
            carregarDados()
        }
    }

    private fun inicializarComponentes() {
        txtDataAtual = findViewById(R.id.txtDataAtual)
        txtTotalTarefas = findViewById(R.id.txtTotalTarefas)
        txtConcluidas = findViewById(R.id.txtConcluidas)
        txtPendentes = findViewById(R.id.txtPendentes)

        containerAtividades = findViewById(R.id.containerAtividadesInicio)
        txtAtividadesVazias = findViewById(R.id.txtAtividadesVazias)

        containerProximosPrazos = findViewById(R.id.containerProximosPrazos)
        txtPrazosVazios = findViewById(R.id.txtPrazosVazios)

        txtProximaAtividade = findViewById(R.id.txtProximaAtividade)

        navInicio = findViewById(R.id.navInicio)
        navRotina = findViewById(R.id.navRotina)
        navCalendario = findViewById(R.id.navCalendario)
    }

    private fun exibirDataAtual() {
        val data = formatoDataExibicao.format(Date())
        txtDataAtual.text = data.replaceFirstChar { it.uppercase() }
    }

    private fun diaSemanaAtual(): Int {
        val dia = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        return (dia + 5) % 7 + 1
    }

    private fun configurarNavegacao() {
        navInicio.setOnClickListener {
            // Já estamos na tela inicial.
        }

        navRotina.setOnClickListener {
            startActivity(Intent(this, ActivityRotina::class.java))
        }

        navCalendario.setOnClickListener {
            startActivity(Intent(this, ActivityCalendario::class.java))
        }
    }

    private fun carregarDados() {
        lifecycleScope.launch {
            try {
                val hoje = formatoData.format(Date())
                val horarioAtual = formatoHorario.format(Date())

                val dados = withContext(Dispatchers.IO) {

                    val atividadesDoDia =
                        banco.atividadeDao().listarPorDia(diaSemanaAtual())

                    val atividadesComConclusao =
                        atividadesDoDia.map { atividade ->

                            val conclusao = banco.conclusaoAtividadeDao()
                                .buscar(atividade.id, hoje)

                            Pair(
                                atividade,
                                conclusao?.concluida ?: false
                            )
                        }

                    val todosEventos = banco.eventoDao().listarTodos()

                    DadosInicio(
                        atividades = atividadesComConclusao,
                        eventos = todosEventos
                    )
                }

                exibirAtividades(dados.atividades)

                exibirProximosPrazos(
                    dados.eventos,
                    hoje,
                    horarioAtual
                )

                exibirProximaAtividade(
                    dados.atividades,
                    horarioAtual
                )

            } catch (erro: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    "Não foi possível carregar os dados do Dawning.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // Exibe as atividades sem permitir alterações nesta tela.
    private fun exibirAtividades(
        atividades: List<Pair<Atividade, Boolean>>
    ) {
        containerAtividades.removeAllViews()

        val total = atividades.size
        val concluidas = atividades.count { it.second }
        val pendentes = total - concluidas

        txtTotalTarefas.text = total.toString()
        txtConcluidas.text = concluidas.toString()
        txtPendentes.text = pendentes.toString()

        if (atividades.isEmpty()) {
            txtAtividadesVazias.visibility = View.VISIBLE
            return
        }

        txtAtividadesVazias.visibility = View.GONE

        atividades.forEachIndexed { indice, item ->

            val atividade = item.first
            val concluida = item.second

            val linha = TextView(this).apply {

                text = if (concluida) {
                    "✓  ${atividade.nome}  •  ${atividade.horario}"
                } else {
                    "○  ${atividade.nome}  •  ${atividade.horario}"
                }

                textSize = 14f

                setTextColor(
                    if (concluida) {
                        Color.rgb(35, 140, 114)
                    } else {
                        Color.rgb(25, 39, 71)
                    }
                )

                gravity = Gravity.CENTER_VERTICAL

                setPadding(
                    0,
                    10.dp(),
                    0,
                    10.dp()
                )

                if (concluida) {
                    paintFlags = paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                }

                isClickable = false
                isFocusable = false
            }

            containerAtividades.addView(linha)

            if (indice != atividades.lastIndex) {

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
    }

    private fun exibirProximosPrazos(
        eventos: List<Evento>,
        hoje: String,
        horarioAtual: String
    ) {
        containerProximosPrazos.removeAllViews()

        val proximosEventos = eventos
            .filter { evento ->
                evento.data > hoje ||
                        (evento.data == hoje && evento.horario >= horarioAtual)
            }
            .sortedWith(
                compareBy<Evento> { it.data }
                    .thenBy { it.horario }
            )
            .take(3)

        if (proximosEventos.isEmpty()) {
            txtPrazosVazios.visibility = View.VISIBLE
            return
        }

        txtPrazosVazios.visibility = View.GONE

        proximosEventos.forEachIndexed { indice, evento ->

            val prazo = TextView(this).apply {
                text = "• ${evento.titulo} — ${formatarPrazo(evento.data)}"
                textSize = 14f
                setTextColor(Color.rgb(126, 52, 73))
                setPadding(0, 8.dp(), 0, 8.dp())
            }

            containerProximosPrazos.addView(prazo)

            if (indice != proximosEventos.lastIndex) {

                val divisor = View(this).apply {
                    setBackgroundColor(Color.rgb(245, 215, 222))

                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        1.dp()
                    )
                }

                containerProximosPrazos.addView(divisor)
            }
        }
    }

    private fun formatarPrazo(data: String): String {
        return try {
            val dataEvento = formatoData.parse(data) ?: return data

            val hoje = Calendar.getInstance()
            val calendarioEvento = Calendar.getInstance()

            calendarioEvento.time = dataEvento

            hoje.set(Calendar.HOUR_OF_DAY, 0)
            hoje.set(Calendar.MINUTE, 0)
            hoje.set(Calendar.SECOND, 0)
            hoje.set(Calendar.MILLISECOND, 0)

            calendarioEvento.set(Calendar.HOUR_OF_DAY, 0)
            calendarioEvento.set(Calendar.MINUTE, 0)
            calendarioEvento.set(Calendar.SECOND, 0)
            calendarioEvento.set(Calendar.MILLISECOND, 0)

            val diferenca = (
                    calendarioEvento.timeInMillis - hoje.timeInMillis
                    ) / (24 * 60 * 60 * 1000)

            when (diferenca) {
                0L -> "Hoje"
                1L -> "Amanhã"
                else -> formatoDiaMes.format(dataEvento)
            }

        } catch (erro: Exception) {
            data
        }
    }

    private fun exibirProximaAtividade(
        atividades: List<Pair<Atividade, Boolean>>,
        horarioAtual: String
    ) {
        val proxima = atividades
            .filter { item ->
                !item.second && item.first.horario >= horarioAtual
            }
            .minByOrNull { item ->
                item.first.horario
            }

        if (proxima == null) {
            txtProximaAtividade.text =
                "Nenhuma atividade pendente para o restante do dia."
        } else {
            txtProximaAtividade.text =
                "${proxima.first.horario}  •  ${proxima.first.nome}"
        }
    }

    private fun Int.dp(): Int {
        return (
                this * resources.displayMetrics.density
                ).toInt()
    }
}
