package com.varas.shopapp.data.repository

import android.content.Context
import android.net.Uri
import com.varas.shopapp.data.remote.api.ProductApi
import com.varas.shopapp.data.remote.dto.RestockRequestDto
import com.varas.shopapp.data.remote.dto.toDomain
import com.varas.shopapp.data.remote.dto.toRequest
import com.varas.shopapp.data.remote.parseApiError
import com.varas.shopapp.data.remote.resolveMediaUrl
import com.varas.shopapp.domain.model.Product
import com.varas.shopapp.domain.model.ProductFilters
import com.varas.shopapp.domain.model.ProductPayload
import com.varas.shopapp.domain.repository.ProductRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepositoryImpl @Inject constructor(
    private val api: ProductApi,
    @ApplicationContext private val context: Context,
) : ProductRepository {

    override suspend fun getProducts(filters: ProductFilters): Result<Pair<List<Product>, Int>> =
        runCatching {
            val params = buildMap<String, String> {
                filters.search?.let   { put("search",    it) }
                filters.category?.let { put("category",  it.toString()) }
                filters.priceMin?.let { put("price_min", it.toString()) }
                filters.priceMax?.let { put("price_max", it.toString()) }
                filters.stockMin?.let { put("stock_min", it.toString()) }
                filters.isActive?.let { put("is_active", it.toString()) }
                filters.ordering?.let { put("ordering",  it) }
                put("page",      filters.page.toString())
                put("page_size", filters.pageSize.toString())
            }
            val response = api.getProducts(params)
            if (response.isSuccessful) {
                val body = response.body()!!
                Pair(body.results.map { it.toDomain() }, body.count)
            } else throw parseApiError(response.code(), response.errorBody())
        }

    override suspend fun getProduct(id: Int): Result<Product> = runCatching {
        val response = api.getProduct(id)
        if (response.isSuccessful) response.body()!!.toDomain()
        else throw parseApiError(response.code(), response.errorBody())
    }

    override suspend fun createProduct(payload: ProductPayload): Result<Product> = runCatching {
        val response = api.createProduct(payload.toRequest())
        if (response.isSuccessful) response.body()!!.toDomain()
        else throw parseApiError(response.code(), response.errorBody())
    }

    override suspend fun updateProduct(id: Int, payload: ProductPayload): Result<Product> =
        runCatching {
            val response = api.updateProduct(id, payload.toRequest())
            if (response.isSuccessful) response.body()!!.toDomain()
            else throw parseApiError(response.code(), response.errorBody())
        }

    override suspend fun deleteProduct(id: Int): Result<Unit> = runCatching {
        val response = api.deleteProduct(id)
        if (!response.isSuccessful) throw parseApiError(response.code(), response.errorBody())
    }

    override suspend fun restock(id: Int, quantity: Int): Result<Int> = runCatching {
        val response = api.restock(id, RestockRequestDto(quantity))
        if (response.isSuccessful) response.body()!!.newStock
        else throw parseApiError(response.code(), response.errorBody())
    }

    override suspend fun getStats(): Result<Map<String, Any>> = runCatching {
        val response = api.getStats()
        if (response.isSuccessful) {
            val s = response.body()!!
            mapOf(
                "total_active"   to s.totalActive,
                "total_inactive" to s.totalInactive,
                "avg_price"      to (s.avgPrice ?: 0.0),
                "total_stock"    to (s.totalStock ?: 0),
                "out_of_stock"   to s.outOfStock,
            )
        } else throw parseApiError(response.code(), response.errorBody())
    }

    override suspend fun uploadProductImage(id: Int, uri: Uri): Result<String> = runCatching {
        // Leer el archivo fuera del hilo principal
        val part     = withContext(Dispatchers.IO) { uri.toMultipart(context, fieldName = "image") }
        val response = api.uploadProductImage(id, part)
        if (response.isSuccessful) {
            // El backend devuelve una ruta relativa: se convierte en URL absoluta para Coil
            resolveMediaUrl(response.body()?.imageUrl)
                ?: error("El servidor no devolvió una URL de imagen")
        } else throw parseApiError(response.code(), response.errorBody())
    }
}
