package com.nim2430511012.aplikasibelanja

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etNamaPembeli = findViewById<EditText>(R.id.etNamaPembeli)
        val spNamaProduk  = findViewById<Spinner>(R.id.spNamaProduk)
        val etHarga       = findViewById<EditText>(R.id.etHarga)
        val etJumlah      = findViewById<EditText>(R.id.etJumlah)
        val spKota        = findViewById<Spinner>(R.id.spKota)
        val rgMember      = findViewById<RadioGroup>(R.id.rgMember)
        val btnHitung     = findViewById<Button>(R.id.btnHitung)
        val btnReset      = findViewById<Button>(R.id.btnReset)

        // View untuk Ringkasan Pembayaran
        val containerOutput = findViewById<LinearLayout>(R.id.containerOutput)
        val tvResNama       = findViewById<TextView>(R.id.tvResNama)
        val tvResProduk     = findViewById<TextView>(R.id.tvResProduk)
        val tvResHarga      = findViewById<TextView>(R.id.tvResHarga)
        val tvResJumlah     = findViewById<TextView>(R.id.tvResJumlah)
        val tvResSubtotal   = findViewById<TextView>(R.id.tvResSubtotal)
        val tvResDiskon     = findViewById<TextView>(R.id.tvResDiskon)
        val tvResOngkir     = findViewById<TextView>(R.id.tvResOngkir)
        val tvResTotal      = findViewById<TextView>(R.id.tvResTotal)
        val tvResPromo      = findViewById<TextView>(R.id.tvResPromo)

        // Inisialisasi Spinner produk
        val daftarProduk = arrayOf("Laptop", "Mouse", "Keyboard", "Monitor", "Printer")
        val adapterProduk = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, daftarProduk)
        spNamaProduk.adapter = adapterProduk

        // Inisialisasi Spinner kota
        val daftarKota = arrayOf("Jakarta", "Bandung", "Surabaya", "Sukabumi")
        val adapterKota = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, daftarKota)
        spKota.adapter = adapterKota

        // Format Ribuan Otomatis untuk Input Harga
        etHarga.addTextChangedListener(object : TextWatcher {
            private var current = ""
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val input = s.toString()
                if (input != current) {
                    etHarga.removeTextChangedListener(this)

                    val cleanString = input.replace(".", "")
                    if (cleanString.isNotEmpty()) {
                        try {
                            val parsed = cleanString.toDouble()
                            val symbols = DecimalFormatSymbols(Locale.forLanguageTag("id-ID"))
                            symbols.groupingSeparator = '.'
                            val df = DecimalFormat("#,###", symbols)

                            val formatted = df.format(parsed)
                            current = formatted
                            etHarga.setText(formatted)
                            etHarga.setSelection(formatted.length)
                        } catch (e: Exception) {
                            current = ""
                            etHarga.setText("")
                        }
                    } else {
                        current = ""
                        etHarga.setText("")
                    }

                    etHarga.addTextChangedListener(this)
                }
            }
        })

        // Tombol Hitung
        btnHitung.setOnClickListener {
            val nama      = etNamaPembeli.text.toString().trim()
            val produk    = spNamaProduk.selectedItem.toString()
            val hargaStr  = etHarga.text.toString().trim().replace(".", "")
            val jumlahStr = etJumlah.text.toString().trim()

            if (nama.isEmpty() || hargaStr.isEmpty() || jumlahStr.isEmpty()) {
                Toast.makeText(this, "⚠️ Harap lengkapi semua data transaksi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val harga      = hargaStr.toDoubleOrNull() ?: 0.0
            val jumlah     = jumlahStr.toIntOrNull() ?: 0
            val kotaTujuan = spKota.selectedItem.toString()
            val isMember   = rgMember.checkedRadioButtonId == R.id.rbMember

            val subtotal   = harga * jumlah
            val ongkir     = if (kotaTujuan.equals("Jakarta", ignoreCase = true)) 0.0 else 20000.0
            val diskon     = if (isMember) subtotal * 0.1 else 0.0
            val totalBayar = (subtotal - diskon) + ongkir

            val df = DecimalFormat("#,###")
            val symbols = DecimalFormatSymbols(Locale.forLanguageTag("id-ID"))
            symbols.groupingSeparator = '.'
            df.decimalFormatSymbols = symbols

            val promo = StringBuilder()
            if (isMember)      promo.append("✔ Promo Member: Diskon 10% aktif\n")
            if (ongkir == 0.0) promo.append("✔ Promo Wilayah: Gratis Ongkir Jakarta")
            if (promo.isEmpty()) promo.append("Tidak ada promo aktif")

            // Tampilkan Container dan Isi Data
            containerOutput.visibility = android.view.View.VISIBLE
            tvResNama.text     = nama.uppercase()
            tvResProduk.text   = "Produk: $produk"
            tvResHarga.text    = "Rp ${df.format(harga)}"
            tvResJumlah.text   = jumlah.toString()
            tvResSubtotal.text = "Rp ${df.format(subtotal)}"
            tvResDiskon.text   = "- Rp ${df.format(diskon)}"
            tvResOngkir.text   = "Rp ${df.format(ongkir)}"
            tvResTotal.text    = "Rp ${df.format(totalBayar)}"
            tvResPromo.text    = promo.toString()
        }

        // Tombol Reset
        btnReset.setOnClickListener {
            etNamaPembeli.text.clear()
            spNamaProduk.setSelection(0)
            etHarga.text.clear()
            etJumlah.text.clear()
            spKota.setSelection(0)
            rgMember.check(R.id.rbNonMember)
            containerOutput.visibility = android.view.View.GONE
        }
    }
}
