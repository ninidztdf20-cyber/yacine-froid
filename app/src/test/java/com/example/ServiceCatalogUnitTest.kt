package com.example

import com.example.core.PdfInvoiceGenerator
import com.example.domain.ServiceCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ServiceCatalogUnitTest {

    @Test
    fun couponEvaluation_handlesValidAndGiftCodes() {
        val welcome = ServiceCatalog.evaluateCoupon("welcome15")
        assertNotNull(welcome)
        assertEquals(15, welcome!!.first)

        val gift = ServiceCatalog.evaluateCoupon("GIFT3030")
        assertNotNull(gift)
        assertEquals(15, gift!!.first)

        assertNull(ServiceCatalog.evaluateCoupon("INVALID"))
    }

    @Test
    fun loyaltyLevelAndMilestoneGifts_progressCorrectly() {
        assertEquals("برونزي", ServiceCatalog.loyaltyLevelForOrders(0).nameAr)
        assertEquals("فضي", ServiceCatalog.loyaltyLevelForOrders(3).nameAr)
        assertEquals("ماسي VIP", ServiceCatalog.loyaltyLevelForOrders(20).nameAr)
        assertEquals("GIFT3030", ServiceCatalog.giftCodeForMilestone(3))
        assertEquals("GIFT2020", ServiceCatalog.giftCodeForMilestone(25))
    }

    @Test
    fun qrVerificationMatrix_isSquareAndNonEmpty() {
        val matrix = PdfInvoiceGenerator.generateVerificationMatrix("YACINE|YCN-1234|0669311364", 15)
        assertEquals(15, matrix.size)
        assertEquals(15, matrix[0].size)
        assertTrue(matrix[0][0]) // finder corner top-left
        assertTrue(matrix[0][14]) // finder corner top-right
    }

    @Test
    fun electricityEstimator_computesReasonableValues() {
        val (kwh, dzd) = ServiceCatalog.estimateMonthlyElectricityDzd(1000, 5.0)
        assertEquals(150.0, kwh, 0.1)
        assertTrue(dzd > 600.0)
    }
}
