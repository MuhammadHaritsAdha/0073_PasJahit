package com.example.pasjahit.data.local

import android.content.Context
import com.example.pasjahit.data.model.Customer
import com.example.pasjahit.data.model.GarmentModel
import com.example.pasjahit.data.model.LocalFileItem
import com.example.pasjahit.data.model.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LocalFileRepository(private val context: Context) {
    private val exportDir: File
        get() {
            val dir = File(context.filesDir, "exports")
            if (!dir.exists()) {
                dir.mkdirs()
            }
            return dir
        }

    private fun generateTimestamp(): String {
        return SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
    }

    private fun escapeCsv(text: String?): String {
        if (text == null) return ""
        val escaped = text.replace("\"", "\"\"")
        return if (escaped.contains(",") || escaped.contains("\n") || escaped.contains("\"")) {
            "\"$escaped\""
        } else {
            escaped
        }
    }

    suspend fun exportOrderNotaTxt(
        order: Order,
        customerName: String?,
        modelName: String?
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val fileName = "pasjahit_nota_${generateTimestamp()}.txt"
            val file = File(exportDir, fileName)
            val rupiahFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
                maximumFractionDigits = 0
            }
            val formattedPrice = try { rupiahFormat.format(order.price) } catch (_: Exception) { "Rp ${order.price}" }

            val content = StringBuilder().apply {
                appendLine("=========================================")
                appendLine("               PASJAHIT                  ")
                appendLine("          NOTA DETAIL PESANAN            ")
                appendLine("=========================================")
                appendLine("ID Pesanan     : ${order.id ?: "-"}")
                appendLine("Pelanggan      : ${customerName ?: order.customerName ?: "Pelanggan"}")
                appendLine("Model Pakaian  : ${modelName ?: order.modelName ?: "Model Pakaian"}")
                appendLine("Status         : ${order.status}")
                appendLine("Target Selesai : ${order.dueDate}")
                appendLine("Harga Total    : $formattedPrice")
                appendLine("-----------------------------------------")
                appendLine("UKURAN TUBUH (CM):")
                appendLine("  • Lingkar Dada (LD)    : ${order.chest} cm")
                appendLine("  • Lingkar Pinggang (LP): ${order.waist} cm")
                appendLine("  • Lingkar Panggul      : ${order.hip} cm")
                appendLine("  • Lebar Bahu           : ${order.shoulder} cm")
                appendLine("  • Panjang Baju         : ${order.length} cm")
                appendLine("-----------------------------------------")
                appendLine("Catatan        : ${order.notes ?: "-"}")
                appendLine("=========================================")
            }.toString()

            file.writeText(content, Charsets.UTF_8)
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun exportOrderNotaCsv(
        order: Order,
        customerName: String?,
        modelName: String?
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val fileName = "pasjahit_nota_${generateTimestamp()}.csv"
            val file = File(exportDir, fileName)

            val header = "ID Pesanan,Pelanggan,Model Pakaian,LD (cm),LP (cm),Panggul (cm),Bahu (cm),Panjang (cm),Harga (Rp),Target Selesai,Status,Catatan"
            val row = listOf(
                escapeCsv(order.id),
                escapeCsv(customerName ?: order.customerName ?: "Pelanggan"),
                escapeCsv(modelName ?: order.modelName ?: "Model Pakaian"),
                escapeCsv(order.chest.toString()),
                escapeCsv(order.waist.toString()),
                escapeCsv(order.hip.toString()),
                escapeCsv(order.shoulder.toString()),
                escapeCsv(order.length.toString()),
                escapeCsv(order.price.toLong().toString()),
                escapeCsv(order.dueDate),
                escapeCsv(order.status),
                escapeCsv(order.notes)
            ).joinToString(",")

            val content = "$header\n$row\n"
            file.writeText(content, Charsets.UTF_8)
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun exportOrdersRecapTxt(
        orders: List<Order>,
        customers: List<Customer>,
        models: List<GarmentModel>
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val fileName = "pasjahit_rekap_pesanan_${generateTimestamp()}.txt"
            val file = File(exportDir, fileName)
            val rupiahFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
                maximumFractionDigits = 0
            }

            val content = StringBuilder().apply {
                appendLine("==========================================================================================")
                appendLine("                                 PASJAHIT - REKAP PESANAN                                 ")
                appendLine("==========================================================================================")
                appendLine("Total Pesanan: ${orders.size}")
                appendLine("------------------------------------------------------------------------------------------")

                orders.forEachIndexed { index, ord ->
                    val custName = ord.customerName ?: customers.find { it.id == ord.customerId }?.name ?: "Pelanggan"
                    val modName = ord.modelName ?: models.find { it.id == ord.modelId }?.name ?: "Model"
                    val formattedPrice = try { rupiahFormat.format(ord.price) } catch (_: Exception) { "Rp ${ord.price}" }

                    appendLine("${index + 1}. $custName | $modName | Status: ${ord.status}")
                    appendLine("   Ukuran: LD:${ord.chest} LP:${ord.waist} Panggul:${ord.hip} Bahu:${ord.shoulder} P.Baju:${ord.length}")
                    appendLine("   Harga: $formattedPrice | Target: ${ord.dueDate}")
                    appendLine("------------------------------------------------------------------------------------------")
                }
            }.toString()

            file.writeText(content, Charsets.UTF_8)
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun exportOrdersRecapCsv(
        orders: List<Order>,
        customers: List<Customer>,
        models: List<GarmentModel>
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val fileName = "pasjahit_rekap_pesanan_${generateTimestamp()}.csv"
            val file = File(exportDir, fileName)

            val header = "No,ID Pesanan,Pelanggan,Model Pakaian,LD (cm),LP (cm),Panggul (cm),Bahu (cm),Panjang (cm),Harga (Rp),Target Selesai,Status,Catatan"
            val rows = orders.mapIndexed { index, ord ->
                val custName = ord.customerName ?: customers.find { it.id == ord.customerId }?.name ?: "Pelanggan"
                val modName = ord.modelName ?: models.find { it.id == ord.modelId }?.name ?: "Model"

                listOf(
                    (index + 1).toString(),
                    escapeCsv(ord.id),
                    escapeCsv(custName),
                    escapeCsv(modName),
                    escapeCsv(ord.chest.toString()),
                    escapeCsv(ord.waist.toString()),
                    escapeCsv(ord.hip.toString()),
                    escapeCsv(ord.shoulder.toString()),
                    escapeCsv(ord.length.toString()),
                    escapeCsv(ord.price.toLong().toString()),
                    escapeCsv(ord.dueDate),
                    escapeCsv(ord.status),
                    escapeCsv(ord.notes)
                ).joinToString(",")
            }

            val content = (listOf(header) + rows).joinToString("\n") + "\n"
            file.writeText(content, Charsets.UTF_8)
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun listExportedFiles(): List<LocalFileItem> = withContext(Dispatchers.IO) {
        val files = exportDir.listFiles { f ->
            f.isFile && (f.extension.equals("txt", ignoreCase = true) || f.extension.equals("csv", ignoreCase = true))
        } ?: emptyArray()

        files.sortedByDescending { it.lastModified() }.map { file ->
            LocalFileItem(
                name = file.name,
                path = file.absolutePath,
                extension = file.extension.lowercase(),
                sizeKb = (file.length() + 1023) / 1024,
                lastModified = file.lastModified(),
                file = file
            )
        }
    }

    suspend fun readFileContent(file: File): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (!file.exists()) {
                return@withContext Result.failure(Exception("File tidak ditemukan"))
            }
            val ext = file.extension.lowercase()
            if (ext != "txt" && ext != "csv") {
                return@withContext Result.failure(Exception("Format file tidak didukung (.txt / .csv sahaja)"))
            }
            val maxSize = 1024 * 1024L // 1 MB (REQ-44)
            if (file.length() > maxSize) {
                return@withContext Result.failure(Exception("Ukuran file melebihi batas maksimum 1 MB"))
            }
            val text = file.readText(Charsets.UTF_8)
            Result.success(text)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteFile(file: File): Boolean = withContext(Dispatchers.IO) {
        if (file.exists()) {
            file.delete()
        } else {
            false
        }
    }
}
