package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ProductCategory
import com.example.data.ProductEntity
import com.example.data.QasimDatabase
import com.example.data.QasimRepository
import com.example.data.SeedData
import com.example.ui.formatPkr
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class QasimCatalogTest {

    private lateinit var db: QasimDatabase
    private lateinit var repo: QasimRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, QasimDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = QasimRepository(db.qasimDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun appName_isQasimBookCenter() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Qasim Book Center", context.getString(R.string.app_name))
    }

    @Test
    fun seedCatalog_hasAtLeast50ProductsAndAllRequiredSections() {
        assertTrue("Expected 50+ products, got ${SeedData.products.size}", SeedData.products.size >= 50)
        assertEquals(10, SeedData.services.size)

        // Verify Classes 1 through 10 are covered
        for (grade in 1..10) {
            assertTrue(
                "Missing Class $grade book",
                SeedData.products.any { it.name.contains("Class $grade ") }
            )
        }

        // Verify key stationery & notebook items
        assertTrue(SeedData.products.any { it.name.contains("Geometry Box") })
        assertTrue(SeedData.products.any { it.name.contains("Ballpoint Pen") })
        assertTrue(SeedData.products.any { it.name.contains("A4 Copier Paper") })
        assertTrue(SeedData.products.any { it.name.contains("Single Line Register") })
    }

    @Test
    fun formatPkr_formatsWithCommas() {
        assertEquals("Rs. 30", formatPkr(30))
        assertEquals("Rs. 1,200", formatPkr(1200))
        assertEquals("Rs. 12,500", formatPkr(12500))
    }

    @Test
    fun adminCrud_addEditAndDeleteProduct_persistsInRoom() = runTest {
        repo.ensureSeeded()
        val initialCount = repo.products.first().size
        assertEquals(SeedData.products.size, initialCount)

        // ADD
        val newProduct = ProductEntity(
            id = "test_prod_1",
            name = "Oxford Urdu Dictionary",
            category = ProductCategory.SCHOOL_BOOKS.name,
            subCategory = "Reference",
            pricePkr = 950,
            unitLabel = "Hardcover",
            description = "Pocket Urdu-English reference dictionary.",
            brandOrBoard = "Academic Press",
            drawableKey = "file:/tmp/sample_photo.jpg",
            inStock = true
        )
        repo.addOrUpdateProduct(newProduct)
        assertEquals(initialCount + 1, repo.products.first().size)

        // EDIT (price, title, photo)
        val edited = newProduct.copy(
            name = "Oxford Urdu Dictionary (2nd Ed)",
            pricePkr = 1100,
            drawableKey = "prod_book_grammar"
        )
        repo.addOrUpdateProduct(edited)
        val stored = repo.products.first().find { it.id == "test_prod_1" }
        assertNotNull(stored)
        assertEquals("Oxford Urdu Dictionary (2nd Ed)", stored?.name)
        assertEquals(1100, stored?.pricePkr)
        assertEquals("prod_book_grammar", stored?.drawableKey)

        // Add to cart & wishlist then DELETE -> should clean both
        repo.addToCart("test_prod_1", 2)
        repo.toggleWishlist("test_prod_1")
        assertTrue(repo.wishlistIds.first().contains("test_prod_1"))

        repo.deleteProduct("test_prod_1")
        assertNull(repo.products.first().find { it.id == "test_prod_1" })
        assertFalse(repo.wishlistIds.first().contains("test_prod_1"))
        assertTrue(repo.cartItems.first().isEmpty())
    }
}
