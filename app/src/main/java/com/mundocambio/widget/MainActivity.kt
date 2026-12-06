package com.mundocambio.widget

import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {

    private lateinit var lvCountries: ListView
    private lateinit var tvStatus: TextView
    private var countries: MutableList<CountryEntry> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        lvCountries = findViewById(R.id.lv_config_countries)
        tvStatus = findViewById(R.id.tv_status)

        findViewById<MaterialButton>(R.id.btn_add_country).setOnClickListener {
            showAddCountryDialog()
        }

        findViewById<MaterialButton>(R.id.btn_sync_now).setOnClickListener {
            tvStatus.text = "Atualizando cotações..."
            ExchangeRateFetcher.fetchAsync(this) { ok ->
                runOnUiThread {
                    tvStatus.text = if (ok) {
                        "Cotações atualizadas! (${WidgetPrefs.getLastSync(this)})"
                    } else {
                        "Sem conexão; usando último câmbio salvo."
                    }
                }
            }
        }

        reloadList()
        ExchangeRateFetcher.fetchAsync(this)
    }

    private fun reloadList() {
        countries = WidgetPrefs.getCountries(this).toMutableList()
        tvStatus.text = "Países ativos: ${countries.size} · ${WidgetPrefs.getLastSync(this)}"
        lvCountries.adapter = ConfigAdapter()
    }

    private fun saveAndRefresh() {
        WidgetPrefs.saveCountries(this, countries)
        WorldClockWidgetProvider.notifyAllWidgets(this)
        reloadList()
    }

    private fun showAddCountryDialog() {
        val catalog = CountryEntry.catalog()
        val labels = catalog.map { "${it.code} · ${it.city} (${it.currencyCode})" } +
            listOf("+ Cadastrar país personalizado...")

        AlertDialog.Builder(this)
            .setTitle("Adicionar país ao widget")
            .setItems(labels.toTypedArray()) { _, which ->
                if (which < catalog.size) {
                    val chosen = catalog[which]
                    val uniqueId = "${chosen.id}_${System.currentTimeMillis()}"
                    countries.add(chosen.copy(id = uniqueId))
                    saveAndRefresh()
                    Toast.makeText(this, "${chosen.city} adicionado!", Toast.LENGTH_SHORT).show()
                } else {
                    showCustomCountryDialog()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showCustomCountryDialog() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }
        val etCode = EditText(this).apply { hint = "Sigla do país (ex: IT)" }
        val etCity = EditText(this).apply { hint = "Cidade (ex: Roma)" }
        val etTz = EditText(this).apply { hint = "Fuso IANA (ex: Europe/Rome)" }
        val etCurr = EditText(this).apply { hint = "Moeda ISO (ex: EUR)" }
        val etSym = EditText(this).apply { hint = "Símbolo (ex: €)" }
        val etRound = EditText(this).apply {
            hint = "Valor redondo (ex: 10)"
            inputType = InputType.TYPE_CLASS_NUMBER
        }
        listOf(etCode, etCity, etTz, etCurr, etSym, etRound).forEach { layout.addView(it) }

        AlertDialog.Builder(this)
            .setTitle("País personalizado")
            .setView(layout)
            .setPositiveButton("Adicionar") { _, _ ->
                val city = etCity.text.toString().trim()
                val tz = etTz.text.toString().trim()
                val curr = etCurr.text.toString().trim().uppercase()
                if (city.isNotEmpty() && tz.isNotEmpty() && curr.isNotEmpty()) {
                    val entry = CountryEntry(
                        id = "custom_${System.currentTimeMillis()}",
                        code = etCode.text.toString().trim().uppercase().ifEmpty { curr.take(2) },
                        city = city,
                        timeZoneId = tz,
                        currencyCode = curr,
                        currencySymbol = etSym.text.toString().trim().ifEmpty { curr },
                        roundAmount = etRound.text.toString().toLongOrNull() ?: 10L
                    )
                    countries.add(entry)
                    saveAndRefresh()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showEditRoundDialog(index: Int) {
        val item = countries[index]
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(item.roundAmount.toString())
        }
        AlertDialog.Builder(this)
            .setTitle("Valor redondo para ${item.city} (${item.currencyCode})")
            .setView(input)
            .setPositiveButton("Salvar") { _, _ ->
                val newVal = input.text.toString().toLongOrNull() ?: item.roundAmount
                countries[index] = item.copy(roundAmount = newVal.coerceAtLeast(1L))
                saveAndRefresh()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    inner class ConfigAdapter : BaseAdapter() {
        override fun getCount(): Int = countries.size
        override fun getItem(position: Int): Any = countries[position]
        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val view = convertView ?: LayoutInflater.from(this@MainActivity)
                .inflate(R.layout.item_country_config, parent, false)
            val item = countries[position]

            view.findViewById<TextView>(R.id.tv_cfg_title).text = "${item.code} · ${item.city}"
            view.findViewById<TextView>(R.id.tv_cfg_sub).text = if (item.isBase) {
                "${item.timeZoneId} · Moeda base (BRL)"
            } else {
                "${item.timeZoneId} · ${item.currencySymbol} ${item.roundAmount} → BRL"
            }

            val btnEdit = view.findViewById<MaterialButton>(R.id.btn_cfg_edit)
            btnEdit.visibility = if (item.isBase) View.GONE else View.VISIBLE
            btnEdit.setOnClickListener { showEditRoundDialog(position) }

            view.findViewById<MaterialButton>(R.id.btn_cfg_remove).setOnClickListener {
                countries.removeAt(position)
                saveAndRefresh()
            }
            return view
        }
    }
}
