package br.com.gconta.crm.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DriveUploadQueueTest {

    @Test
    fun roundTrip_preservesSpecialCharactersAndDocumentId() {
        val items = listOf(
            PendingDriveUpload(
                id = "up-1",
                documentId = "doc_abc_123",
                fileName = "guia \"DAS\" {12-2026}.pdf",
                mimeType = "application/pdf",
                filePath = "/storage/emulated/0/Download/guia \"DAS\" {12-2026}.pdf",
                clientName = "Tech Brasil Soluções & Cia",
                documentTitle = "Apuração Mensal — Simples Nacional",
                category = "FISCAL",
                createdAtMillis = 1764800000000L
            ),
            PendingDriveUpload(
                id = "up-2",
                documentId = "",
                fileName = "balancete_q4.csv",
                mimeType = "text/csv",
                filePath = "/tmp/balancete_q4.csv",
                clientName = "Vértice Logística S.A.",
                documentTitle = "Balancete Q4",
                category = "BALANCETE",
                createdAtMillis = 1764800005000L
            )
        )

        val json = DriveUploadQueueSerializer.serializeQueue(items)
        val restored = DriveUploadQueueSerializer.deserializeQueue(json)

        assertEquals(items, restored)
    }

    @Test
    fun emptyList_serializesToEmptyJsonArrayAndDeserializesToEmptyList() {
        val json = DriveUploadQueueSerializer.serializeQueue(emptyList())
        assertEquals("[]", json)
        assertTrue(DriveUploadQueueSerializer.deserializeQueue(json).isEmpty())
        assertTrue(DriveUploadQueueSerializer.deserializeQueue("").isEmpty())
    }

    @Test
    fun corruptedJson_returnsEmptyListWithoutThrowing() {
        val restored = DriveUploadQueueSerializer.deserializeQueue("{not-valid-json[")
        assertTrue(restored.isEmpty())
    }
}
