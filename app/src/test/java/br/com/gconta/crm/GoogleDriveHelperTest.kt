package br.com.gconta.crm

import br.com.gconta.crm.data.remote.GoogleDriveAuthHelper
import br.com.gconta.crm.data.remote.GoogleDriveService
import org.junit.Assert.assertEquals
import org.junit.Test

class GoogleDriveHelperTest {

    @Test
    fun extractDriveFileId_handlesUrlsAndRawIds() {
        assertEquals(
            "1abcXYZ_987",
            GoogleDriveService.extractDriveFileId("https://drive.google.com/file/d/1abcXYZ_987/view?usp=sharing")
        )
        assertEquals(
            "1queryId_456",
            GoogleDriveService.extractDriveFileId("https://drive.google.com/open?id=1queryId_456")
        )
        assertEquals("rawDriveId", GoogleDriveService.extractDriveFileId("rawDriveId"))
    }

    @Test
    fun normalizeDriveUrl_preservesHttpsOrBuildsViewUrl() {
        val fullUrl = "https://drive.google.com/file/d/1abc/view"
        assertEquals(fullUrl, GoogleDriveService.normalizeDriveUrl(fullUrl))
        assertEquals(
            "https://drive.google.com/file/d/1abc/view",
            GoogleDriveService.normalizeDriveUrl("1abc")
        )
        assertEquals("https://drive.google.com", GoogleDriveService.normalizeDriveUrl("  "))
    }

    @Test
    fun driveFileScope_matchesOfficialGoogleDriveFileScope() {
        assertEquals("https://www.googleapis.com/auth/drive.file", GoogleDriveAuthHelper.DRIVE_FILE_SCOPE)
    }
}
