package com.example.oscar

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import java.io.IOException
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class MainActivity : Activity() {
    private companion object {
        const val PEDIDO_REDE_LOCAL = 1
    }

    private val escopo = MainScope()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val campoLogin = findViewById<EditText>(R.id.campo_login)
        val campoSenha = findViewById<EditText>(R.id.campo_senha)
        val botaoEntrar = findViewById<Button>(R.id.botao_entrar)

        botaoEntrar.setOnClickListener {
            val login = campoLogin.text.toString().trim()
            val senha = campoSenha.text.toString()
            if (login.isBlank()) {
                campoLogin.error = getString(R.string.informe_usuario)
                campoLogin.requestFocus()
                return@setOnClickListener
            }
            if (senha.isBlank()) {
                campoSenha.error = getString(R.string.informe_senha)
                campoSenha.requestFocus()
                return@setOnClickListener
            }
            if (Build.VERSION.SDK_INT >= 37 &&
                checkSelfPermission(Manifest.permission.ACCESS_LOCAL_NETWORK) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(Manifest.permission.ACCESS_LOCAL_NETWORK), PEDIDO_REDE_LOCAL)
                return@setOnClickListener
            }

            botaoEntrar.isEnabled = false
            botaoEntrar.setText(R.string.entrando)
            escopo.launch {
                try {
                    val sessao = ApiOscar.entrar(login, senha)
                    if (sessao == null) {
                        Toast.makeText(this@MainActivity, R.string.login_invalido, Toast.LENGTH_SHORT).show()
                        return@launch
                    }
                    ApiOscar.sessao = sessao
                    campoSenha.text.clear()
                    startActivity(Intent(this@MainActivity, BoasVindasActivity::class.java))
                } catch (erro: IOException) {
                    Log.w("OscarLogin", "Falha no login: ${erro.message}")
                    Toast.makeText(this@MainActivity, R.string.login_indisponivel, Toast.LENGTH_SHORT).show()
                } finally {
                    botaoEntrar.isEnabled = true
                    botaoEntrar.setText(R.string.entrar)
                }
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PEDIDO_REDE_LOCAL &&
            grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED
        ) {
            findViewById<Button>(R.id.botao_entrar).performClick()
        }
    }

    override fun onDestroy() {
        escopo.cancel()
        super.onDestroy()
    }
}
