package com.example.oscar

import android.util.Log
import java.io.IOException
import kotlinx.coroutines.CancellationException

class Voto {
    var filme: Filme? = null
    var diretor: Diretor? = null
    var confirmado = false
    var verificado = false
}

object VotoLocal {
    private var cookie: String? = null
    private var voto = Voto()

    // O voto pertence à sessão de login: um novo login começa com um voto vazio
    fun atual(sessao: Sessao): Voto {
        if (sessao.cookie != cookie) {
            cookie = sessao.cookie
            voto = Voto()
        }
        return voto
    }

    // Consulta o servidor uma vez por sessão, porque o usuário pode ter confirmado o voto em um login anterior
    suspend fun verificarConfirmacao(sessao: Sessao): Voto {
        val voto = atual(sessao)
        if (voto.verificado) return voto

        val resposta = Servicos.votacao.consultarVoto(sessao.cookie)
        when (resposta.code()) {
            200 -> marcarConfirmado(voto, resposta.body() ?: throw IOException("Resposta sem corpo"))
            404 -> Unit
            else -> throw IOException("Consulta de voto HTTP ${resposta.code()}")
        }
        voto.verificado = true
        return voto
    }

    // Nas telas de escolha, uma falha na consulta não impede o voto local; a confirmação valida de novo no servidor
    suspend fun verificarConfirmacaoSePossivel(sessao: Sessao): Voto {
        return try {
            verificarConfirmacao(sessao)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("VotoLocal", "Não foi possível consultar o voto", e)
            atual(sessao)
        }
    }

    suspend fun marcarConfirmado(voto: Voto, confirmado: VotoResponse) {
        if (voto.filme?.id != confirmado.filmeId) {
            voto.filme = Servicos.academia.getFilmes().find { it.id == confirmado.filmeId }
                ?: Filme(confirmado.filmeId, confirmado.filmeId, null, null)
        }
        if (voto.diretor?.id != confirmado.diretorId) {
            voto.diretor = Servicos.academia.getDiretores().find { it.id == confirmado.diretorId }
                ?: Diretor(confirmado.diretorId, confirmado.diretorId)
        }
        voto.confirmado = true
        voto.verificado = true
    }
}
